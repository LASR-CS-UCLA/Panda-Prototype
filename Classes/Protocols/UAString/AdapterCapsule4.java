package FMG.Panda.Protocols.UAString;

import FMG.Panda.*;
import ants.*;

public class AdapterCapsule4
    extends PandaAdaptorCapsule
{
    final private static byte[] MID = 
    findMID("FMG.Panda.Protocols.UAString.AdapterCapsule4");
    protected byte[] mid() { return MID; }

    final private static byte[] PID = 
    findPID("FMG.Panda.Protocols.UAString.AdapterCapsule4");
    protected byte[] pid() { return PID; }

    public ByteArray adapt() {
        ByteArray D = data;
        
        //Adapter must do something more sophisticated than this
        for(int i=0; i<D.length();i++) {
            data.setByte(i,(byte)(data.getByte(i)-1));
        }
        return data;
    }
    
    public AdapterCapsule4(Node n) { super(n); };
    public AdapterCapsule4(ByteArray D, Node n) { super(D, n); }
}


