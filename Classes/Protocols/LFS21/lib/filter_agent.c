#include <strings.h>            /* Used for bzero() */
#include <arpa/inet.h>          /* Used for type uint, etc... */
#include <stdio.h>

#include "filter_agent.h"
#include "tables.c"	/* Include those huge tables... */

int CONREQ	 = 11;
int FILTREQ	 = 12;
int CONFIRM	 = 14;
int DROPI	 = 15;	/* drop all P's and B's and 'n' I's */
int DROPP	 = 16;
int DROPB	 = 17;	
int LOW_PASS	 = 18;
int RE_QUANT     = 19;
int COL_RED      = 20;
int TRANS_CODE   = 21;
int RATE         = 22;
int SMOOTH       = 23;
int FULL         = 24;
int RESET        = 25;
int BPP          = 26;
int CONTRAST     = 27;
int BRIGHTNESS   = 28;
int WHITEBALANCE = 29;

/* Macros for picture code type. */
int I_TYPE = 1;
int P_TYPE = 2;
int B_TYPE = 3;

/* Needed for case labels below */
#define seqHeader	1
#define gopHeader	2
#define picHeader	3
#define eomHeader	4
#define picHeader_I	5	
#define picHeader_P	6	
#define picHeader_B	7

/* Start codes. */
int EXT_START_CODE = 0xb5;
int USER_START_CODE = 0xb2;

int frame_size, block_adj, dest_size;
int MONO, Q_FACTOR,SCALE,SINCLAIR, DEMO, DROPPING, DROP_FACTOR, SMOOTHING;
int PRIMED;
int PROPAGATE;
int box_x, box_y, box_dx, box_dy;
int seq_header_size, gop_header_size;
int no_of_lines, pels_per_line, pel_as_ratio, pict_rate, bit_rate, VBV_buffer_size, no_of_mcus, mcu_no;
int slice_no, stuffing, MB_quant, pict_number,SLICE_quant,NEW_quant;
long int pairs_total, lum_total, chrom_total;

int RLtable[6][64][3]; /* 6 blocks per macro-block */

void PUT_NEXT_N(int *out, int *bit_offset, int number, int N)
{
    int temp, offset, mask;
    
    offset = *bit_offset;
    mask = 0xff << (8 - offset);
    temp = number << (24 - N);
    
    out_buffer[(*out)] = ((out_buffer[*out] & mask) | (temp >> (16 + offset)));
    out_buffer[(*out)+1] = (temp & (0xff0000 >> (8 - offset))) >> (8 + offset);
    out_buffer[(*out)+2] = (temp & (0xff00 >> (8 - offset))) >> offset;
    out_buffer[(*out)+3] = (temp & (0x00ff >> (8 - offset))) << (8 - offset);
    
    *bit_offset = *bit_offset + N;
    
    if (*bit_offset > 7) {
        *out += (*bit_offset) / 8;
        *bit_offset = (*bit_offset) % 8;
    }
}						


void GET_NEXT_N(int *in, int *bit_offset, int N, int *result)
{
    int  b, c, d, e, offset;
    offset = *bit_offset;
    
    b = in_buffer[(*in)];
    c = in_buffer[(*in)+1];
    d = in_buffer[(*in)+2];
    e = in_buffer[(*in)+3];
    
    *bit_offset = *bit_offset + N;
    
    if (*bit_offset > 7) {
        *in = *in+ (*bit_offset) / 8;
        *bit_offset = (*bit_offset) % 8;
    }
    
    *result = (((b & (0xff >> offset)) << (8 + offset)) + (c << offset)
        + ((d >> (8 - offset)) & (0xff >> (8 - offset)))) >> (16-N);
}


void SHOW_NEXT_N(int in, int bit_offset, int N, int *result)
{
    int  b, c, d, e, offset;
    
    offset = bit_offset;
    b = in_buffer[in];
    c = in_buffer[in + 1];
    d = in_buffer[in + 2];
    e = in_buffer[in + 3];
    
    *result = (((b & (0xff >> offset)) << (8 + offset))
        + (c << offset) + ((d>>(8-offset)) & (0xff >> (8 - offset)))) >> (16 - N);
}

