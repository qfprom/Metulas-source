// The small JNI helpers of the original (one out of line copy per return type).
#include "../part1/part1_common.h"
#define CALL(R, NAME, METHOD) R NAME(JNIEnv* e, jobject o, jmethodID m, ...) { va_list a; va_start(a, m); R r = e->METHOD(o, m, a); va_end(a); return r; }
CALL(jint, fn_00148c50_callInt, CallIntMethodV)
CALL(jboolean, fn_001444fc_callBool, CallBooleanMethodV)
CALL(jobject, fn_0015eed8_callObject, CallObjectMethodV)
void fn_00145a18_callVoid(JNIEnv* e, jobject o, jmethodID m, ...) { va_list a; va_start(a, m); e->CallVoidMethodV(o, m, a); va_end(a); }
// @0014456c
void fn_0014456c_clearException() {
    if (!g_001bc018->ExceptionCheck()) return;
    g_001bc018->ExceptionDescribe();
    g_001bc018->ExceptionClear();
}
