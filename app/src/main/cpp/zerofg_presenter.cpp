// ZeroFG Phase 1 presenter for Lumiya Phoenix (clean 9.82 line).
//
// GLES renders into a ring of AHardwareBuffers; this native Vulkan
// presenter imports each AHB, blits it 1:1 (scaled to swapchain extent,
// Y-flipped for GLES bottom-left origin) to a plain SurfaceView's
// swapchain and presents FIFO. No frame generation (phase 2).
//
// Design choices, from the assessment + probe GO on S24 (Vulkan 1.3,
// synchronization2, shaderStorageImageExtendedFormats, AHB bridge and
// native-fence fds pixel-verified):
//  - Vulkan dlopen'd, no -lvulkan link: loads and reports fail-open on
//    devices with no Vulkan loader, exactly like the probe.
//  - BUILD 9.84: dedicated presenter thread owns the blocking Vulkan
//    submit (vkAcquireNextImageKHR FIFO acquire + queuePresent). The
//    9.83-diag timing log convicted the synchronous GL-thread submit:
//    18.9 ms/frame average, 61% of the frame interval, vsync-quantised
//    alternating waits halving FPS and starving per-frame rezzing
//    work on the GL thread. The GL thread now only blit-copies into a
//    ring slot, creates the fence fd, enqueues and returns; the
//    hidden GL surface keeps eglSwapInterval(1) pacing and the ring
//    absorbs phase between the two pacers (+~1 frame latency).
//    Slot state is atomic and no lock is held across a blocking
//    Vulkan call, so presenter acquire can never block GL slot
//    acquire/bind/fence. Lifecycle ops quiesce the presenter thread
//    (drop queued, wait out the in-flight present, bounded by the
//    100 ms acquire timeout) before touching swapchain/ring.
//  - GLES -> Vulkan sync: EGL native-fence fd imported TEMPORARY into a
//    per-slot external SYNC_FD semaphore (probe-verified path).
//  - Vulkan -> GLES sync: CPU fence per slot; a slot is only re-handed
//    to GLES after its blit fence signals, so GLES can never overwrite
//    an AHB Vulkan is still reading. No exported fd needed phase 1.
//  - AHB VkImage layout rests at GENERAL (external/GLES-owned); each
//    blit transitions GENERAL -> TRANSFER_SRC_OPTIMAL -> GENERAL.
//    First use is GENERAL, never UNDEFINED, so GLES content is kept
//    (probe step 10).
//  - Render-complete semaphores are per swapchain image (the correct
//    reuse pattern); acquire semaphores are per ring slot.
//
// Fail-open: every failure returns a negative status, records
// lastError/failures, and DEVICE_LOST (or repeated swapchain failure)
// latches state=FAILED for Java to poll, destroy, and fall back to the
// GLSurfaceView path. Nothing aborts or throws across JNI.

#define VK_USE_PLATFORM_ANDROID_KHR
#include <vulkan/vulkan.h>

#include <android/hardware_buffer.h>
#include <android/log.h>
#include <android/native_window.h>
#include <android/native_window_jni.h>
#include <EGL/egl.h>
#include <EGL/eglext.h>
#include <GLES3/gl3.h>
#include <GLES2/gl2ext.h>
#include <jni.h>

#include <dlfcn.h>
#include <unistd.h>

#include <algorithm>
#include <cmath>
#include <chrono>
#include <atomic>
#include <condition_variable>
#include <deque>
#include <cstdarg>
#include <cstdint>
#include <cstdio>
#include <cstring>
#include <mutex>
#include <string>
#include <thread>
#include <type_traits>
#include <vector>

#include "zerofg_presenter.h"
#include "zerofg/include/zerofg/zerofg.h"  // BUILD 9.85 vendored ZeroFG v1.3.0 (Apache-2.0, see zerofg/NOTICE)

namespace {

using namespace zerofgpresenter;

constexpr const char* kTag = "ZeroFgPresenter";

void logInfo(const char* fmt, ...) {
    char buf[512];
    va_list ap; va_start(ap, fmt);
    vsnprintf(buf, sizeof(buf), fmt, ap);
    va_end(ap);
    __android_log_print(ANDROID_LOG_INFO, kTag, "%s", buf);
}
void logWarn(const char* fmt, ...) {
    char buf[512];
    va_list ap; va_start(ap, fmt);
    vsnprintf(buf, sizeof(buf), fmt, ap);
    va_end(ap);
    __android_log_print(ANDROID_LOG_WARN, kTag, "%s", buf);
}

bool hasExt(const std::vector<std::string>& exts, const char* name) {
    for (const auto& e : exts) if (e == name) return true;
    return false;
}

// ---------------------------------------------------------------------------
// Vulkan entry points, resolved at runtime from libvulkan.so (probe pattern).
// ---------------------------------------------------------------------------
struct Vk {
    void* lib = nullptr;
    PFN_vkGetInstanceProcAddr getInstanceProcAddr = nullptr;
    PFN_vkGetDeviceProcAddr getDeviceProcAddr = nullptr;

    PFN_vkEnumerateInstanceVersion enumerateInstanceVersion = nullptr;
    PFN_vkEnumerateInstanceExtensionProperties enumerateInstanceExtensions = nullptr;
    PFN_vkCreateInstance createInstance = nullptr;
    PFN_vkDestroyInstance destroyInstance = nullptr;
    PFN_vkEnumeratePhysicalDevices enumeratePhysicalDevices = nullptr;
    PFN_vkGetPhysicalDeviceProperties getPhysicalDeviceProperties = nullptr;
    PFN_vkGetPhysicalDeviceFeatures2 getPhysicalDeviceFeatures2 = nullptr;
    PFN_vkGetPhysicalDeviceQueueFamilyProperties getQueueFamilyProperties = nullptr;
    PFN_vkEnumerateDeviceExtensionProperties enumerateDeviceExtensions = nullptr;
    PFN_vkGetPhysicalDeviceFormatProperties getFormatProperties = nullptr;
    PFN_vkGetPhysicalDeviceMemoryProperties getMemoryProperties = nullptr;
    PFN_vkCreateDevice createDevice = nullptr;
    PFN_vkDestroyDevice destroyDevice = nullptr;
    PFN_vkGetDeviceQueue getDeviceQueue = nullptr;
    PFN_vkDeviceWaitIdle deviceWaitIdle = nullptr;
    PFN_vkQueueWaitIdle queueWaitIdle = nullptr;
    PFN_vkCreateImage createImage = nullptr;
    PFN_vkCreateImageView createImageView = nullptr;
    PFN_vkDestroyImageView destroyImageView = nullptr;
    PFN_vkGetPhysicalDeviceProperties2 getPhysicalDeviceProperties2 = nullptr;
    PFN_vkDestroyImage destroyImage = nullptr;
    PFN_vkAllocateMemory allocateMemory = nullptr;
    PFN_vkFreeMemory freeMemory = nullptr;
    PFN_vkBindImageMemory bindImageMemory = nullptr;
    PFN_vkCreateCommandPool createCommandPool = nullptr;
    PFN_vkDestroyCommandPool destroyCommandPool = nullptr;
    PFN_vkAllocateCommandBuffers allocateCommandBuffers = nullptr;
    PFN_vkFreeCommandBuffers freeCommandBuffers = nullptr;
    PFN_vkBeginCommandBuffer beginCommandBuffer = nullptr;
    PFN_vkEndCommandBuffer endCommandBuffer = nullptr;
    PFN_vkResetCommandBuffer resetCommandBuffer = nullptr;
    PFN_vkCmdPipelineBarrier cmdPipelineBarrier = nullptr;
    PFN_vkCmdBlitImage cmdBlitImage = nullptr;
    PFN_vkCreateFence createFence = nullptr;
    PFN_vkDestroyFence destroyFence = nullptr;
    PFN_vkWaitForFences waitForFences = nullptr;
    PFN_vkResetFences resetFences = nullptr;
    PFN_vkGetFenceStatus getFenceStatus = nullptr;
    PFN_vkQueueSubmit queueSubmit = nullptr;
    PFN_vkCreateSemaphore createSemaphore = nullptr;
    PFN_vkDestroySemaphore destroySemaphore = nullptr;
    PFN_vkGetAndroidHardwareBufferPropertiesANDROID getAhbProperties = nullptr;
    PFN_vkImportSemaphoreFdKHR importSemaphoreFd = nullptr;
    // Surface / swapchain.
    PFN_vkCreateAndroidSurfaceKHR createAndroidSurface = nullptr;
    PFN_vkDestroySurfaceKHR destroySurface = nullptr;
    PFN_vkGetPhysicalDeviceSurfaceSupportKHR getSurfaceSupport = nullptr;
    PFN_vkGetPhysicalDeviceSurfaceCapabilitiesKHR getSurfaceCapabilities = nullptr;
    PFN_vkGetPhysicalDeviceSurfaceFormatsKHR getSurfaceFormats = nullptr;
    PFN_vkGetPhysicalDeviceSurfacePresentModesKHR getSurfacePresentModes = nullptr;
    PFN_vkCreateSwapchainKHR createSwapchain = nullptr;
    PFN_vkDestroySwapchainKHR destroySwapchain = nullptr;
    PFN_vkGetSwapchainImagesKHR getSwapchainImages = nullptr;
    PFN_vkAcquireNextImageKHR acquireNextImage = nullptr;
    PFN_vkQueuePresentKHR queuePresent = nullptr;

