#include <jni.h>
#include <string>

extern "C" JNIEXPORT jstring

JNICALL
Java_peak_chao_imagekit_NativeLib_stringFromJNI(
        JNIEnv *env,
        jobject /* this */) {
    std::string hello = "Hello from C++";
    return env->NewStringUTF(hello.c_str());
}