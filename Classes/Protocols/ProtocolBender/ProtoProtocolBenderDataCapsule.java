package FMG.Panda.Protocols.ProtocolBender;

import FMG.Panda.*;
import java.util.*;
import ants.*;

public class ProtoProtocolBenderDataCapsule
    extends PandaDataCapsule
{
    final private static byte[] MID = findMID("FMG.Panda.Protocols.ProtocolBender.ProtoProtocolBenderDataCapsule");
    protected byte[] mid() { return MID; }
    
    final private static byte[] PID = findPID("FMG.Panda.Protocols.ProtocolBender.ProtoProtocolBenderDataCapsule");
    protected byte[] pid() { return PID; }
  
    public int length() {
        return super.length();
    }

  
    public Xdr encode() {
        return super.encode();
    }

    
    public Xdr decode() {
        return super.decode();
    }

    
    public ByteArray runAdaptorNumber(ByteArray data, int adaptorNum) {
        PandaAdaptorCapsule aCap;
        
        switch (adaptorNum) {
        case 1:
            aCap = new AdaptorCapsule1(data, theNode);
            break;
        default:
            return data;
        }
        
        aCap.runAdaptor();
        data = aCap.getData();
        return data;
    }

    public ProtoProtocolBenderDataCapsule() { }

    public ProtoProtocolBenderDataCapsule(int destAntsAddr,
        short destAntsPort,
        int srcAntsAddr,
        short srcAntsPort,
        String destIPAddr,
        int destIPPort,
        String srcIPAddr,
        int srcIPPort,
        String SID,
        int planning,
        boolean fromPA,
        ByteArray data) {

        super(destAntsAddr,
            destAntsPort,
            srcAntsAddr,
            srcAntsPort,
            destIPAddr,
            destIPPort,
            srcIPAddr,
            srcIPPort,
            SID,
            planning,
            fromPA,
            data);
    }
    
}