    bool loadLibrary() {
        lib = dlopen("libvulkan.so", RTLD_NOW | RTLD_LOCAL);
        if (!lib) return false;
        getInstanceProcAddr = reinterpret_cast<PFN_vkGetInstanceProcAddr>(
            dlsym(lib, "vkGetInstanceProcAddr"));
        return getInstanceProcAddr != nullptr;
    }
    void unloadLibrary() {
        if (lib) { dlclose(lib); lib = nullptr; }
    }
    template <typename T> T global(const char* name) const {
        return reinterpret_cast<T>(getInstanceProcAddr(nullptr, name));
    }
    template <typename T> T inst(VkInstance i, const char* name) const {
        return reinterpret_cast<T>(getInstanceProcAddr(i, name));
    }
    template <typename T> T dev(VkInstance i, VkDevice d, const char* name) const {
        PFN_vkVoidFunction fn = nullptr;
        if (getDeviceProcAddr && d) fn = getDeviceProcAddr(d, name);
        if (!fn) fn = getInstanceProcAddr(i, name);
        return reinterpret_cast<T>(fn);
    }
    void loadInstanceFns(VkInstance instance) {
        destroyInstance = inst<PFN_vkDestroyInstance>(instance, "vkDestroyInstance");
        getDeviceProcAddr = inst<PFN_vkGetDeviceProcAddr>(instance, "vkGetDeviceProcAddr");
        enumeratePhysicalDevices = inst<PFN_vkEnumeratePhysicalDevices>(
            instance, "vkEnumeratePhysicalDevices");
        getPhysicalDeviceProperties = inst<PFN_vkGetPhysicalDeviceProperties>(
            instance, "vkGetPhysicalDeviceProperties");
        getPhysicalDeviceFeatures2 = inst<PFN_vkGetPhysicalDeviceFeatures2>(
            instance, "vkGetPhysicalDeviceFeatures2");
        if (!getPhysicalDeviceFeatures2)
            getPhysicalDeviceFeatures2 = inst<PFN_vkGetPhysicalDeviceFeatures2>(
                instance, "vkGetPhysicalDeviceFeatures2KHR");
        getPhysicalDeviceProperties2 = inst<PFN_vkGetPhysicalDeviceProperties2>(
            instance, "vkGetPhysicalDeviceProperties2");
        if (!getPhysicalDeviceProperties2)
            getPhysicalDeviceProperties2 = inst<PFN_vkGetPhysicalDeviceProperties2>(
                instance, "vkGetPhysicalDeviceProperties2KHR");
        getQueueFamilyProperties = inst<PFN_vkGetPhysicalDeviceQueueFamilyProperties>(
            instance, "vkGetPhysicalDeviceQueueFamilyProperties");
        enumerateDeviceExtensions = inst<PFN_vkEnumerateDeviceExtensionProperties>(
            instance, "vkEnumerateDeviceExtensionProperties");
        getFormatProperties = inst<PFN_vkGetPhysicalDeviceFormatProperties>(
            instance, "vkGetPhysicalDeviceFormatProperties");
        getMemoryProperties = inst<PFN_vkGetPhysicalDeviceMemoryProperties>(
            instance, "vkGetPhysicalDeviceMemoryProperties");
        createDevice = inst<PFN_vkCreateDevice>(instance, "vkCreateDevice");
        createAndroidSurface = inst<PFN_vkCreateAndroidSurfaceKHR>(
            instance, "vkCreateAndroidSurfaceKHR");
        destroySurface = inst<PFN_vkDestroySurfaceKHR>(instance, "vkDestroySurfaceKHR");
        getSurfaceSupport = inst<PFN_vkGetPhysicalDeviceSurfaceSupportKHR>(
            instance, "vkGetPhysicalDeviceSurfaceSupportKHR");
        getSurfaceCapabilities = inst<PFN_vkGetPhysicalDeviceSurfaceCapabilitiesKHR>(
            instance, "vkGetPhysicalDeviceSurfaceCapabilitiesKHR");
        getSurfaceFormats = inst<PFN_vkGetPhysicalDeviceSurfaceFormatsKHR>(
            instance, "vkGetPhysicalDeviceSurfaceFormatsKHR");
        getSurfacePresentModes = inst<PFN_vkGetPhysicalDeviceSurfacePresentModesKHR>(
            instance, "vkGetPhysicalDeviceSurfacePresentModesKHR");
    }
    void loadDeviceFns(VkInstance instance, VkDevice device) {
        auto D = [&](auto& slot, const char* name) {
            slot = dev<typename std::decay<decltype(slot)>::type>(instance, device, name);
        };
        D(destroyDevice, "vkDestroyDevice");
        D(getDeviceQueue, "vkGetDeviceQueue");
        D(deviceWaitIdle, "vkDeviceWaitIdle");
        D(queueWaitIdle, "vkQueueWaitIdle");
        D(createImage, "vkCreateImage");
        D(createImageView, "vkCreateImageView");
        D(destroyImageView, "vkDestroyImageView");
        D(destroyImage, "vkDestroyImage");
        D(allocateMemory, "vkAllocateMemory");
        D(freeMemory, "vkFreeMemory");
        D(bindImageMemory, "vkBindImageMemory");
        D(createCommandPool, "vkCreateCommandPool");
        D(destroyCommandPool, "vkDestroyCommandPool");
        D(allocateCommandBuffers, "vkAllocateCommandBuffers");
        D(freeCommandBuffers, "vkFreeCommandBuffers");
        D(beginCommandBuffer, "vkBeginCommandBuffer");
        D(endCommandBuffer, "vkEndCommandBuffer");
        D(resetCommandBuffer, "vkResetCommandBuffer");
        D(cmdPipelineBarrier, "vkCmdPipelineBarrier");
        D(cmdBlitImage, "vkCmdBlitImage");
        D(createFence, "vkCreateFence");
        D(destroyFence, "vkDestroyFence");
        D(waitForFences, "vkWaitForFences");
        D(resetFences, "vkResetFences");
        D(getFenceStatus, "vkGetFenceStatus");
        D(queueSubmit, "vkQueueSubmit");
        D(createSemaphore, "vkCreateSemaphore");
        D(destroySemaphore, "vkDestroySemaphore");
        D(getAhbProperties, "vkGetAndroidHardwareBufferPropertiesANDROID");
        D(importSemaphoreFd, "vkImportSemaphoreFdKHR");
        D(createSwapchain, "vkCreateSwapchainKHR");
        D(destroySwapchain, "vkDestroySwapchainKHR");
        D(getSwapchainImages, "vkGetSwapchainImagesKHR");
        D(acquireNextImage, "vkAcquireNextImageKHR");
        D(queuePresent, "vkQueuePresentKHR");
    }
};

std::vector<std::string> instanceExtensions(const Vk& vk) {
    std::vector<std::string> out;
    if (!vk.enumerateInstanceExtensions) return out;
    uint32_t count = 0;
    if (vk.enumerateInstanceExtensions(nullptr, &count, nullptr) == VK_SUCCESS &&
        count > 0) {
        std::vector<VkExtensionProperties> props(count);
        if (vk.enumerateInstanceExtensions(nullptr, &count, props.data()) ==
            VK_SUCCESS)
            for (uint32_t i = 0; i < count; ++i) out.emplace_back(props[i].extensionName);
    }
    return out;
}

std::vector<std::string> deviceExtensions(const Vk& vk, VkPhysicalDevice phys) {
    std::vector<std::string> out;
    if (!vk.enumerateDeviceExtensions) return out;
    uint32_t count = 0;
    if (vk.enumerateDeviceExtensions(phys, nullptr, &count, nullptr) == VK_SUCCESS &&
        count > 0) {
        std::vector<VkExtensionProperties> props(count);
        if (vk.enumerateDeviceExtensions(phys, nullptr, &count, props.data()) ==
            VK_SUCCESS)
            for (uint32_t i = 0; i < count; ++i) out.emplace_back(props[i].extensionName);
    }
    return out;
}

// Shared instance/physical-device selection for capability + create.
// Caller owns vk.lib and must destroy instance / unload on failure paths
// it controls; on success ownership passes to the caller.
struct DeviceSelection {
    VkInstance instance = VK_NULL_HANDLE;
    VkPhysicalDevice phys = VK_NULL_HANDLE;
    uint32_t queueFamily = UINT32_MAX;
    bool sync2 = false;
    bool storageExtFormats = false;
    bool shaderFloat16 = false;  // BUILD 9.86
    std::vector<std::string> instExts;
    std::vector<std::string> devExts;
    std::string deviceName;
};

bool selectDevice(Vk& vk, DeviceSelection& sel, std::string& error) {
    vk.enumerateInstanceExtensions =
        vk.global<PFN_vkEnumerateInstanceExtensionProperties>(
            "vkEnumerateInstanceExtensionProperties");
    vk.createInstance = vk.global<PFN_vkCreateInstance>("vkCreateInstance");
    if (!vk.createInstance) { error = "vkCreateInstance unavailable"; return false; }
    sel.instExts = instanceExtensions(vk);

    std::vector<const char*> enableInst;
    for (const char* name : {VK_KHR_SURFACE_EXTENSION_NAME,
                             VK_KHR_ANDROID_SURFACE_EXTENSION_NAME})
        if (hasExt(sel.instExts, name)) enableInst.push_back(name);

    VkApplicationInfo app{};
    app.sType = VK_STRUCTURE_TYPE_APPLICATION_INFO;
    app.pApplicationName = "LumiyaPhoenixZeroFg";
    app.applicationVersion = VK_MAKE_VERSION(1, 0, 0);
    app.pEngineName = "ZeroFgPresenter";
    app.engineVersion = VK_MAKE_VERSION(1, 0, 0);
    app.apiVersion = VK_API_VERSION_1_3;
    VkInstanceCreateInfo ici{};
    ici.sType = VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO;
    ici.pApplicationInfo = &app;
    ici.enabledExtensionCount = (uint32_t)enableInst.size();
    ici.ppEnabledExtensionNames = enableInst.empty() ? nullptr : enableInst.data();
    VkResult res = vk.createInstance(&ici, nullptr, &sel.instance);
    if (res != VK_SUCCESS) {
        char buf[128];
        snprintf(buf, sizeof(buf), "vkCreateInstance(1.3) VkResult=%d", (int)res);
        error = buf;
        return false;
    }
    vk.loadInstanceFns(sel.instance);
    if (!vk.enumeratePhysicalDevices || !vk.getPhysicalDeviceProperties ||
        !vk.createDevice) {
        error = "core instance entry points missing";
        return false;
    }
    uint32_t count = 0;
    res = vk.enumeratePhysicalDevices(sel.instance, &count, nullptr);
    if (res != VK_SUCCESS || count == 0) {
        error = "no Vulkan physical devices";
        return false;
    }
    std::vector<VkPhysicalDevice> devices(count);
    res = vk.enumeratePhysicalDevices(sel.instance, &count, devices.data());
    if (res != VK_SUCCESS || count == 0) {
        error = "vkEnumeratePhysicalDevices failed";
        return false;
    }
    sel.phys = devices[0];
    for (auto d : devices) {
        VkPhysicalDeviceProperties props{};
        vk.getPhysicalDeviceProperties(d, &props);
        if (props.deviceType == VK_PHYSICAL_DEVICE_TYPE_DISCRETE_GPU ||
            props.deviceType == VK_PHYSICAL_DEVICE_TYPE_INTEGRATED_GPU) {
            sel.phys = d;
            break;
        }
    }
    VkPhysicalDeviceProperties props{};
    vk.getPhysicalDeviceProperties(sel.phys, &props);
    sel.deviceName = props.deviceName;
    if (props.apiVersion < VK_API_VERSION_1_3) {
        error = "physical device apiVersion < 1.3";
        return false;
    }
    if (vk.getPhysicalDeviceFeatures2) {
        VkPhysicalDeviceVulkan13Features f13{};
        f13.sType = VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_VULKAN_1_3_FEATURES;
        VkPhysicalDeviceVulkan12Features f12{};
        f12.sType = VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_VULKAN_1_2_FEATURES;
        f12.pNext = &f13;
        VkPhysicalDeviceFeatures2 f2{};
        f2.sType = VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_FEATURES_2;
        f2.pNext = &f12;
        vk.getPhysicalDeviceFeatures2(sel.phys, &f2);
        sel.sync2 = f13.synchronization2 == VK_TRUE;
        sel.shaderFloat16 = f12.shaderFloat16 == VK_TRUE;
        sel.storageExtFormats =
            f2.features.shaderStorageImageExtendedFormats == VK_TRUE;
    }
    sel.devExts = deviceExtensions(vk, sel.phys);
    if (vk.getQueueFamilyProperties) {
        uint32_t qCount = 0;
        vk.getQueueFamilyProperties(sel.phys, &qCount, nullptr);
        std::vector<VkQueueFamilyProperties> qprops(qCount);
        if (qCount > 0)
            vk.getQueueFamilyProperties(sel.phys, &qCount, qprops.data());
        for (uint32_t i = 0; i < qCount; ++i) {
            if ((qprops[i].queueFlags & VK_QUEUE_GRAPHICS_BIT) &&
                (qprops[i].queueFlags & VK_QUEUE_COMPUTE_BIT) &&
                qprops[i].queueCount > 0) {
                sel.queueFamily = i;
                break;
            }
        }
    }
    return true;
}

void destroySelection(Vk& vk, DeviceSelection& sel) {
    if (sel.instance && vk.destroyInstance)
        vk.destroyInstance(sel.instance, nullptr);
    sel.instance = VK_NULL_HANDLE;
}

// ---------------------------------------------------------------------------
// Capability check (cached process-wide; creates and destroys an instance).
// ---------------------------------------------------------------------------
std::mutex g_capMutex;
bool g_capDone = false;
int32_t g_capMask = 0;
std::string g_capReport;
std::mutex g_createErrorMutex;
std::string g_lastCreateError;

void setLastCreateError(const std::string& e) {
    std::lock_guard<std::mutex> lock(g_createErrorMutex);
    g_lastCreateError = e;
    logWarn("create failed: %s", e.c_str());
}

int32_t runCapabilityCheck(std::string& report) {
    std::string text;
    auto line = [&](bool ok, const char* what) {
        text += ok ? "PASS " : "FAIL ";
        text += what;
        text += '\n';
    };
    Vk vk;
    if (!vk.loadLibrary()) {
        report = "FAIL dlopen libvulkan.so\n";
        return 0;
    }
    DeviceSelection sel;
    std::string error;
    bool selected = selectDevice(vk, sel, error);
    int32_t mask = 0;
    if (selected) {
        mask |= kCapVulkan13;
        line(true, "Vulkan 1.3 instance + physical device");
        text += "INFO device=\"" + sel.deviceName + "\"\n";
        if (sel.sync2) mask |= kCapSync2;
        line(sel.sync2, "synchronization2");
        if (sel.storageExtFormats) mask |= kCapStorageExtFormats;
        line(sel.storageExtFormats, "shaderStorageImageExtendedFormats");
        bool surface = hasExt(sel.instExts, VK_KHR_SURFACE_EXTENSION_NAME) &&
                       hasExt(sel.instExts, VK_KHR_ANDROID_SURFACE_EXTENSION_NAME);
        if (surface) mask |= kCapAndroidSurface;
        line(surface, "VK_KHR_surface + VK_KHR_android_surface");
        struct ExtCase { const char* name; int32_t bit; };
        for (auto c : {ExtCase{VK_ANDROID_EXTERNAL_MEMORY_ANDROID_HARDWARE_BUFFER_EXTENSION_NAME, kCapAhbExtension},
                       ExtCase{VK_KHR_EXTERNAL_SEMAPHORE_FD_EXTENSION_NAME, kCapExternalSemaphoreFd},
                       ExtCase{VK_KHR_SWAPCHAIN_EXTENSION_NAME, kCapSwapchain}}) {
            bool present = hasExt(sel.devExts, c.name);
            if (present) mask |= c.bit;
            line(present, c.name);
        }
        if (sel.queueFamily != UINT32_MAX) mask |= kCapGraphicsQueue;
        line(sel.queueFamily != UINT32_MAX, "graphics+compute queue family");
        if (vk.getFormatProperties) {
            VkFormatProperties fp{};
            vk.getFormatProperties(sel.phys, VK_FORMAT_A2B10G10R10_UNORM_PACK32, &fp);
            bool storage = (fp.optimalTilingFeatures &
                            VK_FORMAT_FEATURE_STORAGE_IMAGE_BIT) != 0;
            if (storage) mask |= kCapA2b10Storage;
            line(storage, "A2B10G10R10_UNORM_PACK32 optimal storage image");
            vk.getFormatProperties(sel.phys, VK_FORMAT_R8G8B8A8_UNORM, &fp);
            bool blitSrc = (fp.optimalTilingFeatures &
                            (VK_FORMAT_FEATURE_BLIT_SRC_BIT |
                             VK_FORMAT_FEATURE_SAMPLED_IMAGE_BIT |
                             VK_FORMAT_FEATURE_TRANSFER_SRC_BIT)) ==
                           (VK_FORMAT_FEATURE_BLIT_SRC_BIT |
                            VK_FORMAT_FEATURE_SAMPLED_IMAGE_BIT |
                            VK_FORMAT_FEATURE_TRANSFER_SRC_BIT);
            if (blitSrc) mask |= kCapRgba8BlitSrc;
            line(blitSrc, "R8G8B8A8_UNORM optimal blit-src/sampled/transfer-src");
        } else {
            line(false, "vkGetPhysicalDeviceFormatProperties missing");
        }
    } else {
        text += "FAIL device selection: " + error + "\n";
    }
    // AHB allocation is independent of Vulkan; test it either way.
    {
        AHardwareBuffer_Desc desc{};
        desc.width = 64; desc.height = 64; desc.layers = 1;
        desc.format = AHARDWAREBUFFER_FORMAT_R8G8B8A8_UNORM;
        desc.usage = AHARDWAREBUFFER_USAGE_GPU_SAMPLED_IMAGE |
                     AHARDWAREBUFFER_USAGE_GPU_COLOR_OUTPUT;
        AHardwareBuffer* ahb = nullptr;
        int rc = AHardwareBuffer_allocate(&desc, &ahb);
        bool ok = rc == 0 && ahb != nullptr;
        if (ok) { mask |= kCapAhbAlloc; AHardwareBuffer_release(ahb); }
        line(ok, "AHardwareBuffer RGBA8 sampled|color-output allocate");
    }
    text += "INFO EGL native-fence/EGLImage checked at first bind/fence "
            "(needs the app GL display); probe verified on S24\n";
    destroySelection(vk, sel);
    vk.unloadLibrary();
    report = text;
    return mask;
}

int32_t capabilityMaskCached(std::string* reportOut) {
    std::lock_guard<std::mutex> lock(g_capMutex);
    if (!g_capDone) {
        g_capMask = runCapabilityCheck(g_capReport);
        g_capDone = true;
        logInfo("capability mask=0x%x required=0x%x", g_capMask, kCapRequired);
    }
    if (reportOut) *reportOut = g_capReport;
    return g_capMask;
}

// ---------------------------------------------------------------------------
// Presenter.
// ---------------------------------------------------------------------------
// Slot ownership (BUILD 9.84): kFree -> kAcquired (GL thread blits)
// -> kQueued (enqueued) -> kPresenting (presenter thread submits)
// -> kInFlight (blit submitted, fence gates GL re-acquire) -> kFree
// on any drop. State is atomic; transitions are CAS by the owning
// thread only, and no lock is held across a blocking Vulkan call.
// Fence access is never concurrent on one slot: the presenter resets
// a kPresenting slot's fence before publishing kInFlight, and the GL
// thread polls only kInFlight slots.
enum class SlotState { kFree, kAcquired, kQueued, kPresenting, kInFlight, kHeldPrev };  // BUILD 9.85 kHeldPrev: retained as interpolation previous frame

struct Slot {
    AHardwareBuffer* ahb = nullptr;
    VkImage image = VK_NULL_HANDLE;
    VkImageView view = VK_NULL_HANDLE;  // BUILD 9.85 ZeroFG input
    VkDeviceMemory memory = VK_NULL_HANDLE;
    VkCommandBuffer cmd = VK_NULL_HANDLE;
    VkFence fence = VK_NULL_HANDLE;          // signals when blit done
    VkSemaphore acquireSem = VK_NULL_HANDLE; // swapchain acquire (generated / 1:1)
    VkSemaphore acquireSem2 = VK_NULL_HANDLE; // BUILD 9.85 real frame after generated
    VkSemaphore acquireSem3 = VK_NULL_HANDLE; // BUILD 9.86 x3/x4 phase 2
    VkSemaphore acquireSem4 = VK_NULL_HANDLE; // BUILD 9.86 x4 phase 3
    VkFence releaseFence = VK_NULL_HANDLE;  // BUILD 9.85 gen fence gating prev reuse (not owned)
    VkSemaphore importSem = VK_NULL_HANDLE;  // external SYNC_FD (EGL fence)
    EGLDisplay eglDisplay = EGL_NO_DISPLAY;  // cached EGLImage owner
    EGLImageKHR eglImage = EGL_NO_IMAGE_KHR;
    std::atomic<int32_t> state{(int32_t)SlotState::kFree};

    Slot() = default;
    Slot(Slot&& o) noexcept
        : ahb(o.ahb), image(o.image), view(o.view), memory(o.memory), cmd(o.cmd),
          fence(o.fence), acquireSem(o.acquireSem), acquireSem2(o.acquireSem2),
          acquireSem3(o.acquireSem3), acquireSem4(o.acquireSem4),
          releaseFence(o.releaseFence), importSem(o.importSem),
          eglDisplay(o.eglDisplay), eglImage(o.eglImage),
          state(o.state.load()) {}
    Slot& operator=(Slot&& o) noexcept {
        if (this != &o) {
            ahb = o.ahb; image = o.image; view = o.view; memory = o.memory; cmd = o.cmd;
            fence = o.fence; acquireSem = o.acquireSem; acquireSem2 = o.acquireSem2;
            acquireSem3 = o.acquireSem3; acquireSem4 = o.acquireSem4;
            releaseFence = o.releaseFence;
            importSem = o.importSem; eglDisplay = o.eglDisplay;
            eglImage = o.eglImage; state.store(o.state.load());
        }
        return *this;
    }
    Slot(const Slot&) = delete;
    Slot& operator=(const Slot&) = delete;
};

bool casState(Slot& slot, SlotState from, SlotState to) {
    int32_t expected = (int32_t)from;
    return slot.state.compare_exchange_strong(expected, (int32_t)to);
}
SlotState slotState(const Slot& slot) {
    return (SlotState)slot.state.load();
}

struct QueuedFrame {
    int32_t slot = -1;
    int fenceFd = -1;
    int64_t seq = 0;
    int32_t timeoutMs = 100;
    int64_t enqueueNs = 0;  // BUILD 9.85 pacing interval estimate
};

struct Presenter {
    // Lifecycle mutex only (BUILD 9.84): setSurface / resizeRender /
    // invalidateEglCache / destroy. The presenter thread never takes
    // it and per-frame GL calls never take it, so a blocking FIFO
    // acquire on the presenter thread cannot stall the GL thread.
    std::mutex mutex;
    Vk vk;
    VkInstance instance = VK_NULL_HANDLE;
    VkPhysicalDevice phys = VK_NULL_HANDLE;
    VkDevice device = VK_NULL_HANDLE;
    VkQueue queue = VK_NULL_HANDLE;
    uint32_t queueFamily = UINT32_MAX;

    ANativeWindow* window = nullptr;
    VkSurfaceKHR surface = VK_NULL_HANDLE;
    VkSwapchainKHR swapchain = VK_NULL_HANDLE;
    VkFormat swapchainFormat = VK_FORMAT_UNDEFINED;
    // Swapchain/surface/queue are touched only by the presenter
    // thread, or by a lifecycle op while it is quiesced. Extent and
    // desired size are atomic so stats/resizeSurface never block.
    std::atomic<uint32_t> swapchainW{0}, swapchainH{0};
    std::vector<VkImage> swapchainImages;
    std::vector<VkSemaphore> renderComplete;  // per swapchain image
    std::atomic<uint32_t> desiredSurfaceW{0}, desiredSurfaceH{0};
    std::atomic<bool> swapchainDirty{true};
    std::atomic<bool> hasSurface{false};

    VkCommandPool pool = VK_NULL_HANDLE;
    std::vector<Slot> slots;
    std::atomic<uint32_t> renderW{0}, renderH{0};
    std::atomic<uint32_t> ringSize{0};
    uint32_t nextSlot = 0;  // GL thread only (acquireSlot/resizeRender)
    std::atomic<bool> flipY{true};

    // Presenter thread + frame queue (BUILD 9.84).
    std::thread presenterThread;
    bool threadStarted = false;
    std::mutex queueMutex;
    std::condition_variable queueCv;
    std::deque<QueuedFrame> frameQueue;
    bool stopThread = false;  // guarded by queueMutex
    std::atomic<bool> quiesceRequested{false};
    std::atomic<uint64_t> quiesceGen{0};
    std::atomic<uint64_t> quiescedGen{0};
    std::atomic<bool> threadExited{false};
    std::mutex ackMutex;
    std::condition_variable ackCv;
    std::atomic<bool> destroying{false};

    // Stats / failure latch (atomics so poll never blocks on submit).
    std::atomic<int32_t> state{kStateSuspended};
    std::atomic<int64_t> framesPresented{0};
    std::atomic<int64_t> framesDropped{0};
    std::atomic<int64_t> acquireTimeouts{0};
    std::atomic<int64_t> swapchainRecreates{0};
    std::atomic<int64_t> failures{0};
    std::atomic<int32_t> lastVkResult{0};
    std::atomic<int64_t> ringGeneration{0};
    std::atomic<int64_t> lastSeq{-1};
    // BUILD 9.85 ZeroFG x2 generation (presenter thread only, except
    // atomics). Default off; failure latches generation off and the
    // presenter continues 1:1 (fail-open, never a black screen).
    bool shaderFloat16Enabled = false;  // BUILD 9.86, set at device create
    std::atomic<bool> generationEnabled{false};
    int32_t genMultiplier = 2;  // BUILD 9.88: x2 only (x3/x4 removed)
    std::atomic<int32_t> thermalStatus{0};  // BUILD 9.88 thermal guard
    std::atomic<bool> generationFailed{false};
    // BUILD 9.87: engine tier 0=ReallyZero Auto, 1=ReallyZero Compat.
    // Full-quality Zero (9.86) watchdog-stopped the presenter on
    // device at x2/x3/x4; ReallyZero is the 9.85-proven engine.
    int32_t genTier = 0;  // presenter thread only
    std::atomic<bool> genFallbackRequested{false};
    std::atomic<bool> genInitInProgress{false};  // BUILD 9.87 watchdog extension
    std::atomic<int64_t> generatedPresented{0};
    std::atomic<int64_t> realPresented{0};
    std::unique_ptr<::zerofg::Interpolator> interpolator;
    uint32_t genW = 0, genH = 0;
    // BUILD 9.87: one output image per frame context. x3/x4 phases
    // previously shared a single genOutput: phase N+1's Interpolate
    // write could race phase N's blit read of the same image, with
    // only same-queue submission order between them.
    VkImage genOutput[5] = {};
    VkImageView genOutputView[5] = {};
    VkDeviceMemory genOutputMemory[5] = {};
    // BUILD 9.88: downscaled generation inputs per context. Engine
    // previously ran at full render resolution (heat + real-rate
    // halving); inputs/output now capped by pixel budget.
    VkImage genInput[5][2] = {};
    VkImageView genInputView[5][2] = {};
    VkDeviceMemory genInputMemory[5][2] = {};
    VkCommandBuffer genCmd[5] = {};  // BUILD 9.86 contexts = multiplier+1
    VkFence genFence[5] = {};
    uint32_t genContext = 0;
    int32_t prevSlot = -1;
    int64_t prevSeq = -1;
    int64_t lastEnqueueNs = 0;
    double intervalMsEma = 33.3;
    std::mutex errorMutex;
    std::string lastError;

