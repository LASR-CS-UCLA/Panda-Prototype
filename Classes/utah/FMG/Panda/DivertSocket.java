package FMG.Panda;

import java.net.DatagramPacket;
import java.net.InetAddress;

import java.io.IOException;

/**
 * A DivertSocket implementation based on Dave Andersen's divert
 * socket interface.
 * <p>
 * DivertSockets let the caller snoop on packets which are destined to
 * a specific port on any machine.  The source and destination address
 * and port information are provided for each snooped packet.  Spoofed
 * packets can be sent, too.
 *
 */
public class DivertSocket
{
	/**
	 * The divert socket created in divert.c
	 */
	// Used to be final, but we need to set it to null
	// on a close, so no more final :)   -- VEF 7/16/1999
	private kaffe.util.Ptr nativeDivertSocket;
	
	static 
	{
		// libutahdivert.so must exist on LD_LIBRARY_PATH
		System.loadLibrary("utahdivert");
	}

	private static native kaffe.util.Ptr native_openDivertSocket();

	public DivertSocket()
	{
		this.nativeDivertSocket = native_openDivertSocket();
	}
    
	private static native void native_closeDivertSocket(kaffe.util.Ptr nds);

	/**
	 * Stupid debugging tricks.
	 */
	private static void assert(Object o)
	{
		if (o == null)
		{
			System.err.println("assert failed(o==null)");
			new Throwable().printStackTrace(System.err);
			System.exit(11);
		}
	}

	/**
	 * Close this divert socket.  Free the data structure associated
	 * with this socket and makes this object useless.
	 *
	 * Always close your sockets.
	 */
	public void close()
	{
		if (this.nativeDivertSocket != null)
			native_closeDivertSocket(this.nativeDivertSocket);

		this.nativeDivertSocket = null;
	}

	private static native int native_addProxy(kaffe.util.Ptr s, int portNum);
	
	/**
	 * Add portNum as a port to snoop packets from(?)
	 */
	public void addProxy(int portNum)
		throws IOException
	{
		int rc;
		assert(this);
		assert(this.nativeDivertSocket);
		rc = native_addProxy(this.nativeDivertSocket, portNum);
		if (rc != 0)
			throw new IOException("Error " +rc+ " adding proxy port " +portNum+ " to " +this);
	}
	
	
	private static native int native_removeProxy(kaffe.util.Ptr s, int portNum);
	
	public void removeProxy(int portNum)
		throws IOException
	{
		int rc;
		rc = native_removeProxy(this.nativeDivertSocket, portNum);
		if (rc != 0)
			throw new IOException("Error " +rc+ " removing proxy port " +portNum+ " from " +this);
	}
	
	private static native int native_readPacket(kaffe.util.Ptr s,
						    DatagramPacket pkt, 
						    PandaAddr pktHeader);
	

	public void readPacket(DatagramPacket pkt,
			       PandaAddr addr)
		throws IOException
	{
		int rc;
		assert(this);
		assert(pkt);
		assert(addr);
		if (addr.srcAddr == null)
			addr.srcAddr = InetAddress.getLocalHost(); // XX need any InetAddress
		if (addr.destAddr == null)
			addr.destAddr = InetAddress.getLocalHost(); // XX need any InetAddress
		rc = native_readPacket(this.nativeDivertSocket, pkt, addr);
		if (rc != 0)
			throw new IOException("Error " +rc+ " in readPacket()");
	}
	
	
	private static native int native_writePacket(kaffe.util.Ptr s,
						     DatagramPacket pkt,
						     PandaAddr addr);
	
	public void writePacket(DatagramPacket pkt,
				PandaAddr addr)
		throws IOException
	{
		int rc;
		assert(this);
		assert(pkt);
		assert(addr);
		assert(addr.srcAddr);
		assert(addr.destAddr);
		rc = native_writePacket(this.nativeDivertSocket, pkt, addr);
		if (rc != 0)
			throw new IOException("Error " +rc+ " in readPacket()");
	}
	
	public String toString()
	{
		return "[DivertSocket: " +super.toString()+ "]";
	}

    public static boolean isCloseAddress(InetAddress a) {
        byte[] bAddr = a.getAddress();
        
        return ((bAddr[0] & 0xff) == 0 && (bAddr[1] & 0xff) == 0 &&
            (bAddr[2] & 0xff) == 0 && (bAddr[3] & 0xff) == 0);
   }
}
