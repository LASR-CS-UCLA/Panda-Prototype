/* 
 * DISCLAIMER: Lancaster University, 1995 
 * Author:  N J Yeadon, njy@comp.lancs.ac.uk (now nick.yeadon@rd.bbc.co.uk)
 *       
 *
 * Additions Copyright Lancaster University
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



#include <stdio.h>
#include <fcntl.h>
#include <strings.h>
#include <sys/types.h>
#include <sys/time.h>
#include <sys/socket.h>
#include <sys/un.h>
#include <netinet/in.h>
#include <netdb.h>
#include <unistd.h>
#include <arpa/inet.h>

#include "filter_agent.h"

#include "msg.h"
#include "pdu.h"

#include "codes.h"

#include "huff.c"
#include "build_table.c"


int checkInput (int);

/* Agent uses three UDP sockets, one for control (sigName), one for
 * data input (inName), and one for data output after filter operation
 * (outName). Hence, port numbers are given respective names.
 * The (srcName) and (sinkName) identify the upstream and down stream nodes.
 */
 static unsigned char default_intra_matrix[64] = {
    8, 16, 19, 22, 26, 27, 29, 34,
    16, 16, 22, 24, 27, 29, 34, 37,
    19, 22, 26, 27, 29, 34, 34, 38,
    22, 22, 26, 27, 29, 34, 37, 40,
    22, 26, 27, 29, 32, 35, 40, 48,
    26, 27, 29, 32, 35, 40, 48, 58,
    26, 27, 29, 34, 38, 46, 56, 69,
    27, 29, 35, 38, 46, 56, 69, 83};


struct sockaddr_in sigName, inName, outName, srcName, sinkName;
int sigSock, inSock, outSock;
int sigPort, inPort, outPort;
int source_sig_port, source_stream_id; /* sig port and stream id of where the data is coming from */

int clientSigPort;

int sinkPort, sourcePort; /* data ports */
char sinkHost[40], sourceHost[40];

/* for smoothing */
int frame_size, block_adj, dest_size;

#define MAX_BUFFER 65535
#define MAX_STREAMS 50

int MONO, Q_FACTOR,SCALE,SINCLAIR, DEMO, DROPPING, DROP_FACTOR, SMOOTHING;

int PRIMED;
int PROPAGATE;

int box_x, box_y, box_dx, box_dy;

struct stream {
  u_char streamId; 
  int mono;
  int q_factor;
  int scale;
  int new_quant;
  int sinclair;
  int dropping;
  int smoothing;
  int primed;
  int out_sock;
  struct sockaddr_in outName;
};

struct stream stream_state[MAX_STREAMS];

int no_of_streams;

int seq_header_size, gop_header_size;

long int bits_total, pairs_total, lum_total, chrom_total;

/* unhuff block */
struct RLentry {
  int run;
  int level;
  int length;
};

struct RLentry RLtable[6][64]; /* 6 blocks per macro-block */
int slice_no, stuffing, MB_quant, pict_number,SLICE_quant,NEW_quant;

int no_of_lines, pels_per_line, pel_as_ratio, pict_rate, bit_rate, VBV_buffer_size, no_of_mcus, mcu_no;



/*---------------------------------------------------------------------------*/
/* :  Name       PUT_NEXT_N                                                : */
/* :  Function                                                             : */
/* :                                                                       : */
/* :                                                                       : */
/* :  Effect                                                               : */
/* :                                                                       : */
/* :                                                                       : */
/*---------------------------------------------------------------------------*/
/* out or  bit_offset mustm't be expressions */
#define PUT_NEXT_N(out,bit_offset,number,N)					\
 									\
     /* write 'number' of N bits to out_index an 			\
	position 'out' offset by 'offset 				\
	to a max of 24 bits */						\
{									\
  int temp, offset,mask;							\
									\
  offset=(bit_offset);							\
/*  if ((number>0x00ffffff) || (N==0)) 					\
    return (-1);*/							\
									\
  mask= 0xff<<(8-(offset));	      					\
  temp= (number)<<(24-(N));						\
 /* printf ("temp %x number %x size %d index %d offset %d\n",		\
    temp, number,N, out,offset);*/					\
  									\
  out_buffer[(out)]=((out_buffer[(out)] & mask) | (temp>>(16+offset))); \
  out_buffer[(out)+1]=(temp & (0xff0000>>(8-offset)))>>(8+offset);	\
  out_buffer[(out)+2]=(temp & (0xff00>>(8-offset)))>>offset;		\
  out_buffer[(out)+3]=(temp & (0x00ff>>(8-offset)))<<8-offset;		\
/*  printf("Index %x:: %x %x %x %x  before : %x \n",out,		\
    out_buffer[out],out_buffer[out+1], out_buffer[out+2],		\
    out_buffer[out+3],out_buffer[out-1]);*/				\
									\
  bit_offset=(bit_offset)+(N);						\
  if ((bit_offset)>7) {							\
    out+= (bit_offset)/8;						\
    bit_offset=(bit_offset)%8;						\
   }							 		\
}						