    int32_t fail(int32_t status, const char* fmt, ...) {
        char buf[512];
        va_list ap; va_start(ap, fmt);
        vsnprintf(buf, sizeof(buf), fmt, ap);
        va_end(ap);
        {
            std::lock_guard<std::mutex> lock(errorMutex);
            lastError = buf;
        }
        failures.fetch_add(1);
        logWarn("%s (status=%d)", buf, status);
        return status;
    }
    int32_t failVk(VkResult res, const char* what) {
        lastVkResult.store((int32_t)res);
        if (res == VK_ERROR_DEVICE_LOST) {
            state.store(kStateFailed);
            return fail(kErrDeviceLost, "%s VkResult=%d DEVICE_LOST", what, (int)res);
        }
        return fail(kErrVulkan, "%s VkResult=%d", what, (int)res);
    }
    bool failed() const { return state.load() == kStateFailed; }
};

// EGL extension entry points, resolved per call (cheap, display-agnostic).
struct EglExt {
    PFNEGLCREATEIMAGEKHRPROC createImageKHR = nullptr;
    PFNEGLDESTROYIMAGEKHRPROC destroyImageKHR = nullptr;
    PFNEGLGETNATIVECLIENTBUFFERANDROIDPROC getNativeClientBuffer = nullptr;
    PFNEGLCREATESYNCKHRPROC createSyncKHR = nullptr;
    PFNEGLDESTROYSYNCKHRPROC destroySyncKHR = nullptr;
    PFNEGLDUPNATIVEFENCEFDANDROIDPROC dupNativeFenceFd = nullptr;
    PFNGLEGLIMAGETARGETTEXTURE2DOESPROC imageTargetTexture2D = nullptr;
    EglExt() {
        createImageKHR = reinterpret_cast<PFNEGLCREATEIMAGEKHRPROC>(
            eglGetProcAddress("eglCreateImageKHR"));
        destroyImageKHR = reinterpret_cast<PFNEGLDESTROYIMAGEKHRPROC>(
            eglGetProcAddress("eglDestroyImageKHR"));
        getNativeClientBuffer =
            reinterpret_cast<PFNEGLGETNATIVECLIENTBUFFERANDROIDPROC>(
                eglGetProcAddress("eglGetNativeClientBufferANDROID"));
        createSyncKHR = reinterpret_cast<PFNEGLCREATESYNCKHRPROC>(
            eglGetProcAddress("eglCreateSyncKHR"));
        destroySyncKHR = reinterpret_cast<PFNEGLDESTROYSYNCKHRPROC>(
            eglGetProcAddress("eglDestroySyncKHR"));
        dupNativeFenceFd = reinterpret_cast<PFNEGLDUPNATIVEFENCEFDANDROIDPROC>(
            eglGetProcAddress("eglDupNativeFenceFDANDROID"));
        imageTargetTexture2D =
            reinterpret_cast<PFNGLEGLIMAGETARGETTEXTURE2DOESPROC>(
                eglGetProcAddress("glEGLImageTargetTexture2DOES"));
    }
};

int32_t findMemoryType(Presenter& p, uint32_t typeBits) {
    VkPhysicalDeviceMemoryProperties mem{};
    p.vk.getMemoryProperties(p.phys, &mem);
    for (uint32_t i = 0; i < mem.memoryTypeCount; ++i)
        if (typeBits & (1u << i)) return (int32_t)i;
    return -1;
}

void destroySlotEglImage(Slot& slot, bool destroyThem) {
    if (slot.eglImage != EGL_NO_IMAGE_KHR && destroyThem &&
        slot.eglDisplay != EGL_NO_DISPLAY) {
        EglExt egl;
        if (egl.destroyImageKHR) egl.destroyImageKHR(slot.eglDisplay, slot.eglImage);
    }
    slot.eglImage = EGL_NO_IMAGE_KHR;
    slot.eglDisplay = EGL_NO_DISPLAY;
}

// Destroy ring Vulkan objects + AHBs. Caller holds mutex and has waited idle
// (or device is not yet usable). EGLImages destroyed on their display.
void destroyRing(Presenter& p, bool destroyEglImages = true) {
    for (auto& slot : p.slots) {
        destroySlotEglImage(slot, destroyEglImages);
        if (p.device) {
            if (slot.cmd && p.pool && p.vk.freeCommandBuffers)
                p.vk.freeCommandBuffers(p.device, p.pool, 1, &slot.cmd);
            if (slot.fence) p.vk.destroyFence(p.device, slot.fence, nullptr);
            if (slot.acquireSem) p.vk.destroySemaphore(p.device, slot.acquireSem, nullptr);
            if (slot.acquireSem2) p.vk.destroySemaphore(p.device, slot.acquireSem2, nullptr);
            if (slot.acquireSem3) p.vk.destroySemaphore(p.device, slot.acquireSem3, nullptr);
            if (slot.acquireSem4) p.vk.destroySemaphore(p.device, slot.acquireSem4, nullptr);
            if (slot.view && p.vk.destroyImageView) p.vk.destroyImageView(p.device, slot.view, nullptr);
            if (slot.importSem) p.vk.destroySemaphore(p.device, slot.importSem, nullptr);
            if (slot.image) p.vk.destroyImage(p.device, slot.image, nullptr);
            if (slot.memory) p.vk.freeMemory(p.device, slot.memory, nullptr);
        }
        if (slot.ahb) AHardwareBuffer_release(slot.ahb);
        slot = Slot{};
    }
    p.slots.clear();
    p.ringSize.store(0);
}

// Allocate AHB ring + import each into Vulkan + per-slot sync/cmd.
// On failure everything allocated so far is torn down.
int32_t createRing(Presenter& p, uint32_t w, uint32_t h, uint32_t ringSize) {
    p.slots.clear();
    p.slots.reserve(ringSize);
    for (uint32_t i = 0; i < ringSize; ++i) p.slots.emplace_back();
    for (uint32_t i = 0; i < ringSize; ++i) {
        Slot& slot = p.slots[i];
        AHardwareBuffer_Desc desc{};
        desc.width = w; desc.height = h; desc.layers = 1;
        desc.format = AHARDWAREBUFFER_FORMAT_R8G8B8A8_UNORM;
        // Probe-verified flags: GLES FBO color output + Vulkan sampled.
        desc.usage = AHARDWAREBUFFER_USAGE_GPU_SAMPLED_IMAGE |
                     AHARDWAREBUFFER_USAGE_GPU_COLOR_OUTPUT;
        int rc = AHardwareBuffer_allocate(&desc, &slot.ahb);
        if (rc != 0 || !slot.ahb) {
            slot.ahb = nullptr;
            int32_t st = p.fail(kErrAhb, "AHardwareBuffer_allocate %ux%u slot=%u rc=%d",
                                w, h, i, rc);
            destroyRing(p);
            return st;
        }
        VkExternalMemoryImageCreateInfo extInfo{};
        extInfo.sType = VK_STRUCTURE_TYPE_EXTERNAL_MEMORY_IMAGE_CREATE_INFO;
        extInfo.handleTypes =
            VK_EXTERNAL_MEMORY_HANDLE_TYPE_ANDROID_HARDWARE_BUFFER_BIT_ANDROID;
        VkImageCreateInfo ici{};
        ici.sType = VK_STRUCTURE_TYPE_IMAGE_CREATE_INFO;
        ici.pNext = &extInfo;
        ici.imageType = VK_IMAGE_TYPE_2D;
        ici.format = VK_FORMAT_R8G8B8A8_UNORM;
        ici.extent = {w, h, 1};
        ici.mipLevels = 1;
        ici.arrayLayers = 1;
        ici.samples = VK_SAMPLE_COUNT_1_BIT;
        ici.tiling = VK_IMAGE_TILING_OPTIMAL;
        // SAMPLED kept for phase-2 ZeroFG input; TRANSFER_SRC for blit.
        ici.usage = VK_IMAGE_USAGE_SAMPLED_BIT | VK_IMAGE_USAGE_TRANSFER_SRC_BIT;
        ici.sharingMode = VK_SHARING_MODE_EXCLUSIVE;
        ici.initialLayout = VK_IMAGE_LAYOUT_UNDEFINED;  // content via GENERAL rest
        VkResult res = p.vk.createImage(p.device, &ici, nullptr, &slot.image);
        if (res != VK_SUCCESS) {
            int32_t st = p.failVk(res, "vkCreateImage external AHB");
            destroyRing(p);
            return st;
        }
        VkAndroidHardwareBufferFormatPropertiesANDROID fmtProps{};
        fmtProps.sType =
            VK_STRUCTURE_TYPE_ANDROID_HARDWARE_BUFFER_FORMAT_PROPERTIES_ANDROID;
        VkAndroidHardwareBufferPropertiesANDROID ahbProps{};
        ahbProps.sType = VK_STRUCTURE_TYPE_ANDROID_HARDWARE_BUFFER_PROPERTIES_ANDROID;
        ahbProps.pNext = &fmtProps;
        res = p.vk.getAhbProperties(p.device, slot.ahb, &ahbProps);
        if (res != VK_SUCCESS) {
            int32_t st = p.failVk(res, "vkGetAndroidHardwareBufferPropertiesANDROID");
            destroyRing(p);
            return st;
        }
        if ((fmtProps.formatFeatures & VK_FORMAT_FEATURE_BLIT_SRC_BIT) == 0 ||
            (fmtProps.formatFeatures & VK_FORMAT_FEATURE_SAMPLED_IMAGE_BIT) == 0 ||
            (fmtProps.formatFeatures & VK_FORMAT_FEATURE_TRANSFER_SRC_BIT) == 0) {
            int32_t st = p.fail(kErrAhb,
                "AHB formatFeatures=0x%x lacks blit-src/sampled", fmtProps.formatFeatures);
            destroyRing(p);
            return st;
        }
        int32_t memType = findMemoryType(p, ahbProps.memoryTypeBits);
        if (memType < 0) {
            int32_t st = p.fail(kErrAhb, "no memory type for AHB bits=0x%x",
                                ahbProps.memoryTypeBits);
            destroyRing(p);
            return st;
        }
        VkImportAndroidHardwareBufferInfoANDROID importInfo{};
        importInfo.sType = VK_STRUCTURE_TYPE_IMPORT_ANDROID_HARDWARE_BUFFER_INFO_ANDROID;
        importInfo.buffer = slot.ahb;
        VkMemoryDedicatedAllocateInfo dedicated{};
        dedicated.sType = VK_STRUCTURE_TYPE_MEMORY_DEDICATED_ALLOCATE_INFO;
        dedicated.pNext = &importInfo;
        dedicated.image = slot.image;
        VkMemoryAllocateInfo mai{};
        mai.sType = VK_STRUCTURE_TYPE_MEMORY_ALLOCATE_INFO;
        mai.pNext = &dedicated;
        mai.allocationSize = ahbProps.allocationSize;
        mai.memoryTypeIndex = (uint32_t)memType;
        res = p.vk.allocateMemory(p.device, &mai, nullptr, &slot.memory);
        if (res != VK_SUCCESS) {
            int32_t st = p.failVk(res, "vkAllocateMemory import AHB");
            destroyRing(p);
            return st;
        }
        res = p.vk.bindImageMemory(p.device, slot.image, slot.memory, 0);
        if (res != VK_SUCCESS) {
            int32_t st = p.failVk(res, "vkBindImageMemory AHB");
            destroyRing(p);
            return st;
        }
        {
            VkImageViewCreateInfo vci{};
            vci.sType = VK_STRUCTURE_TYPE_IMAGE_VIEW_CREATE_INFO;
            vci.image = slot.image;
            vci.viewType = VK_IMAGE_VIEW_TYPE_2D;
            vci.format = VK_FORMAT_R8G8B8A8_UNORM;
            vci.subresourceRange = {VK_IMAGE_ASPECT_COLOR_BIT, 0, 1, 0, 1};
            res = p.vk.createImageView ? p.vk.createImageView(p.device, &vci, nullptr, &slot.view)
                                       : VK_ERROR_FEATURE_NOT_PRESENT;
            if (res != VK_SUCCESS) {
                int32_t st = p.failVk(res, "vkCreateImageView AHB");
                destroyRing(p);
                return st;
            }
        }
        VkCommandBufferAllocateInfo cai{};
        cai.sType = VK_STRUCTURE_TYPE_COMMAND_BUFFER_ALLOCATE_INFO;
        cai.commandPool = p.pool;
        cai.level = VK_COMMAND_BUFFER_LEVEL_PRIMARY;
        cai.commandBufferCount = 1;
        res = p.vk.allocateCommandBuffers(p.device, &cai, &slot.cmd);
        if (res != VK_SUCCESS) {
            int32_t st = p.failVk(res, "vkAllocateCommandBuffers");
            destroyRing(p);
            return st;
        }
        // Fence starts signaled so first acquireSlot passes immediately.
        VkFenceCreateInfo fci{};
        fci.sType = VK_STRUCTURE_TYPE_FENCE_CREATE_INFO;
        fci.flags = VK_FENCE_CREATE_SIGNALED_BIT;
        res = p.vk.createFence(p.device, &fci, nullptr, &slot.fence);
        if (res != VK_SUCCESS) {
            int32_t st = p.failVk(res, "vkCreateFence");
            destroyRing(p);
            return st;
        }
        VkSemaphoreCreateInfo sci{};
        sci.sType = VK_STRUCTURE_TYPE_SEMAPHORE_CREATE_INFO;
        res = p.vk.createSemaphore(p.device, &sci, nullptr, &slot.acquireSem);
        if (res != VK_SUCCESS) {
            int32_t st = p.failVk(res, "vkCreateSemaphore acquire");
            destroyRing(p);
            return st;
        }
        res = p.vk.createSemaphore(p.device, &sci, nullptr, &slot.acquireSem2);
        if (res != VK_SUCCESS) {
            int32_t st = p.failVk(res, "vkCreateSemaphore acquire2");
            destroyRing(p);
            return st;
        }
        res = p.vk.createSemaphore(p.device, &sci, nullptr, &slot.acquireSem3);
        if (res != VK_SUCCESS) {
            int32_t st = p.failVk(res, "vkCreateSemaphore acquire3");
            destroyRing(p);
            return st;
        }
        res = p.vk.createSemaphore(p.device, &sci, nullptr, &slot.acquireSem4);
        if (res != VK_SUCCESS) {
            int32_t st = p.failVk(res, "vkCreateSemaphore acquire4");
            destroyRing(p);
            return st;
        }
        VkExportSemaphoreCreateInfo exportInfo{};
        exportInfo.sType = VK_STRUCTURE_TYPE_EXPORT_SEMAPHORE_CREATE_INFO;
        exportInfo.handleTypes = VK_EXTERNAL_SEMAPHORE_HANDLE_TYPE_SYNC_FD_BIT;
        sci.pNext = &exportInfo;
        res = p.vk.createSemaphore(p.device, &sci, nullptr, &slot.importSem);
        if (res != VK_SUCCESS) {
            int32_t st = p.failVk(res, "vkCreateSemaphore import SYNC_FD");
            destroyRing(p);
            return st;
        }
        slot.state.store((int32_t)SlotState::kFree);
    }
    p.renderW.store(w);
    p.renderH.store(h);
    p.ringSize.store(ringSize);
    p.nextSlot = 0;
    p.ringGeneration.fetch_add(1);
    logInfo("ring created %u slots %ux%u generation=%lld", ringSize, w, h,
            (long long)p.ringGeneration.load());
    return kOk;
}

// BUILD 9.85: ZeroFG generation resources. Presenter thread creates /
// resizes; lifecycle ops destroy only while quiesced + device idle.
// Any failure latches generationFailed and presentation continues 1:1.
void destroyGeneration(Presenter& p) {
    for (auto& slot : p.slots) slot.releaseFence = VK_NULL_HANDLE;
    p.interpolator.reset();
    if (p.device) {
        for (int i = 0; i < 5; ++i) {
            if (p.genCmd[i] && p.pool && p.vk.freeCommandBuffers)
                p.vk.freeCommandBuffers(p.device, p.pool, 1, &p.genCmd[i]);
            p.genCmd[i] = VK_NULL_HANDLE;
            // BUILD 9.87: genFence[i] intentionally kept alive across
            // destroyGeneration: slot.releaseFence may alias it and
            // the GL thread polls that alias in acquireSlot. Fences
            // die only in destroyPresenter, after thread join and
            // sink detach. ensureGeneration reuses non-null fences.
        }
        for (int i = 0; i < 5; ++i) {
            if (p.genOutputView[i] && p.vk.destroyImageView)
                p.vk.destroyImageView(p.device, p.genOutputView[i], nullptr);
            if (p.genOutput[i]) p.vk.destroyImage(p.device, p.genOutput[i], nullptr);
            if (p.genOutputMemory[i]) p.vk.freeMemory(p.device, p.genOutputMemory[i], nullptr);
            p.genOutput[i] = VK_NULL_HANDLE;
            p.genOutputView[i] = VK_NULL_HANDLE;
            p.genOutputMemory[i] = VK_NULL_HANDLE;
            for (int k = 0; k < 2; ++k) {
                if (p.genInputView[i][k] && p.vk.destroyImageView)
                    p.vk.destroyImageView(p.device, p.genInputView[i][k], nullptr);
                if (p.genInput[i][k]) p.vk.destroyImage(p.device, p.genInput[i][k], nullptr);
                if (p.genInputMemory[i][k]) p.vk.freeMemory(p.device, p.genInputMemory[i][k], nullptr);
                p.genInput[i][k] = VK_NULL_HANDLE;
                p.genInputView[i][k] = VK_NULL_HANDLE;
                p.genInputMemory[i][k] = VK_NULL_HANDLE;
            }
        }
    }
    p.genW = p.genH = 0;
    p.prevSlot = -1;
    p.prevSeq = -1;
}

// BUILD 9.88: generation dims capped by pixel budget; moderate
// thermal status lowers the cap, severe suspends (presenterLoop).
void generationDims(Presenter& p, uint32_t w, uint32_t h,
                    uint32_t& gw, uint32_t& gh) {
    uint64_t cap = p.thermalStatus.load() >= 2 ? 450000ull : 750000ull;
    uint64_t px = (uint64_t)w * h;
    // BUILD 9.94: generation budget scales with render pixels
    // below the 75%-scale point (~1.42 Mpx -> 750k). A flat
    // 750k cap meant lowering render scale to 50% (~0.63 Mpx)
    // barely cheapened generation, defeating the FPS lever.
    // Floor 300k keeps generated frames usable; px<=cap below
    // still presents generation at full render size.
    uint64_t scaled = px * 53ull / 100ull;
    if (scaled < cap) cap = scaled < 300000ull ? 300000ull : scaled;
    if (px <= cap) { gw = w; gh = h; return; }
    double scale = std::sqrt((double)cap / (double)px);
    gw = std::max(64u, (uint32_t)(w * scale) & ~1u);
    gh = std::max(64u, (uint32_t)(h * scale) & ~1u);
}

bool ensureGeneration(Presenter& p, uint32_t w, uint32_t h) {
    if (p.generationFailed.load()) return false;
    if (p.interpolator && p.genW == w && p.genH == h && p.genOutput[0])
        return true;
    // BUILD 9.87: pipeline compile runs on this presenter thread;
    // flag it so the Java watchdog extends instead of fail-opening
    // mid-compile. Cleared on every exit below via guard.
    struct GenInitGuard {
        Presenter& p;
        ~GenInitGuard() { p.genInitInProgress.store(false); }
    } genInitGuard{p};
    p.genInitInProgress.store(true);
    if (w < 64 || h < 64) return false;  // ZeroFG minimum picture
    // Resize only with no in-flight generation: presenter thread is the
    // sole submitter and presents sequentially; wait queue idle here
    // (outside hot path, size change only).
    if (p.vk.queueWaitIdle) p.vk.queueWaitIdle(p.queue);
    destroyGeneration(p);
    const char* genModeName = "Zero";
    auto makeInterpolator = [&](::zerofg::Mode mode,
                                ::zerofg::Backend backend) -> bool {
        ::zerofg::CreateInfo info;
        info.vulkan.instance = p.instance;
        info.vulkan.physical_device = p.phys;
        info.vulkan.device = p.device;
        info.vulkan.get_instance_proc_addr = p.vk.getInstanceProcAddr;
        info.mode = mode;
        info.zero_options = 0;  // full quality Zero, not ZeroLight
        info.backend = backend;
        info.frame_context_count = (uint32_t)(p.genMultiplier + 1);
        info.capabilities.effective_api_version = VK_API_VERSION_1_3;
        info.capabilities.synchronization2_enabled = true;
        info.capabilities.shader_storage_image_extended_formats_enabled = true;
        // BUILD 9.86: report only what device creation actually enabled.
        info.capabilities.shader_float16_supported = false;
        info.capabilities.shader_float16_enabled = false;
        if (p.vk.getPhysicalDeviceProperties2) {
            VkPhysicalDeviceSubgroupProperties sub{};
            sub.sType = VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_SUBGROUP_PROPERTIES;
            VkPhysicalDeviceSubgroupSizeControlProperties subCtl{};
            subCtl.sType =
                VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_SUBGROUP_SIZE_CONTROL_PROPERTIES;
            subCtl.pNext = &sub;
            VkPhysicalDeviceProperties2 props{};
            props.sType = VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_PROPERTIES_2;
            props.pNext = &subCtl;
            p.vk.getPhysicalDeviceProperties2(p.phys, &props);
            info.capabilities.subgroup_size = sub.subgroupSize;
            info.capabilities.subgroup_supported_operations = sub.supportedOperations;
            info.capabilities.subgroup_supported_stages = sub.supportedStages;
        }
        ::zerofg::Status st = ::zerofg::Status::kUnsupported;
        p.interpolator = ::zerofg::Interpolator::Create(info, &st);
        if (!p.interpolator) return false;
        st = p.interpolator->Resize(w, h, VK_FORMAT_R8G8B8A8_UNORM,
                                    VK_FORMAT_A2B10G10R10_UNORM_PACK32);
        if (st != ::zerofg::Status::kSuccess) {
            p.interpolator.reset();
            return false;
        }
        return true;
    };
    // BUILD 9.87: ReallyZero is the device-proven engine (9.85 x2
    // ran, shimmer only). 9.86 full-quality Zero watchdog-stopped
    // the presenter at x2, x3 and x4 on the S24, and its fallback
    // tiers only covered Create/Resize failure, never a runtime
    // stall. Zero is out of the runtime order until a diag proves
    // it on device; shimmer pacing/gap terms from 9.86 stay.
    // Tier 0 Auto, tier 1 Compat; a create failure advances tier,
    // a runtime failure/watchdog requests the next tier (see
    // presenterLoop fallback handling).
    bool genReady = false;
    while (!genReady && p.genTier <= 1) {
        genReady = makeInterpolator(
            ::zerofg::Mode::kReallyZero,
            p.genTier == 0 ? ::zerofg::Backend::kAuto
                           : ::zerofg::Backend::kCompat);
        if (!genReady) p.genTier++;
    }
    genModeName = "ReallyZero";
    if (!genReady) {
        p.generationFailed.store(true);
        p.fail(kErrNotCapable, "ZeroFG Create/Resize failed %ux%u; 1:1 presenter continues", w, h);
        return false;
    }
    // Output image: A2B10 storage direct-write, blitted to swapchain.
    VkImageCreateInfo ici{};
    ici.sType = VK_STRUCTURE_TYPE_IMAGE_CREATE_INFO;
    ici.imageType = VK_IMAGE_TYPE_2D;
    ici.format = VK_FORMAT_A2B10G10R10_UNORM_PACK32;
    ici.extent = {w, h, 1};
    ici.mipLevels = 1;
    ici.arrayLayers = 1;
    ici.samples = VK_SAMPLE_COUNT_1_BIT;
    ici.tiling = VK_IMAGE_TILING_OPTIMAL;
    ici.usage = VK_IMAGE_USAGE_STORAGE_BIT | VK_IMAGE_USAGE_TRANSFER_SRC_BIT |
                VK_IMAGE_USAGE_SAMPLED_BIT;
    ici.sharingMode = VK_SHARING_MODE_EXCLUSIVE;
    ici.initialLayout = VK_IMAGE_LAYOUT_UNDEFINED;
    VkResult res = VK_SUCCESS;
    for (int oi = 0; res == VK_SUCCESS && oi < p.genMultiplier + 1; ++oi) {
    res = p.vk.createImage(p.device, &ici, nullptr, &p.genOutput[oi]);
    if (res == VK_SUCCESS) {
        VkMemoryRequirements req{};
        // vkGetImageMemoryRequirements via device fn table slot reuse:
        // resolved through getInstanceProcAddr in loadDeviceFns is not
        // present, so use the Vulkan 1.3 core entry via proc addr.
        auto getReq = reinterpret_cast<PFN_vkGetImageMemoryRequirements>(
            p.vk.getInstanceProcAddr(p.instance, "vkGetImageMemoryRequirements"));
        if (!getReq) res = VK_ERROR_FEATURE_NOT_PRESENT;
        else {
            getReq(p.device, p.genOutput[oi], &req);
            int32_t memType = findMemoryType(p, req.memoryTypeBits);
            if (memType < 0) res = VK_ERROR_OUT_OF_DEVICE_MEMORY;
            else {
                VkMemoryAllocateInfo mai{};
                mai.sType = VK_STRUCTURE_TYPE_MEMORY_ALLOCATE_INFO;
                mai.allocationSize = req.size;
                mai.memoryTypeIndex = (uint32_t)memType;
                res = p.vk.allocateMemory(p.device, &mai, nullptr, &p.genOutputMemory[oi]);
                if (res == VK_SUCCESS)
                    res = p.vk.bindImageMemory(p.device, p.genOutput[oi], p.genOutputMemory[oi], 0);
            }
        }
    }
    if (res == VK_SUCCESS) {
        VkImageViewCreateInfo vci{};
        vci.sType = VK_STRUCTURE_TYPE_IMAGE_VIEW_CREATE_INFO;
        vci.image = p.genOutput[oi];
        vci.viewType = VK_IMAGE_VIEW_TYPE_2D;
        vci.format = VK_FORMAT_A2B10G10R10_UNORM_PACK32;
        vci.subresourceRange = {VK_IMAGE_ASPECT_COLOR_BIT, 0, 1, 0, 1};
        res = p.vk.createImageView(p.device, &vci, nullptr, &p.genOutputView[oi]);
    }
    }  // per-context outputs
    // BUILD 9.88 downscaled RGBA8 inputs per context.
    for (int oi = 0; res == VK_SUCCESS && oi < p.genMultiplier + 1; ++oi) {
        for (int k = 0; res == VK_SUCCESS && k < 2; ++k) {
            VkImageCreateInfo iici{};
            iici.sType = VK_STRUCTURE_TYPE_IMAGE_CREATE_INFO;
            iici.imageType = VK_IMAGE_TYPE_2D;
            iici.format = VK_FORMAT_R8G8B8A8_UNORM;
            iici.extent = {w, h, 1};
            iici.mipLevels = 1; iici.arrayLayers = 1;
            iici.samples = VK_SAMPLE_COUNT_1_BIT;
            iici.tiling = VK_IMAGE_TILING_OPTIMAL;
            iici.usage = VK_IMAGE_USAGE_SAMPLED_BIT |
                         VK_IMAGE_USAGE_TRANSFER_DST_BIT |
                         VK_IMAGE_USAGE_TRANSFER_SRC_BIT;
            iici.sharingMode = VK_SHARING_MODE_EXCLUSIVE;
            iici.initialLayout = VK_IMAGE_LAYOUT_UNDEFINED;
            res = p.vk.createImage(p.device, &iici, nullptr, &p.genInput[oi][k]);
            if (res == VK_SUCCESS) {
                auto getReq = reinterpret_cast<PFN_vkGetImageMemoryRequirements>(
                    p.vk.getInstanceProcAddr(p.instance, "vkGetImageMemoryRequirements"));
                VkMemoryRequirements req{};
                if (!getReq) res = VK_ERROR_FEATURE_NOT_PRESENT;
                else {
                    getReq(p.device, p.genInput[oi][k], &req);
                    int32_t memType = findMemoryType(p, req.memoryTypeBits);
                    if (memType < 0) res = VK_ERROR_OUT_OF_DEVICE_MEMORY;
                    else {
                        VkMemoryAllocateInfo mai{};
                        mai.sType = VK_STRUCTURE_TYPE_MEMORY_ALLOCATE_INFO;
                        mai.allocationSize = req.size;
                        mai.memoryTypeIndex = (uint32_t)memType;
                        res = p.vk.allocateMemory(p.device, &mai, nullptr,
                                                  &p.genInputMemory[oi][k]);
                        if (res == VK_SUCCESS)
                            res = p.vk.bindImageMemory(p.device, p.genInput[oi][k],
                                                       p.genInputMemory[oi][k], 0);
                    }
                }
            }
            if (res == VK_SUCCESS) {
                VkImageViewCreateInfo vci{};
                vci.sType = VK_STRUCTURE_TYPE_IMAGE_VIEW_CREATE_INFO;
                vci.image = p.genInput[oi][k];
                vci.viewType = VK_IMAGE_VIEW_TYPE_2D;
                vci.format = VK_FORMAT_R8G8B8A8_UNORM;
                vci.subresourceRange = {VK_IMAGE_ASPECT_COLOR_BIT, 0, 1, 0, 1};
                res = p.vk.createImageView(p.device, &vci, nullptr,
                                           &p.genInputView[oi][k]);
            }
        }
    }
    for (int i = 0; res == VK_SUCCESS && i < p.genMultiplier + 1; ++i) {
        VkCommandBufferAllocateInfo cai{};
        cai.sType = VK_STRUCTURE_TYPE_COMMAND_BUFFER_ALLOCATE_INFO;
        cai.commandPool = p.pool;
        cai.level = VK_COMMAND_BUFFER_LEVEL_PRIMARY;
        cai.commandBufferCount = 1;
        res = p.vk.allocateCommandBuffers(p.device, &cai, &p.genCmd[i]);
        if (res != VK_SUCCESS) break;
        if (!p.genFence[i]) {
            VkFenceCreateInfo fci{};
            fci.sType = VK_STRUCTURE_TYPE_FENCE_CREATE_INFO;
            fci.flags = VK_FENCE_CREATE_SIGNALED_BIT;
            res = p.vk.createFence(p.device, &fci, nullptr, &p.genFence[i]);
        }
    }
    if (res != VK_SUCCESS) {
        p.generationFailed.store(true);
        p.failVk(res, "ZeroFG output resources; 1:1 presenter continues");
        destroyGeneration(p);
        return false;
    }
    p.genW = w;
    p.genH = h;
    p.genContext = 0;
    logInfo("ZeroFG generation ready %ux%u %s x%d fp16=%d", w, h,
            genModeName, p.genMultiplier, p.shaderFloat16Enabled ? 1 : 0);
    return true;
}

void destroySwapchain(Presenter& p) {
    if (p.device) {
        for (auto sem : p.renderComplete)
            if (sem) p.vk.destroySemaphore(p.device, sem, nullptr);
        if (p.swapchain) p.vk.destroySwapchain(p.device, p.swapchain, nullptr);
    }
    p.renderComplete.clear();
    p.swapchainImages.clear();
    p.swapchain = VK_NULL_HANDLE;
    p.swapchainW.store(0);
    p.swapchainH.store(0);
    p.swapchainDirty.store(true);
}

// (Re)create swapchain for current surface. Caller holds mutex; waits idle
// first when replacing a live swapchain (oldSwapchain handed over so the
// driver can retire it; images/semaphores of the old one die here, which
// is why idle-wait precedes it).
int32_t createSwapchain(Presenter& p) {
    if (!p.surface) return p.fail(kErrSuspended, "createSwapchain with no surface");
    VkSurfaceCapabilitiesKHR caps{};
    VkResult res = p.vk.getSurfaceCapabilities(p.phys, p.surface, &caps);
    if (res != VK_SUCCESS) return p.failVk(res, "vkGetPhysicalDeviceSurfaceCapabilitiesKHR");
    if ((caps.supportedUsageFlags & VK_IMAGE_USAGE_TRANSFER_DST_BIT) == 0)
        return p.fail(kErrVulkan, "surface usage lacks TRANSFER_DST (blit dst)");

    uint32_t fmtCount = 0;
    res = p.vk.getSurfaceFormats(p.phys, p.surface, &fmtCount, nullptr);
    if (res != VK_SUCCESS || fmtCount == 0)
        return p.failVk(res, "vkGetPhysicalDeviceSurfaceFormatsKHR");
    std::vector<VkSurfaceFormatKHR> formats(fmtCount);
    res = p.vk.getSurfaceFormats(p.phys, p.surface, &fmtCount, formats.data());
    if (res != VK_SUCCESS) return p.failVk(res, "vkGetPhysicalDeviceSurfaceFormatsKHR(list)");
    // Prefer UNORM (no double gamma; GLES frame is already display-referred).
    // Blit converts RGBA<->BGRA by component name, so either is correct.
    VkSurfaceFormatKHR chosen = formats[0];
    for (auto want : {VK_FORMAT_R8G8B8A8_UNORM, VK_FORMAT_B8G8R8A8_UNORM}) {
        bool found = false;
        for (auto& f : formats) {
            if (f.format == want &&
                f.colorSpace == VK_COLOR_SPACE_SRGB_NONLINEAR_KHR) {
                chosen = f; found = true; break;
            }
        }
        if (found) break;
    }
    // Blit-dst support on the chosen format is mandatory phase 1.
    {
        VkFormatProperties fp{};
        p.vk.getFormatProperties(p.phys, chosen.format, &fp);
        if ((fp.optimalTilingFeatures & VK_FORMAT_FEATURE_BLIT_DST_BIT) == 0)
            return p.fail(kErrVulkan, "swapchain format %d lacks blit-dst",
                          (int)chosen.format);
    }
    uint32_t modeCount = 0;
    res = p.vk.getSurfacePresentModes(p.phys, p.surface, &modeCount, nullptr);
    if (res != VK_SUCCESS || modeCount == 0)
        return p.failVk(res, "vkGetPhysicalDeviceSurfacePresentModesKHR");
    std::vector<VkPresentModeKHR> modes(modeCount);
    res = p.vk.getSurfacePresentModes(p.phys, p.surface, &modeCount, modes.data());
    if (res != VK_SUCCESS) return p.failVk(res, "vkGetPhysicalDeviceSurfacePresentModesKHR(list)");
    bool fifo = false;
    for (auto m : modes) if (m == VK_PRESENT_MODE_FIFO_KHR) fifo = true;
    if (!fifo) return p.fail(kErrVulkan, "FIFO present mode unavailable");

    VkExtent2D extent;
    if (caps.currentExtent.width != UINT32_MAX) {
        extent = caps.currentExtent;
    } else {
        extent.width = std::clamp(p.desiredSurfaceW.load(),
                                  caps.minImageExtent.width,
                                  caps.maxImageExtent.width);
        extent.height = std::clamp(p.desiredSurfaceH.load(),
                                   caps.minImageExtent.height,
                                   caps.maxImageExtent.height);
    }
    if (extent.width == 0 || extent.height == 0)
        return p.fail(kErrSuspended, "swapchain extent 0 (surface not ready)");

    uint32_t imageCount = caps.minImageCount + 1;
    if (caps.maxImageCount > 0) imageCount = std::min(imageCount, caps.maxImageCount);

    VkSurfaceTransformFlagBitsKHR preTransform = VK_SURFACE_TRANSFORM_IDENTITY_BIT_KHR;
    if ((caps.supportedTransforms & VK_SURFACE_TRANSFORM_IDENTITY_BIT_KHR) == 0) {
        // Compositor will not rotate for us; we would have to render
        // rotated. Phase 1 fails open rather than presenting sideways.
        return p.fail(kErrVulkan,
            "surface lacks IDENTITY transform (current=0x%x supported=0x%x)",
            caps.currentTransform, caps.supportedTransforms);
    }
    VkCompositeAlphaFlagBitsKHR alpha = VK_COMPOSITE_ALPHA_OPAQUE_BIT_KHR;
    if ((caps.supportedCompositeAlpha & alpha) == 0) {
        for (auto a : {VK_COMPOSITE_ALPHA_INHERIT_BIT_KHR,
                       VK_COMPOSITE_ALPHA_PRE_MULTIPLIED_BIT_KHR,
                       VK_COMPOSITE_ALPHA_POST_MULTIPLIED_BIT_KHR}) {
            if (caps.supportedCompositeAlpha & a) { alpha = a; break; }
        }
    }

    if (p.swapchain && p.vk.deviceWaitIdle) p.vk.deviceWaitIdle(p.device);
    VkSwapchainKHR old = p.swapchain;
    // Old per-image semaphores die with the old swapchain (idle above).
    for (auto sem : p.renderComplete)
        if (sem) p.vk.destroySemaphore(p.device, sem, nullptr);
    p.renderComplete.clear();
    p.swapchainImages.clear();
    p.swapchain = VK_NULL_HANDLE;

    VkSwapchainCreateInfoKHR sci{};
    sci.sType = VK_STRUCTURE_TYPE_SWAPCHAIN_CREATE_INFO_KHR;
    sci.surface = p.surface;
    sci.minImageCount = imageCount;
    sci.imageFormat = chosen.format;
    sci.imageColorSpace = chosen.colorSpace;
    sci.imageExtent = extent;
    sci.imageArrayLayers = 1;
    sci.imageUsage = VK_IMAGE_USAGE_TRANSFER_DST_BIT;
    if (caps.supportedUsageFlags & VK_IMAGE_USAGE_COLOR_ATTACHMENT_BIT)
        sci.imageUsage |= VK_IMAGE_USAGE_COLOR_ATTACHMENT_BIT;
    sci.imageSharingMode = VK_SHARING_MODE_EXCLUSIVE;
    sci.preTransform = preTransform;
    sci.compositeAlpha = alpha;
    sci.presentMode = VK_PRESENT_MODE_FIFO_KHR;
    sci.clipped = VK_TRUE;
    sci.oldSwapchain = old;
    res = p.vk.createSwapchain(p.device, &sci, nullptr, &p.swapchain);
    if (old) p.vk.destroySwapchain(p.device, old, nullptr);
    if (res != VK_SUCCESS) {
        p.swapchainDirty.store(true);
        return p.failVk(res, "vkCreateSwapchainKHR");
    }
    uint32_t imgCount = 0;
    res = p.vk.getSwapchainImages(p.device, p.swapchain, &imgCount, nullptr);
    if (res != VK_SUCCESS || imgCount == 0) {
        destroySwapchain(p);
        return p.failVk(res, "vkGetSwapchainImagesKHR");
    }
    p.swapchainImages.assign(imgCount, VK_NULL_HANDLE);
    res = p.vk.getSwapchainImages(p.device, p.swapchain, &imgCount,
                                  p.swapchainImages.data());
    if (res != VK_SUCCESS) {
        destroySwapchain(p);
        return p.failVk(res, "vkGetSwapchainImagesKHR(list)");
    }
    p.renderComplete.assign(imgCount, VK_NULL_HANDLE);
    for (uint32_t i = 0; i < imgCount; ++i) {
        VkSemaphoreCreateInfo semInfo{};
        semInfo.sType = VK_STRUCTURE_TYPE_SEMAPHORE_CREATE_INFO;
        res = p.vk.createSemaphore(p.device, &semInfo, nullptr, &p.renderComplete[i]);
        if (res != VK_SUCCESS) {
            destroySwapchain(p);
            return p.failVk(res, "vkCreateSemaphore renderComplete");
        }
    }
    p.swapchainFormat = chosen.format;
    p.swapchainW.store(extent.width);
    p.swapchainH.store(extent.height);
    p.swapchainDirty.store(false);
    p.swapchainRecreates.fetch_add(1);
    logInfo("swapchain %ux%u format=%d images=%u", extent.width, extent.height,
            (int)chosen.format, imgCount);
    return kOk;
}

void destroySurfaceAndWindow(Presenter& p) {
    p.hasSurface.store(false);
    destroySwapchain(p);
    if (p.surface && p.vk.destroySurface) p.vk.destroySurface(p.instance, p.surface, nullptr);
    p.surface = VK_NULL_HANDLE;
    if (p.window) { ANativeWindow_release(p.window); p.window = nullptr; }
}

// Attach ANativeWindow (takes ownership of the acquired reference).
int32_t attachWindow(Presenter& p, ANativeWindow* window) {
    destroySurfaceAndWindow(p);
    p.window = window;
    VkAndroidSurfaceCreateInfoKHR sci{};
    sci.sType = VK_STRUCTURE_TYPE_ANDROID_SURFACE_CREATE_INFO_KHR;
    sci.window = window;
    VkResult res = p.vk.createAndroidSurface(p.instance, &sci, nullptr, &p.surface);
    if (res != VK_SUCCESS) {
        destroySurfaceAndWindow(p);
        p.state.store(kStateSuspended);
        return p.failVk(res, "vkCreateAndroidSurfaceKHR");
    }
    VkBool32 presentSupport = VK_FALSE;
    res = p.vk.getSurfaceSupport(p.phys, p.queueFamily, p.surface, &presentSupport);
    if (res != VK_SUCCESS || presentSupport != VK_TRUE) {
        destroySurfaceAndWindow(p);
        p.state.store(kStateSuspended);
        return p.fail(kErrVulkan, "queue family %u cannot present (VkResult=%d support=%d)",
                      p.queueFamily, (int)res, (int)presentSupport);
    }
    p.desiredSurfaceW.store(
        (uint32_t)std::max(0, ANativeWindow_getWidth(window)));
    p.desiredSurfaceH.store(
        (uint32_t)std::max(0, ANativeWindow_getHeight(window)));
    p.hasSurface.store(true);
    int32_t st = createSwapchain(p);
    if (st == kOk) p.state.store(kStateCreated);
    else if (!p.failed()) p.state.store(kStateSuspended);
    return st;
}

void presenterLoop(Presenter* p);

// Quiesce the presenter thread for a lifecycle op: queued frames are
// dropped (fence fds closed, slots freed), the in-flight present is
// waited out (bounded by its 100 ms acquire timeout), then the
// thread parks until resumePresenter. Returns false when no thread
// is running (create failure paths), true when quiesced.
bool quiescePresenter(Presenter& p) {
    if (!p.threadStarted || p.threadExited.load()) return false;
    uint64_t gen = p.quiesceGen.fetch_add(1) + 1;
    p.quiesceRequested.store(true);
    p.queueCv.notify_all();
    std::unique_lock<std::mutex> lock(p.ackMutex);
    p.ackCv.wait(lock, [&] {
        return p.quiescedGen.load() >= gen || p.threadExited.load();
    });
    return true;
}
void resumePresenter(Presenter& p) {
    p.quiesceRequested.store(false);
    p.queueCv.notify_all();
}
struct QuiesceGuard {
    Presenter& p;
    bool active;
    explicit QuiesceGuard(Presenter& pp) : p(pp), active(quiescePresenter(pp)) {}
    ~QuiesceGuard() { if (active) resumePresenter(p); }
    QuiesceGuard(const QuiesceGuard&) = delete;
    QuiesceGuard& operator=(const QuiesceGuard&) = delete;
};
// Stop and join the presenter thread before any Vulkan teardown.
// Queued frames are dropped by the thread on its way out.
void stopPresenterThread(Presenter& p) {
    if (!p.threadStarted) return;
    {
        std::lock_guard<std::mutex> lock(p.queueMutex);
        p.stopThread = true;
    }
    p.quiesceRequested.store(false);
    p.queueCv.notify_all();
    if (p.presenterThread.joinable()) p.presenterThread.join();
    p.threadStarted = false;
}

void destroyPresenter(Presenter* p) {
    if (!p) return;
    p->destroying.store(true);
    stopPresenterThread(*p);
    {
        std::lock_guard<std::mutex> lock(p->mutex);
        if (p->device && p->vk.deviceWaitIdle) p->vk.deviceWaitIdle(p->device);
        destroyGeneration(*p);
        if (p->device) for (int i = 0; i < 5; ++i)
            if (p->genFence[i]) p->vk.destroyFence(p->device, p->genFence[i], nullptr);
        destroySurfaceAndWindow(*p);
        destroyRing(*p);
        if (p->device) {
            if (p->pool) p->vk.destroyCommandPool(p->device, p->pool, nullptr);
            if (p->vk.destroyDevice) p->vk.destroyDevice(p->device, nullptr);
        }
        if (p->instance && p->vk.destroyInstance)
            p->vk.destroyInstance(p->instance, nullptr);
        p->vk.unloadLibrary();
    }
    delete p;
}

// ---------------------------------------------------------------------------
// Create / lifecycle operations (mutex held by caller unless noted).
// ---------------------------------------------------------------------------
Presenter* createPresenter(ANativeWindow* window, uint32_t renderW,
                           uint32_t renderH, uint32_t ringSize,
                           int32_t generationMultiplier) {
    if (!window || renderW == 0 || renderH == 0) {
        if (window) ANativeWindow_release(window);
        setLastCreateError("invalid create arguments");
        return nullptr;
    }
    int32_t mask = capabilityMaskCached(nullptr);
    if ((mask & kCapRequired) != kCapRequired) {
        ANativeWindow_release(window);
        char buf[128];
        snprintf(buf, sizeof(buf), "capability gate mask=0x%x required=0x%x",
                 mask, kCapRequired);
        setLastCreateError(buf);
        return nullptr;
    }
    auto* p = new Presenter();
    if (!p->vk.loadLibrary()) {
        ANativeWindow_release(window);
        setLastCreateError("dlopen libvulkan.so failed");
        delete p;
        return nullptr;
    }
    DeviceSelection sel;
    std::string error;
    if (!selectDevice(p->vk, sel, error)) {
        ANativeWindow_release(window);
        setLastCreateError(error);
        destroySelection(p->vk, sel);
        p->vk.unloadLibrary();
        delete p;
        return nullptr;
    }
    p->instance = sel.instance;
    p->phys = sel.phys;
    p->queueFamily = sel.queueFamily;

    float priority = 1.0f;
    VkDeviceQueueCreateInfo qci{};
    qci.sType = VK_STRUCTURE_TYPE_DEVICE_QUEUE_CREATE_INFO;
    qci.queueFamilyIndex = sel.queueFamily;
    qci.queueCount = 1;
    qci.pQueuePriorities = &priority;
    std::vector<const char*> enableDev;
    for (const char* name : {
             VK_ANDROID_EXTERNAL_MEMORY_ANDROID_HARDWARE_BUFFER_EXTENSION_NAME,
             VK_KHR_EXTERNAL_SEMAPHORE_FD_EXTENSION_NAME,
             VK_KHR_SWAPCHAIN_EXTENSION_NAME})
        if (hasExt(sel.devExts, name)) enableDev.push_back(name);
    VkPhysicalDeviceVulkan13Features enable13{};
    enable13.sType = VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_VULKAN_1_3_FEATURES;
    enable13.synchronization2 = VK_TRUE;  // gate guarantees presence
    // BUILD 9.87: no Vulkan 1.2 feature chain at all -- byte-identical
    // to the 9.85 proven device create (9.86 fp16 chain coincided
    // with presenter watchdog stops).
    p->shaderFloat16Enabled = false;
    VkPhysicalDeviceFeatures2 enableFeatures{};
    enableFeatures.sType = VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_FEATURES_2;
    enableFeatures.pNext = &enable13;
    enableFeatures.features.shaderStorageImageExtendedFormats = VK_TRUE;
    VkDeviceCreateInfo dci{};
    dci.sType = VK_STRUCTURE_TYPE_DEVICE_CREATE_INFO;
    dci.pNext = &enableFeatures;
    dci.queueCreateInfoCount = 1;
    dci.pQueueCreateInfos = &qci;
    dci.enabledExtensionCount = (uint32_t)enableDev.size();
    dci.ppEnabledExtensionNames = enableDev.empty() ? nullptr : enableDev.data();
    VkResult res = p->vk.createDevice(p->phys, &dci, nullptr, &p->device);
    if (res != VK_SUCCESS) {
        ANativeWindow_release(window);
        char buf[128];
        snprintf(buf, sizeof(buf), "vkCreateDevice VkResult=%d", (int)res);
        setLastCreateError(buf);
        destroyPresenter(p);
        return nullptr;
    }
    p->vk.loadDeviceFns(p->instance, p->device);
    if (!p->vk.getDeviceQueue || !p->vk.createSwapchain ||
        !p->vk.acquireNextImage || !p->vk.queuePresent || !p->vk.cmdBlitImage ||
        !p->vk.importSemaphoreFd || !p->vk.getAhbProperties) {
        ANativeWindow_release(window);
        setLastCreateError("device entry points missing");
        destroyPresenter(p);
        return nullptr;
    }
    p->vk.getDeviceQueue(p->device, p->queueFamily, 0, &p->queue);
    VkCommandPoolCreateInfo pci{};
    pci.sType = VK_STRUCTURE_TYPE_COMMAND_POOL_CREATE_INFO;
    pci.flags = VK_COMMAND_POOL_CREATE_RESET_COMMAND_BUFFER_BIT;
    pci.queueFamilyIndex = p->queueFamily;
    res = p->vk.createCommandPool(p->device, &pci, nullptr, &p->pool);
    if (res != VK_SUCCESS) {
        ANativeWindow_release(window);
        char buf[128];
        snprintf(buf, sizeof(buf), "vkCreateCommandPool VkResult=%d", (int)res);
        setLastCreateError(buf);
        destroyPresenter(p);
        return nullptr;
    }
    ringSize = std::clamp(ringSize, 2u, 6u);  // BUILD 9.85 generation ring 5
    // BUILD 9.88: x3/x4 removed (presented only x2, halved real
    // rate, heated phone). Any stored multiplier becomes x2.
    p->genMultiplier = 2;
    p->generationEnabled.store(generationMultiplier >= 2);
    {
        std::lock_guard<std::mutex> lock(p->mutex);
        int32_t st = createRing(*p, renderW, renderH, ringSize);
        if (st == kOk) st = attachWindow(*p, window);  // owns window either way
        else ANativeWindow_release(window);
        if (st != kOk) {
            std::string e;
            {
                std::lock_guard<std::mutex> elock(p->errorMutex);
                e = p->lastError;
            }
            setLastCreateError(e.empty() ? "presenter create failed" : e);
            // destroyPresenter re-locks mutex: release via scope exit first.
            // (Handled below by flag; see note.)
            p->state.store(kStateFailed);
            // fall through to cleanup after lock scope
            // Use a marker in lastSeq to signal create failure.
            p->lastSeq.store(-2);
        }
    }
    if (p->lastSeq.load() == -2) {
        destroyPresenter(p);
        return nullptr;
    }
    // BUILD 9.84: the presenter thread owns every blocking submit
    // from here on; the GL thread only enqueues.
    try {
        p->presenterThread = std::thread(presenterLoop, p);
        p->threadStarted = true;
    } catch (...) {
        setLastCreateError("presenter thread create failed");
        destroyPresenter(p);
        return nullptr;
    }
    logInfo("presenter created render=%ux%u ring=%u", renderW, renderH, ringSize);
    return p;
}

// ---------------------------------------------------------------------------
// Per-frame operations.
// ---------------------------------------------------------------------------
// GL thread, lock-free (BUILD 9.84): CAS scan over atomic slot
// state. The presenter thread's blocking FIFO acquire holds no lock
// this path needs, so slot acquire can never stall behind it. Only
// kInFlight slots have their fence polled, and the presenter never
// touches an kInFlight slot's fence (it resets fences only for the
// kPresenting slot it owns, before publishing kInFlight).
int32_t acquireSlot(Presenter& p, int32_t timeoutMs) {
    if (p.failed()) return p.fail(kErrDeviceLost, "acquireSlot on failed presenter");
    if (p.ringSize.load() == 0)
        return p.fail(kErrWrongState, "acquireSlot with no ring");
    auto tryOnce = [&]() -> int32_t {
        uint32_t count = (uint32_t)p.slots.size();
        for (uint32_t n = 0; n < count; ++n) {
            uint32_t i = (p.nextSlot + n) % count;
            Slot& slot = p.slots[i];
            SlotState st = slotState(slot);
            if (st == SlotState::kFree) {
                if (casState(slot, SlotState::kFree, SlotState::kAcquired)) {
                    p.nextSlot = (i + 1) % count;
                    return (int32_t)i;
                }
                continue;
            }
            if (st == SlotState::kInFlight) {
                VkFence gate = slot.releaseFence ? slot.releaseFence : slot.fence;
                VkResult res = p.vk.getFenceStatus(p.device, gate);
                if (res == VK_SUCCESS) {  // blit done: GLES may overwrite
                    if (casState(slot, SlotState::kInFlight,
                                 SlotState::kAcquired)) {
                        slot.releaseFence = VK_NULL_HANDLE;
                        p.nextSlot = (i + 1) % count;
                        return (int32_t)i;
                    }
                    continue;
                }
                if (res != VK_NOT_READY) return p.failVk(res, "vkGetFenceStatus");
            }
        }
        return kErrNoSlot;
    };
    int32_t slot = tryOnce();
    if (slot >= 0 || timeoutMs <= 0) {
        if (slot == kErrNoSlot) p.framesDropped.fetch_add(1);
        return slot;
    }
    // Wait on the oldest in-flight slot, then retry once.
    for (uint32_t n = 0; n < p.slots.size(); ++n) {
        Slot& s = p.slots[(p.nextSlot + n) % p.slots.size()];
        if (slotState(s) == SlotState::kInFlight) {
            VkFence gate = s.releaseFence ? s.releaseFence : s.fence;
            VkResult res = p.vk.waitForFences(
                p.device, 1, &gate, VK_TRUE,
                (uint64_t)timeoutMs * 1000 * 1000);
            if (res == VK_TIMEOUT) break;
            if (res != VK_SUCCESS) return p.failVk(res, "vkWaitForFences slot");
            break;
        }
    }
    slot = tryOnce();
    if (slot == kErrNoSlot) p.framesDropped.fetch_add(1);
    return slot;
}

int32_t bindSlotTexture(Presenter& p, int32_t slotIdx, uint32_t texId) {
    if (slotIdx < 0 || slotIdx >= (int32_t)p.slots.size() || texId == 0)
        return p.fail(kErrInvalidArgument, "bindSlotTexture slot=%d tex=%u",
                      slotIdx, texId);
    EGLDisplay display = eglGetCurrentDisplay();
    if (display == EGL_NO_DISPLAY)
        return p.fail(kErrEgl, "bindSlotTexture with no current EGL display");
    Slot& slot = p.slots[slotIdx];
    EglExt egl;
    if (!egl.getNativeClientBuffer || !egl.createImageKHR ||
        !egl.imageTargetTexture2D)
        return p.fail(kErrEgl, "EGLImage entry points missing");
    if (slot.eglImage == EGL_NO_IMAGE_KHR || slot.eglDisplay != display) {
        destroySlotEglImage(slot, true);
        EGLClientBuffer client = egl.getNativeClientBuffer(slot.ahb);
        if (!client)
            return p.fail(kErrEgl, "eglGetNativeClientBufferANDROID null error=0x%x",
                          eglGetError());
        const EGLint attribs[] = {EGL_IMAGE_PRESERVED_KHR, EGL_TRUE, EGL_NONE};
        slot.eglImage = egl.createImageKHR(display, EGL_NO_CONTEXT,
                                           EGL_NATIVE_BUFFER_ANDROID, client,
                                           attribs);
        if (slot.eglImage == EGL_NO_IMAGE_KHR)
            return p.fail(kErrEgl, "eglCreateImageKHR error=0x%x", eglGetError());
        slot.eglDisplay = display;
    }
    glBindTexture(GL_TEXTURE_2D, texId);
    egl.imageTargetTexture2D(GL_TEXTURE_2D, slot.eglImage);
    GLenum glErr = glGetError();
    if (glErr != GL_NO_ERROR)
        return p.fail(kErrEgl, "glEGLImageTargetTexture2DOES glError=0x%x", glErr);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
    return kOk;
}

int32_t createFenceFd(Presenter& p) {
    EGLDisplay display = eglGetCurrentDisplay();
    if (display == EGL_NO_DISPLAY) {
        p.fail(kErrEgl, "createFenceFd with no current EGL display");
        return -1;
    }
    EglExt egl;
    if (!egl.createSyncKHR || !egl.dupNativeFenceFd) {
        p.fail(kErrEgl, "native fence entry points missing");
        return -1;
    }
    glFlush();  // fence must cover all prior GLES work on this context
    const EGLint attribs[] = {EGL_SYNC_NATIVE_FENCE_FD_ANDROID,
                              EGL_NO_NATIVE_FENCE_FD_ANDROID, EGL_NONE};
    EGLSyncKHR sync = egl.createSyncKHR(display, EGL_SYNC_NATIVE_FENCE_ANDROID,
                                        attribs);
    if (sync == EGL_NO_SYNC_KHR) {
        p.fail(kErrEgl, "eglCreateSyncKHR native fence error=0x%x", eglGetError());
        return -1;
    }
    int fd = egl.dupNativeFenceFd(display, sync);
    if (egl.destroySyncKHR) egl.destroySyncKHR(display, sync);
    if (fd < 0)
        p.fail(kErrEgl, "eglDupNativeFenceFDANDROID fd=%d error=0x%x", fd,
               eglGetError());
    return fd;
}

void imageBarrier(Presenter& p, VkCommandBuffer cmd, VkImage image,
                  VkImageLayout oldLayout, VkImageLayout newLayout,
                  VkAccessFlags srcAccess, VkAccessFlags dstAccess,
                  VkPipelineStageFlags srcStage, VkPipelineStageFlags dstStage) {
    VkImageMemoryBarrier barrier{};
    barrier.sType = VK_STRUCTURE_TYPE_IMAGE_MEMORY_BARRIER;
    barrier.oldLayout = oldLayout;
    barrier.newLayout = newLayout;
    barrier.srcQueueFamilyIndex = VK_QUEUE_FAMILY_IGNORED;
    barrier.dstQueueFamilyIndex = VK_QUEUE_FAMILY_IGNORED;
    barrier.image = image;
    barrier.subresourceRange = {VK_IMAGE_ASPECT_COLOR_BIT, 0, 1, 0, 1};
    barrier.srcAccessMask = srcAccess;
    barrier.dstAccessMask = dstAccess;
    p.vk.cmdPipelineBarrier(cmd, srcStage, dstStage, 0, 0, nullptr, 0, nullptr,
                            1, &barrier);
}


// After a successful acquire, the acquire semaphore is (or will be)
// signaled and the image is ours. If we then fail before the blit
// submit, both must be drained or the next acquire reuses a signaled
// semaphore (invalid) and strands the image. Submit an empty batch
// waiting on acquire (+import if already imported) with the slot
// fence; slot goes IN_FLIGHT so acquireSlot re-gates on that fence.
int32_t drainAcquired(Presenter& p, Slot& slot, bool waitImport, int32_t status,
                      VkSemaphore acquireSem = VK_NULL_HANDLE) {
    p.swapchainDirty.store(true);
    VkResult res = p.vk.resetFences(p.device, 1, &slot.fence);
    if (res == VK_SUCCESS) {
        VkSemaphore waitSems[2] = {acquireSem ? acquireSem : slot.acquireSem, slot.importSem};
        VkPipelineStageFlags waitStages[2] = {VK_PIPELINE_STAGE_ALL_COMMANDS_BIT,
                                              VK_PIPELINE_STAGE_ALL_COMMANDS_BIT};
        VkSubmitInfo submit{};
        submit.sType = VK_STRUCTURE_TYPE_SUBMIT_INFO;
        submit.waitSemaphoreCount = waitImport ? 2 : 1;
        submit.pWaitSemaphores = waitSems;
        submit.pWaitDstStageMask = waitStages;
        res = p.vk.queueSubmit(p.queue, 1, &submit, slot.fence);
    }
    if (res == VK_SUCCESS) {
        slot.state.store((int32_t)SlotState::kInFlight);
    } else {
        // Drain itself failed (device-lost class): latch via failVk and
        // free the slot; presenter is FAILED or swapchain-dirty either way.
        p.failVk(res, "drain acquired image");
        slot.state.store((int32_t)SlotState::kFree);
    }
    p.framesDropped.fetch_add(1);
    return status;
}

// Presenter thread only (BUILD 9.84). Slot arrives kPresenting,
// owned by this thread. Takes ownership of fenceFd on every path
// (see header). The blocking FIFO acquire below is the wait that
// used to stall the GL thread for ~19 ms/frame (9.83-diag log).
int32_t presentFrame(Presenter& p, int32_t slotIdx, int fenceFd, int64_t seq,
                     int32_t timeoutMs, bool holdAsPrev = false,
                     bool useAcquireSem2 = false) {
    // BUILD 9.85: holdAsPrev retains the slot as the next interpolation
    // previous frame; useAcquireSem2 is the real frame following a
    // generated frame (its import fence was already waited by the
    // generation submit on this same queue, so fenceFd arrives -1).
    auto drop = [&](int32_t status) -> int32_t {
        if (fenceFd >= 0) close(fenceFd);
        if (slotIdx >= 0 && slotIdx < (int32_t)p.slots.size())
            casState(p.slots[slotIdx], SlotState::kPresenting,
                     SlotState::kFree);
        p.framesDropped.fetch_add(1);
        return status;
    };
    if (slotIdx < 0 || slotIdx >= (int32_t)p.slots.size())
        return drop(p.fail(kErrInvalidArgument, "presentFrame slot=%d", slotIdx));
    Slot& slot = p.slots[slotIdx];
    if (slotState(slot) != SlotState::kPresenting)
        return drop(p.fail(kErrWrongState,
                           "presentFrame slot=%d not presenting", slotIdx));
    if (p.failed()) return drop(kErrDeviceLost);
    if (!p.surface || !p.window)
        return drop(p.fail(kErrSuspended, "presentFrame with no surface"));
    if (p.swapchainDirty.load() || !p.swapchain) {
        int32_t st = createSwapchain(p);
        if (st != kOk) return drop(st);
    }

    // Acquire first, import the EGL fence only once we know we will
    // submit: an imported-but-never-waited TEMPORARY payload is a
    // driver-variance trap, a closed fd is not.
    uint32_t imageIndex = UINT32_MAX;
    uint64_t timeoutNs = timeoutMs < 0 ? UINT64_MAX
                                       : (uint64_t)timeoutMs * 1000 * 1000;
    for (int attempt = 0; attempt < 2; ++attempt) {
        VkResult res = p.vk.acquireNextImage(p.device, p.swapchain, timeoutNs,
                                             useAcquireSem2 ? slot.acquireSem2
                                                            : slot.acquireSem,
                                             VK_NULL_HANDLE, &imageIndex);
        if (res == VK_SUCCESS || res == VK_SUBOPTIMAL_KHR) {
            if (res == VK_SUBOPTIMAL_KHR) p.swapchainDirty.store(true);
            break;
        }
        if (res == VK_TIMEOUT || res == VK_NOT_READY) {
            p.acquireTimeouts.fetch_add(1);
            // Acquire semaphore was not signaled on timeout (spec), and
            // the slot returns to FREE, so reuse stays safe.
            return drop(kErrAcquireTimeout);
        }
        if (res == VK_ERROR_OUT_OF_DATE_KHR && attempt == 0) {
            p.swapchainDirty.store(true);
            int32_t st = createSwapchain(p);
            if (st != kOk) return drop(st);
            continue;
        }
        return drop(p.failVk(res, "vkAcquireNextImageKHR"));
    }
    if (imageIndex >= p.swapchainImages.size())
        return drop(p.fail(kErrVulkan, "acquire imageIndex=%u out of range", imageIndex));

    bool waitImport = false;
    if (fenceFd >= 0) {
        VkImportSemaphoreFdInfoKHR importInfo{};
        importInfo.sType = VK_STRUCTURE_TYPE_IMPORT_SEMAPHORE_FD_INFO_KHR;
        importInfo.semaphore = slot.importSem;
        importInfo.flags = VK_SEMAPHORE_IMPORT_TEMPORARY_BIT;
        importInfo.handleType = VK_EXTERNAL_SEMAPHORE_HANDLE_TYPE_SYNC_FD_BIT;
        importInfo.fd = fenceFd;
        VkResult res = p.vk.importSemaphoreFd(p.device, &importInfo);
        if (res != VK_SUCCESS) {
            // Import failed: fd ownership stayed with us; drop() closes it.
            int32_t st = p.failVk(res, "vkImportSemaphoreFdKHR EGL fence");
            if (fenceFd >= 0) close(fenceFd);
            return drainAcquired(p, slot, false, st,
                                 useAcquireSem2 ? slot.acquireSem2 : slot.acquireSem);
        }
        fenceFd = -1;  // consumed by Vulkan
        waitImport = true;
    }

    VkResult res = p.vk.resetCommandBuffer(slot.cmd, 0);
    if (res != VK_SUCCESS) {
        return drainAcquired(p, slot, waitImport,
                             p.failVk(res, "vkResetCommandBuffer"),
                             useAcquireSem2 ? slot.acquireSem2 : slot.acquireSem);
    }
    VkCommandBufferBeginInfo begin{};
    begin.sType = VK_STRUCTURE_TYPE_COMMAND_BUFFER_BEGIN_INFO;
    begin.flags = VK_COMMAND_BUFFER_USAGE_ONE_TIME_SUBMIT_BIT;
    res = p.vk.beginCommandBuffer(slot.cmd, &begin);
    if (res != VK_SUCCESS) {
        return drainAcquired(p, slot, waitImport,
                             p.failVk(res, "vkBeginCommandBuffer"),
                             useAcquireSem2 ? slot.acquireSem2 : slot.acquireSem);
    }
    VkImage swapImage = p.swapchainImages[imageIndex];
    imageBarrier(p, slot.cmd, slot.image, VK_IMAGE_LAYOUT_GENERAL,
                 VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL,
                 VK_ACCESS_MEMORY_WRITE_BIT, VK_ACCESS_TRANSFER_READ_BIT,
                 VK_PIPELINE_STAGE_ALL_COMMANDS_BIT, VK_PIPELINE_STAGE_TRANSFER_BIT);
    imageBarrier(p, slot.cmd, swapImage, VK_IMAGE_LAYOUT_UNDEFINED,
                 VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, 0,
                 VK_ACCESS_TRANSFER_WRITE_BIT, VK_PIPELINE_STAGE_TOP_OF_PIPE_BIT,
                 VK_PIPELINE_STAGE_TRANSFER_BIT);
    VkImageBlit blit{};
    blit.srcSubresource = {VK_IMAGE_ASPECT_COLOR_BIT, 0, 0, 1};
    // GLES FBO row 0 is the scene bottom; swapchain row 0 is display
    // top. Flip Y in the blit (configurable for the device verdict).
    bool flipY = p.flipY.load();
    int32_t renderW = (int32_t)p.renderW.load();
    int32_t renderH = (int32_t)p.renderH.load();
    blit.srcOffsets[0] = {0, flipY ? renderH : 0, 0};
    blit.srcOffsets[1] = {renderW, flipY ? 0 : renderH, 1};
    blit.dstSubresource = {VK_IMAGE_ASPECT_COLOR_BIT, 0, 0, 1};
    blit.dstOffsets[0] = {0, 0, 0};
    blit.dstOffsets[1] = {(int32_t)p.swapchainW.load(),
                          (int32_t)p.swapchainH.load(), 1};
    p.vk.cmdBlitImage(slot.cmd, slot.image, VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL,
                      swapImage, VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, 1, &blit,
                      VK_FILTER_LINEAR);
    imageBarrier(p, slot.cmd, slot.image, VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL,
                 VK_IMAGE_LAYOUT_GENERAL, VK_ACCESS_TRANSFER_READ_BIT,
                 VK_ACCESS_MEMORY_READ_BIT | VK_ACCESS_MEMORY_WRITE_BIT,
                 VK_PIPELINE_STAGE_TRANSFER_BIT, VK_PIPELINE_STAGE_ALL_COMMANDS_BIT);
    imageBarrier(p, slot.cmd, swapImage, VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL,
                 VK_IMAGE_LAYOUT_PRESENT_SRC_KHR, VK_ACCESS_TRANSFER_WRITE_BIT, 0,
                 VK_PIPELINE_STAGE_TRANSFER_BIT, VK_PIPELINE_STAGE_BOTTOM_OF_PIPE_BIT);
    res = p.vk.endCommandBuffer(slot.cmd);
    if (res != VK_SUCCESS) {
        return drainAcquired(p, slot, waitImport,
                             p.failVk(res, "vkEndCommandBuffer"),
                             useAcquireSem2 ? slot.acquireSem2 : slot.acquireSem);
    }

    res = p.vk.resetFences(p.device, 1, &slot.fence);
    if (res != VK_SUCCESS) {
        return drainAcquired(p, slot, waitImport,
                             p.failVk(res, "vkResetFences"),
                             useAcquireSem2 ? slot.acquireSem2 : slot.acquireSem);
    }
    VkSemaphore waitSems[2] = {useAcquireSem2 ? slot.acquireSem2 : slot.acquireSem,
                               slot.importSem};
    VkPipelineStageFlags waitStages[2] = {VK_PIPELINE_STAGE_TRANSFER_BIT,
                                          VK_PIPELINE_STAGE_ALL_COMMANDS_BIT};
    uint32_t waitCount = waitImport ? 2 : 1;
    VkSubmitInfo submit{};
    submit.sType = VK_STRUCTURE_TYPE_SUBMIT_INFO;
    submit.waitSemaphoreCount = waitCount;
    submit.pWaitSemaphores = waitSems;
    submit.pWaitDstStageMask = waitStages;
    submit.commandBufferCount = 1;
    submit.pCommandBuffers = &slot.cmd;
    submit.signalSemaphoreCount = 1;
    submit.pSignalSemaphores = &p.renderComplete[imageIndex];
    res = p.vk.queueSubmit(p.queue, 1, &submit, slot.fence);
    if (res != VK_SUCCESS) {
        // Fence was reset and will never signal: mark slot in-flight
        // only if device is alive would wedge acquire forever, so free
        // it and force swapchain recreation; DEVICE_LOST latches FAILED.
        p.swapchainDirty.store(true);
        int32_t st = p.failVk(res, "vkQueueSubmit blit");
        if (fenceFd >= 0) close(fenceFd);
        slot.state.store((int32_t)SlotState::kFree);
        p.framesDropped.fetch_add(1);
        return st;
    }
    slot.releaseFence = VK_NULL_HANDLE;
    slot.state.store((int32_t)(holdAsPrev ? SlotState::kHeldPrev
                                          : SlotState::kInFlight));

    VkPresentInfoKHR present{};
    present.sType = VK_STRUCTURE_TYPE_PRESENT_INFO_KHR;
    present.waitSemaphoreCount = 1;
    present.pWaitSemaphores = &p.renderComplete[imageIndex];
    present.swapchainCount = 1;
    present.pSwapchains = &p.swapchain;
    present.pImageIndices = &imageIndex;
    res = p.vk.queuePresent(p.queue, &present);
    if (res == VK_SUCCESS) {
        p.framesPresented.fetch_add(1);
        p.realPresented.fetch_add(1);
        p.lastSeq.store(seq);
        return kOk;
    }
    if (res == VK_SUBOPTIMAL_KHR || res == VK_ERROR_OUT_OF_DATE_KHR) {
        // Frame may or may not have reached the screen; recreate before
        // the next submit and count it presented (1:1 pacing preserved).
        p.swapchainDirty.store(true);
        p.framesPresented.fetch_add(1);
        p.realPresented.fetch_add(1);
        p.lastSeq.store(seq);
        logInfo("vkQueuePresentKHR VkResult=%d; swapchain recreate pending", (int)res);
        return kOk;
    }
    p.swapchainDirty.store(true);
    p.framesDropped.fetch_add(1);
    return p.failVk(res, "vkQueuePresentKHR");
}

// BUILD 9.85: present one ZeroFG-generated midpoint frame between the
// held previous real frame and the current real frame. Presenter thread
// only. Returns kOk when the generated frame was queued for present and
// fenceFd was consumed (imported); returns kErrSuspended when generation
// is unavailable BEFORE acquiring/importing, leaving fenceFd untouched
// so the caller falls back to the plain 1:1 real present. Any later
// failure latches generation off, drains the acquired swapchain image,
// and returns the error with fenceFd consumed (caller drops current).
// BUILD 9.87: runtime generation failure advances engine tier
// (Auto -> Compat) via the presenter loop instead of latching
// generation off outright; only the last tier latches off.
void requestGenerationFallback(Presenter& p) {
    if (p.genTier <= 0) p.genFallbackRequested.store(true);
    else p.generationFailed.store(true);
}

int32_t presentGenerated(Presenter& p, int32_t prevIdx, int32_t currIdx,
                         int& fenceFd, int64_t seq, int32_t timeoutMs,
                         float phase = 0.5f, int32_t phaseIndex = 1) {
    // BUILD 9.86: one generated phase of the pair (x3: 1/3,2/3;
    // x4: 1/4,1/2,3/4). Same pair+sequence each phase so the engine
    // reuses per-pair work. Acquire semaphore per phase so binary
    // semaphores are never re-signalled while a wait is pending.
    VkSemaphore phaseAcquireSem = phaseIndex <= 1 ? p.slots[currIdx].acquireSem
        : phaseIndex == 2 ? p.slots[currIdx].acquireSem3
                          : p.slots[currIdx].acquireSem4;
    uint32_t rw = p.renderW.load(), rh = p.renderH.load();
    uint32_t w = rw, h = rh;
    generationDims(p, rw, rh, w, h);  // BUILD 9.88 pixel cap
    if (!p.generationEnabled.load() || p.generationFailed.load() ||
        p.thermalStatus.load() >= 3 ||
        prevIdx < 0 || prevIdx >= (int32_t)p.slots.size() ||
        currIdx < 0 || currIdx >= (int32_t)p.slots.size() ||
        !ensureGeneration(p, w, h))
        return kErrSuspended;
    Slot& prev = p.slots[prevIdx];
    Slot& curr = p.slots[currIdx];
    if (!prev.view || !curr.view) return kErrSuspended;
    if (!p.surface || !p.window) return kErrSuspended;
    if (p.swapchainDirty.load() || !p.swapchain) {
        if (createSwapchain(p) != kOk) return kErrSuspended;
    }
    uint32_t ctx = p.genContext;
    // Frame-context reuse gate: previous submission on this context done.
    VkResult res = p.vk.waitForFences(p.device, 1, &p.genFence[ctx], VK_TRUE,
                                      100ull * 1000 * 1000);
    if (res != VK_SUCCESS) {
        requestGenerationFallback(p);
        p.failVk(res, "ZeroFG context fence wait; generation off, 1:1 continues");
        return kErrSuspended;
    }
    uint32_t imageIndex = UINT32_MAX;
    uint64_t timeoutNs = timeoutMs < 0 ? UINT64_MAX
                                       : (uint64_t)timeoutMs * 1000 * 1000;
    for (int attempt = 0; attempt < 2; ++attempt) {
        res = p.vk.acquireNextImage(p.device, p.swapchain, timeoutNs,
                                    phaseAcquireSem, VK_NULL_HANDLE, &imageIndex);
        if (res == VK_SUCCESS || res == VK_SUBOPTIMAL_KHR) {
            if (res == VK_SUBOPTIMAL_KHR) p.swapchainDirty.store(true);
            break;
        }
        if (res == VK_ERROR_OUT_OF_DATE_KHR && attempt == 0) {
            p.swapchainDirty.store(true);
            if (createSwapchain(p) != kOk) return kErrSuspended;
            continue;
        }
        // Timeout/other: no image acquired, fenceFd untouched, fallback.
        if (res == VK_TIMEOUT || res == VK_NOT_READY) p.acquireTimeouts.fetch_add(1);
        return kErrSuspended;
    }
    if (imageIndex >= p.swapchainImages.size()) return kErrSuspended;
    bool waitImport = false;
    if (fenceFd >= 0) {
        VkImportSemaphoreFdInfoKHR importInfo{};
        importInfo.sType = VK_STRUCTURE_TYPE_IMPORT_SEMAPHORE_FD_INFO_KHR;
        importInfo.semaphore = curr.importSem;
        importInfo.flags = VK_SEMAPHORE_IMPORT_TEMPORARY_BIT;
        importInfo.handleType = VK_EXTERNAL_SEMAPHORE_HANDLE_TYPE_SYNC_FD_BIT;
        importInfo.fd = fenceFd;
        res = p.vk.importSemaphoreFd(p.device, &importInfo);
        if (res != VK_SUCCESS) {
            requestGenerationFallback(p);
            int32_t st = p.failVk(res, "ZeroFG import EGL fence; generation off");
            close(fenceFd);
            fenceFd = -1;
            return drainAcquired(p, curr, false, st, phaseAcquireSem);
        }
        fenceFd = -1;
        waitImport = true;
    }
    auto failGen = [&](int32_t st) -> int32_t {
        requestGenerationFallback(p);
        return drainAcquired(p, curr, waitImport, st, phaseAcquireSem);
    };
    VkCommandBuffer cmd = p.genCmd[ctx];
    res = p.vk.resetCommandBuffer(cmd, 0);
    if (res != VK_SUCCESS) return failGen(p.failVk(res, "ZeroFG reset cmd"));
    VkCommandBufferBeginInfo begin{};
    begin.sType = VK_STRUCTURE_TYPE_COMMAND_BUFFER_BEGIN_INFO;
    begin.flags = VK_COMMAND_BUFFER_USAGE_ONE_TIME_SUBMIT_BIT;
    res = p.vk.beginCommandBuffer(cmd, &begin);
    if (res != VK_SUCCESS) return failGen(p.failVk(res, "ZeroFG begin cmd"));
    // BUILD 9.88: downscale prev/curr into per-context inputs.
    {
        Slot* srcs[2] = {&prev, &curr};
        for (int k = 0; k < 2; ++k) {
            imageBarrier(p, cmd, srcs[k]->image, VK_IMAGE_LAYOUT_GENERAL,
                         VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL,
                         VK_ACCESS_MEMORY_WRITE_BIT, VK_ACCESS_TRANSFER_READ_BIT,
                         VK_PIPELINE_STAGE_ALL_COMMANDS_BIT,
                         VK_PIPELINE_STAGE_TRANSFER_BIT);
            imageBarrier(p, cmd, p.genInput[ctx][k],
                         VK_IMAGE_LAYOUT_UNDEFINED,
                         VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, 0,
                         VK_ACCESS_TRANSFER_WRITE_BIT,
                         VK_PIPELINE_STAGE_TOP_OF_PIPE_BIT,
                         VK_PIPELINE_STAGE_TRANSFER_BIT);
            VkImageBlit db{};
            db.srcSubresource = {VK_IMAGE_ASPECT_COLOR_BIT, 0, 0, 1};
            db.srcOffsets[0] = {0, 0, 0};
            db.srcOffsets[1] = {(int32_t)rw, (int32_t)rh, 1};
            db.dstSubresource = {VK_IMAGE_ASPECT_COLOR_BIT, 0, 0, 1};
            db.dstOffsets[0] = {0, 0, 0};
            db.dstOffsets[1] = {(int32_t)w, (int32_t)h, 1};
            p.vk.cmdBlitImage(cmd, srcs[k]->image,
                              VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL,
                              p.genInput[ctx][k],
                              VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, 1, &db,
                              VK_FILTER_LINEAR);
            imageBarrier(p, cmd, p.genInput[ctx][k],
                         VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL,
                         VK_IMAGE_LAYOUT_GENERAL,
                         VK_ACCESS_TRANSFER_WRITE_BIT,
                         VK_ACCESS_MEMORY_READ_BIT,
                         VK_PIPELINE_STAGE_TRANSFER_BIT,
                         VK_PIPELINE_STAGE_ALL_COMMANDS_BIT);
            imageBarrier(p, cmd, srcs[k]->image,
                         VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL,
                         VK_IMAGE_LAYOUT_GENERAL,
                         VK_ACCESS_TRANSFER_READ_BIT,
                         VK_ACCESS_MEMORY_READ_BIT | VK_ACCESS_MEMORY_WRITE_BIT,
                         VK_PIPELINE_STAGE_TRANSFER_BIT,
                         VK_PIPELINE_STAGE_ALL_COMMANDS_BIT);
        }
    }
    auto wrap = [&](int k, int64_t sequence) {
        ::zerofg::Image img;
        img.image = p.genInput[ctx][k];
        img.view = p.genInputView[ctx][k];
        img.layout = VK_IMAGE_LAYOUT_GENERAL;
        img.format = VK_FORMAT_R8G8B8A8_UNORM;
        img.width = w;
        img.height = h;
        img.usage = VK_IMAGE_USAGE_SAMPLED_BIT | VK_IMAGE_USAGE_TRANSFER_SRC_BIT;
        img.sequence = sequence > 0 ? (uint64_t)sequence : 0;
        return img;
    };
    ::zerofg::Image output;
    output.image = p.genOutput[ctx];
    output.view = p.genOutputView[ctx];
    output.layout = VK_IMAGE_LAYOUT_GENERAL;
    output.format = VK_FORMAT_A2B10G10R10_UNORM_PACK32;
    output.width = w;
    output.height = h;
    output.usage = VK_IMAGE_USAGE_STORAGE_BIT | VK_IMAGE_USAGE_TRANSFER_SRC_BIT |
                   VK_IMAGE_USAGE_SAMPLED_BIT;
    ::zerofg::Status zst = p.interpolator->Interpolate(
        cmd, ctx, wrap(0, seq - 1), wrap(1, seq), phase, output);
    if (zst != ::zerofg::Status::kSuccess) {
        // End the partial command buffer before draining semaphores.
        p.vk.endCommandBuffer(cmd);
        return failGen(p.fail(kErrVulkan, "ZeroFG Interpolate status=%d; generation off",
                              (int)zst));
    }
    VkImage swapImage = p.swapchainImages[imageIndex];
    imageBarrier(p, cmd, p.genOutput[ctx], VK_IMAGE_LAYOUT_GENERAL,
                 VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL,
                 VK_ACCESS_MEMORY_WRITE_BIT, VK_ACCESS_TRANSFER_READ_BIT,
                 VK_PIPELINE_STAGE_ALL_COMMANDS_BIT, VK_PIPELINE_STAGE_TRANSFER_BIT);
    imageBarrier(p, cmd, swapImage, VK_IMAGE_LAYOUT_UNDEFINED,
                 VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, 0,
                 VK_ACCESS_TRANSFER_WRITE_BIT, VK_PIPELINE_STAGE_TOP_OF_PIPE_BIT,
                 VK_PIPELINE_STAGE_TRANSFER_BIT);
    VkImageBlit blit{};
    blit.srcSubresource = {VK_IMAGE_ASPECT_COLOR_BIT, 0, 0, 1};
    bool flipY = p.flipY.load();
    blit.srcOffsets[0] = {0, flipY ? (int32_t)h : 0, 0};
    blit.srcOffsets[1] = {(int32_t)w, flipY ? 0 : (int32_t)h, 1};
    blit.dstSubresource = {VK_IMAGE_ASPECT_COLOR_BIT, 0, 0, 1};
    blit.dstOffsets[0] = {0, 0, 0};
    blit.dstOffsets[1] = {(int32_t)p.swapchainW.load(),
                          (int32_t)p.swapchainH.load(), 1};
    p.vk.cmdBlitImage(cmd, p.genOutput[ctx], VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL,
                      swapImage, VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, 1, &blit,
                      VK_FILTER_LINEAR);
    imageBarrier(p, cmd, p.genOutput[ctx], VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL,
                 VK_IMAGE_LAYOUT_GENERAL, VK_ACCESS_TRANSFER_READ_BIT,
                 VK_ACCESS_MEMORY_READ_BIT | VK_ACCESS_MEMORY_WRITE_BIT,
                 VK_PIPELINE_STAGE_TRANSFER_BIT, VK_PIPELINE_STAGE_ALL_COMMANDS_BIT);
    imageBarrier(p, cmd, swapImage, VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL,
                 VK_IMAGE_LAYOUT_PRESENT_SRC_KHR, VK_ACCESS_TRANSFER_WRITE_BIT, 0,
                 VK_PIPELINE_STAGE_TRANSFER_BIT, VK_PIPELINE_STAGE_BOTTOM_OF_PIPE_BIT);
    res = p.vk.endCommandBuffer(cmd);
    if (res != VK_SUCCESS) return failGen(p.failVk(res, "ZeroFG end cmd"));
    res = p.vk.resetFences(p.device, 1, &p.genFence[ctx]);
    if (res != VK_SUCCESS) return failGen(p.failVk(res, "ZeroFG reset fence"));
    VkSemaphore waitSems[2] = {phaseAcquireSem, curr.importSem};
    VkPipelineStageFlags waitStages[2] = {VK_PIPELINE_STAGE_TRANSFER_BIT,
                                          VK_PIPELINE_STAGE_ALL_COMMANDS_BIT};
    VkSubmitInfo submit{};
    submit.sType = VK_STRUCTURE_TYPE_SUBMIT_INFO;
    submit.waitSemaphoreCount = waitImport ? 2 : 1;
    submit.pWaitSemaphores = waitSems;
    submit.pWaitDstStageMask = waitStages;
    submit.commandBufferCount = 1;
    submit.pCommandBuffers = &cmd;
    submit.signalSemaphoreCount = 1;
    submit.pSignalSemaphores = &p.renderComplete[imageIndex];
    res = p.vk.queueSubmit(p.queue, 1, &submit, p.genFence[ctx]);
    if (res != VK_SUCCESS) {
        requestGenerationFallback(p);
        return drainAcquired(p, curr, waitImport,
                             p.failVk(res, "ZeroFG queueSubmit; generation off"),
                             phaseAcquireSem);
    }
    // Previous frame may be reused only after this generation completes.
    prev.releaseFence = p.genFence[ctx];
    p.genContext = (ctx + 1) % (uint32_t)(p.genMultiplier + 1);
    VkPresentInfoKHR present{};
    present.sType = VK_STRUCTURE_TYPE_PRESENT_INFO_KHR;
    present.waitSemaphoreCount = 1;
    present.pWaitSemaphores = &p.renderComplete[imageIndex];
    present.swapchainCount = 1;
    present.pSwapchains = &p.swapchain;
    present.pImageIndices = &imageIndex;
    res = p.vk.queuePresent(p.queue, &present);
    if (res == VK_SUCCESS || res == VK_SUBOPTIMAL_KHR ||
        res == VK_ERROR_OUT_OF_DATE_KHR) {
        if (res != VK_SUCCESS) p.swapchainDirty.store(true);
        p.framesPresented.fetch_add(1);
        p.generatedPresented.fetch_add(1);
        return kOk;
    }
    requestGenerationFallback(p);
    p.swapchainDirty.store(true);
    return p.failVk(res, "ZeroFG queuePresent; generation off");
}

// GL thread (BUILD 9.84): enqueue a blitted slot for the presenter
// thread and return immediately. Always takes ownership of fenceFd.
// The quiesce/stop check, slot CAS and queue push happen under
// queueMutex, the same lock the presenter drops the queue under, so
// a frame can never be pushed past a quiesce ack into a ring that a
// lifecycle op is about to reallocate. Drops here are backpressure
// or suspension, not failure; the Java watchdog fail-opens only if
// no present succeeds for ~2 s while frames are being enqueued.
int32_t enqueueFrame(Presenter& p, int32_t slotIdx, int fenceFd, int64_t seq,
                     int32_t timeoutMs) {
    auto drop = [&](int32_t status) -> int32_t {
        if (fenceFd >= 0) close(fenceFd);
        if (slotIdx >= 0 && slotIdx < (int32_t)p.slots.size())
            casState(p.slots[slotIdx], SlotState::kAcquired,
                     SlotState::kFree);
        p.framesDropped.fetch_add(1);
        return status;
    };
    if (slotIdx < 0 || slotIdx >= (int32_t)p.slots.size())
        return drop(p.fail(kErrInvalidArgument, "enqueueFrame slot=%d",
                           slotIdx));
    if (p.failed()) return drop(kErrDeviceLost);
    {
        std::lock_guard<std::mutex> lock(p.queueMutex);
        if (p.stopThread || p.quiesceRequested.load() ||
            !p.hasSurface.load())
            return drop(kErrSuspended);
        if (!casState(p.slots[slotIdx], SlotState::kAcquired,
                      SlotState::kQueued))
            return drop(p.fail(kErrWrongState,
                               "enqueueFrame slot=%d not acquired", slotIdx));
        int64_t nowNs = std::chrono::duration_cast<std::chrono::nanoseconds>(
            std::chrono::steady_clock::now().time_since_epoch()).count();
        p.frameQueue.push_back(QueuedFrame{slotIdx, fenceFd, seq, timeoutMs, nowNs});
    }
    p.queueCv.notify_one();
    return kOk;
}

// Drop every queued frame. Caller holds queueMutex.
void dropQueuedLocked(Presenter& p) {
    for (auto& frame : p.frameQueue) {
        if (frame.fenceFd >= 0) close(frame.fenceFd);
        if (frame.slot >= 0 && frame.slot < (int32_t)p.slots.size())
            casState(p.slots[frame.slot], SlotState::kQueued,
                     SlotState::kFree);
        p.framesDropped.fetch_add(1);
    }
    p.frameQueue.clear();
    // BUILD 9.85: quiesce/stop also releases the held previous frame;
    // lifecycle ops device-wait-idle before ring teardown.
    if (p.prevSlot >= 0 && p.prevSlot < (int32_t)p.slots.size())
        casState(p.slots[p.prevSlot], SlotState::kHeldPrev, SlotState::kFree);
    p.prevSlot = -1;
    p.prevSeq = -1;
}

// Dedicated presenter thread (BUILD 9.84): sole owner of swapchain
// acquire/submit/present. Parks on the queue condition variable;
// quiesce drops queued frames, acks, and parks until resumed; stop
// drops queued frames and exits so destroy can join before teardown.
void presenterLoop(Presenter* p) {
    for (;;) {
        QueuedFrame frame;
        {
            std::unique_lock<std::mutex> lock(p->queueMutex);
            p->queueCv.wait(lock, [&] {
                return p->stopThread || p->quiesceRequested.load() ||
                       !p->frameQueue.empty();
            });
            if (p->stopThread) {
                dropQueuedLocked(*p);
                break;
            }
            if (p->quiesceRequested.load()) {
                dropQueuedLocked(*p);
                p->quiescedGen.store(p->quiesceGen.load());
                p->ackCv.notify_all();
                p->queueCv.wait(lock, [&] {
                    return p->stopThread || !p->quiesceRequested.load();
                });
                if (p->stopThread) {
                    dropQueuedLocked(*p);
                    break;
                }
                continue;
            }
            frame = p->frameQueue.front();
            p->frameQueue.pop_front();
        }
        if (frame.slot < 0 || frame.slot >= (int32_t)p->slots.size() ||
            !casState(p->slots[frame.slot], SlotState::kQueued,
                      SlotState::kPresenting)) {
            if (frame.fenceFd >= 0) close(frame.fenceFd);
            p->framesDropped.fetch_add(1);
            continue;
        }
        try {
            // BUILD 9.87: engine-tier fallback requested by a runtime
            // generation failure or the Java watchdog. Bounded fence
            // waits; if the GPU is truly wedged, latch generation
            // off and let 1:1 / watchdog fail-open take over.
            if (p->genFallbackRequested.exchange(false) &&
                p->genTier <= 0 && !p->generationFailed.load()) {
                VkFence fences[5]; uint32_t fenceCount = 0;
                for (int i = 0; i < 5; ++i)
                    if (p->genFence[i]) fences[fenceCount++] = p->genFence[i];
                bool idle = fenceCount == 0 || p->vk.waitForFences(
                    p->device, fenceCount, fences, VK_TRUE,
                    100ull * 1000 * 1000) == VK_SUCCESS;
                if (p->prevSlot >= 0 &&
                    p->prevSlot < (int32_t)p->slots.size())
                    casState(p->slots[p->prevSlot], SlotState::kHeldPrev,
                             SlotState::kInFlight);
                if (idle) {
                    destroyGeneration(*p);
                    p->genTier = 1;
                    logInfo("ZeroFG engine fallback to ReallyZero Compat");
                } else {
                    p->generationFailed.store(true);
                    p->prevSlot = -1;
                    p->prevSeq = -1;
                    logInfo("ZeroFG fallback fences busy; generation off, 1:1 continues");
                }
            }
            // BUILD 9.85 x2 generation: with a held previous frame and
            // consecutive sequence, present generated midpoint first,
            // pace ~half the real interval, then the real frame; the
            // real frame becomes the next previous. Every failure
            // falls back to the 1:1 real present (fail-open).
            bool gen = p->generationEnabled.load() &&
                       !p->generationFailed.load() &&
                       p->thermalStatus.load() < 3;  // 9.88 thermal
            double frameIntervalMs = 0.0;
            if (frame.enqueueNs > 0 && p->lastEnqueueNs > 0 &&
                frame.seq == p->prevSeq + 1) {
                double ms = (frame.enqueueNs - p->lastEnqueueNs) / 1e6;
                frameIntervalMs = ms;
                // BUILD 9.86: trimmed EMA -- busy-scene stalls must not
                // inflate the pacing interval and clump later pairs.
                if (ms > 5.0 && ms < 100.0) {
                    double clamped = std::min(ms, p->intervalMsEma * 1.5);
                    p->intervalMsEma = p->intervalMsEma * 0.7 + clamped * 0.3;
                }
                // BUILD 9.86: never interpolate across a stall / teleport /
                // scene-cut gap; present this real frame 1:1 and re-seed
                // prev from it (engine scene-cut detection is the second
                // line, not the only one).
                if (frameIntervalMs > 100.0) gen = false;
            }
            if (frame.enqueueNs > 0) p->lastEnqueueNs = frame.enqueueNs;
            auto releasePrev = [&]() {
                if (p->prevSlot >= 0 &&
                    p->prevSlot < (int32_t)p->slots.size())
                    casState(p->slots[p->prevSlot], SlotState::kHeldPrev,
                             SlotState::kInFlight);
                p->prevSlot = -1;
                p->prevSeq = -1;
            };
            // BUILD 9.88: stale backlog -- don't burn GPU
            // interpolating frames already late; present 1:1.
            {
                std::lock_guard<std::mutex> lock(p->queueMutex);
                if (p->frameQueue.size() > 1) gen = false;
            }
            if (gen && p->prevSlot >= 0 && frame.seq == p->prevSeq + 1) {
                // BUILD 9.86: generated phases evenly spaced between
                // prev and curr (x2 midpoint; x3 thirds; x4 quarters),
                // deadline-paced at interval/multiplier, backlog skips
                // waits. A suspended later phase just proceeds to the
                // real frame; hard failure latches generation off.
                auto genStart = std::chrono::steady_clock::now();
                int fenceFd = frame.fenceFd;
                int32_t mult = p->genMultiplier;
                // BUILD 9.88: spacing follows actual interval
                // (was clamped to 16.7ms, clumping phases when
                // real rate was low).
                double spacingMs = std::clamp(
                    p->intervalMsEma / mult, 6.0, 50.0);
                int32_t gst = kOk;
                bool anyGenerated = false;
                for (int32_t ph = 1; ph < mult; ++ph) {
                    if (ph > 1) {
                        bool backlog = false;
                        {
                            std::lock_guard<std::mutex> lock(p->queueMutex);
                            backlog = !p->frameQueue.empty();
                        }
                        double elapsedMs =
                            std::chrono::duration<double, std::milli>(
                                std::chrono::steady_clock::now() - genStart)
                                .count();
                        double sleepMs = spacingMs * ph - elapsedMs;
                        if (!backlog && sleepMs > 0.5)
                            std::this_thread::sleep_for(
                                std::chrono::duration<double, std::milli>(
                                    std::min(sleepMs, spacingMs)));
                    }
                    gst = presentGenerated(*p, p->prevSlot, frame.slot,
                                           fenceFd, frame.seq,
                                           frame.timeoutMs,
                                           (float)ph / (float)mult, ph);
                    if (gst == kOk) { anyGenerated = true; continue; }
                    break;
                }
                if (anyGenerated && gst != kOk && gst != kErrSuspended) {
                    releasePrev();
                } else if (anyGenerated) {
                    bool backlog = false;
                    {
                        std::lock_guard<std::mutex> lock(p->queueMutex);
                        backlog = !p->frameQueue.empty();
                    }
                    double elapsedMs =
                        std::chrono::duration<double, std::milli>(
                            std::chrono::steady_clock::now() - genStart)
                            .count();
                    double sleepMs = spacingMs * mult - elapsedMs;
                    // Real frame is due one spacing after last phase;
                    // spacing*mult from gen start overshoots by the
                    // generation lead, so cap the wait at one spacing.
                    sleepMs = std::min(sleepMs, spacingMs);
                    // BUILD 9.88: pacing sleep only when ahead of
                    // cadence; behind, FIFO acquire is the pacer.
                    if (!backlog && p->intervalMsEma <= 40.0 &&
                        sleepMs > 0.5)
                        std::this_thread::sleep_for(
                            std::chrono::duration<double, std::milli>(
                                std::min(sleepMs, spacingMs)));
                    int32_t rst = presentFrame(*p, frame.slot, -1, frame.seq,
                                               frame.timeoutMs, true, true);
                    releasePrev();
                    if (rst == kOk) {
                        p->prevSlot = frame.slot;
                        p->prevSeq = frame.seq;
                    }
                } else if (gst == kErrSuspended) {
                    int32_t rst = presentFrame(*p, frame.slot, fenceFd,
                                               frame.seq, frame.timeoutMs,
                                               true, false);
                    releasePrev();
                    if (rst == kOk) {
                        p->prevSlot = frame.slot;
                        p->prevSeq = frame.seq;
                    }
                } else {
                    releasePrev();
                }
            } else {
                bool seedPrev = p->generationEnabled.load() &&
                                !p->generationFailed.load() &&
                                p->thermalStatus.load() < 3;
                int32_t rst = presentFrame(*p, frame.slot, frame.fenceFd,
                                           frame.seq, frame.timeoutMs,
                                           seedPrev, false);
                releasePrev();
                if (seedPrev && rst == kOk) {
                    p->prevSlot = frame.slot;
                    p->prevSeq = frame.seq;
                }
            }
        } catch (...) {
            // fd ownership unknowable after a throw (OOM class); do
            // not double-close. Free the slot so the ring cannot wedge.
            p->fail(kErrVulkan, "presentFrame exception");
            casState(p->slots[frame.slot], SlotState::kPresenting,
                     SlotState::kFree);
        }
    }
    p->threadExited.store(true);
    p->ackCv.notify_all();
}

Presenter* fromHandle(jlong handle) {
    return reinterpret_cast<Presenter*>(handle);
}

}  // namespace

