import ants.*;

public class ModCapsule
    extends mCapsule
{
    final private static byte[] MID = findMID("ModCapsule");
    protected byte[] mid() { return MID; }
    public static byte[] getMID() { return MID; }

    final private static byte[] PID = findPID("ModCapsule");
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
        System.out.println("ModCapsule class loaded and running!!!!!!!");
    }
  
    public boolean evaluate(Node n) {
        return true;
    }
  
    public ModCapsule() { }

    public ModCapsule(short sa, short da, int na, ByteArray d) {
        super(sa, da, na, d);
    }
}

