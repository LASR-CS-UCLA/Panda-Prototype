##
## Makefile for Utah DivertSocket native code
##

KAFFEH_HEADER:=kaffeh -classpath ${KAFFEHOME}/share/kaffe/Klasses.jar:${CLASSPATH}

CFLAGS=-fPIC -I${KAFFEHOME}/include/kaffe -g -Wall -DDEBUG=1

all: sanitycheck headerfiles libutahdivert.so

libutahdivert.so: divert.o DivertSocket-FreeBSD.o divert_hash.o
	ld -shared -o $@ divert.o DivertSocket-FreeBSD.o divert_hash.o

headerfiles: FMG_Panda_DivertSocket.h \
	FMG_Panda_PandaAddr.h \
	java_net_DatagramPacket.h \
	java_net_InetAddress.h

FMG_Panda_DivertSocket.h:
	$(KAFFEH_HEADER) FMG.Panda.DivertSocket

FMG_Panda_PandaAddr.h:
	$(KAFFEH_HEADER) FMG.Panda.PandaAddr

java_net_DatagramPacket.h:
	$(KAFFEH_HEADER) java.net.DatagramPacket

java_net_InetAddress.h:
	$(KAFFEH_HEADER) java.net.InetAddress


sanitycheck:
	test -d ${KAFFEHOME}/include/kaffe || false

#eof
