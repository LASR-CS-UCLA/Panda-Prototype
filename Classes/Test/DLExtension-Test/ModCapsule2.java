import ants.*;

public class ModCapsule2
    extends mCapsule
{
    final private static byte[] MID = findMID("ModCapsule2");
    protected byte[] mid() { return MID; }

    public static byte[] getMID() {
        return MID;
    }

    final private static byte[] PID = findPID("ModCapsule2");
    protected byte[] pid() { return PID; }

    public int length() {
        return super.length() + Xdr.BOOLEAN;
    }
  
    public Xdr encode() {
        Xdr xdr = super.encode();
        xdr.PUT(true);

        return xdr;
    }

    public Xdr decode() {
        Xdr xdr = super.decode();
        xdr.BOOLEAN();
 
        return xdr;
    }

    public void doit() {
        System.out.println("ModCapsule2 class loaded and running!!!!!!!");
    }
  
    public boolean evaluate(Node n) {
        return true;
    }
  
    public ModCapsule2() { }

    public ModCapsule2(short sa, short da, int na, ByteArray d) {
        super(sa, da, na, d);
    }
}

