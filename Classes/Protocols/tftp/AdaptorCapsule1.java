package FMG.Panda.Protocols.tftp;

import FMG.Panda.*;
import ants.*;

public class AdaptorCapsule1 
    extends PandaAdaptorCapsule
{
    final private static byte[] MID = 
    findMID("FMG.Panda.Protocols.tftp.AdaptorCapsule1");
    protected byte[] mid() { return MID; }

    final private static byte[] PID = 
    findPID("FMG.Panda.Protocols.tftp.AdaptorCapsule1");
    protected byte[] pid() { return PID; }

    public ByteArray adapt() {
        // Do Nothing
        System.out.println("Running tftp.AdaptorCapsule1");
        return data;
    }
    
    public AdaptorCapsule1(Node n) { super(n); };
    public AdaptorCapsule1(ByteArray D, Node n) { super(D, n); }
}


