package FMG.Panda.Protocols.LFS21;

import FMG.Panda.*;
import ants.*;

public class AdaptorCapsule2
    extends PandaAdaptorCapsule
{

    static {
        System.out.println("Calling loadLibrary for LFSfilt");
        System.loadLibrary("LFSfilt");
    }
    
    final private static byte[] MID = 
    findMID("FMG.Panda.Protocols.LFS21.AdaptorCapsule2");
    protected byte[] mid() { return MID; }

    final private static byte[] PID = 
    findPID("FMG.Panda.Protocols.LFS21.AdaptorCapsule2");
    protected byte[] pid() { return PID; }

    public native byte[] nativeAdapt(byte[] theData);

    public ByteArray adapt() {
        byte[] inData = data.toBytes();
        byte[] outData;
        
        outData = nativeAdapt(inData);

        data = new ByteArray(outData);

        return data;
    }
    
    public AdaptorCapsule2(Node n) { super(n); };
    public AdaptorCapsule2(ByteArray D, Node n) { super(D, n); }
}


