package FMG.Panda.Protocols.WaveVideo;

import FMG.Panda.*;
import ants.*;
import java.util.*;

public class AdaptorCapsule1 
    extends PandaAdaptorCapsule
{
  byte buf[] = new byte[4];
  final private static byte[] MID = 
    findMID("FMG.Panda.Protocols.WaveVideo.AdaptorCapsule1");
    protected byte[] mid() { return MID; }

    final private static byte[] PID = 
    findPID("FMG.Panda.Protocols.WaveVideo.AdaptorCapsule1");
    protected byte[] pid() { return PID; }

  public ByteArray adapt() {
    String plan = (String) theNode.getCache().get("WV");
    System.out.println("got plan " + plan);
      
  	data.getBytes(0,buf,0,4);
/*
	System.out.println("Frame #    : " + sequenceNumber(buf));
	System.out.println("Color      : " + getColorTag(buf));
	System.out.println("Frame Type : " + (isIFrame(buf) ? "I-Frame" : "D-Frame"));
	System.out.println("Depth      : " + getDepth(buf));
	System.out.println("Direction  : " + getDirection(buf));
*/
	
//	if(getDepth(buf) <2 || getDirection(buf) > 0 )       {System.out.println("************** DROPPING " + getDepth(buf) + "***************");  return new ByteArray(0);}

    if(plan!=null) {
      if(plan.equals("bw")) if(isColor(buf)) return new ByteArray(0);	
      if(plan.equals("depth")) if(getDepth(buf) < 3) return new ByteArray(0);	
    }
	return data;
	

    }
    
public boolean isColor(byte tag[]) {
  if((tag[2] & 0x03)>0) return true;
  else return false;
}
	
/**********************************************************************
** getColorTag **
*****************/
/**
** getColorTag returns the String tag associated with the Color code 
** tag in the wavelet packet.
**/

        public String getColorTag(byte tag[]) {
	  switch ((int) (tag[2] & 0x03)) {
	  case 0: 
	    return new String("Black and White");
	  case 1:
	    return new String("Cb");
	  case 2:
	    return new String("Cr");
	  default:
	    return new String("Error!");
	  }
	}



public  boolean isIFrame(byte tag[]) {
  if((tag[0] & 0x80)>0) return true;
  else return false;
}

public int sequenceNumber(byte tag[]) {
  return (int) tag[3];
}

public int getDepth(byte tag[]) {
return (int) ((tag[0] & 0x38) >> 3);

}

  public int getDirection (byte tag[]) {
    int tmp = (int) (tag[1] << 8) + (int) tag[2];
    return (int) (0x03 & (tmp >> (2*getDepth(tag))));
  }
  

    public AdaptorCapsule1(Node n) { super(n); };
    public AdaptorCapsule1(ByteArray D, Node n) { super(D, n); }

   public static String printableByteArray(byte[] bytes, int first, int last) {
      StringBuffer sb = new StringBuffer(last - first + 1);
      for (int i=first; i<=last; i++) {
         sb.append(printableByte(bytes[i]));
	 sb.append(" ");
       }
      return sb.toString();
   }

   public static StringBuffer printableByte(byte buf) {
    char newbuf[] = new char[2];
    StringBuffer result = new StringBuffer();
     newbuf[0] = (char) ((buf >> 4) & 0xf);
     newbuf[1] = (char) (buf & 0xf);
    result.append("0x");
    for(int i = 0;i<2;i++) {

    if(newbuf[i] >= 10) 
      result.append((char) ('a' + (newbuf[i]-10)));
    else
      result.append((char) ('0' + newbuf[i]));
  }
   
     return result;
     
   }  
   


}