/*---------------------------------------------------------------------------*/
/* :  Name                                                                 : */
/* :  Function                                                             : */
/* :                                                                       : */
/* :                                                                       : */
/* :  Effect                                                               : */
/* :                                                                       : */
/* :                                                                       : */
/*---------------------------------------------------------------------------*/


#define GET_NEXT_N(in,bit_offset,N,result)    \
/* in,bit_offset and result  can't be expressions as these are written to*/ \
{									\
  int  b, c, d, e, offset;						\
  									\
  offset = (bit_offset);						\
									\
									\
  b=in_buffer[(in)];							\
  c=in_buffer[(in)+1];							\
  d=in_buffer[(in)+2];							\
  e=in_buffer[(in)+3];							\
								        \
  bit_offset=bit_offset+(N);						\
  									\
  if ((bit_offset)>7) {							\
    in=(in)+ (bit_offset)/8;						\
    bit_offset=(bit_offset)%8;						\
  }									\
   								        \
									\
   result =(((b & (0xff>>offset))<<(8+offset))+			        \
		 (((int)c)<<offset)	                              	\
		 + ((d>>(8-offset)) & (0xff>>(8-offset)))>>(16-(N)));   \
}


/*---------------------------------------------------------------------------*/
/* :  Name                                                                 : */
/* :  Function                                                             : */
/* :                                                                       : */
/* :                                                                       : */
/* :  Effect                                                               : */
/* :                                                                       : */
/* :                                                                       : */
/*---------------------------------------------------------------------------*/

#define SHOW_NEXT_N(in,bit_offset,N,result)    \
/* in,bit_offset and result  can't be expressions as these are written to*/ \
{									\
  int  b, c, d, e, offset;						\
  									\
  offset = (bit_offset);						\
									\
									\
  b=in_buffer[(in)];							\
  c=in_buffer[(in)+1];							\
  d=in_buffer[(in)+2];							\
  e=in_buffer[(in)+3];							\
								        \
   result =(((b & (0xff>>offset))<<(8+offset))+			        \
		 (((int)c)<<offset)	                              	\
		 + ((d>>(8-offset)) & (0xff>>(8-offset)))>>(16-(N)));   \
}



/*---------------------------------------------------------------------------*/
/* :  Name                                                                 : */
/* :  Function                                                             : */
/* :                                                                       : */
/* :                                                                       : */
/* :  Effect                                                               : */
/* :                                                                       : */
/* :                                                                       : */
/*---------------------------------------------------------------------------*/

rewindN(in_index, in_offset,N)
     int *in_index, *in_offset, N;
{
  int temp_in;

  temp_in = (*in_index*8)+*in_offset-N;

  *in_index = (temp_in)/8;
  *in_offset= (temp_in)%8;

}


/*---------------------------------------------------------------------------*/
/* :  Name                                                                 : */
/* :  Function                                                             : */
/* :                                                                       : */
/* :                                                                       : */
/* :  Effect                                                               : */
/* :                                                                       : */
/* :                                                                       : */
/*---------------------------------------------------------------------------*/

init_mpeg_tables()
{
  int loop, absval,last_absval, cat,length,codepos,codeneg, value,limit;
  
  cat=0;
  last_absval=0;
  absval =1;
  codepos=0;
  codeneg=-1;

  /* this produces tables D.12 & D.13 */
  
 
  while (absval<256)
    {
      for (loop=last_absval; loop<=absval; loop++)
	{
	  diff_VLC_lum[loop][0]=diff_DC_cat_lum[cat][0];
	  diff_VLC_lum[loop][1]=diff_DC_cat_lum[cat][1];
	  diff_VLC_chrom[loop][0]=diff_DC_cat_chrom[cat][0];
	  diff_VLC_chrom[loop][1]=diff_DC_cat_chrom[cat][1];
	  diff_DC_add[255+loop][0]=codepos;
	  diff_DC_add[255+loop][1]=cat;
	  codepos++;
	  codeneg++;
	  if (cat==0) cat++;
	}
      codeneg=0;
      last_absval=absval+1;
      absval = (absval<<1)+1;
      cat++;
    }

  cat=8;
  last_absval=255;
  absval = 0x80;
  while (absval>0)
    {
      for (loop=last_absval;loop>=absval; loop--)
	{  
	  diff_DC_add[255-loop][0]=codeneg;
	  diff_DC_add[255-loop][1]=cat;
	  codeneg++;
	}  
      last_absval=absval-1;
      absval>>=1;
      cat--;
      codeneg=0;
    }
  
  /* this produces D.16 for decoding */
  
  for (loop=0; loop<9; loop++)
    {
      value = diff_DC_cat_lum[loop][0];
      value = (value << (7-diff_DC_cat_lum[loop][1]));
      limit = (value | (0x7f>>diff_DC_cat_lum[loop][1]));
      for (absval=value; absval<=limit; absval++)
	{
	  DC_lum_quick[absval][0]=loop;
	  DC_lum_quick[absval][1]=diff_DC_cat_lum[loop][1];
	}
    }

  for (loop=0; loop<9; loop++)
    {
      value = diff_DC_cat_chrom[loop][0];
      value = (value << (8-diff_DC_cat_chrom[loop][1]));
      limit = (value | (0xff>>diff_DC_cat_chrom[loop][1]));
      for (absval=value; absval<=limit; absval++)
	{
	  DC_chrom_quick[absval][0]=loop;
	  DC_chrom_quick[absval][1]=diff_DC_cat_chrom[loop][1];
	}
    }

   
  /* this produces table D.17 for the level codes */
  codeneg = 0x8001;
  
  for (loop=-255; loop<-127;loop++)
    {
      DCT_level[255+loop][0]=codeneg;
      DCT_level[255+loop][1]=16;
      codeneg++;
    }

  codeneg=0x81;

  for (loop=-127; loop<0; loop++)
    {
      DCT_level[255+loop][0]=codeneg;
      DCT_level[255+loop][1]=8;
      codeneg++;
    }
  codepos=0x01;

  for (loop=1; loop<128; loop++)
    {
      DCT_level[255+loop][0]=codepos;
      DCT_level[255+loop][1]=8;
      codepos++;
    }

  codepos=0x80;
  for (loop=128; loop<=255; loop++)
    {
      DCT_level[255+loop][0]=codepos;
      DCT_level[255+loop][1]=16;
      codepos++;
    }
 
  
}




