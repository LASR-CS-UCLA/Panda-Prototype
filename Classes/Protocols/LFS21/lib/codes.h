/* Macros for picture code type. */

#define I_TYPE 1
#define P_TYPE 2
#define B_TYPE 3

/* Start codes. */

#define SEQ_END_CODE 0xb7
#define SEQ_START_CODE 0xb3
#define GOP_START_CODE 0xb8
#define PICTURE_START_CODE 0x00
#define SLICE_MIN_START_CODE 0x01
#define SLICE_MAX_START_CODE 0xaf
#define EXT_START_CODE 0xb5
#define USER_START_CODE 0xb2

#define SOF 0xc0 /* Baseline DCT */
#define SOI 0xd8
#define EOI 0xd9
#define SOS 0xda
#define DQT 0xdb
#define DHT 0xc4
#define DNL 0xdc
#define DRI 0xdd
#define DHP 0xde
#define COM 0xfe

/* structures for use in conversion etc */


