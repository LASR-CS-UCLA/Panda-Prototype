INCLUDES = -I/usr/local/java/include/ \
           -I/usr/local/java/include/genunix/ \
	   -I/usr/local/java/include/linux \
	   -I/h/users/kfe/panda/VANOS/src

.SUFFIXES: .java .class

OBJS = VANApi.o

CLASSES = VanManager.class

CFLAGS = -D_REENTRANT

all: java libVanApi.so 

libVanApi.so: $(OBJS)
	cc -shared -Wl,-soname,libVanApi.so -o libVanApi.so $(OBJS) libvan_api.so libvan_util.so

java: $(CLASSES) jni

jni: 
	javah -jni FMG.Panda.VAN.VanManager

clean:
	rm -f libVanApi.so VANApi.o *.class FMG_Panda_VAN_VanManager.h

.cc.o:
	g++ -fPIC -c $(INCLUDES) $(CFLAGS) $<

.java.class: 
	javac -g $<
