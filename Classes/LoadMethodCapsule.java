package FMG.Panda;

import ants.*;

public class LoadMethodCapsule
    extends DataCapsule
{
    final private static byte[] MID = findMID("FMG.Panda.LoadMethodCapsule");
    protected byte[] mid() { return MID; }
    
    final private static byte[] PID = findPID("FMG.Panda.LoadMethodCapsule");
    protected byte[] pid() { return PID; }
    
    public boolean methLoaded = false;
    public boolean ack = false;
    public int ackSrc = 0;
    
    public int length() {
        return super.length() + Xdr.BOOLEAN + Xdr.BOOLEAN + Xdr.INT;
    }
    
    public Xdr encode() {
        Xdr xdr = super.encode();
        xdr.PUT(methLoaded);
        xdr.PUT(ack);
        xdr.PUT(ackSrc);
        
        return xdr;
    }
    
    public Xdr decode() {
        Xdr xdr = super.decode();
        methLoaded = xdr.BOOLEAN();
        ack = xdr.BOOLEAN();
        ackSrc = xdr.INT();
        
        return xdr;
    }
    
    
    public boolean evaluate(Node n) {
        
        if (n.getAddress() != getDst()) {
            return n.routeForNode(this, getDst());
        }
        
        if (ack)
            return n.deliverToApp(this, spt);
        
        Class extClass, cl;
        Extension ext;
        int extNum;
        Object[] loadMethArgs;
        Class[] loadMethArgsType;
        
        extNum = Extension.findNamedExtension("FMG.Panda.DLExtension");
        ext = n.getExtension(extNum);
        extClass = ext.getClass();
        
        loadMethArgs = new Object[2];
        loadMethArgsType = new Class[2];
        loadMethArgsType[0] = getData().getClass();
        loadMethArgsType[1] = Integer.TYPE;
        
        try {
            java.lang.reflect.Method loadMeth =(java.lang.reflect.Method)
                extClass.getMethod("loadMethodID", loadMethArgsType);
            
            loadMethArgs[0] = getData();
            loadMethArgs[1] = new Integer(getSrc());
            cl = (Class) loadMeth.invoke((Object) ext, loadMethArgs);
            
        } catch (Exception e) {
            cl = null;
            System.out.println(e);
            e.printStackTrace();
        }
        
        // ACK the sender
        ack = true;
        if (cl == null) {
            // Method not loaded
            methLoaded = false;
        } else {
            methLoaded = true;
        }
        setDst(getSrc());
        ackSrc = n.getAddress();
        return n.routeForNode(this, getDst());
    }
    
    public LoadMethodCapsule() { }
    
    public LoadMethodCapsule(short sa, short da, int na, ByteArray d) {
        super(sa, da, na, d);
    }
}