/*---------------------------------------------------------------------------*/
/* :  Name                                                                 : */
/* :  Function                                                             : */
/* :                                                                       : */
/* :                                                                       : */
/* :  Effect                                                               : */
/* :                                                                       : */
/*---------------------------------------------------------------------------*/

int next_start_code(in_index)
     int *in_index;
{
  int data,state=0;
    
  while(*in_index<MAX_BUFFER)
  {
    data = in_buffer[*in_index];
    *in_index=*in_index+1;
    
   
    /* If next byte is zero... */
    if (data == 0) {
      
      /* If state < 2, advance state. */
      
      if (state < 2) state++;
    }
    
    /* If next byte is one... */
    else if (data == 1) {
      
      /* If state == 2, advance state (i.e. start code found). */
      
      if (state == 2) state++;
      
      /* Otherwise, reset state to zero. */
      
      else state = 0;
    }
    
    /* Otherwise byte is neither 1 or 0, reset state to 0. */
    
    else {
      state = 0;
    }
    
    /* If state == 3 (i.e. start code found)... */
    
    if (state == 3) {
      return(in_buffer[*in_index]);      
    }
  }
  /* error no start code found */
  printf("no start codes\n");
  return(-1);

}


/*---------------------------------------------------------------------------*/
/* :  Name: copySeqHeader                                                  : */
/* :  Function: copy sequence header from input to output extracting info  : */
/* :            on the way                                                 : */
/* :                                                                       : */
/* :  Effect                                                               : */
/* :                                                                       : */
/* :                                                                       : */
/*---------------------------------------------------------------------------*/

int copySeqHeader(header_size)
     int header_size;
{
  int off, in_index;
  int head_size;

  head_size = sizeof(head_pdu)-1; 
  off=0;
  in_index= head_size+5;

  
  /* get vertical and horizontal sizes */
  GET_NEXT_N(in_index,off,12,pels_per_line);
  
  GET_NEXT_N(in_index,off,12,no_of_lines);

  seq_header_size=header_size; 
  memcpy (seq_buffer,in_buffer,header_size);
 
}

/*---------------------------------------------------------------------------*/
/* :  Name: copyGOPHeader                                                : */
/* :  Function: copy GOP, USER and EXTENSION data from input to output     : */
/* :                                                                       : */
/* :                                                                       : */
/* :  Effect                                                               : */
/* :                                                                       : */
/* :                                                                       : */
/*---------------------------------------------------------------------------*/

int copyGOPHeader(header_size)
     int header_size;
{
  
  gop_header_size=header_size;
  memcpy (gop_buffer,in_buffer,header_size);

}

/*---------------------------------------------------------------------------*/
/* :  Name: copyOtherHeader                                                : */
/* :  Function: copy GOP, USER and EXTENSION data from input to output     : */
/* :                                                                       : */
/* :                                                                       : */
/* :  Effect                                                               : */
/* :                                                                       : */
/* :                                                                       : */
/*---------------------------------------------------------------------------*/

int copyOtherHeader(in_index,out_index)
     int *in_index, *out_index;
{
  int off;
  int temp_index,header_size;

  off=0;
  

  temp_index=*in_index;
  if (next_start_code(&temp_index)==-1) {
    printf("corrupt file \n");
    exit(1);
  }
 
  /* copy headers */
  header_size=temp_index-*in_index;
  memcpy (&out_buffer[*out_index],&in_buffer[*in_index-3],header_size);
  *out_index=*out_index+header_size;
  *in_index=*in_index+header_size-3;
}

