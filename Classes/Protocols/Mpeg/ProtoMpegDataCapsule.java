package FMG.Panda.Protocols.Mpeg;

import FMG.Panda.*;
import java.util.*;
import ants.*;

public class ProtoMpegDataCapsule
	extends PandaDataCapsule
{
	final private static byte[] MID = findMID("FMG.Panda.Protocols.Mpeg.ProtoMpegDataCapsule");
	protected byte[] mid() { return MID; }
	
	final private static byte[] PID = findPID("FMG.Panda.Protocols.Mpeg.ProtoMpegDataCapsule");
	protected byte[] pid() { return PID; }

/*
	adaptMpeg variable : '0' means DONT adapt mpeg stream, pass only high bytes (default)
				 		 '1' means ADAPT mpeg stream, pass only low bytes
	public int adaptMpeg = 0;		

-KES
*/

	public int length() {
		return super.length();
	}
	
	public Xdr encode() {
		Xdr xdr = super.encode();
// 		xdr.PUT(adaptMpeg);		- KES

		return xdr;
	}
		
	public Xdr decode() {
		Xdr xdr = super.decode();
//		adaptMpeg = xdr.INT();	- KES

		return xdr;
	}

	public ByteArray runAdaptorNumber(ByteArray data, int adaptorNum) {
		PandaAdaptorCapsule aCap;

		switch (adaptorNum) {
		// Adaptor for stripping off high bytes
		case 1:
			aCap = new AdaptorCapsule1(data, theNode);
			break;
		// Adaptor for stripping off low bytes
		case 2:
			aCap = new AdaptorCapsule2(data, theNode);
			break;
		// Default action is to pass on data as is
		default:
			aCap = new AdaptorCapsule0(data, theNode);
			break;
		}

		data = aCap.runAdaptor();
//		data = aCap.getData();
		return data;
	}

	public ProtoMpegDataCapsule() { }

	public ProtoMpegDataCapsule(int destAntsAddr,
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

	

