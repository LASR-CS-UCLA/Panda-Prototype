package FMG.Panda;

import FMG.IPcept.*;
import java.net.DatagramSocket;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.io.IOException;

public class DivertSocket
{
    DatagramSocket s = null;
	
    public DivertSocket() {
	open();
    }
    
    private void open() {
        try {
            s = new DatagramSocket();
        } catch (Exception e)  {
            System.err.println("WHoops!");
            System.exit(11);
        }
    }
    
    public void close()
    {
	s.close();
    }
    
    public void addProxy(int portNum)
	throws IOException
    {
        DatagramSocketControl.addProxy(s, portNum);
    }

    public void removeProxy(int portNum)
        throws IOException
    {
        DatagramSocketControl.removeProxy(s, portNum);
    }

    public void readPacket(DatagramPacket pkt,
			  PandaAddr addr)
        throws IOException
    {
        s.receive(pkt);

        addr.destAddr = DatagramSocketControl.getLastRecvDestAddr(s);
        addr.destPort = DatagramSocketControl.getLastRecvDestPort(s);
        
        addr.srcAddr = pkt.getAddress();
        addr.srcPort = pkt.getPort();

        // Silly check
        if (addr.srcAddr.getHostAddress().equals("127.0.0.1")) {
            addr.srcAddr = InetAddress.getLocalHost();
        }
        
    }
    
    
    public void writePacket(DatagramPacket pkt,
			   PandaAddr addr)
        throws IOException
    {
        DatagramSocketControl.setDontProxy(s);
        // This next call has to change (no longer masquerade pair)
        DatagramSocketControl.addMasqueradePair(s, addr.destAddr, addr.destPort,
            addr.srcAddr, addr.srcPort);

        // This should have been done already...
        pkt.setAddress(addr.destAddr);
        pkt.setPort(addr.destPort);

        s.send(pkt);
        
    }
    
    public static boolean isCloseAddress(InetAddress a) {
        byte[] bAddr = a.getAddress();
        
        return ((bAddr[0] & 0xff) == 0 && (bAddr[1] & 0xff) == 0 &&
            (bAddr[2] & 0xff) == 0 && (bAddr[3] & 0xff) == 0);
   }
}
