/* DISCLAIMER: Lancaster University, 1995 
 * Author: F Garcia, frankie@comp.lancs.ac.uk
 *
 * file: pdu.h
 * 	 MPEG 1 video data packet header.
 *
 * Permission to use, copy, modify, and distribute this software and its
 * documentation for any purpose, without fee, and without written agreement is
 * hereby granted, provided that the following two paragraphs appear in 
 * all copies of this software.
 *
 * IN NO EVENT SHALL LANCASTER UNIVERSITY  BE LIABLE TO ANY PARTY FOR
 * DIRECT, INDIRECT, SPECIAL, INCIDENTAL, OR CONSEQUENTIAL DAMAGES ARISING OUT
 * OF THE USE OF THIS SOFTWARE AND ITS DOCUMENTATION, EVEN IF LANCASTER
 * UNIVERSITY HAS BEEN ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 *
 * THE LANCASTER UNIVERSITY SPECIFICALLY DISCLAIMS ANY WARRANTIES,
 * INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY
 * AND FITNESS FOR A PARTICULAR PURPOSE.  THE SOFTWARE PROVIDED HEREUNDER IS
 * ON AN "AS IS" BASIS, AND LANCASTER UNIVERSITY  HAS NO OBLIGATION TO
 * PROVIDE MAINTENANCE, SUPPORT, UPDATES, ENHANCEMENTS, OR MODIFICATIONS.
 */


/* picHeader: is a temporary setting employed while packetising the MPEG1 video stream.
 * It is never actually transmitted in a packet.
 * eomHeader: transmitted with last packet of video stream. Packet does not specify if 
 * it is an I-, P- or B-picture packet.
 */

#define seqHeader	1
#define gopHeader	2
#define picHeader	3
#define eomHeader	4
#define picHeader_I	5	
#define picHeader_P	6	
#define picHeader_B	7	

typedef struct head_pdu {
  u_short	header;		/* set to one of the above defined types */ 
  u_short	pad;		/* for byte alignment, set to zero for now */
  u_long	seqNum;		/* packet sequence number */
  u_long	stamp;		/* timestamp gettimeofday() */
} head_pdu;
