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

    int defaultPort=4000;
    int defaultBufferLength=512;
    int PORT, PINport, POUTport;
    PA p;
    Node n;
    short port;	//ANTS port
    
    int count;
    String sequence_adaptations;
    DATACapsule capsule;
    int Address;
    ByteArray BA;
    SessionID SID;
    String Adaptations;


    public CommPICThread(int PORT,
                         int pinport,
                         int poutport,
		         Node na,
		         PA pa,
		         short port) {
        
        this.PORT = PORT;
        PINport = pinport;
        POUTport = poutport;
        p = pa;
        this.n = na;
        this.port = port;

        int count = 0;
        sequence_adaptations="";

        //protected static int defaultPort=2000;
        int defaultBufferLength=512;
    }


    
    public void run() {
        // ACTIONS AS SENDER

        int defaultPort = 4000;
        int defaultBufferLength = 512;
        int PORT, PINPORT, POUTPORT;
        
        DatagramPacket PacketFromPIC;
        int len;
        Integer c = new Integer(0);
        PORT = defaultPort;   //Well known port for PIC-PA communication 
        PORT = PINport;
        
        len = defaultBufferLength;
        DatagramSocket withPIC;
        int signal = 1;
        
        Sessions S = new Sessions();
        
        try {
            withPIC = new DatagramSocket();	// Don't care what the address is
            
            if (PINport == 2500)
                DatagramSocketControl.addProxy(withPIC, 4001);
            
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

                    // Put the payload into a ByteArray
                    String Data = new String(PacketFromPIC.getData(),0,
                        PacketFromPIC.getLength());
                    byte[] payload = new byte[Data.length()];
                    Data.getBytes(0, Data.length(), payload, 0);
                    ByteArray Buf = new ByteArray(payload, 0, payload.length);
                    
                    // Get sequence of adaptations from the POC
                    sequence_adaptations = p.AskPOC(destAddr.getHostName(), 
                        destIPPort.toString(), Data, "");
                    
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
                    DATACapsule cap=new DATACapsule(p.thisNode().getAddress(), port,
                        p.thisNode().getAddress(), port,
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
                        // Later we do this instead of the current kludge
                        // destAntsAddr = NodeAddress.fromString(destIPAddr);
                        destAntsAddr = NodeAddress.fromString("18.31.12.3");
                    } catch(Exception e) {
                        System.err.println(e);
                    }

                    // Create the capsule
                    DATACapsule capsule = new DATACapsule(destAntsAddr, port,
                        n.getAddress(), port,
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
                        Adaptations);
                    
                }
                catch (IOException e) {
                    System.err.println(e);
                }
            } // while
            
        } catch (SocketException se) {
            System.err.println(se);
        } catch (IOException ioe) {
            System.err.println(ioe);
        }
    }
}
