package FMG.Panda;

import java.net.*;
import java.io.*;
import java.util.*;
import java.lang.reflect.*;
import utils.*;
import ants.*;

import FMG.IPcept.*;
import FMG.Panda.Planning.*;
import FMG.Panda.Protocols.Planning.*;

/*
 * receiver
 *
 * 
 */

public class PA extends Application //implements Runnable
{
    public SessionManager sessions;
    CommPICThread thePIC;
    
    public int count = 0;
    DivertSocket proxySock;
    
    public boolean doProxy = false;

    public PandaProtocol theProtocol;
    public String protocolName = "FMG.Panda.PandaProtocol"; // The protocol default name
    private Constructor pDataCapConstructor; // The protocol data capsule constructor

    public PAGUI gui;

    String plannerName, plannerArgs;
    public Planner thePlanner;

    // For Fake multicast routing
    public int altDest = 0;
    
    public PA()
        throws Exception {
        super();

        try {
            gui = new PAGUI(this);
        } catch (Exception e) {
            gui = null;
            System.out.println("Failed creating GUI, skipping it.");
        }

        sessions = new SessionManager();
    }

    // Get the ANTS Application (the PA) port number
    public short getPAPort() {
        return port;
    }
    
    public void start() 
        throws Exception {
        System.out.println("PANDA Application starts");

        // Create a socket for PA -> UA communication
        proxySock = new DivertSocket();

        // Register the Protocols and Planner
        try {
            String tmp = protocolName;
            Class protoClass, pDataCapClass, plannerClass;

            // Create Planner
            if (plannerName == null) {
                // Use default planner
                plannerName = "LocalPlanner";
                plannerArgs = "1";
            }
            
            plannerName = "FMG.Panda.Planning." + plannerName;
            plannerClass = Class.forName(plannerName);
            thePlanner = (Planner) plannerClass.newInstance();
            thePlanner.init(thisNode(), this, plannerArgs);
            
        
            // Always register the Planning Protocol
            thisNode().register(new UserPlanProtocol());
            
            if (tmp.equals("FMG.Panda.PandaProtocol")) {
                // Default protocol
                theProtocol = new PandaProtocol();
                thisNode().register(theProtocol);

                // Set the name of the DataCapsule
                tmp = "FMG.Panda.PandaDataCapsule";
            } else {
                // Find the app specific protocol; put on the correct prefix
                tmp = "FMG.Panda.Protocols." + tmp;
                protoClass = Class.forName(tmp);
                theProtocol = (PandaProtocol) protoClass.newInstance();

                // Register the Panda Protocol but with app specific protocol
                // capsules
                thisNode().register(new PandaProtocol(theProtocol));

                // Set the name of the DataCapsule
                tmp = tmp + "DataCapsule";
            }

            // Get the constructor for the DataCapsule
            pDataCapClass = Class.forName(tmp);
            pDataCapConstructor =
                pDataCapClass.getConstructor(PandaDataCapsule.getConstructorArgs());
            
        } catch (Exception e) {
            System.out.println(e);
            e.printStackTrace();
        }
        
        // Create a new thread for Interception
        thePIC = new CommPICThread(thisNode(), this, port,
            theProtocol.getAppReqIPPort());
        
        if (doProxy) {
            System.out.println("Starting CommPICThread");
            thePIC.start();
        }

        // Startup the display for the PA
        if (gui != null)
            gui.initDisplay();
    }

    
    private void receiveDataCapsule(PandaDataCapsule capsule) {
        SessionID SID = new SessionID(capsule.SID);        
        sessions.addSession(SID);
        count++;

        if (capsule.getDst() == thisNode().getAddress()) {
            // the capsule arrived to its destination
            try {

                // Check if it's a client REQUEST packet
                if ((capsule.planning & PandaDataCapsule.REQUEST) ==
                    PandaDataCapsule.REQUEST) {
                    System.out.println("Got request capsule");
                    thePIC.addProxy(theProtocol.getAppIPPort(capsule));

                    if ((capsule.planning & PandaDataCapsule.DATA) !=
                        PandaDataCapsule.DATA)
                        return;
                }
                
                // Send to destination host; dest port is in the capsule
                InetAddress ia = InetAddress.getByName(capsule.destIPAddr);
		ByteArray ba = capsule.data;
                byte[] data = ba.toBytes();
                
		PandaAddr masqaddr = new PandaAddr();
		masqaddr.srcAddr = InetAddress.getByName(capsule.srcIPAddr);
		masqaddr.srcPort = capsule.srcIPPort;
		masqaddr.destAddr = ia;
		masqaddr.destPort = capsule.destIPPort;

                // Create UDP packet
                DatagramPacket toPIC = new DatagramPacket(data,
                    data.length, ia, capsule.destIPPort);

		proxySock.writePacket(toPIC,
				      masqaddr);
		
            } catch (IOException e) {
                System.err.println(e);
                e.printStackTrace();
            }
        }

        if (gui != null) {
            gui.updateDisplay(count, 
                Integer.toString(capsule.srcAntsAddr),
                Integer.toString(capsule.getDst()),
                Integer.toString(thisNode().getAddress()),
                Integer.toString(capsule.srcIPPort),
                capsule.thePlan.get(),
                capsule.getAdpHist());
        }
    }

    
    private void receiveCloseCapsule(UserPlan capsule) {
        SessionID sid = new SessionID(capsule.SID);

        System.out.println("Got close capsule");

        closeSessionID(sid);
        
        if (capsule.getDst() != thisNode().getAddress()) {
            System.out.println("Forwarding close capsule to destination");
            capsule.fromPA = true;
            send(capsule);
        }
    }

    
    synchronized public void receive(Capsule cap) {
        super.receive(cap);

        if (cap instanceof UserPlan) {
            UserPlan capsule = (UserPlan) cap;
            
            // Just a "Priming" Capsule for the Cache...
            if (capsule.SID.equals(""))
                return;

            switch (capsule.planning) {
            case PandaDataCapsule.PLANNING:
                thePlanner.receivePlanningCapsule(capsule);
                return;
            case PandaDataCapsule.CLOSE:
                receiveCloseCapsule(capsule);
                return;
            default:
                return;
            }
            
        } else if (cap instanceof PandaDataCapsule) {
            PandaDataCapsule capsule = (PandaDataCapsule) cap;

            // Just a "Priming" Capsule for the Cache...
            if (capsule.SID.equals(""))
                return;

            receiveDataCapsule(capsule);
        }
    }

