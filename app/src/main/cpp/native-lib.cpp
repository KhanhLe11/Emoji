#include <jni.h>

// JNI names follow the package of Secrets.kt: renaming that package means renaming these functions.

extern "C" JNIEXPORT jstring JNICALL
Java_com_at1consult_emojibattery_data_remote_Secrets_getBaseUrl(JNIEnv *env, jobject /* this */) {
    // TODO: replace with the real base URL (must end with "/").
    return env->NewStringUTF("https://example.com/");
}