/*---------------------------------------------------------------------------*/
/* :  Name: writeSeqTrailer                                                : */
/* :  Function: write 4 byte end-of sequence marker                        : */
/* :                                                                       : */
/* :                                                                       : */
/* :  Effect                                                               : */
/* :                                                                       : */
/* :                                                                       : */
/*---------------------------------------------------------------------------*/

int writeSeqTrailer(header_size)
     int header_size;
{
  memcpy (out_buffer,in_buffer,header_size);
  
}


/*---------------------------------------------------------------------------*/
/* :  Name: copySliceHeader                                                : */
/* :  Function: write 4 byte slice header                                  : */
/* :                                                                       : */
/* :                                                                       : */
/* :  Effect                                                               : */
/* :                                                                       : */
/* :                                                                       : */
/*---------------------------------------------------------------------------*/

int copySliceHeader(in_index,in_off,out_index,out_off)
     int *in_index, *out_index, *in_off, *out_off;
{
   
  int extra, x_info, quantizer;

  *in_off=0;
  
  
  if (*out_off!=0)
    {
      *out_index=*out_index+1;
      *out_off =0;
    }
  out_buffer[*out_index]=0;
  out_buffer[*out_index+1]=0;
  out_buffer[*out_index+2]=1;
  out_buffer[*out_index+3]=in_buffer[*in_index+3];


  if ((in_buffer[*in_index+3]==0) || (in_buffer[*in_index+3]>0xaf))
    {
      fprintf (stderr,"illegal header %x \n",in_buffer[*in_index+3]);
      exit(1);
    }

  *in_index=*in_index+4;  
  *out_index=*out_index+4;
  
  
  /* get quantizer scale */
  GET_NEXT_N(*in_index,*in_off,5,SLICE_quant);
  if (SCALE==1)
    {
      quantizer = SLICE_quant+NEW_quant;
      if (quantizer>31) quantizer=31;
      /* write new quantizer scale */
      PUT_NEXT_N(*out_index,*out_off,(quantizer),5);
    }
  else
    /* write quantizer scale */
    PUT_NEXT_N(*out_index,*out_off,SLICE_quant,5);

 
  /* check for extra bit slice */
  GET_NEXT_N(*in_index,*in_off,1,extra);
  PUT_NEXT_N(*out_index, *out_off,extra,1);

  while (extra==1)
    {
       /* copy extra info field   */
      GET_NEXT_N(*in_index,*in_off,8,x_info);
      PUT_NEXT_N(*out_index, *out_off,x_info,8);

      GET_NEXT_N(*in_index,*in_off,1,extra);
      PUT_NEXT_N(*out_index, *out_off,extra,1);
    }
 
  
}


/*---------------------------------------------------------------------------*/
/* :  Name: processPicture                                                 : */
/* :  Function: entropy decodes mpeg picture , filters and re-encodes it   : */
/* :                                                                       : */
/* :                                                                       : */
/* :  Effect                                                               : */
/* :                                                                       : */
/* :                                                                       : */
/*---------------------------------------------------------------------------*/

int processPicture(in_index,out_index)
     int *in_index, *out_index;
{
  int in_offset, out_offset, mcu, temp_ref, pict_type, vbv_delay,code,extra, x_info, dum_off;

  static old_q;

  slice_no=0;
  stuffing=0;
  MB_quant=0;
  
  box_x=6;
  box_y=4;
  box_dx=10;
  box_dy=10;

  in_offset=0;
  out_offset=0;

  *in_index=*in_index+1;

  /* copy temporal reference, picture type, vbv _delay */
  GET_NEXT_N(*in_index,in_offset,10,temp_ref);
  GET_NEXT_N(*in_index,in_offset,3,pict_type);
  GET_NEXT_N(*in_index,in_offset,16,vbv_delay);

  /* write header */
  out_buffer[*out_index]=0;
  out_buffer[*out_index+1]=0;
  out_buffer[*out_index+2]=1;
  out_buffer[*out_index+3]=0;
  *out_index=*out_index+4;
  PUT_NEXT_N(*out_index,out_offset,temp_ref,10);
  PUT_NEXT_N(*out_index,out_offset,pict_type,3);
  PUT_NEXT_N(*out_index,out_offset,vbv_delay,16);

  /* check for extra_bit_picture */
  GET_NEXT_N(*in_index,in_offset,1,extra);
  PUT_NEXT_N(*out_index, out_offset,extra,1);

  while (extra==1)
    {
       /* copy extra info field   */
      GET_NEXT_N(*in_index,in_offset,8,x_info);
      PUT_NEXT_N(*out_index, out_offset,x_info,8);

      GET_NEXT_N(*in_index,in_offset,1,extra);
      PUT_NEXT_N(*out_index, out_offset,extra,1);
    }

  /* check for extension and user data */ 
  code = next_start_code(in_index);
  if (code==EXT_START_CODE)
    {
    
      copyOtherHeader(in_index,out_index);
    }
  else
    *in_index=*in_index-3;

  code = next_start_code(in_index);
  if (code==USER_START_CODE)
    {
     
      copyOtherHeader(in_index,out_index);
    }
  else
    *in_index=*in_index-3;

  no_of_mcus=((pels_per_line+15)/16)*((no_of_lines+15)/16);

  mcu=0;
  in_offset=0;

 
  while (mcu<no_of_mcus)
    {
      /* check for slice header */
      stuffing=0;
      MB_quant=0;
      
       
      if (in_offset!=0) 
	*in_index=*in_index+1;
      SHOW_NEXT_N(*in_index,0,16,code);

      if (code == 0)
	{

	  *in_index=*in_index+2;
	  while (code==0)
	    {
	      dum_off=0;
	      GET_NEXT_N(*in_index,dum_off,8,code);
	    }

	  if (code ==0x01)
	    {
	      *in_index=*in_index-3;
	      copySliceHeader(in_index,&in_offset,out_index,&out_offset);
	    }
	  else
	    {
	      *in_index=*in_index-3;
	      if (in_offset!=0)
		*in_index=*in_index-1;
	    }
	}
      else
	if (in_offset!=0)
	  *in_index=*in_index-1;

      if (decodeMacroBlock(in_index,&in_offset)==-1)
	{
	  
	  printf ("decode error \n");
	  exit(1);
	}
/*      if (Q_FACTOR<63) 
	old_q=Q_FACTOR;
      if ((mcu%((pels_per_line+15)/16)>box_y) && (mcu%((pels_per_line+15)/16)<(box_y+box_dy)) && (mcu/((pels_per_line+15)/16)>box_x) && (mcu/((pels_per_line+15)/16)<(box_x+box_dx)))
	Q_FACTOR=63;
      else
	Q_FACTOR=old_q;
*/
      mcu++;
      
      filterMacroBlock(*in_index, *out_index);
     
      encodeMacroBlock(out_index,&out_offset);
     
    }
  if  (out_offset!=0)
    *out_index=*out_index+1;

  
}


