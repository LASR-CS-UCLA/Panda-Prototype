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
    DivertSocket sockPIC;
    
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
            
            while (true) {
                byte[] buffer = new byte[len];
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
                        continue;
                    }
                    
                    // Every 100 packets, we want to do planning
                    if (SID.getLastPktNum() % 100 == 0) {
                        // Get sequence of adaptations from the POC
                        sequence_adaptations = p.getLocalPlan(
			    packetHeader.destAddr.getHostName(), 
                            Integer.toString(packetHeader.destPort), Buf, "");
                        
                        p.setLocalPlan(sequence_adaptations, SID);

                        UserPlan cap = new UserPlan(
                            destAntsAddr, antsPAPort,
                            n.getAddress(), antsPAPort,
                            destIPAddr, packetHeader.destPort,
                            srcIPAddr, packetHeader.srcPort,
                            SID.toString(),
                            PandaDataCapsule.PLANNING,
                            true,
                            new ByteArray(1));

                        /*
                         * Have to do this because of differences
                         * in evaluation on source and intermediate nodes...
                         * On intermediate nodes, the capsule passes through
                         * evaluate twice.  On source, only goes through
                         * evaluate once.
                         */
                        cap.thePlan = new PlanHashCapsule(n, cap.SID);
                        cap.thePlan.put(sequence_adaptations);
                        cap.pathList = new Vector(1);
                        cap.pathList.addElement(new Integer(n.getAddress()));
                        
                        System.out.println("Sending planning Capsule to " +
                            destIPAddr + ":" + packetHeader.destPort);
                        p.send(cap);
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
                    
                    //  Capsule is sent
                    p.send(capsule);
                    count++;
                    
                    // Show on the screen capsule/Node data
                    p.gui.updateDisplay(count, 
                        packetHeader.srcAddr.getHostName(),
                        packetHeader.destAddr.getHostName(),
                        Integer.toString(n.getAddress()),
                        Integer.toString(packetHeader.destPort), 
                        sequence_adaptations,
                        sequence_adaptations);
                    
                }
                catch (IOException e) {
                    System.err.println("CommPICThread:" +e);
                    e.printStackTrace();
                }
            } // while
            
        } catch (Exception e) {
            System.err.println("CommPICThread (2):" +e);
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
            
            // Set the local plan to null.  Eventually the plan will timeout
            p.setLocalPlan("0", sid);
        
            // Use the SID to get all info...
            UserPlan cap = new UserPlan(
                sid.destAddr, sid.destPort,
                sid.srcAddr, sid.srcPort,
                sid.destIPAddr, sid.destIPPort,
                sid.srcIPAddr, sid.srcIPPort,
                sid.toString(),
                PandaDataCapsule.CLOSE,
                true,
                new ByteArray(1));
        
            /*
             * Have to do this because of differences
             * in evaluation on source and intermediate nodes...
             * On intermediate nodes, the capsule passes through
             * evaluate twice.  On source, the cpasule only goes through
             * evaluate once.
             */
            cap.thePlan = new PlanHashCapsule(n, cap.SID);
            cap.thePlan.put("0");
            cap.pathList = new Vector(1);
            cap.pathList.addElement(new Integer(sid.srcAddr));
            
            System.out.println("Sending planning/CLOSE Capsule");
            p.send(cap);
            p.closeSessionID(sid);
        }
    }
}
