package FMG.Panda;

import java.util.*;
import ants.*;

 /**
  * Capsule is same as PAC or calls PAC from the Node
  * All adapeters are in Capsule
  */

public class DATACapsule
    extends PandaDataCapsule
{
    final private static byte[] MID = findMID("FMG.Panda.DATACapsule");
    protected byte[] mid() { return MID; }
    
    final private static byte[] PID = findPID("FMG.Panda.DATACapsule");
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

    
    public ByteArray Adaptate(ByteArray data, int adapter, int flag) {
        PandaAdaptorCapsule aCap = new PandaAdaptorCapsule(data);
        
        if (flag == 0) { 
            switch(adapter) {
            case 0:
                break;
            case 1:
                aCap = new AdapterCapsule1(data);
                break;
            case 2:
                aCap = new AdapterCapsule2(data);
                break;
            case 3:
                aCap = new AdapterCapsule3(data);
                break;
            }
        } else {
            switch(adapter) {
            case 0:
                break;
            case 1:
                aCap = new AdapterCapsule4(data);
                break;
            case 2:
                aCap = new AdapterCapsule5(data);
                break;
            case 3:
                aCap = new AdapterCapsule6(data);
                break;
            }
        }
    
        aCap.runAdaptor();
        data = aCap.getData();
        return data;
    }

    public DATACapsule() { }

    public DATACapsule(int destAntsAddr,
        short destAntsPort,
        int srcAntsAddr,
        short srcAntsPort,
        String destIPAddr,
        int destIPPort,
        String srcIPAddr,
        int srcIPPort,
        String SID,
        int planning,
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
            data);
    }
    
}

