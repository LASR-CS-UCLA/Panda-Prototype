package FMG.Panda.Protocols.UAString;

import FMG.Panda.*;
import java.util.*;
import ants.*;

 /**
  * Capsule is same as PAC or calls PAC from the Node
  * All adapeters are in Capsule
  */

public class Protocol1DataCapsule
    extends PandaDataCapsule
{
    final private static byte[] MID = findMID("FMG.Panda.Protocols.UAString.Protocol1DataCapsule");
    protected byte[] mid() { return MID; }
    
    final private static byte[] PID = findPID("FMG.Panda.Protocols.UAString.Protocol1DataCapsule");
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
        case 0:
            aCap = new PandaAdaptorCapsule(data, theNode);
            break;
        case 1:
            aCap = new AdapterCapsule1(data, theNode);
            break;
        case 2:
            aCap = new AdapterCapsule2(data, theNode);
            break;
        case 3:
            aCap = new AdapterCapsule3(data, theNode);
            break;

        case 4:
            aCap = new AdapterCapsule4(data, theNode);
            break;
        case 5:
            aCap = new AdapterCapsule5(data, theNode);
            break;
        case 6:
            aCap = new AdapterCapsule6(data, theNode);
            break;

        default:
            aCap = new PandaAdaptorCapsule(data, theNode);
            break;
        }
        
        aCap.runAdaptor();
        data = aCap.getData();
        return data;
    }

    public Protocol1DataCapsule() { }

    public Protocol1DataCapsule(int destAntsAddr,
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

