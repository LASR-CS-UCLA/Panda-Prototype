import ants.*;


public class PingCapsule
    extends DataCapsule
{
    final private static byte[] MID = findMID("PingCapsule");
    protected byte[] mid() { return MID; }
    
    final private static byte[] PID = findPID("PingCapsule");
    protected byte[] pid() { return PID; }
    
    public boolean ping = false;
    
    public int length() {
        return super.length() + Xdr.BOOLEAN;
    }
    
    public Xdr encode() {
        Xdr xdr = super.encode();
        xdr.PUT(ping);
        
        return xdr;
    }
    
    public Xdr decode() {
        Xdr xdr = super.decode();
        ping = xdr.BOOLEAN();
        
        return xdr;
    }
    
    
    public boolean evaluate(Node n) {
        Class cl;
        
        if (n.getAddress() != getDst()) {
            System.out.println("PingCapsule Evaluating, not at destination");
            return n.routeForNode(this, getDst());
        }
        
        System.out.println("PingCapsule Evaluating at destination");
        
        cl = getClassByMethodID(getData(), n);
        
        if (cl == null) {
            System.out.println("Class not loaded, but it should be...");
            return false;
        }
        
        try {
            mCapsule modcap = (mCapsule) cl.newInstance();
            modcap.doit();
        } catch (Exception e) {
            System.out.println(e);
            e.printStackTrace();
        }
        
        return true;
    }
    
    public Class getClassByMethodID(ByteArray midBA, Node n) {
        Class extClass, cl;
        Extension ext;
        int extNum;
        Object[] lookupMethArgs;
        Class[] lookupMethArgsType;
        
        extNum = Extension.findNamedExtension("FMG.Panda.DLExtension");
        ext = n.getExtension(extNum);
        
        extClass = ext.getClass();
        lookupMethArgsType = new Class[1];
        lookupMethArgsType[0] = midBA.getClass();
        
        try {
            java.lang.reflect.Method lookupMeth = (java.lang.reflect.Method)
                extClass.getMethod("lookupMethodID", lookupMethArgsType);
            
            lookupMethArgs = new Object[1];
            lookupMethArgs[0] = midBA;
            cl = (Class) lookupMeth.invoke((Object) ext, lookupMethArgs);
        } catch (Exception e) {
            cl = null;
            System.out.println(e);
            e.printStackTrace();
        }

        return cl;
    }
    
    public PingCapsule() { }
    
    public PingCapsule(short sa, short da, int na, ByteArray d) {
        super(sa, da, na, d);
    }
}

