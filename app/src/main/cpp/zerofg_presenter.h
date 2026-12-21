// ZeroFG Phase 1 presenter — shared contract between native and Java.
//
// Phase 1 only: GLES renders into a ring of AHardwareBuffers; Vulkan
// imports each AHB, blits it 1:1 (scaled to the swapchain extent) to a
// plain SurfaceView's swapchain, and presents FIFO. No frame generation.
//
// Fail-open by contract: no function aborts or throws across JNI. Every
// failure returns a negative status, records lastError, and leaves the
// presenter in a state Java can poll (stats / hasFailed) so it can tear
// down and fall back to the GLSurfaceView path for the session.
//
// Threading (BUILD 9.84): a dedicated native presenter thread owns
// swapchain acquire/submit/present. submitFrame() on the GL thread
// only enqueues {slot, fenceFd, seq} and returns; slot state is
// atomic and no lock is held across a blocking Vulkan call, so the
// presenter thread's FIFO acquire can never stall GL slot acquire.
// Lifecycle ops (setSurface/resizeRender/destroy) quiesce the
// presenter thread first: queued frames drop, the in-flight present
// is waited out (bounded by the 100 ms acquire timeout), destroy
// joins the thread before teardown. Drops are backpressure, not
// failure; Java fail-opens on a ~2 s no-present watchdog or a hard
// native state (device lost / not capable).
//
// Ownership rules (the parts that bite if ignored):
//  - The presenter owns the AHB ring. Java never sees a releasable AHB
//    handle: acquireSlot() returns a slot index, bindSlotTexture() binds
//    that slot's EGLImage to a Java-owned GL texture on the GL thread.
//    nativeSlotAhbPtr() exists for diagnostics only; do not release it.
//  - createFenceFd() returns a dup'd EGL native-fence fd owned by the
//    caller. submitFrame() ALWAYS takes ownership of the fd passed in
//    (Vulkan consumes it on import; native closes it on every failure
//    path). Never close it in Java after submit, never reuse it.
//  - A slot handed out by acquireSlot() must be returned exactly once,
//    via submitFrame() or abortSlot(), before it can be re-acquired.
//    Re-acquire is gated on the slot's Vulkan fence, which is what makes
//    GLES overwriting the AHB safe (no VK->EGL fence fd needed phase 1).
#pragma once

#include <cstdint>

namespace zerofgpresenter {  // renamed BUILD 9.85: engine owns ::zerofg

// Status codes returned by every fallible entry point (Java mirrors).
enum Status : int32_t {
    kOk = 0,
    kErrInvalidArgument = -1,   // bad handle/slot/size, null surface
    kErrNotCapable = -2,        // capability gate failed (see mask)
    kErrVulkan = -3,            // a VkResult failure; see lastVkResult
    kErrNoSlot = -4,            // ring exhausted within timeout
    kErrSuspended = -5,         // no surface (paused); frame dropped
    kErrAcquireTimeout = -6,    // swapchain acquire timed out; dropped
    kErrEgl = -7,               // EGLImage / native-fence failure
    kErrAhb = -8,               // AHardwareBuffer alloc/import failure
    kErrWrongState = -9,        // e.g. submit of a slot not acquired
    kErrDeviceLost = -10,       // VK_ERROR_DEVICE_LOST: fail open, destroy
};

// Presenter states (stats[0]).
enum State : int32_t {
    kStateCreated = 0,    // device + ring ready, swapchain live
    kStateSuspended = 1,  // surface detached (pause); ring/device kept
    kStateFailed = 2,     // unrecoverable; Java must destroy + fall back
};

// Capability bits (nativeCapabilityMask). kCapRequired is the gate for
// create(): the full ZeroFG requirement set from the assessment, even
// though the 1:1 presenter alone needs only a subset — there is no point
// presenting through Vulkan on a device phase 2 can never run on.
enum Capability : int32_t {
    kCapVulkan13 = 1 << 0,
    kCapSync2 = 1 << 1,
    kCapStorageExtFormats = 1 << 2,
    kCapA2b10Storage = 1 << 3,
    kCapAhbExtension = 1 << 4,        // VK_ANDROID_external_memory_android_hardware_buffer
    kCapExternalSemaphoreFd = 1 << 5, // VK_KHR_external_semaphore_fd
    kCapSwapchain = 1 << 6,           // VK_KHR_swapchain
    kCapAndroidSurface = 1 << 7,      // VK_KHR_android_surface (+ VK_KHR_surface)
    kCapRgba8BlitSrc = 1 << 8,        // R8G8B8A8 optimal blit-src + sampled
    kCapGraphicsQueue = 1 << 9,       // graphics (+compute) queue family
    kCapAhbAlloc = 1 << 10,           // RGBA8 AHB sampled|color-output alloc
    kCapRequired = (1 << 11) - 1,
};

// Indices into the long[] returned by nativeStats (Java mirrors).
enum StatIndex : int32_t {
    kStatState = 0,
    kStatFramesPresented = 1,
    kStatFramesDropped = 2,
    kStatAcquireTimeouts = 3,
    kStatSwapchainRecreates = 4,
    kStatFailures = 5,
    kStatLastVkResult = 6,
    kStatRingGeneration = 7,  // bumps when the AHB ring is reallocated;
                              // Java must rebind textures when it changes
    kStatSwapchainWidth = 8,
    kStatSwapchainHeight = 9,
    kStatRenderWidth = 10,
    kStatRenderHeight = 11,
    kStatRingSize = 12,
    kStatLastSeq = 13,        // seq of last presented frame (-1 if none)
    kStatGeneratedPresented = 14,  // BUILD 9.85 ZeroFG generated frames presented
    kStatRealPresented = 15,       // BUILD 9.85 real frames presented
    kStatGenInitInProgress = 16,   // BUILD 9.87 engine init compile running
    kStatCount = 17,
};

}  // namespace zerofgpresenter
