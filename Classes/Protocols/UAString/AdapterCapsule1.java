package FMG.Panda.Protocols.UAString;

import FMG.Panda.*;
import ants.*;

public class AdapterCapsule1 
    extends PandaAdaptorCapsule
{
    final private static byte[] MID = 
    findMID("FMG.Panda.Protocols.UAString.AdapterCapsule1");
    protected byte[] mid() { return MID; }

    final private static byte[] PID = 
    findPID("FMG.Panda.Protocols.UAString.AdapterCapsule1");
    protected byte[] pid() { return PID; }

    public ByteArray adapt() {
        
        //Adapter must do something more sophisticated than this
        for(int i=0; i<data.length();i++) {
            data.setByte(i,(byte)(data.getByte(i)+1));
        }
        return data;
    }
    
    public AdapterCapsule1(Node n) { super(n); };
    public AdapterCapsule1(ByteArray D, Node n) { super(D, n); }
}