/*---------------------------------------------------------------------------*/
/* :  Name    filterMacroBlock                                             : */
/* :  Function                                                             : */
/* :                                                                       : */
/* :                                                                       : */
/* :  Effect                                                               : */
/* :                                                                       : */
/* :                                                                       : */
/*---------------------------------------------------------------------------*/
int filterMacroBlock(in_index, out_index)
     int in_index, out_index;
{
  int blockno,RSno,shift,quantizer;
  int rand_val;
  struct RLentry swap[64]; 
  
  static blockcount, DCcount;

  if (MONO==1)
    
    {
      for (blockno=4;blockno<6; blockno++)
	{
	  for (RSno=0; RSno<2; RSno++)
	    {
	      
	      RLtable[blockno][RSno].run=0;
	      RLtable[blockno][RSno].level=0;
	      
	    }
	}
    }
  
  if (SINCLAIR==1)
    
    {
      /*
	 blockcount++;
	 if (blockcount==40)
	RLtable[0][0].level= DCcount;
	if (blockcount>40)
	DCcount=0;
	
	if (blockcount <40)
	{
	blockcount++;

      for (blockno=0;blockno<4; blockno++)
	{
	      
	  RLtable[blockno][0].run= 0;
	      DCcount=DCcount+RLtable[blockno][0].level;
	      RLtable[blockno][0].level=0;
	
	      RLtable[blockno][1].run= 0;
	      RLtable[blockno][1].level= 128/(SLICE_quant*default_intra_matrix[RSno]);

	      
	    }
	}
    }
    */  
   /*   for (RSno=0; RSno<64; RSno++)
	{
	  swap[RSno].run=RLtable[4][RSno].run;
	  swap[RSno].level=RLtable[4][RSno].level;
	}
      for (RSno=0; RSno<64; RSno++)
	{
	  RLtable[4][RSno].run=RLtable[5][RSno].run;
	  RLtable[4][RSno].level=RLtable[5][RSno].level;
	}
      for (RSno=0; RSno<64; RSno++)
	{
	  RLtable[5][RSno].run=swap[RSno].run;
	  RLtable[5][RSno].level=swap[RSno].level;
	}
    }
*/
      for (blockno=4;blockno<6; blockno++)
	{
	  for (RSno=1; RSno<2; RSno++)
	  {

	    RLtable[blockno][RSno].run=0;
	    RLtable[blockno][RSno].level=0;

	  }
	}
    }
  
  

  
  if (SMOOTHING != 0)
    { /* VBR -> CBR -this adjusts the low-pass frequency on a 
	 per macroblock basis */
      
      if (frame_size>SMOOTHING)
	{
	  if (((float)SMOOTHING/(float)frame_size)>(((float)out_index/(float)in_index)))
	    {
	      if (block_adj==0)
		{
		  Q_FACTOR++;
		  
		  if (Q_FACTOR>64)
		    Q_FACTOR=64;
		  
		  block_adj= 10;
		}
	      
	    }  
	  else
	    if (((float)SMOOTHING /(float)frame_size)<(((float)out_index/(float)in_index)))
	      {
		if (block_adj==0)
		  {
		    Q_FACTOR--;
		    if (Q_FACTOR<0)
		      Q_FACTOR=0;
		    
		    block_adj= 10;
		  }
	      }
	  block_adj--;
	  if (block_adj<0)
	    block_adj=0;
	}
      /*    else
	    if (((float)SMOOTHING/(float)frame_size)>(((float)out_index/(float)in_index)))
	  {
	    stuffing=(in_index*((float)SMOOTHING/(float)frame_size-1))*8.0/11.0;
	    printf ("Stuffing: %d\n",stuffing);
	  } */
    }
  
  
  if (SCALE==1)
    { /* requantise */
      for (blockno=0; blockno<6; blockno++)
	{
	  shift=0;
	  for (RSno=1; RSno<64; RSno++)
	    {

	      if (RLtable[blockno][RSno].level==0)
		{
		  RLtable[blockno][RSno-shift].level=0;
		  RLtable[blockno][RSno-shift].run=0;
		  break;
		}
	      if (MB_quant==0)
		/*		quantizer=NEW_quant; */

	    
		 quantizer=SLICE_quant+NEW_quant; 
	      else
		quantizer= MB_quant+NEW_quant; 
	     
	      if (quantizer>31) quantizer=31;
	      if (quantizer<1) quantizer=1;
	      RLtable[blockno][RSno-shift].level=(SLICE_quant*RLtable[blockno][RSno].level)/(quantizer);
	      RLtable[blockno][RSno-shift].run=RLtable[blockno][RSno].run; 
	      if (RLtable[blockno][RSno-shift].level==0) 
		{
		 if (RSno==63)
		   { 
		     RLtable[blockno][RSno].run=0;
		     break;
		   }
		 RLtable[blockno][RSno+1].run=RLtable[blockno][RSno].run+1;
		 shift++;
	       }

	      
	    }
	}
    }
}
/*---------------------------------------------------------------------------*/
/* :  Name    decodeMacroBlock                                             : */
/* :  Function                                                             : */
/* :                                                                       : */
/* :                                                                       : */
/* :  Effect                                                               : */
/* :                                                                       : */
/* :                                                                       : */
/*---------------------------------------------------------------------------*/

 int decodeMacroBlock(in_index, bit_offset)
     int *in_index,*bit_offset;
{
  int blockno, component, RSno, run, level,size, huffcode,EOB, total_run;

  int stuff,lcode;

  register int code;
  static int block_count;
 
  /* check for MB stuffing */

  SHOW_NEXT_N(*in_index,*bit_offset,11,stuff);

  while (stuff==0x0f)
    {
      GET_NEXT_N(*in_index,*bit_offset,11,stuff);
      stuffing++;
      SHOW_NEXT_N(*in_index,*bit_offset,11,stuff);
    }

  /* get macro block address increment */
  GET_NEXT_N(*in_index,*bit_offset,1,code);

  if (code!=1) {
    fprintf (stderr,"I've been passed a non-intra coded frame:  %d index %x . %d mcu= %d\n",code,*in_index,*bit_offset,mcu_no);
    return(-1);
  }

  /*get macro block type */
  GET_NEXT_N(*in_index,*bit_offset,1,code);
 
  if (code ==0) /* macroblock_quant */
    {
      GET_NEXT_N(*in_index,*bit_offset,1,code);
      if (code !=1)
	{
	  fprintf (stderr,"I've been passed a non-intra coded frame: %d index %x . %d mcu= %d\n",code,*in_index,*bit_offset,mcu_no);
	  return(-1);
	}
      /* get quantizer scale */
      GET_NEXT_N(*in_index,*bit_offset,5,MB_quant);
    }

  component=0;
  RSno=0;

  for (blockno=0; blockno<6; blockno++)
    {
      if (blockno>3) component++;

      total_run=0;
      for (RSno=0; RSno<64; RSno++)
	{
	  pairs_total++;
	  if (RSno==0) /* DC component */
	    {
	      if (component==0) /* luminance */
		{
		  /* get dc_lum size */
		  GET_NEXT_N(*in_index,*bit_offset,7,code);
		  run=RLtable[blockno][RSno].run=0;
		  level=RLtable[blockno][RSno].level=DC_lum_quick[code][0];
		  size=RLtable[blockno][RSno].length=DC_lum_quick[code][1];
		  rewindN(in_index,bit_offset,(7-size));
		  
		  if (level !=0)
		    {
		      SHOW_NEXT_N(*in_index,*bit_offset,1,code);
		      if (code==1)
			{
			  
			  GET_NEXT_N(*in_index,*bit_offset,level,code);
			  level=RLtable[blockno][RSno].level=code;
			}
		      else
			{
			  
			  GET_NEXT_N(*in_index,*bit_offset,level,code);
			  level=RLtable[blockno][RSno].level=(1-((0x1)<<level)+code);
			}
		      
		    }
		}
	      else /* chrominance */
		{
		  /* get dc_chrom size */
		  GET_NEXT_N(*in_index,*bit_offset,8,code); 
		  run=RLtable[blockno][RSno].run=0;
		  level=RLtable[blockno][RSno].level=DC_chrom_quick[code][0]; 
		  size=RLtable[blockno][RSno].length=DC_chrom_quick[code][1];
		  rewindN(in_index,bit_offset,(8-size));
		  
		  if (level !=0)
		    {
		      SHOW_NEXT_N(*in_index,*bit_offset,1,code);
		      if (code==1)
			{
			  
			  GET_NEXT_N(*in_index,*bit_offset,level,code);
			  level=RLtable[blockno][RSno].level=code;
			}
		      else
			{
			  
			  GET_NEXT_N(*in_index,*bit_offset,level,code);
			  level=RLtable[blockno][RSno].level=(1-((0x1)<<level)+code);
			}
		    }
		}
	      
	    }
	  else /* AC component */
	    {
	      GET_NEXT_N(*in_index,*bit_offset,9,code);

	      if (code>7)
		{
		  
		  run=RLtable[blockno][RSno].run=quick9[code].run;
		  level=RLtable[blockno][RSno].level=quick9[code].level;
		  size=RLtable[blockno][RSno].length=quick9[code].length;
		  rewindN(in_index,bit_offset,(9-size));

		  if ((run==0) && (level==0)) /* EOB */
		    {

		      break; /* goto to next block */
		    }
		  
		  if ((run==-1) && (level==-1)) /* escape sequence */
		    {

		      GET_NEXT_N(*in_index,*bit_offset,6,code);
		      run=RLtable[blockno][RSno].run=code;
		      GET_NEXT_N(*in_index,*bit_offset,8,code);
		      
		      if (code==0)
			{
			  GET_NEXT_N(*in_index,*bit_offset,8,code);
			  level=RLtable[blockno][RSno].level=code;
			}
		      else
			if (code==128)
			  {
			    GET_NEXT_N(*in_index,*bit_offset,8,code);
			    level=RLtable[blockno][RSno].level=code-256;
			  }
			else
			  if (code>128)
			    level=RLtable[blockno][RSno].level=code-256;
			  else
			    level=RLtable[blockno][RSno].level=code;
		    }      
		}
	      else
		{
		  code<<=8;
		  GET_NEXT_N(*in_index,*bit_offset,8,lcode);
		  code = ((code | lcode) & 0x7fff);
		  run=RLtable[blockno][RSno].run=quick15[code].run;
		  level=RLtable[blockno][RSno].level=quick15[code].level;
		  size=RLtable[blockno][RSno].length=quick15[code].length;
	
		  rewindN(in_index,bit_offset,(17-size));
		}
	      
	      if (run==-2) {
		fprintf (stderr,"error!! illegal code\n");
		exit(1);
	      }
	    }
	}
    }  
}




