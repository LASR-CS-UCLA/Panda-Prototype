INCLUDES = -I/usr/local/java/include/ \
           -I/usr/local/java/include/genunix/

OBJS = 	FMG_Panda_Protocols_LFS21_AdaptorCapsule2.o \
	filter_agent.o

CFLAGS = -DDEBUG

JFLAGS = -J-mx32M

.SUFFIXES: .java .class

all: libLFSfilt.so.1.0 links

libLFSfilt.so.1.0: $(OBJS)
	cc -shared -Wl,-soname,libLFSfilt.so.1 -o libLFSfilt.so.1.0 $(OBJS)

clean:
	rm -f filter_agent.class
	rm -f libLFSfilt.so.1.0 $(OBJS)

removelinks:
	rm -f libLFSfilt.so libLFSfilt_g.so libLFSfilt.so.1

immaculate: clean removelinks

realclean:	immaculate

links: removelinks
	ln -s libLFSfilt.so.1.0 libLFSfilt.so.1
	ln -s libLFSfilt.so.1 libLFSfilt.so
	ln -s libLFSfilt.so libLFSfilt_g.so

.c.o:
	cc -fPIC -Wall -c $(INCLUDES) $(CFLAGS) $<
.cc.o:
	g++ -fPIC -c $(INCLUDES) $(CFLAGS) $<

.java.class:
	javac $(JFLAGS) $<
