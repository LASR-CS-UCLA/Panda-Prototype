#include "FMG_Panda_Protocols_LFS21_AdaptorCapsule2.h"
#include "filter_agent.h"

/*
 * Class:     FMG_Panda_Protocols_LFS21_AdaptorCapsule2
 * Method:    nativeAdapt
 * Signature: ([B)[B
 */
JNIEXPORT jbyteArray JNICALL Java_FMG_Panda_Protocols_LFS21_AdaptorCapsule2_nativeAdapt
  (JNIEnv *env, jobject obj, jbyteArray inArray,
   jint mono, jint sinc, jint scal, jint new_q, jint smoo, jint q_fac)
{
    jboolean isCopy;
    jbyte *inArrayPtr = env->GetByteArrayElements(inArray, &isCopy);
    jint inArraySz = env->GetArrayLength(inArray);

    memcpy(in_buffer, inArrayPtr, inArraySz);

    if (isCopy == JNI_TRUE)
        env->ReleaseByteArrayElements(inArray, inArrayPtr, JNI_ABORT);

    // Call Wilkie's code
    int ret = InCase(inArraySz, mono, sinc, scal, new_q, smoo, q_fac);

    jbyteArray outArray;
    jbyte *outArrayPtr;
    jint outArraySz;
    
    if (ret == -1) {
        outArray = env->NewByteArray(inArraySz);
        outArrayPtr = env->GetByteArrayElements(outArray, &isCopy);
        outArraySz = env->GetArrayLength(outArray);
        
        memcpy(outArrayPtr, in_buffer, outArraySz);
        
    } else {
        outArray = env->NewByteArray(ret);
        outArrayPtr = env->GetByteArrayElements(outArray, &isCopy);
        outArraySz = env->GetArrayLength(outArray);

        memcpy(outArrayPtr, out_buffer, outArraySz);
    }
    

    if (isCopy == JNI_TRUE)
        env->ReleaseByteArrayElements(outArray, outArrayPtr, 0);

    return outArray;
}
