package FMG.Panda.Protocols.LFS21;

import FMG.Panda.*;
import ants.*;

public class AdaptorCapsule2
    extends PandaAdaptorCapsule
{

// Contains the entry point to MPEG adaptor written in C
// All other adaptors refer to this

    public int MONO = 0;
    public int SINCLAIR = 0;
    public int SCALE = 0;
    public int NEW_quant = 31;
    public int SMOOTHING = 0;
    public int Q_FACTOR = 63;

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


    /*
     * Default values for nativeAdapt() (function InCase() in C code)
     * MONO = 0;
     * SINCLAIR = 0;
     * SCALE = 0;
     * NEW_quant = 31;
     * SMOOTHING = 0;
     * Q_FACTOR = 63;
     * nativeAdapt(inData, 0, 0, 0, 31, 0, 63);
     *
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

    public native byte[] nativeAdapt(byte[] theData, 
        int mono, int sinc, int scal, int new_q, int smoo, int q_fac);

    public ByteArray adapt() {
        byte[] inData = data.toBytes();
        byte[] outData;
        
        outData = nativeAdapt(inData, MONO, SINCLAIR, SCALE, NEW_quant,
	                      SMOOTHING, Q_FACTOR);

        data = new ByteArray(outData);

        return data;
    }
    
    public AdaptorCapsule2(Node n) { super(n); };
    public AdaptorCapsule2(ByteArray D, Node n) { super(D, n); }
}
