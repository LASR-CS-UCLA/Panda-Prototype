package FMG.Panda;

import ants.*;

public class AdapterCapsule3
extends Capsule
{
  final private static byte[] MID = 
  findMID("FMG.Panda.AdapterCapsule3");
  protected byte[] mid() { return MID; }

  final private static byte[] PID = 
  findPID("FMG.Panda.AdapterCapsule3");
  protected byte[] pid() { return PID; }

  public ByteArray data;
  Integer c=new Integer(0);

  public ByteArray getData() { return data;}

  protected ByteArray adaptate(ByteArray D) {
    //Adapter must do something more sophisticated than this
    for(int i=0; i<D.length();i++) {
      D.setByte(i,(byte)(D.getByte(i)+10));
    }
    return D;
  }
  protected ByteArray un_adaptate(ByteArray D) {
    //Adapter must do something more sophisticated than this
    for(int i=0; i<D.length();i++) {
      D.setByte(i,(byte)(D.getByte(i)-10));
    }
    return D;
  }
  public boolean evaluate(Node n) {return true;}

  public AdapterCapsule3(){};
  public AdapterCapsule3(ByteArray D, int flag) {
    if(flag==0) data=adaptate(D); else data=un_adaptate(D);
  }
}


