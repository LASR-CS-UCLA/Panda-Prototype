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
    PA p;
    Node n;
    short antsPAPort;	// ANTS Application port
    int proxyIPPort;    // IP Port that we want to intercept
    DivertSocket sockPIC;
    
    int count;
    String sequence_adaptations;

    // Max AAL5 and IP packet size (from LFS-2.1)
    final public static int defaultBufferLength = 65535;
    
    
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

        try {
            sockPIC = new DivertSocket();	// Don't care what the address is
        } catch (Exception e) {
            System.err.println(e);
            e.printStackTrace();
        }
    }

    public boolean addProxy(int portNum) {
        try {
            System.err.println("Trying to proxy port " + portNum);
            sockPIC.addProxy(portNum);
        } catch (Exception e) {
            System.err.println(e);
            e.printStackTrace();
            return false;
        }

        if (!isAlive()) {
            System.out.println("Starting CommPICThread");
            start();
        }
        
        return true;
    }

    
    public void run() {
        DatagramPacket pktFromUA;
        int len = defaultBufferLength;
        
        try {
            // Check to make sure we really want to proxy and get client requests
            if (p.doProxy == true) {
                addProxy(proxyIPPort);
            }
            
            byte[] buffer = new byte[len];
            while (true) {
                pktFromUA = new DatagramPacket(buffer, buffer.length);

                try {
		    PandaAddr packetHeader = new PandaAddr();
		    sockPIC.readPacket(pktFromUA, packetHeader);
		    
                    // Check to see if it was a Close Message
                    // Must do this BEFORE trying to get the hostname or else
                    // java will crash
                    if (DivertSocket.isCloseAddress(packetHeader.destAddr)) {
                        // Need to shut down the session here...
                        System.out.println(packetHeader.srcAddr.toString() +
                            " port " + packetHeader.srcPort + " Closed");
                        
                        closeSocket(n.getAddress(), antsPAPort,
				    packetHeader.srcPort);
                        continue;
                    }

                    // Get the actual IP addresses of src/dest
                    String destIPAddr = packetHeader.destAddr.getHostAddress();
                    String srcIPAddr = packetHeader.srcAddr.getHostAddress();

                    // Find the destination ANTS Node address
                    // FIXME:  Current hack is to set the Node ANTS address
                    // as the internet address.  Assuming that Panda is running
                    // only on intermediate nodes, how do we find the destination
                    // ANTS address?  --VEF June 21, 1999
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
                    SessionID SID = p.sessions.newPktSessionID(
                        n.getAddress(), antsPAPort, srcIPAddr, packetHeader.srcPort,
                        destAntsAddr, antsPAPort, destIPAddr, packetHeader.destPort);

                    // Check if it's a client request packet to a server
                    // FIXME:  This is static right now...
                    if (packetHeader.destPort == p.getProtoReqPort()) {
                        PandaDataCapsule capsule = new PandaDataCapsule(
                            destAntsAddr, antsPAPort,
                            n.getAddress(), antsPAPort,
                            destIPAddr, packetHeader.destPort,
                            srcIPAddr, packetHeader.srcPort,
                            SID.toString(),
                            PandaDataCapsule.REQUEST | PandaDataCapsule.DATA,
                            true,
                            Buf);

                        p.send(capsule);

                        // Also need to send out the POC-IPC packet
                        // to send POC data to the planning node (the planning
                        // node is the node that gets the request packet,
                        // the one actually sending the data.
                        
                        continue;
                    }
                    
                    // Create the capsule
                    PandaDataCapsule capsule =
                        p.newProtoDataCapsule(
                            destAntsAddr, antsPAPort,
                            n.getAddress(), antsPAPort,
                            destIPAddr, packetHeader.destPort,
                            srcIPAddr, packetHeader.srcPort,
                            SID.toString(),
                            PandaDataCapsule.DATA,
                            true,
                            Buf);

                    // Run the planner for this capsule
                    p.thePlanner.planForCapsule(capsule, SID);
                    
                    //  Capsule is sent
                    p.send(capsule);
                    count++;
                    
                    // Show on the screen capsule/Node data
                    if (p.gui != null) {
                        p.gui.updateDisplay(count, 
                            packetHeader.srcAddr.getHostName(),
                            packetHeader.destAddr.getHostName(),
                            Integer.toString(n.getAddress()),
                            Integer.toString(packetHeader.destPort), 
                            sequence_adaptations,
                            sequence_adaptations);
                    }
                    
                }
                catch (IOException e) {
                    System.err.println("CommPICThread: " + e);
                    e.printStackTrace();
                }
            } // while
            
        } catch (Exception e) {
            System.err.println("CommPICThread (2): " + e);
            e.printStackTrace();
        }
    }

    
    // Close out all the sessions for this Socket
    private void closeSocket(int srcAddr, short srcPort, int srcIPPort) {
        Hashtable destSessions;
        Enumeration sockSessions;
        String srcKey = SessionID.getSrcKey(srcAddr, srcPort, srcIPPort);

        destSessions = p.sessions.getDestSessions(srcKey);

        if (destSessions == null)
            return;

        sockSessions = destSessions.elements();

        while (sockSessions.hasMoreElements()) {
            SessionID sid = (SessionID) sockSessions.nextElement();
            
            // Tell the PA to close the session ID.
            p.closeSessionID(sid);
            
        }
    }
}