// ---------------------------------------------------------------------------
// JNI: com.lumiyaviewer.lumiya.zerofg.ZeroFgPresenter
// ---------------------------------------------------------------------------
#define JNI_FN(ret, name) \
    extern "C" JNIEXPORT ret JNICALL \
        Java_com_lumiyaviewer_lumiya_zerofg_ZeroFgPresenter_##name

JNI_FN(jint, nativeCapabilityMask)(JNIEnv*, jclass) {
    try { return capabilityMaskCached(nullptr); } catch (...) { return 0; }
}

JNI_FN(jstring, nativeCapabilityReport)(JNIEnv* env, jclass) {
    std::string report;
    try {
        capabilityMaskCached(&report);
    } catch (...) {
        report = "FAIL capability check raised a native exception\n";
    }
    return env->NewStringUTF(report.c_str());
}

JNI_FN(jstring, nativeLastCreateError)(JNIEnv* env, jclass) {
    std::string e;
    {
        std::lock_guard<std::mutex> lock(g_createErrorMutex);
        e = g_lastCreateError;
    }
    return env->NewStringUTF(e.c_str());
}

JNI_FN(jlong, nativeCreate)(JNIEnv* env, jclass, jobject surface,
                           jint renderW, jint renderH, jint ringSize,
                           jint generationMultiplier) {
    try {
        ANativeWindow* window = ANativeWindow_fromSurface(env, surface);
        if (!window) {
            setLastCreateError("ANativeWindow_fromSurface returned null");
            return 0;
        }
        Presenter* p = createPresenter(window, (uint32_t)renderW,
                                       (uint32_t)renderH, (uint32_t)ringSize,
                                       (int32_t)generationMultiplier);
        return reinterpret_cast<jlong>(p);
    } catch (...) {
        setLastCreateError("nativeCreate raised a native exception");
        return 0;
    }
}

