/* The Java side of the C surface in exports.blood: turns byte arrays into pointers and back, nothing else. */
#include <jni.h>
#include <stdint.h>
#include <stdlib.h>
#include <string.h>

extern uint64_t spider_new(uint32_t low);
extern int32_t spider_free(uint64_t core);
extern int64_t spider_add(uint64_t core, uint32_t kind, const uint8_t *list, size_t size);
extern int32_t spider_judge(uint64_t core, uint32_t kind, uint32_t flags, const uint8_t *address, size_t address_size,
                            const uint8_t *page, size_t page_size);
extern int32_t spider_dangerous(uint64_t core, const uint8_t *address, size_t size);
extern int64_t spider_text(uint64_t core, uint32_t kind, const uint8_t *input, size_t size, uint8_t *out, size_t room);
extern uint64_t spider_ui_new(void);
extern int32_t spider_ui_free(uint64_t ui);
extern int32_t spider_ui_tell(uint64_t ui, uint32_t what, int32_t a, int32_t b, const uint8_t *message, size_t size, int64_t now);
extern int32_t spider_ui_touch(uint64_t ui, uint32_t kind, uint32_t id, int64_t now);
extern int64_t spider_ui_scene(uint64_t ui, uint32_t screen, int64_t now, uint8_t *out, size_t room);
extern int64_t spider_ui_order(uint64_t ui, uint8_t *out, size_t room);

#define NAME(f) Java_com_spider_browser_engine_SpiderCore_##f
#define SHORT 4096

/* Copies an array into [near] when it fits, otherwise into new memory. NULL when there is no memory. */
static uint8_t *copy(JNIEnv *env, jbyteArray from, uint8_t *near, size_t *size) {
    jsize n = (*env)->GetArrayLength(env, from);
    uint8_t *to = n <= SHORT ? near : malloc((size_t) n);
    if (!to) return NULL;
    (*env)->GetByteArrayRegion(env, from, 0, n, (jbyte *) to);
    *size = (size_t) n;
    return to;
}

JNIEXPORT jlong JNICALL NAME(create)(JNIEnv *env, jclass type, jboolean low) {
    return (jlong) spider_new(low ? 1 : 0);
}

JNIEXPORT void JNICALL NAME(free)(JNIEnv *env, jclass type, jlong core) { spider_free((uint64_t) core); }

JNIEXPORT jlong JNICALL NAME(add)(JNIEnv *env, jclass type, jlong core, jint kind, jbyteArray list) {
    uint8_t near[SHORT];
    size_t size;
    uint8_t *data = copy(env, list, near, &size);
    if (!data) return -1;
    jlong count = spider_add((uint64_t) core, (uint32_t) kind, data, size);
    if (data != near) free(data);
    return count;
}

JNIEXPORT jint JNICALL NAME(judge)(JNIEnv *env, jclass type, jlong core, jint kind, jint flags, jbyteArray address, jbyteArray page) {
    uint8_t near[SHORT], nearPage[SHORT];
    size_t size, pageSize;
    uint8_t *a = copy(env, address, near, &size);
    uint8_t *p = copy(env, page, nearPage, &pageSize);
    jint found = a && p ? spider_judge((uint64_t) core, (uint32_t) kind, (uint32_t) flags, a, size, p, pageSize) : -1;
    if (a != near) free(a);
    if (p != nearPage) free(p);
    return found;
}

JNIEXPORT jint JNICALL NAME(dangerous)(JNIEnv *env, jclass type, jlong core, jbyteArray address) {
    uint8_t near[SHORT];
    size_t size;
    uint8_t *a = copy(env, address, near, &size);
    if (!a) return -1;
    jint bad = spider_dangerous((uint64_t) core, a, size);
    if (a != near) free(a);
    return bad;
}

JNIEXPORT jbyteArray JNICALL NAME(text)(JNIEnv *env, jclass type, jlong core, jint kind, jbyteArray input) {
    uint8_t near[SHORT];
    size_t size;
    uint8_t *in = copy(env, input, near, &size);
    if (!in) return NULL;
    size_t room = 16384;
    uint8_t *out = malloc(room);
    int64_t n = out ? spider_text((uint64_t) core, (uint32_t) kind, in, size, out, room) : -1;
    if (n > (int64_t) room) {
        free(out);
        room = (size_t) n;
        out = malloc(room);
        n = out ? spider_text((uint64_t) core, (uint32_t) kind, in, size, out, room) : -1;
    }
    jbyteArray result = NULL;
    if (n >= 0 && n <= (int64_t) room) {
        result = (*env)->NewByteArray(env, (jsize) n);
        if (result) (*env)->SetByteArrayRegion(env, result, 0, (jsize) n, (const jbyte *) out);
    }
    free(out);
    if (in != near) free(in);
    return result;
}

/* The interface: com.spider.browser.engine.SpiderUi */
#define UI(f) Java_com_spider_browser_engine_SpiderUi_##f

JNIEXPORT jlong JNICALL UI(create)(JNIEnv *env, jclass type) { return (jlong) spider_ui_new(); }

JNIEXPORT void JNICALL UI(free)(JNIEnv *env, jclass type, jlong ui) { spider_ui_free((uint64_t) ui); }

JNIEXPORT jint JNICALL UI(tell)(JNIEnv *env, jclass type, jlong ui, jint what, jint a, jint b, jbyteArray message, jlong now) {
    uint8_t near[SHORT];
    size_t size;
    uint8_t *data = copy(env, message, near, &size);
    if (!data) return -1;
    jint done = spider_ui_tell((uint64_t) ui, (uint32_t) what, a, b, data, size, now);
    if (data != near) free(data);
    return done;
}

JNIEXPORT jint JNICALL UI(touch)(JNIEnv *env, jclass type, jlong ui, jint kind, jint id, jlong now) {
    return spider_ui_touch((uint64_t) ui, (uint32_t) kind, (uint32_t) id, now);
}

/* A picture for screen 0 and up, the next order for -1. */
JNIEXPORT jbyteArray JNICALL UI(read)(JNIEnv *env, jclass type, jlong ui, jint screen, jlong now) {
    size_t room = 32768;
    uint8_t *out = malloc(room);
    int64_t n = -1;
    for (int turn = 0; out && turn < 2; turn++) {
        n = screen < 0 ? spider_ui_order((uint64_t) ui, out, room) : spider_ui_scene((uint64_t) ui, (uint32_t) screen, now, out, room);
        if (n <= (int64_t) room) break;
        free(out);
        room = (size_t) n;
        out = malloc(room);
    }
    jbyteArray result = NULL;
    if (out && n >= 0 && n <= (int64_t) room) {
        result = (*env)->NewByteArray(env, (jsize) n);
        if (result) (*env)->SetByteArrayRegion(env, result, 0, (jsize) n, (const jbyte *) out);
    }
    free(out);
    return result;
}
