#ifndef _filter_agent_h
#define _filter_agent_h

#define MAX_BUFFER 65535
#define MAX_STREAMS 50

/* input and ouput buffers */
unsigned char in_buffer[MAX_BUFFER], out_buffer[MAX_BUFFER],
              seq_buffer[MAX_BUFFER],gop_buffer[MAX_BUFFER];

typedef struct head_pdu {
  u_short	header;		/* set to one of the above defined types */ 
  u_short	pad;		/* for byte alignment, set to zero for now */
  u_long	seqNum;		/* packet sequence number */
  u_long	stamp;		/* timestamp gettimeofday() */
} head_pdu;

struct RLentry {
  int run;
  int level;
  int length;
};

struct quicky {
  int run;
  int level;
  int length;
};

#ifdef __cplusplus
extern "C" {
#endif
    int InCase(int);
#ifdef __cplusplus
}
#endif

#endif