JNI_FN(void, nativeDestroy)(JNIEnv*, jclass, jlong handle) {
    try { destroyPresenter(fromHandle(handle)); } catch (...) {}
}

JNI_FN(jint, nativeSetSurface)(JNIEnv* env, jclass, jlong handle, jobject surface) {
    Presenter* p = fromHandle(handle);
    if (!p) return kErrInvalidArgument;
    try {
        std::lock_guard<std::mutex> lock(p->mutex);
        if (p->destroying.load()) return kErrWrongState;
        if (p->failed()) return kErrDeviceLost;
        // Presenter thread owns the swapchain; quiesce it (drop
        // queued, wait out in-flight) before surface teardown.
        QuiesceGuard quiesce(*p);
        if (!surface) {
            if (p->device && p->vk.deviceWaitIdle) p->vk.deviceWaitIdle(p->device);
            destroySurfaceAndWindow(*p);
            p->state.store(kStateSuspended);
            logInfo("surface detached (suspended)");
            return kOk;
        }
        ANativeWindow* window = ANativeWindow_fromSurface(env, surface);
        if (!window) return p->fail(kErrInvalidArgument,
                                     "ANativeWindow_fromSurface returned null");
        if (p->device && p->vk.deviceWaitIdle) p->vk.deviceWaitIdle(p->device);
        return attachWindow(*p, window);
    } catch (...) {
        return p->fail(kErrVulkan, "nativeSetSurface exception");
    }
}

