/* DISCLAIMER: Lancaster University, 1995 
 * Author: N J Yeadon, njy@comp.lancs.ac.uk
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



#include <stdio.h>
#include <fcntl.h>
#include <string.h>
#include <sys/time.h>
  

#undef DEBUG

build_table()
{


  int run,code,level,size,fill,limit, no_codes;

  /* fill tables with not allowed markers (run=-2) */
  for (fill=0; fill<=255; fill++)
   quick9[fill].run=-2;
  
  for (fill=0; fill<=32767; fill++)
   quick15[fill].run=-2;
  
  
  for (run=0;run<32;run++)
    {
     
      for (level=1; level<huff_maxlevel[run]; level++)
	{
	  size = *(huff_bits[run]+level);
	  if (size>9) {
	    /* positive level codes */
	    code = *(huff_table[run]+level);
	    code<<=17-size;
	    
	    limit = (code | (0x7fff>>(size-2)));
#ifdef DEBUG
	   printf ("15code %x to limit %x with run %d level %d size %d\n",code,limit,run,level,size);	
#endif
	    
	    for (fill=code; fill<=limit;fill++)
	      {
		no_codes++;

		quick15[fill].run=run;
		quick15[fill].level=level;
		quick15[fill].length=size; 
	      }
	    
	    /* negative level codes */
	    code = *(huff_table[run]+level);
	    code++;
	    code<<=17-size;
	     limit =(code | (0x7fff>>(size-2)));
#ifdef DEBUG
	     printf ("15code %x to limit %x with run %d level %d size %d\n",code,limit,run,-level,size);	
#endif	    
	    for (fill=code; fill<=limit;fill++)
	      {
		no_codes++;

		quick15[fill].run=run;
		quick15[fill].level=-level;
		quick15[fill].length=size; 
	      }
	     

	  }
	  else
	    {
	      /* positive level codes */
	      code= *(huff_table[run]+level);
	      code<<= 9-size;
	      limit=(code | (0x1ff>>size));
#ifdef DEBUG	      
	     
	      printf ("9code %x to limit %x with run %d level %d size %d\n",code,limit,run,level,size);	
#endif
	      for (fill=code; fill<=limit; fill++)
		{
		  no_codes++;

		  quick9[fill].run=run;
		  quick9[fill].level=level;
		  quick9[fill].length=size; 
		}

	      /* negative level codes */
	      code= *(huff_table[run]+level);
	      code++;
	      code<<= 9-size;
	      limit=(code | (0x1ff>>size));
#ifdef DEBUG
	     printf ("9code %x to limit %x with run %d level %d size %d\n",code,limit,run,-level,size);	
#endif
	      for (fill=code; fill<=limit; fill++)
		{
		  no_codes++;
		  quick9[fill].run=run;
		  quick9[fill].level=-level;
		  quick9[fill].length=size; 
		}
	    }
	}
    }
  /*put in EOB  (run=0, level=0)*/
  size = 2;
  code = 0x100;
  limit=(code | (0x1ff>>size));
  run=0;
  level=0;
#ifdef DEBUG
	      printf ("EOB:code %x to limit%x with run %d level %d size %d\n",code,limit,run,level,size);	
#endif
  for (fill=code; fill<=limit; fill++)
    {
      no_codes++;

      quick9[fill].run=run;
      quick9[fill].level=level;
      quick9[fill].length=size; 
    }
  
  /* put in escape code */
  size=6;
  code= 0x08;
  limit=(code | (0x1ff>>size));
  run= -1;
  level= -1;
#ifdef DEBUG
	      printf ("escape:code %x to limit%x with run %d level %d size %d\n",code,limit,run,level,size);		
#endif
  for (fill=code; fill<=limit; fill++)
    {
      no_codes++;

      quick9[fill].run=run;
      quick9[fill].level=level;
      quick9[fill].length=size; 
    }

#ifdef DEBUG
  printf ("done codes %d\n", no_codes);
  printf("run %d, level %d length %d\n",quick9[0x100].run,quick9[0x100].level,quick9[0x100].length);
  printf("run %d, level %d length %d\n",quick9[0x1e].run,quick9[0x1e].level,quick9[0x1e].length);
  printf("run %d, level %d length %d\n",quick15[0x36].run,quick15[0x36].level,quick15[0x36].length);
  printf("run %d, level %d length %d\n",quick15[0x66].run,quick15[0x66].level,quick15[0x66].length);
  printf("run %d, level %d length %d\n",quick15[0x0800].run,quick15[0x800].level,quick15[0x800].length);
#endif
  
}
/*

main()
{
build_table();
}

*/