void rewindN(int *in_index, int *in_offset,int N)
{
    int temp_in;
    
    temp_in = (*in_index*8)+*in_offset-N;
    
    *in_index = (temp_in)/8;
    *in_offset= (temp_in)%8;
}


int next_start_code(int *in_index)
{
    int data,state=0;
    
    while(*in_index<MAX_BUFFER) {
        data = in_buffer[*in_index];
        *in_index=*in_index+1;
   
        if (data == 0) {
            if (state < 2) state++;
        } else if (data == 1) {
            if (state == 2) state++;
            else state = 0;
        } else {
            state = 0;
        }
        
        if (state == 3) {
            return(in_buffer[*in_index]);      
        }
    }
    return -1;

}


void copySeqHeader(int header_size)
{
    int off, in_index;
    int head_size;

    /* Next line was "head_size = sizeof(head_pdu) - 1" */
    head_size = ((sizeof(short) + sizeof(long)) * 2) - 1; 
    off=0;
    in_index= head_size+5;
    
    GET_NEXT_N(&in_index, &off, 12, &pels_per_line);
    GET_NEXT_N(&in_index, &off, 12, &no_of_lines);
    
    seq_header_size=header_size; 
    memcpy(seq_buffer,in_buffer,header_size);
}

void copyOtherHeader(int *in_index, int *out_index)
{
    int off;
    int temp_index,header_size;
    
    off=0;
    
    temp_index=*in_index;
    if (next_start_code(&temp_index)==-1) {
        exit(1);
    }
    
    /* copy headers */
    header_size=temp_index-*in_index;
    memcpy (&out_buffer[*out_index],&in_buffer[*in_index-3],header_size);
    *out_index=*out_index+header_size;
    *in_index=*in_index+header_size-3;
}


void copySliceHeader(int *in_index, int *in_off, int *out_index, int *out_off)
{
    int extra, x_info, quantizer;
    *in_off=0;
    
    if (*out_off!=0) {
        *out_index=*out_index+1;
        *out_off =0;
    }
    out_buffer[*out_index]=0;
    out_buffer[*out_index+1]=0;
    out_buffer[*out_index+2]=1;
    out_buffer[*out_index+3]=in_buffer[*in_index+3];
    
    if ((in_buffer[*in_index+3]==0) || (in_buffer[*in_index+3]>0xaf)) {
        exit(1);
    }
    
    *in_index=*in_index+4;  
    *out_index=*out_index+4;
    
    
    /* get quantizer scale */
    GET_NEXT_N(in_index, in_off, 5, &SLICE_quant);
    if (SCALE==1) {
        quantizer = SLICE_quant+NEW_quant;
        if (quantizer>31)
            quantizer=31;
        /* write new quantizer scale */
        PUT_NEXT_N(out_index, out_off, quantizer, 5);
    } else {
        /* write quantizer scale */
        PUT_NEXT_N(out_index, out_off, SLICE_quant, 5);
    }
    
    
    /* check for extra bit slice */
    GET_NEXT_N(in_index, in_off, 1, &extra);
    PUT_NEXT_N(out_index, out_off, extra, 1);
    
    while (extra==1) {
        /* copy extra info field   */
        GET_NEXT_N(in_index, in_off, 8, &x_info);
        PUT_NEXT_N(out_index, out_off, x_info, 8);
        
        GET_NEXT_N(in_index, in_off, 1, &extra);
        PUT_NEXT_N(out_index, out_off, extra, 1);
    }
}


