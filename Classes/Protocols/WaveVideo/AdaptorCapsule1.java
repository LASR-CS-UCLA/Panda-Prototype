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
      

      
        System.out.println("Running WaveVideo.AdaptorCapsule1");

	data.getBytes(0,buf,0,4);
	System.out.println("Frame #: " + sequenceNumber(buf));
	if(isColor(buf)) System.out.println("Color");
	
	else System.out.println("B/W");
	if(isIFrame(buf)) System.out.println("I Frame");
	else System.out.println("Delta");
	if(((sequenceNumber(buf) % 2) == 0) &&!isIFrame(buf)) return new ByteArray(0);
	

	
	
        return data;
    }
    
public  boolean isColor(byte tag[]) {
  if((tag[2] & 0x03)>0) return true;
  else return false;
}

public  boolean isIFrame(byte tag[]) {
  if((tag[0] & 0x80)>0) return true;
  else return false;
}

public int sequenceNumber(byte tag[]) {
  return (int) tag[3];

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