JNI_FN(jint, nativeResizeSurface)(JNIEnv*, jclass, jlong handle, jint w, jint h) {
    Presenter* p = fromHandle(handle);
    if (!p || w <= 0 || h <= 0) return kErrInvalidArgument;
    if (p->destroying.load()) return kErrWrongState;
    p->desiredSurfaceW.store((uint32_t)w);
    p->desiredSurfaceH.store((uint32_t)h);
    // Recreated lazily by the presenter thread before next present
    // (also covers rotation where caps.currentExtent changes).
    p->swapchainDirty.store(true);
    return kOk;
}

JNI_FN(jint, nativeResizeRender)(JNIEnv*, jclass, jlong handle, jint w, jint h) {
    Presenter* p = fromHandle(handle);
    if (!p || w <= 0 || h <= 0) return kErrInvalidArgument;
    try {
        std::lock_guard<std::mutex> lock(p->mutex);
        if (p->destroying.load()) return kErrWrongState;
        if (p->failed()) return kErrDeviceLost;
        if ((uint32_t)w == p->renderW.load() &&
            (uint32_t)h == p->renderH.load()) return kOk;
        uint32_t ringSize = std::max<uint32_t>(p->ringSize.load(), 3);
        // Ring realloc: quiesce the presenter (queued dropped,
        // in-flight waited out) so no present touches freed slots.
        // Caller is the GL thread, so no GL slot use races either.
        QuiesceGuard quiesce(*p);
        if (p->device && p->vk.deviceWaitIdle) p->vk.deviceWaitIdle(p->device);
        destroyGeneration(*p);
        // BUILD 9.87: tier/failed persist across resize; a rotation
        // or adaptive scale change must not re-arm a failed tier.
        destroyRing(*p);
        return createRing(*p, (uint32_t)w, (uint32_t)h, ringSize);
    } catch (...) {
        return p->fail(kErrAhb, "nativeResizeRender exception");
    }
}

