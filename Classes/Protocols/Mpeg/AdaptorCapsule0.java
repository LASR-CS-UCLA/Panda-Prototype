package FMG.Panda.Protocols.Mpeg;

import FMG.Panda.*;
import ants.*;

public class AdaptorCapsule0 
    extends PandaAdaptorCapsule
{
    final private static byte[] MID = 
    findMID("FMG.Panda.Protocols.Mpeg.AdaptorCapsule0");
    protected byte[] mid() { return MID; }

    final private static byte[] PID = 
    findPID("FMG.Panda.Protocols.Mpeg.AdaptorCapsule0");
    protected byte[] pid() { return PID; }

    public ByteArray adapt() {
		//System.out.println("Adaptor0 running");	

        // Do Nothing
        return data;
    }
    
    public AdaptorCapsule0(Node n) { super(n); };
    public AdaptorCapsule0(ByteArray D, Node n) { super(D, n); }
}


