package FMG.Panda;

import java.awt.*;
import java.net.*;
import java.io.*;
import java.util.*;
import java.lang.reflect.*;
import utils.*;
import ants.*;

import FMG.IPcept.*;
import FMG.Panda.Protocols.Planning.*;

/*
 * receiver
 *
 * 
 */

public class PA extends Application //implements Runnable
{
    SessionManager sessions;
    CommPICThread thePIC;
    
    int count = 0;
    String sequence_adaptations = "";
    DatagramSocket proxySock;
    
    public boolean doProxy = false;

    // Data for the POC / Plan
    int[] thePlan;
    
    public PandaProtocol theProtocol;
    public String protocolName = "FMG.Panda.PandaProtocol"; // The protocol default name
    private Constructor pDataCapConstructor; // The protocol data capsule constructor

    // Labels for the PA display
    Label n_capsules, src_address, dst_address, home_address, 
        string_data,UAPort, Local_adaptation, Accum_adaptation;

    // Text Field and button for the Plan
    TextField planInput;
    Button applyPlan;

    // For Fake multicast routing
    public int altDest = 0;

    
    public PA()
        throws Exception {
        super();

        sessions = new SessionManager();
    }
    
    public void start() 
        throws Exception {
        System.out.println("PANDA Application starts");

        // Create a socket for PA -> UA communication
        proxySock = new DatagramSocket();
        DatagramSocketControl.setDontProxy(proxySock);

        // Register the Protocols
        try {
            String tmp = protocolName;
            Class protoClass, pDataCapClass;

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
            e.printStackTrace();        }

        
        // Create a new thread for Interception
        thePIC = new CommPICThread(thisNode(), this, port,
            theProtocol.getAppReqIPPort());
        
        if (doProxy) {
            System.out.println("Starting CommPICThread");
            thePIC.start();
        }

        // Startup the display for the PA
        initPADisplay();
    }

    
    private void receivePlanningCapsule(UserPlan capsule) {
        SessionID SID = new SessionID(capsule.SID);
            
        count++;
        sessions.addSession(SID);
        System.out.println("Got planning Capsule");
            
        sequence_adaptations = getLocalPlan(
            Integer.toString(capsule.getDst()), 
            Integer.toString(capsule.srcIPPort), null, 
            capsule.getAdpHist());

        // Put the adaptations in the cache
        setLocalPlan(sequence_adaptations, SID);
        capsule.thePlan.put(sequence_adaptations);

        // Forward the Capsule on
        if (capsule.getDst() != thisNode().getAddress()) {
            UserPlan capsule1 = new UserPlan(capsule.getDst(), port,
                capsule.srcAntsAddr, port,
                capsule.destIPAddr, capsule.destIPPort,
                capsule.srcIPAddr, capsule.srcIPPort,
                SID.toString(),
                capsule.planning,
                true,
                capsule.data);
            
            capsule1.thePlan = capsule.thePlan;
            capsule1.pathList = capsule.pathList;
            
            send(capsule1);
            System.out.println("Sending Planning Capsule");
        }

        // Update the display
        updatePADisplay(count, 
            Integer.toString(capsule.srcAntsAddr),
            Integer.toString(capsule.getDst()),
            Integer.toString(thisNode().getAddress()),
            Integer.toString(capsule.srcIPPort),
            capsule.thePlan.get(),
            capsule.getAdpHist());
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
                
                // Send to localhost; dest port is in the capsule
                InetAddress ia = InetAddress.getLocalHost();
                byte[] data = capsule.data.toBytes();
                
                // Masquerade as original source
                DatagramSocketControl.addMasqueradePair(proxySock,
                    ia, capsule.destIPPort,
                    InetAddress.getByName(capsule.srcIPAddr),
                    capsule.srcIPPort);
                
                // Create UDP packet
                DatagramPacket toPIC = new DatagramPacket(data,
                    data.length, ia, capsule.destIPPort);
                
                // Send the UDP packet to the UA
                proxySock.send(toPIC);
                
            } catch (IOException e) {
                System.err.println(e);
                e.printStackTrace();
            }
        }
        
        updatePADisplay(count, 
            Integer.toString(capsule.srcAntsAddr),
            Integer.toString(capsule.getDst()),
            Integer.toString(thisNode().getAddress()),
            Integer.toString(capsule.srcIPPort),
            capsule.thePlan.get(),
            capsule.getAdpHist());
    }

    
    private void receiveCloseCapsule(UserPlan capsule) {
        SessionID sid = new SessionID(capsule.SID);

        System.out.println("Got close capsule");

        setLocalPlan("0", sid);

        if (capsule.getDst() != thisNode().getAddress()) {
            System.out.println("Forwarding close capsule to destination");
            capsule.fromPA = true;
            send(capsule);
        }
        
        closeSessionID(sid);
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
                receivePlanningCapsule(capsule);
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
        setLocalPlan("0", sid);
        sessions.closeSessionID(sid);
    }

    
    // This function needs to be real (get data from the POC, etc...)
    // Should never return null; at least return "0" as the plan
    public String getLocalPlan(String Address, 
        String Port, 
        ByteArray Data,
        String Adaptations) {

        StringBuffer tmp = new StringBuffer();
        
        if (thePlan == null)
            return new String("0");
        
        for (int j = 0; j < thePlan.length; j++) {
            tmp.append(thePlan[j]);
            tmp.append(' ');
        }
        
        return tmp.toString().trim();
    }

    public boolean setLocalPlan(PlanHashCapsule cap) {
        boolean ret;
        if (cap == null) {
            return false;
        }

        // Set the plan in the node cache
        ret = send(cap);

        // Special case for fake multicast routing
        if (altDest != 0) {
            System.out.println("Putting altDest in cache");
            thisNode().getCache().put("altDest", new Integer(altDest),
                Integer.MAX_VALUE, NodeCache.READSHARED|NodeCache.WRITESHARED);
            thisNode().getCache().setAccess("altDest",
                NodeCache.READSHARED|NodeCache.WRITESHARED);
        }

        return ret;
    }

    public boolean setLocalPlan(String locPlan, SessionID SID) {
        PlanHashCapsule cap = new PlanHashCapsule(thisNode(), SID.toString());

        cap.put(locPlan);
        return setLocalPlan(cap);
    }

    public void initPADisplay() {
        // Create a window for the PA
        setSize(300, 225);
        
        // 2 rows by 2 columns with 2 pixel point 
        // spaces in between them
        setLayout(new BorderLayout()); 
        
        Panel outputDisplay = new Panel();
        outputDisplay.setLayout(new GridLayout(7, 2, 0, 0));
        
        outputDisplay.add(new Label
            ("# of capsules received", Label.LEFT));
        n_capsules = new Label("0", Label.LEFT);
        outputDisplay.add(n_capsules);
        
        outputDisplay.add(new Label
            ("Source address: ", Label.LEFT));
        src_address = new Label("", Label.LEFT);
        outputDisplay.add(src_address);
        
        outputDisplay.add(new Label
            ("Destination address: ", Label.LEFT));
        dst_address = new Label("", Label.LEFT);
        outputDisplay.add(dst_address);

        outputDisplay.add(new Label
            ("Node address: ", Label.LEFT));
        home_address = new Label("", Label.LEFT);

        outputDisplay.add(home_address);

        outputDisplay.add(new Label
            ("UA Port ", Label.LEFT));
        UAPort = new Label("0", Label.LEFT);
        outputDisplay.add(UAPort);

        outputDisplay.add(new Label("Local Adpt: ", Label.LEFT));
        Local_adaptation = new Label("", Label.LEFT);
        outputDisplay.add(Local_adaptation);

        outputDisplay.add(new Label("Accum. Adpt: ", Label.LEFT));
        Accum_adaptation = new Label("", Label.LEFT);
        outputDisplay.add(Accum_adaptation);

        outputDisplay.setSize(300, 150);

        // Now the Plan area and button
        Panel planDisplay = new Panel();
        planDisplay.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        planInput = new TextField(getLocalPlan(null, null, null, null), 10);
        applyPlan = new Button("Apply Plan");
        planDisplay.add(planInput);
        planDisplay.add(applyPlan);

        
        Panel topPanel = new Panel();
        topPanel.setLayout(new BorderLayout());

        topPanel.add("North", outputDisplay);
        topPanel.add("South", planDisplay);
    
        add("Center", topPanel);
        show();
    }

    public boolean action(Event evt, Object arg) {
        if (evt.target.equals(applyPlan)) {
            String newPlan = planInput.getText();
            
            StringTokenizer planST = new StringTokenizer(newPlan);
            int numAdapts = planST.countTokens();
            
            if (numAdapts < 1)
                return true;
            System.out.println("Changing plan to: " + newPlan);

            thePlan = new int[numAdapts];
            for (int j = 0; j < numAdapts; j++) {
                thePlan[j] = Integer.parseInt(planST.nextToken());
            }
            
            return true;
        }

        return super.action(evt, arg);
    }

    public void updatePADisplay(int count, 
        String SrcAddress, 
        String Address,
        String Add,
        String Port, 
        String sequence_adaptations,
        String Adaptations) {

        // Show on the screen capsule/Node data
        n_capsules.setText(Integer.toString(count));
        src_address.setText(SrcAddress);
        dst_address.setText(Address);
        home_address.setText(Add);
        UAPort.setText(Port);
        Local_adaptation.setText(sequence_adaptations);
        Accum_adaptation.setText(Adaptations);
    }

    public void setArgs(KeyArgs k) 
        throws Exception
    {
        // super.setArgs(k);

        int numAdapts = 0;
        
        for (int i = 0; i < k.length(); i++) {
            if (k.key(i).equals("-numAdapts")) {
                numAdapts = Integer.parseInt(k.arg(i));
                thePlan = new int[numAdapts];
                k.strike(i);
                
            } else if (k.key(i).equals("-doProxy")) {
                if (k.arg(i).equals("true"))
                    doProxy = true;
                
                k.strike(i);
                
            } else if (k.key(i).equals("-protocolName")) {
                protocolName = new String(k.arg(i));
                
                k.strike(i);
                
            } else if (k.key(i).equals("-adaptSeq")) {
                StringTokenizer planST = new StringTokenizer(k.arg(i));

                for (int j = 0; j < numAdapts; j++) {
                    thePlan[j] = Integer.parseInt(planST.nextToken());
                }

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
