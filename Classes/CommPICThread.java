package FMG.Panda;

import java.awt.*;
import java.net.*;
import java.io.*;
import utils.*;
import java.util.*;
import ants.*;

import FMG.IPcept.*;
import FMG.Panda.util.*;

class CommPICThread extends Thread {

    int defaultBufferLength = 65535; // Max AAL5 and IP packet size (from LFS-2.1)
    PA p;
    Node n;
    short antsPAPort;	// ANTS Application port
    int proxyIPPort;            // IP Port that we want to intercept
    
    int count;
    String sequence_adaptations;
    DATACapsule capsule;

    
    public CommPICThread(Node n,
		         PA p,
		         short antsPAPort,
        		 int proxyIPPort) {
        this.p = p;
        this.n = n;
        this.antsPAPort = antsPAPort;
        this.proxyIPPort = proxyIPPort;

        count = 0;
        sequence_adaptations = "";
    }

    
    public void run() {
        DatagramPacket PacketFromPIC;
        int len;
        
        len = defaultBufferLength;
        DatagramSocket withPIC;
        int signal = 1;
        
        Sessions S = new Sessions();
        
        try {
            withPIC = new DatagramSocket();	// Don't care what the address is

            // This is only Temporary while we're running on one physical node...
            if (n.getAddress() == NodeAddress.fromString("18.31.12.1"))
                DatagramSocketControl.addProxy(withPIC, proxyIPPort);
            
            byte[] buffer = new byte[len];
            
            while (true) {
                PacketFromPIC = new DatagramPacket(buffer, buffer.length);
                
                try {
                    withPIC.receive(PacketFromPIC);

                    // Get the source and destination addr/port
                    InetAddress destAddr =
                        DatagramSocketControl.getLastRecvDestAddr(withPIC);
                    Integer destIPPort =
                        new Integer(DatagramSocketControl.getLastRecvDestPort(withPIC));
                    InetAddress srcAddr = InetAddress.getLocalHost();
                    Integer srcIPPort = new Integer(PacketFromPIC.getPort());
                    
                    // Check to see if it was a Close Message
                    // Must do this BEFORE trying to get the hostname or else
                    // java will crash
                    byte[] bAddr = destAddr.getAddress();
                    if ((bAddr[0] & 0xff) == 0 && (bAddr[1] & 0xff) == 0 &&
                        (bAddr[2] & 0xff) == 0 && (bAddr[3] & 0xff) == 0) {
                        
                        // Need to shut down the session here...
                        continue;
                    }

                    // Get the actual IP addresses of src/dest
                    String destIPAddr = destAddr.getHostAddress();
                    String srcIPAddr = srcAddr.getHostAddress();

                    // Put the payload into a ByteArray and String
                    ByteArray Buf = new ByteArray(PacketFromPIC.getData(),
                        0, PacketFromPIC.getLength());
                    String Data = new String(PacketFromPIC.getData(), 0,
                        PacketFromPIC.getLength());
                    
                    // Get sequence of adaptations from the POC
                    sequence_adaptations = p.AskPOC(destAddr.getHostName(), 
                        destIPPort.toString(), Buf, "");
                    
                    // Get SessionID
                    SessionID SID = S.getSessionID(Integer.toString(n.getAddress()),
                        destAddr.getHostName(), destIPPort.toString());

                    // Every 100 packets, we want to do planning
                    if (SID.getLastPacketNumber() % 100 == 0) 
                        signal = 1; 
                    else 
                        signal = 0;

                    // Send a "null" capsule to initialize some variable in the
                    // cache so we can use it from the ANTS application level
                    DATACapsule cap=new DATACapsule(p.thisNode().getAddress(), antsPAPort,
                        p.thisNode().getAddress(), antsPAPort,
                        "", 0,
                        "", 0,
                        "",
                        0,
                        Buf);
                    p.send(cap);
                    
                    // Sequence of adaptations is put into CACHE
                    p.thisNode().getCache().put(SID.getSessionID(), 
                        sequence_adaptations,
                        1000000);

                    // Find the destination ANTS Node address
                    int destAntsAddr = 0;
                    try {
                        destAntsAddr = NodeAddress.fromString(destIPAddr);
                        // destAntsAddr = NodeAddress.fromString("18.31.12.3");
                    } catch(Exception e) {
                        System.err.println(e);
                    }

                    // Create the capsule
                    DATACapsule capsule = new DATACapsule(destAntsAddr, antsPAPort,
                        n.getAddress(), antsPAPort,
                        destIPAddr, destIPPort.intValue(),
                        srcIPAddr, srcIPPort.intValue(),
                        SID.getSessionID(),
                        signal,
                        Buf);
                    
                    //  Capsule is sent
                    p.send(capsule);
                    count++;
                    
                    // Show on the screen capsule/Node data
                    p.pokaz(count, 
                        srcAddr.getHostName(),
                        destAddr.getHostName(),
                        Integer.toString(n.getAddress()),
                        destIPPort.toString(), 
                        Data, 
                        sequence_adaptations,
                        "");
                    
                }
                catch (IOException e) {
                    System.err.println(e);
                }
            } // while
            
        } catch (SocketException se) {
            System.err.println(se);
        } catch (IOException ioe) {
            System.err.println(ioe);
        } catch (Exception e) {
            System.err.println(e);
        }
    }
}