/*---------------------------------------------------------------------------*/
/* :  Name                                                                 : */
/* :  Function                                                             : */
/* :                                                                       : */
/* :                                                                       : */
/* :  Effect                                                               : */
/* :                                                                       : */
/* :                                                                       : */
/*---------------------------------------------------------------------------*/

 int encodeMacroBlock(out_index, bit_offset)
     int *out_index,*bit_offset;
{
  int blockno, component, RSno, run, level,size, huffcode,EOB, total_run;

  int stuff_loop,quantizer;
  

  static int block_count;

  /* replicate any MB stuffing */
  for (stuff_loop=0; stuff_loop<stuffing; stuff_loop++)
    {
      PUT_NEXT_N(*out_index,*bit_offset,0x0f,11);
     
    }
  /* set macro block address increment to 1 */
  PUT_NEXT_N(*out_index,*bit_offset,1,1);

  /* macro block type */
  if (MB_quant !=0) /* MB quant type */
    {
    
      /* write type */
      PUT_NEXT_N(*out_index,*bit_offset,1,2);
      if (SCALE==1)
	{
	  quantizer=(MB_quant+NEW_quant);
	  if (quantizer>31) quantizer=31;

	  /* write new quantizer */
	  PUT_NEXT_N(*out_index,*bit_offset,quantizer,5);
	  SLICE_quant=MB_quant;
	}
      else
	/* write quantizer */
	PUT_NEXT_N(*out_index,*bit_offset,MB_quant,5);
    }
  else
    /* default quantizer */
    PUT_NEXT_N(*out_index,*bit_offset,1,1);
  
   /* huffman encode macroblock */
  
  component=0;
  RSno=0;

  for (blockno=0; blockno<6; blockno++)
    {
      if (blockno>3) component++;

      total_run=0;
      for (RSno=0; RSno<64; RSno++)
	{
	  pairs_total++;
	  run= RLtable[blockno][RSno].run;
	  level= RLtable[blockno][RSno].level;

	  total_run+=run+1;
	  if (RSno==0)
	    {
	      if (abs(level)>255)
		{
		  printf(" excessive DC code curtailing \n");
		  if (level<-255) level = -255;
		  if (level>255) level =255;
		}
	      if (component<1)
		{
 
		  /* write Diff DC Catergory table D.12 (lum) */
		  
		  PUT_NEXT_N(*out_index,*bit_offset,diff_VLC_lum[abs(level)][0],diff_VLC_lum[abs(level)][1]);

		  lum_total+=diff_VLC_lum[abs(level)][1];
		}
	      else 
		{

		  /* write Diff DC Catergory table D.12 (chrom) */
		  PUT_NEXT_N(*out_index,*bit_offset,diff_VLC_chrom[abs(level)][0],diff_VLC_chrom[abs(level)][1]);

		  chrom_total+=diff_VLC_chrom[abs(level)][1];
		}
	      
	      /* write additional code table D.13 */
	      PUT_NEXT_N(*out_index,*bit_offset,diff_DC_add[255+level][0],diff_DC_add[255+level][1]);
	      
	      if (component<1) 
		lum_total+=diff_DC_add[255+level][1];
	      else
		chrom_total+=diff_DC_add[255+level][1];
	    }
	  else
	    {
	      
	      if (((run==0) && (level== 0)) || (total_run>Q_FACTOR))
		{ /* EOB */
		  block_count++;
		  PUT_NEXT_N(*out_index,*bit_offset,2,2);
		  if (component<1) 
		    lum_total+=2;
		  else
		    chrom_total+=2;
		  break;
		}
	      else 
		if (run>=32) /* escape sequence */
		  { /* put 6 bit run-length code table D.16 */
 		    

		    /* escape code */
		    PUT_NEXT_N(*out_index,*bit_offset,1,6);
		    /* put 6 bit run-length code table D.16 */
		    PUT_NEXT_N(*out_index,*bit_offset,run,6);
		    /* put VL level code table D.17 */		  
		    PUT_NEXT_N(*out_index,*bit_offset,DCT_level[255+level][0],DCT_level[255+level][1]);

		    if (component<1) 
		      lum_total+=12+DCT_level[255+level][1];
		    else
		      chrom_total+=12+DCT_level[255+level][1];		    
		  }
		else
		  if ((abs(level)+1)> huff_maxlevel[run]) /* escape sequence */
		    {
		      

		      /* escape code */
		      PUT_NEXT_N(*out_index,*bit_offset,1,6);
		      /* put 6 bit run-length code table D.16 */
		      PUT_NEXT_N(*out_index,*bit_offset,run,6);
		      /* put VL level code table D.17 */
		      PUT_NEXT_N(*out_index,*bit_offset,DCT_level[255+level][0],DCT_level[255+level][1]);

		      if (component<1) 
			lum_total+=12+DCT_level[255+level][1];
		      else
			chrom_total+=12+DCT_level[255+level][1];		       
		    }
		  else
		    {
		      huffcode= *(huff_table[run]+(abs(level)));
		      if (level<0) huffcode++;			
		      PUT_NEXT_N(*out_index, *bit_offset, huffcode,*(huff_bits[run]+(abs(level))));

		      if (component<1) 
			lum_total+=*(huff_bits[run]+(abs(level)));
		      else
			chrom_total+=*(huff_bits[run]+(abs(level)));	    
		    }  
	    }		  
	}		
    } 
}