JNI_FN(jint, nativeSetFlipY)(JNIEnv*, jclass, jlong handle, jboolean flipY) {
    Presenter* p = fromHandle(handle);
    if (!p) return kErrInvalidArgument;
    p->flipY.store(flipY == JNI_TRUE);
    logInfo("flipY=%d", p->flipY.load() ? 1 : 0);
    return kOk;
}

JNI_FN(jint, nativeInvalidateEglCache)(JNIEnv*, jclass, jlong handle,
                                      jboolean destroyThem) {
    Presenter* p = fromHandle(handle);
    if (!p) return kErrInvalidArgument;
    std::lock_guard<std::mutex> lock(p->mutex);
    if (p->destroying.load()) return kErrWrongState;
    for (auto& slot : p->slots) destroySlotEglImage(slot, destroyThem == JNI_TRUE);
    return kOk;
}

JNI_FN(jint, nativeAcquireSlot)(JNIEnv*, jclass, jlong handle, jint timeoutMs) {
    Presenter* p = fromHandle(handle);
    if (!p) return kErrInvalidArgument;
    try {
        return acquireSlot(*p, timeoutMs);
    } catch (...) {
        return p->fail(kErrVulkan, "nativeAcquireSlot exception");
    }
}

JNI_FN(jint, nativeBindSlotTexture)(JNIEnv*, jclass, jlong handle, jint slot,
                                   jint texId) {
    Presenter* p = fromHandle(handle);
    if (!p) return kErrInvalidArgument;
    try {
        return bindSlotTexture(*p, slot, (uint32_t)texId);
    } catch (...) {
        return p->fail(kErrEgl, "nativeBindSlotTexture exception");
    }
}

