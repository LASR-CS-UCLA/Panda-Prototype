/* DISCLAIMER: Lancaster University, 1995 
 * Authors: F Garcia, frankie@comp.lancs.ac.uk
 *          N J Yeadon, njy@comp.lancs.ac.uk
 *
 * file: msg.h
 *	 Describes the messages exchanged to intialise communication and
 *	 filter operations.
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

#define CONREQ		11
#define FILTREQ		12	
#define CONFIRM		14

#define DROPI		15 	/* drop all P's and B's and 'n' I's */
#define DROPP		16	
#define DROPB		17	

#define LOW_PASS        18
#define RE_QUANT        19
#define COL_RED         20

#define TRANS_CODE      21

#define RATE            22

#define SMOOTH          23
#define FULL            24
#define RESET           25

#define BPP             26
#define CONTRAST        27
#define BRIGHTNESS      28
#define WHITEBALANCE    29

/* Message used to request filter operations */
struct fmsg {
	u_short cmd;		/* set to FILTREQ */
	u_short sinkPort;
	u_short op;
	u_short num;
	u_short streamId;
	char sourceHost[40];
	char sinkHost[40];	
} fmsg;

/* Message used to initiate data transfer */
struct confirm  {
	u_short cmd;		/* set to CONFIRM */
	u_short sig_port;
	u_short stream_id;
    
} confirm;

/* Message used to connect a client */
struct con_req {
	u_short cmd;		/* set to CONREQ */
	u_short CDatPort;	/* clients data port */
	u_long rate;		/* clients required data rate in bytes/sec */
	char ClientHost[40];	/* clients host end-system name */
	char fileName[128];	/* MPEG 1 video stream required */
} con_req;


char *filters[] = {"err","err","err","err","err","err","err","err","err","err","err","CONREQ","FILTREQ","err","CONFIRM","DROP_BP","DROP_B","FULL","LOW_PASS", "RE_QUANT","COL_RED","TRANS_CODE","RATE","SMOOTH","FULL","RESET"};







