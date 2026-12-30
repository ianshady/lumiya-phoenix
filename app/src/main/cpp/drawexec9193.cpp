// BUILD 9.193: native draw-command executor for
// Lumiya Phoenix compiled outfit packets (see
// Perf9193.java). Executes a validated primitive
// command buffer on the GL thread in one JNI
// call: ES 3.1 glDrawElementsIndirect per
// command, one glMultiDrawElementsIndirectEXT
// where that extension exists (it does NOT on
// Nessa's S24 Ultra -- a missing extension cannot
// be added in software; this is the workaround),
// otherwise a native glDrawElements loop.
//
// Fail-open contract: the whole buffer is
// validated before any GL draw is issued; a -1
// return means nothing was drawn and the Java
// caller redraws the batch exactly. No GL error
// queries (they would sync the pipeline); entry
// points resolve via eglGetProcAddress with a
// dlsym fallback and are re-resolved on context
// change (reset9193).

#include <jni.h>
#include <GLES3/gl3.h>
#include <EGL/egl.h>
#include <dlfcn.h>
#include <cstdint>
#include <cstring>

namespace {

constexpr GLenum kDrawIndirectBuffer = 0x8F3F;
constexpr GLenum kStreamDraw = 0x88E0;

using DrawElementsIndirectFn = void (*)(GLenum, GLenum,
                                        const void *);
using MultiDrawElementsIndirectFn =
    void (*)(GLenum, GLenum, const void *,
             GLsizei, GLsizei);

DrawElementsIndirectFn g_indirect = nullptr;
MultiDrawElementsIndirectFn g_multi = nullptr;
bool g_resolved = false;

void *resolve(const char *name) {
    void *p = reinterpret_cast<void *>(
        eglGetProcAddress(name));
    if (p == nullptr) {
        p = dlsym(RTLD_DEFAULT, name);
    }
    return p;
}

void resolveAll() {
    if (g_resolved) {
        return;
    }
    g_resolved = true;
    g_indirect = reinterpret_cast<
        DrawElementsIndirectFn>(
        resolve("glDrawElementsIndirect"));
    g_multi = reinterpret_cast<
        MultiDrawElementsIndirectFn>(
        resolve("glMultiDrawElementsIndirectEXT"));
}

struct Cmd {
    uint32_t count;
    uint32_t instanceCount;
    uint32_t firstIndex;
    int32_t baseVertex;
    uint32_t baseInstance;
};

bool validate(const Cmd *cmds, int n) {
    if (cmds == nullptr || n <= 0 || n > 65536) {
        return false;
    }
    for (int i = 0; i < n; i++) {
        const Cmd &c = cmds[i];
        if (c.count == 0 || c.count > (1u << 28) ||
            c.instanceCount != 1 ||
            c.firstIndex > (1u << 28) ||
            c.baseVertex != 0 ||
            c.baseInstance != 0) {
            return false;
        }
    }
    return true;
}

}  // namespace

extern "C" {

JNIEXPORT jint JNICALL
Java_com_lumiyaviewer_lumiya_render_DrawExec9193_probe9193(
    JNIEnv *, jclass) {
    resolveAll();
    jint bits = 0;
    if (g_indirect != nullptr) {
        bits |= 1;
    }
    if (g_multi != nullptr) {
        bits |= 2;
    }
    return bits;
}

JNIEXPORT void JNICALL
Java_com_lumiyaviewer_lumiya_render_DrawExec9193_reset9193(
    JNIEnv *, jclass) {
    g_resolved = false;
    g_indirect = nullptr;
    g_multi = nullptr;
}

JNIEXPORT jint JNICALL
Java_com_lumiyaviewer_lumiya_render_DrawExec9193_nativeExecute9193(
    JNIEnv *env, jclass, jobject buffer, jint n,
    jint indirectBuffer, jint mode) {
    if (buffer == nullptr || n <= 0) {
        return -1;
    }
    jlong capacity = env->GetDirectBufferCapacity(buffer);
    if (capacity < static_cast<jlong>(n) *
                       static_cast<jlong>(sizeof(Cmd))) {
        return -1;
    }
    const Cmd *cmds = static_cast<const Cmd *>(
        env->GetDirectBufferAddress(buffer));
    if (!validate(cmds, n)) {
        return -1;
    }
    resolveAll();
    if (mode == 3) {
        // One multi-draw call (extension present).
        if (g_multi == nullptr || indirectBuffer <= 0) {
            return -1;
        }
        glBindBuffer(kDrawIndirectBuffer,
                     static_cast<GLuint>(indirectBuffer));
        glBufferData(kDrawIndirectBuffer,
                     static_cast<GLsizeiptr>(
                         n * sizeof(Cmd)),
                     cmds, kStreamDraw);
        g_multi(GL_TRIANGLES, GL_UNSIGNED_INT,
                nullptr, n,
                static_cast<GLsizei>(sizeof(Cmd)));
        glBindBuffer(kDrawIndirectBuffer, 0);
        return n;
    }
    if (mode == 2) {
        // ES 3.1 indirect single draws.
        if (g_indirect == nullptr ||
            indirectBuffer <= 0) {
            return -1;
        }
        glBindBuffer(kDrawIndirectBuffer,
                     static_cast<GLuint>(indirectBuffer));
        glBufferData(kDrawIndirectBuffer,
                     static_cast<GLsizeiptr>(
                         n * sizeof(Cmd)),
                     cmds, kStreamDraw);
        for (int i = 0; i < n; i++) {
            g_indirect(GL_TRIANGLES, GL_UNSIGNED_INT,
                       reinterpret_cast<const void *>(
                           static_cast<uintptr_t>(
                               i * sizeof(Cmd))));
        }
        glBindBuffer(kDrawIndirectBuffer, 0);
        return n;
    }
    if (mode == 1) {
        for (int i = 0; i < n; i++) {
            glDrawElements(
                GL_TRIANGLES,
                static_cast<GLsizei>(cmds[i].count),
                GL_UNSIGNED_INT,
                reinterpret_cast<const void *>(
                    static_cast<uintptr_t>(
                        cmds[i].firstIndex) *
                    sizeof(uint32_t)));
        }
        return n;
    }
    return -1;
}

}  // extern "C"
