#include <stdio.h>
#include "FMG_Panda_VAN_VanManager.h"
#include <van_api.h>

#define DEBUG

/**
   demo credential structure
**/
vcrd_t vcrd = {0, 0, 8, "vandemo"};

/** vanInitVsrver **
 ** This method is called to initialize the VAN.  The parameters
 ** are the hostname to connect to, the name of the van, and an optional
 ** parent VAN.  If parent is set to 0, it will be ignored.
 **/

JNIEXPORT jint JNICALL Java_FMG_Panda_VAN_VanManager_vanInitVsrvr
(JNIEnv *env, jobject VanMgrObj, jstring host, jstring name, jint parent) {
    
    xhdl_t *handle;
    xhdl_t *parentptr;
    
    char *hostname, *vanname;
    
    
    hostname = (char *)env->GetStringUTFChars(host,NULL); //get the string
    vanname = (char *)env->GetStringUTFChars(name,NULL); //byte buffers
    
    if(parent == 0) {
        parentptr = NULL; 
    }
    else parentptr = (xhdl_t *)parent;
    //call the library routine
    handle = vs_init_vsrvr(hostname,vanname,parentptr,&vcrd);
    
#ifdef DEBUG  
    printf("<VanManager> vanInitVsrvr: Got handle: %d\n",handle);
#endif
    //clean up memory from char * allocation by allowing the GC to 
    //do it's job.
    env->ReleaseStringUTFChars(host,hostname);
    env->ReleaseStringUTFChars(name,vanname);
    
    return (jint) handle;
    
}


JNIEXPORT jstring JNICALL Java_FMG_Panda_VAN_VanManager_vanQueryName
(JNIEnv *env, jobject VanMgrObj, jint targetvan) {
    jstring returnstring;
    char *vanname = vs_query_name((xhdl_t *)targetvan, &vcrd);
    returnstring = env->NewStringUTF(vanname); //create a Java String
    return returnstring;
}




JNIEXPORT jint JNICALL Java_FMG_Panda_VAN_VanManager_vanFreeVsrvr
(JNIEnv *env, jobject VanMgrObj, jint targetvan) {
    return vs_free_vsrvr((xhdl_t *)targetvan, &vcrd);
}


JNIEXPORT jint JNICALL Java_FMG_Panda_VAN_VanManager_vanInitVnode
(JNIEnv *env, jobject VanMgrObj, jstring host, jstring name, jint van, jstring engine) {
    
    xhdl_t *handle;
    char *hostname, *vnodename, *enginename;
    
    hostname = (char *)env->GetStringUTFChars(host,NULL); //get the string
    vnodename = (char *)env->GetStringUTFChars(name,NULL); //byte buffer
    enginename = (char *)env->GetStringUTFChars(engine,NULL);
    
    
    //call the library routine
    handle = vn_init_vnode(hostname,vnodename,(xhdl_t *)van,enginename,&vcrd);
    
#ifdef DEBUG  
    printf("<VanManager> vanInitVnode: Got handle: %d\n",handle);
#endif
    //clean up memory from char * allocation by allowing the GC to 
    //do it's job.
    env->ReleaseStringUTFChars(host,hostname);
    env->ReleaseStringUTFChars(name,vnodename);
    env->ReleaseStringUTFChars(engine,enginename);
    return (jint) handle;
}


JNIEXPORT jint JNICALL Java_FMG_Panda_VAN_VanManager_vanFreeVnode
(JNIEnv *env, jobject VanMgrObj, jint targetvnode) {
    return vn_free_vnode((xhdl_t *)targetvnode, &vcrd);
    
}

JNIEXPORT jint JNICALL Java_FMG_Panda_VAN_VanManager_vanConfVnode
(JNIEnv *env, jobject VanMgrObj, jint targetvnode, jstring code) {
    int ret;
    char *codetosend = (char *) env->GetStringUTFChars(code, NULL); //byte buffers
    
    ret = vn_conf_vnode((xhdl_t*) targetvnode, codetosend, &vcrd);
    
    env->ReleaseStringUTFChars(code, codetosend);

    return (jint) ret;
}

