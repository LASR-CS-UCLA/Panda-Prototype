package FMG.Panda.Protocols.Mpeg;

import FMG.Panda.*;
import ants.*;

public class AdaptorCapsule2
	extends PandaAdaptorCapsule
{
	final private static byte[] MID =
		findMID("FMG.Panda.Protocols.Mpeg.AdaptorCapsule2");
	protected byte[] mid() { return MID; }
	
	final private static byte[] PID =
		findPID("FMG.Panda.Protocols.Mpeg.AdaptorCapsule2");
	protected byte[] pid() { return PID; }

	public ByteArray adapt() {
		byte[] buf;
		byte[] newbuf;
		int highBytesize;
		int lowBytesize;
		ByteArray newBA;

		//System.out.println("Adaptor2 running");
		
		buf = data.toBytes();
		// Calculate sizes of high and low byte arrays
		highBytesize = ( ((buf[2 + 0] & 0xff) << 24) | ((buf[2 + 1] & 0xff) << 16)
						| ((buf[2 + 2] & 0xff) << 8) | (buf[2 + 3] & 0xff) );
		lowBytesize = ( ((buf[6 + 0] & 0xff) << 24) | ((buf[6 + 1] & 0xff) << 16)
						| ((buf[6 + 2] & 0xff) << 8) | (buf[6 + 3] & 0xff) );

		newbuf = new byte[2+highBytesize];

		// Copy counter bytes into newbuf[]
		System.arraycopy(buf, 0, newbuf, 0, 2);
		// Copy high bytes into newbuf[]
		System.arraycopy(buf, 2+4+4, newbuf, 2, highBytesize);
		newBA = new ByteArray(newbuf);
		
		return newBA;
	}
		
	public AdaptorCapsule2(Node n) { super(n); }
	public AdaptorCapsule2(ByteArray D, Node n) { super(D, n); }
}