int InCase (int i) 
{
    int inout;

    SINCLAIR = 0;
    Q_FACTOR = 63;
    DEMO = 0;
    SCALE = 0;
    DROPPING = DROPB;
    SMOOTHING = 0;
    DROP_FACTOR = 0;
    PRIMED = 1;
    
    inout = checkInput(i);

    return inout;
}

int checkInput(int i) 
{
  int inout;
  int len = sizeof(in_buffer);
  int fromlen;
  struct sockaddr_in from;
  head_pdu *ptr;
  fd_set outfd;
  struct timeval ptime;
  struct timezone zone;
  u_long pre_time, post_time;
  static u_long min_time, max_time,proc_time, total_time;
  static u_long total_pre_size, total_post_size;
  int head_size;
  
  int loopy;

  static int  last_frame, lostFrames;
  int bytes_read, in_index, out_index, in_offset, out_offset, code, arg;

  int current_stream;
  
  head_size=sizeof(head_pdu)-1;
  in_index=0;
  out_index=0;
  in_offset=out_offset=0;
  pict_number=0;
  
  ptr = (head_pdu *)in_buffer;
 
      /* clear out buffer */
      bzero(out_buffer,MAX_BUFFER);
      /* get details for this stream */
      
      MONO = 1;

      switch(ntohs(ptr->header)) {
      case seqHeader:
	copySeqHeader(i);
	inout = -1;
	break;
      case gopHeader:
	inout = -1;	
	break;
      case eomHeader:
	inout = -1;
	exit(1);
	break;
      case picHeader_I:
	memcpy(out_buffer,in_buffer, head_size+1);
	
	
	in_index=head_size+4;
	out_index=head_size+1;
	frame_size=i;

	if (MONO==1)
	  {
	    processPicture(&in_index,&out_index);
	    inout = out_index+1;
          }
	else
	  {	
	    /* check if output buffer is clear */
	    inout = -1;
	  }
	break;
      case picHeader_P:
          inout = 0;
          break;
      case picHeader_B:
          inout = 0;
          break;

      }
      
      return inout;
}



