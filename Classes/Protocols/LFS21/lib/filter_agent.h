#ifndef _filter_agent_h
#define _filter_agent_h

#define MAX_BUFFER 65535
/* input and ouput buffers */
unsigned char in_buffer[MAX_BUFFER], out_buffer[MAX_BUFFER], \
             /* for join requests */ 
              seq_buffer[MAX_BUFFER],gop_buffer[MAX_BUFFER];

#ifdef __cplusplus
extern "C" {
#endif
    int InCase(int);
#ifdef __cplusplus
}
#endif

#endif
