/*
 * DivertSocket.c
 *
 * For the UUtah interface for DivertSockets.
 * This is the FreeBSD interface.
 *
 * This is using Kaffe's native interface.  It could probably be
 * changed to use JNI, if necessary.
 *
 * Written by Patrick Tullmann <tullmann@cs.utah.edu>
 */

#include <sys/types.h>
#include <stdio.h>
#include <netinet/in.h>
#include <errno.h>
#include <native.h>
#include <assert.h>

#include "java_net_DatagramPacket.h"
#include "java_net_InetAddress.h"
#include "FMG_Panda_PandaAddr.h"
#include "FMG_Panda_DivertSocket.h"

#include "divert.h"

#ifdef DEBUG
/* Generate a string for an inet addr (in host form). */
static char *
addr2dottedfour(unsigned int addr) 
{
	static char addrbuf[(4 * 3) + 3];
	unsigned int top = (addr >> 24);
	unsigned int tmid = (addr >> 16) & 0xFF;
	unsigned int bmid = (addr >> 8) & 0xFF;
	unsigned int bottom = addr & 0xFF;

	sprintf(addrbuf, "%u.%u.%u.%u", top, tmid, bmid, bottom);
	return addrbuf;
}
#endif /* def DEBUG */

struct Hkaffe_util_Ptr* 
FMG_Panda_DivertSocket_native_openDivertSocket(void)
{
	return (struct Hkaffe_util_Ptr*)get_socket();
}


void 
FMG_Panda_DivertSocket_native_closeDivertSocket(struct Hkaffe_util_Ptr* msock)
{
	free_socket((struct msockinfo*)msock);
}


jint FMG_Panda_DivertSocket_native_addProxy(struct Hkaffe_util_Ptr* msock,
					    jint port)
{
	int rc;
	assert(msock);
	assert(port);
	rc = add_mask_port((struct msockinfo*)msock, port);
	assert(rc == 0);
	return 0;
}

jint FMG_Panda_DivertSocket_native_removeProxy(struct Hkaffe_util_Ptr* msock,
					       jint port)
{
	int rc;
	rc = rem_mask_port((struct msockinfo*)msock, port);
	assert(rc == 0);
	return 0;
}

jint FMG_Panda_DivertSocket_native_readPacket(struct Hkaffe_util_Ptr* msock,
					      struct Hjava_net_DatagramPacket* pkt,
					      struct HFMG_Panda_PandaAddr* pktHeader)
{
	char *pktBuf;
	int pktlen;
	jint bufLen;
	struct in_addr srcAddr;
	short srcPort;
	struct in_addr destAddr;
	short destPort;

	assert(msock);
	assert(pkt);
	assert(pktHeader);
	assert(unhand(pktHeader)->srcAddr);
	assert(unhand(pktHeader)->destAddr);
	assert(unhand(pkt)->buf);

	pktBuf = unhand_array(unhand(pkt)->buf)->body;
	assert(pktBuf);
	bufLen = obj_length(unhand(pkt)->buf);
	assert(bufLen > 0);

#ifdef DEBUG
	printf("doing receive.\n");
#endif 
	/*
	 * Snoop a packet.  Packet payload is pushed into pktBuf,
	 * and the src/dest addr/port are filled in. Length of the
	 * packet is returned.
	 */
	pktlen = receive_snoop((struct msockinfo *)msock,
			       pktBuf, bufLen,
			       /* fill-in source: */ &srcAddr, &srcPort,
			       /* fill-in dest:   */ &destAddr, &destPort);

#ifdef DEBUG
	printf("Snoop'd packet to %s:%d (from %s:%d) of %d bytes (pktBuf=%p)\n",
	       addr2dottedfour(ntohl(srcAddr.s_addr)), ntohs(srcPort),
	       addr2dottedfour(ntohl(destAddr.s_addr)), ntohs(destPort),
	       pktlen, pktBuf);
#endif	

	if (pktlen == -1)
		return errno;

	/* Fill in pktHeader with the source and destination information of the packet. */
	srcAddr.s_addr = ntohl(srcAddr.s_addr);
	unhand(unhand(pktHeader)->srcAddr)->address = srcAddr.s_addr;

	srcPort = ntohs(srcPort);
	unhand(unhand(pktHeader)->srcPort) = srcPort;
	
	destAddr.s_addr = ntohl(destAddr.s_addr);
	unhand(unhand(pktHeader)->destAddr)->address = destAddr.s_addr;

	destPort = ntohs(destPort);
	unhand(unhand(pktHeader)->destPort) = destPort;

	/* Eewwww! */
	unhand(pkt)->length = pktlen; 
	unhand(pkt)->address = unhand(pktHeader)->srcAddr;
	unhand(pkt)->port = srcPort;

	printf("bar\n");
	
	return 0;
}

jint FMG_Panda_DivertSocket_native_writePacket(struct Hkaffe_util_Ptr* msock,
					       struct Hjava_net_DatagramPacket* pkt,
					       struct HFMG_Panda_PandaAddr* pktHeader)
{
	char *pktBuf;
	int bufLen;
	struct in_addr srcAddr;
	short srcPort;
	struct in_addr destAddr;
	short destPort;
	int len;

	/* Grok the buffer pointer and length from the DatagramPacket */
	pktBuf = unhand_array(unhand(pkt)->buf)->body;
	bufLen = obj_length(unhand(pkt)->buf);

	/* Snarf and swap the addr/ports from addr */
	srcAddr.s_addr = unhand(unhand(pktHeader)->srcAddr)->address;
	srcAddr.s_addr = htonl(srcAddr.s_addr);

	srcPort = unhand(unhand(pktHeader)->srcPort);
	srcPort = htons(srcPort);
	
	destAddr.s_addr = unhand(unhand(pktHeader)->destAddr)->address;
	destAddr.s_addr = htonl(destAddr.s_addr);

	destPort = unhand(unhand(pktHeader)->destPort);
	destPort = htons(destPort);
	
	len = send_snoop((struct msockinfo *)msock,
			 pktBuf, bufLen,
			 srcAddr, srcPort,
			 destAddr, destPort);

	assert(len == bufLen);

	if (len == -1)
		return errno;

	return 0;
}