JNI_FN(jint, nativeCreateFenceFd)(JNIEnv*, jclass, jlong handle) {
    Presenter* p = fromHandle(handle);
    if (!p) return -1;
    try {
        return createFenceFd(*p);
    } catch (...) {
        p->fail(kErrEgl, "nativeCreateFenceFd exception");
        return -1;
    }
}

JNI_FN(jint, nativeSubmitFrame)(JNIEnv*, jclass, jlong handle, jint slot,
                               jint fenceFd, jlong seq, jint timeoutMs) {
    Presenter* p = fromHandle(handle);
    if (!p) {
        if (fenceFd >= 0) close(fenceFd);
        return kErrInvalidArgument;
    }
    try {
        // BUILD 9.84: enqueue only; the presenter thread submits.
        // Returns immediately so the GL thread keeps its vsync pace.
        return enqueueFrame(*p, slot, fenceFd, seq, timeoutMs);
    } catch (...) {
        // fd ownership was ours; enqueue may or may not have consumed
        // it before throwing. Only close if slot never left kAcquired is
        // unknowable here, so leak-avoidance loses to double-close
        // avoidance: do not close. (std exceptions here are OOM-class.)
        return p->fail(kErrVulkan, "nativeSubmitFrame exception");
    }
}

JNI_FN(jint, nativeAbortSlot)(JNIEnv*, jclass, jlong handle, jint slot) {
    Presenter* p = fromHandle(handle);
    if (!p) return kErrInvalidArgument;
    if (slot < 0 || slot >= (int32_t)p->slots.size())
        return p->fail(kErrInvalidArgument, "abortSlot slot=%d", slot);
    casState(p->slots[slot], SlotState::kAcquired, SlotState::kFree);
    return kOk;
}

JNI_FN(jlong, nativeSlotAhbPtr)(JNIEnv*, jclass, jlong handle, jint slot) {
    Presenter* p = fromHandle(handle);
    if (!p) return 0;
    std::lock_guard<std::mutex> lock(p->mutex);
    if (slot < 0 || slot >= (int32_t)p->slots.size()) return 0;
    return reinterpret_cast<jlong>(p->slots[slot].ahb);
}

JNI_FN(jlongArray, nativeStats)(JNIEnv* env, jclass, jlong handle) {
    Presenter* p = fromHandle(handle);
    jlong values[kStatCount] = {};
    if (p) {
        // All atomics (BUILD 9.84): poll never blocks behind the
        // presenter thread's FIFO acquire.
        values[kStatState] = p->state.load();
        values[kStatFramesPresented] = p->framesPresented.load();
        values[kStatFramesDropped] = p->framesDropped.load();
        values[kStatAcquireTimeouts] = p->acquireTimeouts.load();
        values[kStatSwapchainRecreates] = p->swapchainRecreates.load();
        values[kStatFailures] = p->failures.load();
        values[kStatLastVkResult] = p->lastVkResult.load();
        values[kStatRingGeneration] = p->ringGeneration.load();
        values[kStatLastSeq] = p->lastSeq.load();
        values[kStatSwapchainWidth] = p->swapchainW.load();
        values[kStatSwapchainHeight] = p->swapchainH.load();
        values[kStatRenderWidth] = p->renderW.load();
        values[kStatRenderHeight] = p->renderH.load();
        values[kStatRingSize] = p->ringSize.load();
        values[kStatGeneratedPresented] = p->generatedPresented.load();
        values[kStatRealPresented] = p->realPresented.load();
        values[kStatGenInitInProgress] = p->genInitInProgress.load() ? 1 : 0;
    }
    jlongArray out = env->NewLongArray(kStatCount);
    if (out) env->SetLongArrayRegion(out, 0, kStatCount, values);
    return out;
}

JNI_FN(jstring, nativeLastError)(JNIEnv* env, jclass, jlong handle) {
    Presenter* p = fromHandle(handle);
    std::string e = "invalid presenter handle";
    if (p) {
        std::lock_guard<std::mutex> lock(p->errorMutex);
        e = p->lastError;
    }
    return env->NewStringUTF(e.c_str());
}

JNI_FN(void, nativeFallbackGeneration)(JNIEnv*, jclass, jlong handle) {
    // BUILD 9.87: Java watchdog first expiry: advance engine tier
    // on the presenter thread; presentation continues meanwhile.
    Presenter* p = fromHandle(handle);
    if (p) p->genFallbackRequested.store(true);
}

JNI_FN(void, nativeDisableGeneration)(JNIEnv*, jclass, jlong handle) {
    // BUILD 9.87: Java watchdog degrade path. Latch generation off;
    // presenter thread continues 1:1 (prev slot released on its next
    // frame via the seedPrev/gen checks).
    Presenter* p = fromHandle(handle);
    if (p) {
        p->generationFailed.store(true);
        logInfo("generation disabled by watchdog; 1:1 presenter continues");
    }
}

JNI_FN(void, nativeSetThermalStatus)(JNIEnv*, jclass, jlong handle,
                                     jint status) {
    Presenter* p = fromHandle(handle);
    if (p) p->thermalStatus.store(status);
}

JNI_FN(void, nativeCloseFd)(JNIEnv*, jclass, jint fd) {
    if (fd >= 0) close(fd);
}
