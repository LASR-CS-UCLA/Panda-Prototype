package FMG.Panda;

import java.awt.*;
import java.net.*;
import java.io.*;
import utils.*;
import java.util.*;
import ants.*;

import FMG.IPcept.*;
import FMG.Panda.util.*;
import FMG.Panda.Protocols.Planning.*;

class CommPICThread extends Thread {

    int defaultBufferLength = 65535; // Max AAL5 and IP packet size (from LFS-2.1)
    PA p;
    Node n;
    short antsPAPort;	// ANTS Application port
    int proxyIPPort;    // IP Port that we want to intercept
    
    int count;
    String sequence_adaptations;

    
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
        DatagramPacket pktFromUA;
        int len;
        
        len = defaultBufferLength;
        DatagramSocket sockPIC;
        
        Sessions S = new Sessions();
        
        try {
            sockPIC = new DatagramSocket();	// Don't care what the address is

            // Check to make sure we really want to proxy
            if (p.doProxy == true)
                DatagramSocketControl.addProxy(sockPIC, proxyIPPort);
            
            while (true) {
                byte[] buffer = new byte[len];
                
                pktFromUA = new DatagramPacket(buffer, buffer.length);
                
                try {
                    sockPIC.receive(pktFromUA);

                    // Get the source and destination addr/port
                    InetAddress destAddr =
                        DatagramSocketControl.getLastRecvDestAddr(sockPIC);
                    Integer destIPPort =
                        new Integer(DatagramSocketControl.getLastRecvDestPort(sockPIC));
                    InetAddress srcAddr = InetAddress.getLocalHost();
                    Integer srcIPPort = new Integer(pktFromUA.getPort());
                    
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

                    // Find the destination ANTS Node address
                    int destAntsAddr = 0;
                    try {
                        destAntsAddr = NodeAddress.fromString(destIPAddr);
                    } catch(Exception e) {
                        System.err.println(e);
                        e.printStackTrace();
                    }
                    
                    // Put the payload into a ByteArray
                    ByteArray Buf = new ByteArray(pktFromUA.getData(),
                        0, pktFromUA.getLength());
                    
                    // Get SessionID
                    SessionID SID = S.getSessionID(Integer.toString(n.getAddress()),
                        destAddr.getHostName(), destIPPort.toString());

                    // Every 100 packets, we want to do planning
                    if (SID.getLastPacketNumber() % 100 == 0) {

                        // Get sequence of adaptations from the POC
                        sequence_adaptations = p.AskPOC(destAddr.getHostName(), 
                            destIPPort.toString(), Buf, "");
                        
                        p.setLocalPlan(sequence_adaptations, SID);

                        UserPlan cap = new UserPlan(
                            destAntsAddr, antsPAPort,
                            n.getAddress(), antsPAPort,
                            destIPAddr, destIPPort.intValue(),
                            srcIPAddr, srcIPPort.intValue(),
                            SID.getSessionID(),
                            0,
                            true,
                            new ByteArray(1));

                        cap.thePlan = new PlanHashCapsule(n, cap.SID);
                        cap.thePlan.put(sequence_adaptations);
                        cap.pathList = new Vector(1);
                        cap.pathList.addElement(new Integer(n.getAddress()));
                        
                        System.out.println("Sending planning Capsule");
                        p.send(cap);
                    }

                    // Create the capsule
                    PandaDataCapsule capsule =
                        p.newProtoDataCapsule(
                            destAntsAddr, antsPAPort,
                            n.getAddress(), antsPAPort,
                            destIPAddr, destIPPort.intValue(),
                            srcIPAddr, srcIPPort.intValue(),
                            SID.getSessionID(),
                            0,			// Is planning capsule (unused)
                            true,
                            Buf);
                    
                    //  Capsule is sent
                    p.send(capsule);
                    count++;
                    
                    // Show on the screen capsule/Node data
                    p.updatePADisplay(count, 
                        srcAddr.getHostName(),
                        destAddr.getHostName(),
                        Integer.toString(n.getAddress()),
                        destIPPort.toString(), 
                        sequence_adaptations,
                        sequence_adaptations);
                    
                }
                catch (IOException e) {
                    System.err.println(e);
                    e.printStackTrace();
                }
            } // while
            
        } catch (Exception e) {
            System.err.println(e);
            e.printStackTrace();
        }
    }
}
