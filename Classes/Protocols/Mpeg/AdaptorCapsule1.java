package FMG.Panda.Protocols.Mpeg;

import FMG.Panda.*;
import ants.*;

public class AdaptorCapsule1
	extends PandaAdaptorCapsule
{
	final private static byte[] MID =
		findMID("FMG.Panda.Protocols.Mpeg.AdaptorCapsule1");
	protected byte[] mid() { return MID; }
	
	final private static byte[] PID =
		findPID("FMG.Panda.Protocols.Mpeg.AdaptorCapsule1");
	protected byte[] pid() { return PID; }

	public ByteArray adapt() {
		byte[] buf;
		byte[] newbuf;
		int highBytesize;
		int lowBytesize;
		ByteArray newBA;
		
		//System.out.println("Adaptor1 running");

		buf = data.toBytes();
		// Calculate sizes of high and low byte arrays
		highBytesize = ( ((buf[2 + 0] & 0xff) << 24) | ((buf[2 + 1] & 0xff) << 16)
						| ((buf[2 + 2] & 0xff) << 8) | (buf[2 + 3] & 0xff) );
		lowBytesize = ( ((buf[6 + 0] & 0xff) << 24) | ((buf[6 + 1] & 0xff) << 16)
						| ((buf[6 + 2] & 0xff) << 8) | (buf[6 + 3] & 0xff) );
		//System.out.println("buf[0]: " + (int)buf[0] );
		//System.out.println("buf[1]: " + (int)buf[1] );
		//System.out.println("highByte: " + buf[2] + " " + buf[3] + " "
					       //+ buf[4] + " " + buf[5] );
		//System.out.println("lowByte: " + buf[6] + " " + buf[7] + " "
					        //+ buf[8] + " " + buf[9] );
		//System.out.println("highBytesize: " + highBytesize );
		//System.out.println("lowBytesize: " + lowBytesize );

	
		newbuf = new byte[2+lowBytesize];

		// Copy counter bytes into newbuf[]
		System.arraycopy(buf, 0, newbuf, 0, 2);
		// Copy low bytes into newbuf[]
		System.arraycopy(buf, 2+4+4+highBytesize, newbuf, 2, lowBytesize);
		newBA = new ByteArray(newbuf);
		
		return newBA;
	}
		
	public AdaptorCapsule1(Node n) { super(n); }
	public AdaptorCapsule1(ByteArray D, Node n) { super(D, n); }
}