void filterMacroBlock(int in_index, int out_index)
{
    int blockno,RSno,shift,quantizer;
  
    if (MONO==1) {
        for (blockno=4;blockno<6; blockno++) {
            for (RSno=0; RSno<2; RSno++) {
                RLtable[blockno][RSno][0]=0;
                RLtable[blockno][RSno][1]=0;
	    }
	}
    }
  
    if (SINCLAIR==1) {
        for (blockno=4;blockno<6; blockno++) {
            for (RSno=1; RSno<2; RSno++) {
                RLtable[blockno][RSno][0]=0;
                RLtable[blockno][RSno][1]=0;
            }
	}
    }
  
    if (SMOOTHING != 0) {
	/* VBR -> CBR -this adjusts the low-pass frequency on a per macroblock basis */
        if (frame_size>SMOOTHING) {
            if (((float)SMOOTHING/(float)frame_size) >
                (((float)out_index/(float)in_index))) {
                if (block_adj==0) {
                    Q_FACTOR++;
		  
                    if (Q_FACTOR>64)
                        Q_FACTOR=64;
                    
                    block_adj= 10;
		}
	    } else if (((float)SMOOTHING /(float)frame_size) <
                (((float)out_index/(float)in_index))) {
                if (block_adj==0) {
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
    }
    
    
    if (SCALE==1) { /* requantise */
        for (blockno=0; blockno<6; blockno++) {
            shift=0;
            for (RSno=1; RSno<64; RSno++) {
                if (RLtable[blockno][RSno][1]==0) {
                    RLtable[blockno][RSno-shift][1]=0;
                    RLtable[blockno][RSno-shift][0]=0;
                    break;
                }
                if (MB_quant==0)
                    quantizer=SLICE_quant+NEW_quant; 
                else
                    quantizer= MB_quant+NEW_quant; 
            
                if (quantizer>31)
                    quantizer=31;
                if (quantizer<1)
                    quantizer=1;
                
                RLtable[blockno][RSno-shift][1] =
                    (SLICE_quant*RLtable[blockno][RSno][1])/(quantizer);
                RLtable[blockno][RSno-shift][0] = RLtable[blockno][RSno][0];
                
                if (RLtable[blockno][RSno-shift][1] == 0) {
                    if (RSno==63) { 
                        RLtable[blockno][RSno][0]=0;
                        break;
                    }
                    RLtable[blockno][RSno+1][0]=RLtable[blockno][RSno][0]+1;
                    shift++;
                }
            }
        }
    }
}


int decodeMacroBlock(int *in_index, int *bit_offset)
{
    int blockno, component, RSno, run, level,size, total_run;
    int stuff, lcode, code;
 
    SHOW_NEXT_N(*in_index, *bit_offset, 11, &stuff);

    while (stuff==0x0f) {
        GET_NEXT_N(in_index, bit_offset, 11, &stuff);
        stuffing++;
        SHOW_NEXT_N(*in_index, *bit_offset, 11, &stuff);
    }

    /* get macro block address increment */
    GET_NEXT_N(in_index, bit_offset, 1, &code);

    if (code!=1) {
        return -1;
    }

    /*get macro block type */
    GET_NEXT_N(in_index, bit_offset, 1, &code);
 
    if (code == 0) {
        /* macroblock_quant */
        GET_NEXT_N(in_index, bit_offset, 1, &code);
        if (code !=1 ) {
            return -1;
	}
        /* get quantizer scale */
        GET_NEXT_N(in_index, bit_offset, 5, &MB_quant);
    }

    component=0;
    RSno=0;

    for (blockno=0; blockno<6; blockno++) {
        if (blockno>3) component++;

        total_run=0;
        for (RSno=0; RSno<64; RSno++) {
            pairs_total++;
            if (RSno==0) {
		/* DC component */
                if (component==0) {
                    /* luminance */
                    /* get dc_lum size */
                    GET_NEXT_N(in_index, bit_offset, 7, &code);
                    run=RLtable[blockno][RSno][0]=0;
                    level=RLtable[blockno][RSno][1]=DC_lum_quick[code][0];
                    size=RLtable[blockno][RSno][2]=DC_lum_quick[code][1];
                    rewindN(in_index,bit_offset,(7-size));
		  
                    if (level !=0) {
                        SHOW_NEXT_N(*in_index, *bit_offset, 1, &code);
                        if (code==1) {
                            GET_NEXT_N(in_index, bit_offset, level, &code);
                            level=RLtable[blockno][RSno][1]=code;
			} else {
                            GET_NEXT_N(in_index, bit_offset, level, &code);
                            level=RLtable[blockno][RSno][1]=(1-((0x1)<<level)+code);
			}
		    }
		} else {
                    /* chrominance */
                    /* get dc_chrom size */
                    GET_NEXT_N(in_index, bit_offset, 8, &code); 
                    run=RLtable[blockno][RSno][0]=0;
                    level=RLtable[blockno][RSno][1]=DC_chrom_quick[code][0]; 
                    size=RLtable[blockno][RSno][2]=DC_chrom_quick[code][1];
                    rewindN(in_index,bit_offset,(8-size));
		  
                    if (level !=0) {
                        SHOW_NEXT_N(*in_index, *bit_offset, 1, &code);
                        if (code==1) {
                            GET_NEXT_N(in_index, bit_offset, level, &code);
                            level=RLtable[blockno][RSno][1]=code;
			} else {
                            GET_NEXT_N(in_index, bit_offset, level, &code);
                            level=RLtable[blockno][RSno][1]=(1-((0x1)<<level)+code);
			}
		    }
		}
	      
	    } else {
		/* AC component */
                GET_NEXT_N(in_index, bit_offset, 9, &code);

                if (code>7) {
                    run=RLtable[blockno][RSno][0]=quick9[code][0];
                    level=RLtable[blockno][RSno][1]=quick9[code][1];
                    size=RLtable[blockno][RSno][2]=quick9[code][2];
                    rewindN(in_index,bit_offset,(9-size));

                    if ((run==0) && (level==0)) { /* EOB */
                        break; /* goto to next block */
		    }
		  
                    if ((run==-1) && (level==-1)) { /* escape sequence */
                        GET_NEXT_N(in_index, bit_offset, 6, &code);
                        run=RLtable[blockno][RSno][0]=code;
                        GET_NEXT_N(in_index, bit_offset, 8, &code);
		      
                        if (code==0) {
                            GET_NEXT_N(in_index, bit_offset, 8, &code);
                            level=RLtable[blockno][RSno][1]=code;
			} else if (code==128) {
                            GET_NEXT_N(in_index, bit_offset, 8, &code);
                            level=RLtable[blockno][RSno][1]=code-256;
                        } else if (code>128) {
                            level=RLtable[blockno][RSno][1]=code-256;
                        } else {
                            level=RLtable[blockno][RSno][1]=code;
                        }
		    }
                    
		} else {
                    code<<=8;
                    GET_NEXT_N(in_index, bit_offset, 8, &lcode);
                    code = ((code | lcode) & 0x7fff);
                    run=RLtable[blockno][RSno][0]=quick15[code][0];
                    level=RLtable[blockno][RSno][1]=quick15[code][1];
                    size=RLtable[blockno][RSno][2]=quick15[code][2];
	
                    rewindN(in_index,bit_offset,(17-size));
		}
	      
                if (run==-2) {
                    exit(1);
                }
	    }
	}
    }
    return 1;
}


void encodeMacroBlock(int *out_index, int *bit_offset)
{
    int blockno, component, RSno, run, level, huffcode, total_run;
    int stuff_loop,quantizer;
    static int block_count;

    /* replicate any MB stuffing */
    for (stuff_loop=0; stuff_loop<stuffing; stuff_loop++) {
        PUT_NEXT_N(out_index, bit_offset, 0x0f, 11);
    }
    /* set macro block address increment to 1 */
    PUT_NEXT_N(out_index, bit_offset, 1, 1);

    /* macro block type */
    if (MB_quant !=0) { /* MB quant type */
        /* write type */
        PUT_NEXT_N(out_index, bit_offset, 1, 2);
        if (SCALE==1) {
            quantizer=(MB_quant+NEW_quant);
            if (quantizer>31) quantizer=31;

            /* write new quantizer */
            PUT_NEXT_N(out_index, bit_offset, quantizer, 5);
            SLICE_quant=MB_quant;
	} else {
            /* write quantizer */
            PUT_NEXT_N(out_index, bit_offset, MB_quant,5);
        }
    } else { /* default quantizer */
        PUT_NEXT_N(out_index, bit_offset, 1, 1);
    }
    
    /* huffman encode macroblock */
  
    component=0;
    RSno=0;

    for (blockno=0; blockno<6; blockno++) {
        if (blockno>3) component++;

        total_run=0;
        for (RSno=0; RSno<64; RSno++) {
            pairs_total++;
            run= RLtable[blockno][RSno][0];
            level= RLtable[blockno][RSno][1];

            total_run+=run+1;
            if (RSno==0) {
                if (abs(level)>255) {
                    if (level<-255) level = -255;
                    if (level>255) level =255;
		}
                
                if (component<1) {
                     /* write Diff DC Catergory table D.12 (lum) */
                    PUT_NEXT_N(out_index, bit_offset,
                        diff_VLC_lum[abs(level)][0],
                        diff_VLC_lum[abs(level)][1]);

                    lum_total+=diff_VLC_lum[abs(level)][1];
		} else {
                    /* write Diff DC Catergory table D.12 (chrom) */
                    PUT_NEXT_N(out_index, bit_offset,
                        diff_VLC_chrom[abs(level)][0],
                        diff_VLC_chrom[abs(level)][1]);
                    chrom_total+=diff_VLC_chrom[abs(level)][1];
		}
	      
                /* write additional code table D.13 */
                PUT_NEXT_N(out_index, bit_offset,
                    diff_DC_add[255+level][0],
                    diff_DC_add[255+level][1]);
                
                if (component<1) 
                    lum_total+=diff_DC_add[255+level][1];
                else
                    chrom_total+=diff_DC_add[255+level][1];
	    } else {
                if (((run==0) && (level== 0)) || (total_run>Q_FACTOR)) { /* EOB */
                    block_count++;
                    PUT_NEXT_N(out_index, bit_offset, 2, 2);
                    if (component<1) 
                        lum_total+=2;
                    else
                        chrom_total+=2;
                    break;
		} else if (run>=32) { /* escape sequence */
                    /* escape code */
                    PUT_NEXT_N(out_index, bit_offset, 1, 6);
                    /* put 6 bit run-length code table D.16 */
                    PUT_NEXT_N(out_index, bit_offset, run, 6);
                    /* put VL level code table D.17 */		  
                    PUT_NEXT_N(out_index, bit_offset,
                        DCT_level[255+level][0],
                        DCT_level[255+level][1]);
                    
                    if (component<1) 
                        lum_total+=12+DCT_level[255+level][1];
                    else
                        chrom_total+=12+DCT_level[255+level][1];		    
                } else if ((abs(level)+1)> huff_maxlevel[run]) {/* escape sequence */
                    /* escape code */
                    PUT_NEXT_N(out_index, bit_offset, 1, 6);
                    /* put 6 bit run-length code table D.16 */
                    PUT_NEXT_N(out_index, bit_offset, run, 6);
                    /* put VL level code table D.17 */
                    PUT_NEXT_N(out_index, bit_offset,
                        DCT_level[255+level][0],
                        DCT_level[255+level][1]);
                    
                    if (component<1) 
                        lum_total+=12+DCT_level[255+level][1];
                    else
                        chrom_total+=12+DCT_level[255+level][1];		       
                } else {
                    huffcode= *(huff_table[run]+(abs(level)));
                    if (level<0) huffcode++;			
                    PUT_NEXT_N(out_index, bit_offset, huffcode,
                        *(huff_bits[run]+(abs(level))));
                    
                    if (component<1) 
                        lum_total+=*(huff_bits[run]+(abs(level)));
                    else
                        chrom_total+=*(huff_bits[run]+(abs(level)));	    
                }  
	    }		  
	}	
    }
}

void processPicture(int *in_index, int *out_index)
{
    int in_offset, out_offset, mcu, temp_ref, pict_type, vbv_delay, code;
    int extra, x_info, dum_off, old_q;

    slice_no = 0;
    stuffing = 0;
    MB_quant = 0;
  
    box_x = 6;
    box_y = 4;
    box_dx = 10;
    box_dy = 10;

    in_offset = 0;
    out_offset = 0;

    *in_index = *in_index+1;

    /* copy temporal reference, picture type, vbv _delay */
    GET_NEXT_N(in_index, &in_offset, 10, &temp_ref);
    GET_NEXT_N(in_index, &in_offset, 3, &pict_type);
    GET_NEXT_N(in_index, &in_offset, 16, &vbv_delay);

    /* write header */
    out_buffer[*out_index]=0;
    out_buffer[*out_index+1]=0;
    out_buffer[*out_index+2]=1;
    out_buffer[*out_index+3]=0;
    *out_index = *out_index+4;
    PUT_NEXT_N(out_index, &out_offset, temp_ref, 10);
    PUT_NEXT_N(out_index, &out_offset, pict_type, 3);
    PUT_NEXT_N(out_index, &out_offset, vbv_delay, 16);

    /* check for extra_bit_picture */
    GET_NEXT_N(in_index, &in_offset, 1, &extra);
    PUT_NEXT_N(out_index, &out_offset, extra, 1);

    while(extra == 1) {
        /* copy extra info field   */
        GET_NEXT_N(in_index, &in_offset, 8, &x_info);
        PUT_NEXT_N(out_index, &out_offset, x_info, 8);

        GET_NEXT_N(in_index, &in_offset, 1, &extra);
        PUT_NEXT_N(out_index, &out_offset, extra, 1);
    }

    /* check for extension and user data */ 
    code = next_start_code(in_index);
    if (code == EXT_START_CODE) {
        copyOtherHeader(in_index, out_index);
    } else {
        *in_index = *in_index - 3;
    }

    code = next_start_code(in_index);
    if (code == USER_START_CODE) {
        copyOtherHeader(in_index, out_index);
    } else {
        *in_index = *in_index - 3;
    }

    no_of_mcus = ((pels_per_line+15)/16)*((no_of_lines+15)/16);

    mcu = 0;
    in_offset = 0;
 
    while (mcu < no_of_mcus) {
        /* check for slice header */
        stuffing=0;
        MB_quant=0;
       
        if (in_offset!=0) 
            *in_index=*in_index+1;
        
        SHOW_NEXT_N(*in_index, 0, 16, &code);

        if (code == 0) {
            *in_index = *in_index + 2;
            while (code==0) {
                dum_off=0;
                GET_NEXT_N(in_index, &dum_off, 8, &code);
	    }

            if (code ==0x01) {
                *in_index=*in_index-3;
                copySliceHeader(in_index,&in_offset,out_index,&out_offset);
	    } else {
                *in_index=*in_index-3;
                if (in_offset!=0)
                    *in_index=*in_index-1;
	    }
	} else if (in_offset!=0)
            *in_index=*in_index-1;

        if (decodeMacroBlock(in_index,&in_offset)==-1) {
            // Error
            return;
        }
      
        if (Q_FACTOR<63) 
            old_q=Q_FACTOR;
        
        if ((mcu%((pels_per_line+15)/16)>box_y) &&
            (mcu%((pels_per_line+15)/16)<(box_y+box_dy)) &&
            (mcu/((pels_per_line+15)/16)>box_x) &&
            (mcu/((pels_per_line+15)/16)<(box_x+box_dx)))
            Q_FACTOR=63;
        else
            Q_FACTOR=old_q;
        
        mcu++;
        
        filterMacroBlock(*in_index, *out_index);
        encodeMacroBlock(out_index,&out_offset);
    }
    
    if (out_offset != 0)
        *out_index = *out_index+1;
}


int checkInput(int i) 
{
    int inout;
    int head_size;
    int in_index, out_index, in_offset, out_offset;

    /* Next line was "head_size = sizeof(head_pdu) - 1" */
    head_size = ((sizeof(short) + sizeof(long)) * 2) - 1;
    in_index = 0;
    out_index = 0;
    in_offset = out_offset = 0;
    pict_number = 0;
  
    /* clear out buffer */
    bzero(out_buffer,MAX_BUFFER);

    switch (ntohs(*((short *)in_buffer))) {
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

	if ((MONO==1) || (SCALE==1) || (SINCLAIR==1) || (Q_FACTOR<63) ||
	    (SMOOTHING>0)) {
	    processPicture(&in_index,&out_index);
	    inout = out_index+1;
        } else {	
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

// The real "start" routine
int InCase(int i, int mono, int sinc, int scal, int new_q, 
           int smoo, int q_fac)
{
    PRIMED = 1;

    MONO = mono;
    SINCLAIR = sinc;
    SCALE = scal;
    NEW_quant = new_q;
    SMOOTHING = smoo;
    Q_FACTOR = q_fac;

#if 0
    // Defaults
    SINCLAIR = 0;
    Q_FACTOR = 63;
    SCALE = 0;
    SMOOTHING = 0;
    MONO = 0;


    // Convert to Monochrome
    // MONO = 1;

    // Use SINCLAIR
    // SINCLAIR = 1;
    
    // Re-Quantize
    // SCALE = 1;
    // NEW_quant = 31;             /* Somewhere between 1-31 */

    // Smoothing (0-20000)
    // SMOOTHING = 10000;

    // Use Low Pass
    // Change the Q-Factor (1-63)
    // Q_FACTOR = 10;
#endif
    
    return checkInput(i);
}