    public int getProtoReqPort() {
        return theProtocol.getAppReqIPPort();
    }

    public PandaDataCapsule newProtoDataCapsule(int destAntsAddr,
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
        
        PandaDataCapsule cap = new PandaDataCapsule();

        try {
            Object[] tmp = new Object[PandaDataCapsule.getConstructorArgs().length];
            
            tmp[0] = new Integer(destAntsAddr);
            tmp[1] = new Short(destAntsPort);
            tmp[2] = new Integer(srcAntsAddr);
            tmp[3] = new Short(srcAntsPort);
            tmp[4] = destIPAddr;
            tmp[5] = new Integer(destIPPort);
            tmp[6] = srcIPAddr;
            tmp[7] = new Integer(srcIPPort);
            tmp[8] = SID;
            tmp[9] = new Integer(planning);
            tmp[10] = new Boolean(fromPA);
            tmp[11] = data;

            cap = (PandaDataCapsule) pDataCapConstructor.newInstance(tmp);
            
        } catch (Exception e) {
            System.out.println(e);
            e.printStackTrace();
        }

        return cap;
    }

    
    // Close a session
    public void closeSessionID(SessionID sid) {
        // Set the local plan to null.  Eventually the plan will timeout
        thePlanner.closeSessionID(sid);
        sessions.closeSessionID(sid);
    }

    
    public void setArgs(KeyArgs k) 
        throws Exception
    {
        // super.setArgs(k);
        
        int numAdapts = 0;

        for (int i = 0; i < k.length(); i++) {
            if (k.key(i).equals("-doProxy")) {
                if (k.arg(i).equals("true"))
                    doProxy = true;
                
                k.strike(i);
                
            } else if (k.key(i).equals("-protocolName")) {
                protocolName = new String(k.arg(i));
                
                k.strike(i);
                
            } else if (k.key(i).equals("-plannerName")) {
                plannerName = new String(k.arg(i));
                
                k.strike(i);

            } else if (k.key(i).equals("-plannerArgs")) {
                plannerArgs = new String(k.arg(i));
                
                k.strike(i);
                
            } else if (k.key(i).equals("-altDest")) {
                // For Fake multicast
                InetAddress altIA = InetAddress.getByName(new String(k.arg(i)));
                String altIPAddr = altIA.getHostAddress();
                System.out.println("Alternate Destination is " + altIPAddr);
                
                try {
                    altDest = NodeAddress.fromString(altIPAddr);
                } catch(Exception e) {
                    System.err.println(e);
                    e.printStackTrace();
                }
                
                k.strike(i);
            }
        }
    }
}