JNIEXPORT jint JNICALL Java_FMG_Panda_VAN_VanManager_vanInitVport
(JNIEnv *env, jobject VanMgrObj, jstring type, jstring name, jint vnode) {
    
    xhdl_t *handle;
    
    
    char *tname, *vportname;
    
    
    tname = (char *)env->GetStringUTFChars(type,NULL); //get the string
    vportname = (char *)env->GetStringUTFChars(name,NULL); //byte buffers
    
    //call the library routine
    handle = vp_init_vport(tname,vportname,(xhdl_t *)vnode,&vcrd);
    
#ifdef DEBUG  
    printf("<VanManager> vanInitVport: Got handle: %d\n",handle);
#endif
    //clean up memory from char * allocation by allowing the GC to 
    //do it's job.
    env->ReleaseStringUTFChars(type,tname);
    env->ReleaseStringUTFChars(name,vportname);
    
    return (jint) handle;
    
    
}


JNIEXPORT jint JNICALL Java_FMG_Panda_VAN_VanManager_vanFreeVport
(JNIEnv *env, jobject VanMgrObj, jint targetvport) {
    return vp_free_vport((xhdl_t *)targetvport, &vcrd);
}

JNIEXPORT jint JNICALL Java_FMG_Panda_VAN_VanManager_vanConfVport
(JNIEnv *env, jobject VanMgrObj, jint vport, jstring code) {
    jint errnum;
    char *codetosend = (char *) env->GetStringUTFChars(code,NULL);
    errnum = vp_conf_vport((xhdl_t *) vport, codetosend, &vcrd);
    env->ReleaseStringUTFChars(code,codetosend);
    return errnum;
}

JNIEXPORT jint JNICALL Java_FMG_Panda_VAN_VanManager_vanQueryTxpkt
(JNIEnv *env, jobject VanMgrObj, jint vport) {
    return vp_query_txpkt((xhdl_t *)vport, &vcrd);
}


JNIEXPORT jint JNICALL Java_FMG_Panda_VAN_VanManager_vanQueryRxpkt
(JNIEnv *env, jobject VanMgrObj, jint vport) {
    return vp_query_rxpkt((xhdl_t *)vport, &vcrd);
}

JNIEXPORT jint JNICALL Java_FMG_Panda_VAN_VanManager_vanQueryTxdrp
(JNIEnv *env, jobject VanMgrObj, jint vport) {
    return vp_query_txdrp((xhdl_t *)vport, &vcrd);
}

JNIEXPORT jint JNICALL Java_FMG_Panda_VAN_VanManager_vanQueryRxdrp
(JNIEnv *env, jobject VanMgrObj, jint vport) {
    return vp_query_rxdrp((xhdl_t *)vport, &vcrd);
}

JNIEXPORT jint JNICALL Java_FMG_Panda_VAN_VanManager_vanInitVlink
(JNIEnv *env, jobject VanMgrObj, jint vport1, jint vport2, jstring engine, jstring qospec) {
    xhdl_t *handle;
    char *qspec, *enginecode;
    qspec = (char *)env->GetStringUTFChars(qospec,NULL); //get the string
    enginecode = (char *)env->GetStringUTFChars(engine,NULL); //byte buffers
    
    //call the library routine
    handle = vl_init_vlink((xhdl_t *) vport1, (xhdl_t *) vport2, enginecode, qspec,&vcrd);
    
#ifdef DEBUG  
    printf("<VanManager> vanInitVlink: Got handle: %d\n",handle);
#endif
    //clean up memory from char * allocation by allowing the GC to 
    //do it's job.
    env->ReleaseStringUTFChars(engine,enginecode);
    env->ReleaseStringUTFChars(qospec,qspec);
    
    return (jint) handle;
}


JNIEXPORT jint JNICALL Java_FMG_Panda_VAN_VanManager_vanFreeVlink
(JNIEnv *env, jobject VanMgrObj, jint vlink) {
    return vl_free_vlink((xhdl_t *) vlink, &vcrd);
}


JNIEXPORT jstring JNICALL Java_FMG_Panda_VAN_VanManager_vanQueryStat
(JNIEnv *env, jobject VanMgrObj, jint vlink) {
    jstring returnstring;
    char *querystats = vl_query_stat((xhdl_t *)vlink, &vcrd);
    returnstring = env->NewStringUTF(querystats); //create a Java String
    return returnstring;
}
