import ants.*;

public class mCapsule
    extends DataCapsule
{
    final private static byte[] MID = findMID("mCapsule");
    protected byte[] mid() { return MID; }

    public static byte[] getMID() {
        return MID;
    }

    final private static byte[] PID = findPID("mCapsule");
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
        System.out.println("mCapsule doit()");
    }
  
    public boolean evaluate(Node n) {
        return true;
    }
  
    public mCapsule() { }

    public mCapsule(short sa, short da, int na, ByteArray d) {
        super(sa, da, na, d);
    }
}

