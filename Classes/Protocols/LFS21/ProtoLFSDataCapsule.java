package FMG.Panda.Protocols.LFS21;

import FMG.Panda.*;
import java.util.*;
import ants.*;

 /**
  * Capsule is same as PAC or calls PAC from the Node
  * All adapeters are in Capsule
  */

public class ProtoLFSDataCapsule
    extends PandaDataCapsule
{
    final private static byte[] MID = findMID("FMG.Panda.Protocols.LFS21.ProtoLFSDataCapsule");
    protected byte[] mid() { return MID; }
    
    final private static byte[] PID = findPID("FMG.Panda.Protocols.LFS21.ProtoLFSDataCapsule");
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
	AdaptorCapsule2 mpegCap;

        
    /*
     * Convert to Monochrome
     * MONO = 1;
     *
     * Use SINCLAIR
     * SINCLAIR = 1;
     *
     * Re-Quantize
     * SCALE = 1;
     * NEW_quant = 31;             ( Somewhere between 1-31 )
     *
     * Smoothing (0-20000)
     * SMOOTHING = 10000;
     *
     * Use Low Pass
     * Change the Q-Factor (1-63)
     * Q_FACTOR = 8;
     */

        switch (adaptorNum) {
        case 0:
            aCap = new PandaAdaptorCapsule(data, theNode);
            break;
        case 1:
            aCap = new AdaptorCapsule1(data, theNode);
            break;
        case 2:
	    // Mono - Works well
            aCap = new AdaptorCapsule2(data, theNode);
	    mpegCap = (AdaptorCapsule2) aCap;
	    mpegCap.MONO = 1;
            break;
        case 3:
	    // Sinclair - Works well
            aCap = new AdaptorCapsule2(data, theNode);
	    mpegCap = (AdaptorCapsule2) aCap;
	    mpegCap.SINCLAIR = 1;
            break;
        case 4:
	    // Re-Quantize / Scaling
            aCap = new AdaptorCapsule2(data, theNode);
	    mpegCap = (AdaptorCapsule2) aCap;
	    mpegCap.SCALE = 1;
	    mpegCap.NEW_quant = 2;
        case 5:
	    // Smoothing
            aCap = new AdaptorCapsule2(data, theNode);
	    mpegCap = (AdaptorCapsule2) aCap;
	    mpegCap.SMOOTHING = 10000;
            break;
        case 6:
	    // Low Pass - Works well
            aCap = new AdaptorCapsule2(data, theNode);
	    mpegCap = (AdaptorCapsule2) aCap;
	    mpegCap.Q_FACTOR = 4;
            break;
        case 7:
            // Low Pass with B&W conversion
            aCap = new AdaptorCapsule2(data, theNode);
	    mpegCap = (AdaptorCapsule2) aCap;
	    mpegCap.MONO = 1;
	    mpegCap.Q_FACTOR = 4;
            break;
            
        default:
            aCap = new PandaAdaptorCapsule(data, theNode);
            break;
        }
        
        aCap.runAdaptor();
        data = aCap.getData();
        return data;
    }

    public ProtoLFSDataCapsule() { }

    public ProtoLFSDataCapsule(int destAntsAddr,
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

