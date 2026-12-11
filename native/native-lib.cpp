#include <jni.h>

extern "C" JNIEXPORT jstring JNICALL
Java_dev_swiftide_NativeBridge_version(JNIEnv* env, jobject /* thiz */) {
    return env->NewStringUTF("SwiftIDE native core 0.1.0");
}
