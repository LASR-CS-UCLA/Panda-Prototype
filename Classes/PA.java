package FMG.Panda;

import java.awt.*;
import java.net.*;
import java.io.*;
import java.util.*;
import java.lang.reflect.*;
import utils.*;
import ants.*;

import FMG.IPcept.*;

/**
 * receiver
 *
 * 
 */

public class PA extends Application //implements Runnable
{
    int count = 0;
    String sequence_adaptations = "";
    SessionID SID;
    ByteArray Adaptations;
    DatagramSocket proxySock;
    
    public boolean doProxy = false;

    // Data for the POC / Plan
    int[] thePlan;
    
    public PandaProtocol theProtocol;
    public String protocolName = "FMG.Panda.PandaProtocol"; // The protocol default name
    private Constructor pDataCapConstructor; // The protocol data capsule constructor

    Label n_capsules, src_address, dst_address, home_address, 
        string_data,UAPort, Local_adaptation, Accum_adaptation;

    
    synchronized public void receive(Capsule cap) {

        super.receive(cap);

        if (cap instanceof PandaDataCapsule) {
            count++;
            
            PandaDataCapsule capsule = (PandaDataCapsule) cap;

            // See if this was a "null" capsule used for priming the
            // Cache.  If so, discard it.
            if (capsule.SID.equals(""))
                return;
            
            ByteArray B = new ByteArray(capsule.data, 0);
            // The payload as a string;
            String Data = B.getString(0, 0, B.length());
            
            Adaptations = capsule.adaptations;
            SID = new SessionID(capsule.SID);

            if (capsule.getDst() == thisNode().getAddress()) {
                // the capsule arrived to its destination

                if (capsule.planning == 1) {
                    // This is a planning capsule.  Get the sequence of
                    // adaptations from the POC, and run them.
                    sequence_adaptations = AskPOC(Integer.toString(capsule.getDst()), 
                        Integer.toString(capsule.srcIPPort), B, 
                        Adaptations.getString(0,0,Adaptations.length()));

                    // Put the adaptations in the cache
                    thisNode().getCache().put(SID.getSessionID(), 
                        sequence_adaptations, Integer.MAX_VALUE);

                    // Run them.
                    capsule.runAdaptationsForward(thisNode());
                    
                }
                
                try {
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

	
            } else {
                // the capsule visted this PA just for 
                // planning/adaptation
                sequence_adaptations = AskPOC(Integer.toString(capsule.getDst()), 
                    Integer.toString(capsule.srcIPPort), B, 
                    Adaptations.getString(0,0,Adaptations.length()));

                // May need to initialize the cache by sending a "null"
                // capsule to ourselves, but we don't do that now...
                
                // Put the adaptations in the cache
                thisNode().getCache().put(SID.getSessionID(), 
                    sequence_adaptations, Integer.MAX_VALUE);

                PandaDataCapsule capsule1 = newProtoDataCapsule(capsule.getDst(), port,
                    capsule.srcAntsAddr, port,
                    capsule.destIPAddr, capsule.destIPPort,
                    capsule.srcIPAddr, capsule.srcIPPort,
                    SID.getSessionID(),
                    capsule.planning,
                    true,
                    capsule.data);

                send(capsule1);
            }
            
            updatePADisplay(count, 
                Integer.toString(capsule.srcAntsAddr),
                Integer.toString(capsule.getDst()),
                Integer.toString(thisNode().getAddress()),
                Integer.toString(capsule.srcIPPort),
                Data, 
                sequence_adaptations,
                Adaptations.getString(0,0,Adaptations.length()));
        }
    }

    
    public void updatePADisplay(int count, 
        String SrcAddress, 
        String Address,
        String Add,
        String Port, 
        String Data, 
        String sequence_adaptations,
        String Adaptations) {

        // Show on the screen capsule/Node data
        n_capsules.setText(Integer.toString(count));
        src_address.setText(SrcAddress);
        dst_address.setText(Address);
        home_address.setText(Add);
        UAPort.setText(Port);
        string_data.setText(Data);
        Local_adaptation.setText(sequence_adaptations);
        Accum_adaptation.setText(Adaptations);
    }

    
    public boolean handleEvent(Event evt) {
        if (evt.id == Event.ACTION_EVENT) {
            new Thread(this).start();
            return true;
        } else {
            return super.handleEvent(evt);
        }
    }

    
    public void run() {  }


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
                StringTokenizer planST = new StringTokenizer(k.arg(i), ",");

                for (int j = 0; j < numAdapts; j++) {
                    thePlan[j] = Integer.parseInt(planST.nextToken());
                }

                k.strike(i);
            }
        }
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
        

    public void start() 
        throws Exception {
        System.out.println("PANDA Application starts");

        // Create a socket for PA -> UA communication
        proxySock = new DatagramSocket();
        DatagramSocketControl.setDontProxy(proxySock);

        // Register the Protocol
        try {
            String tmp = protocolName;
            Class protoClass, pDataCapClass;
            
            if (tmp.equals("FMG.Panda.PandaProtocol")) {
                // Default protocol
                protoClass = Class.forName(tmp);
                theProtocol = (PandaProtocol) protoClass.newInstance();
                thisNode().register((Protocol) theProtocol);

                // Set the name of the DataCapsule
                tmp = "FMG.Panda.PandaDataCapsule";
            } else {
                // Using new protocol, put on the correct prefix
                tmp = "FMG.Panda.Protocols." + tmp;
                protoClass = Class.forName(tmp);
                theProtocol = (PandaProtocol) protoClass.newInstance();
                thisNode().register((Protocol) theProtocol);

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
        CommPICThread rt = new CommPICThread(thisNode(),
            this,
            port,
            theProtocol.getAppIPPort());
        
        rt.start();

        // Startup the display for the PA
        initPADisplay();
    }
  

    public PA() 
        throws Exception {
        super();
    }


    public void initPADisplay() {
        // Create a window for the PA
        resize(500, 300);
        
        // 2 rows by 2 columns with 2 pixel point 
        // spaces in between them
        setLayout(new BorderLayout()); 
        
        Panel outputDisplay = new Panel();
        outputDisplay.setLayout(new GridLayout(10, 5, 3, 3));
        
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

        outputDisplay.add(new Label
            ("String part of capsule data", Label.LEFT));
        string_data = new Label("", Label.LEFT);
        outputDisplay.add(string_data);

        outputDisplay.add(new Label("Local Adpt: ", Label.LEFT));
        Local_adaptation = new Label("", Label.LEFT);
        outputDisplay.add(Local_adaptation);

        outputDisplay.add(new Label("Accum. Adpt: ", Label.LEFT));
        Accum_adaptation = new Label("", Label.LEFT);
        outputDisplay.add(Accum_adaptation);


        Panel topPanel = new Panel();
        topPanel.setLayout(new GridLayout(2, 2, 1, 1));

        topPanel.add(outputDisplay);
    
        add("Center", topPanel);
        show();
}


    
    public String AskPOC(String Address, 
        String Port, 
        ByteArray Data,
        String Adaptations) {

        String tmp = new String("");
        
        if (thePlan == null)
            return tmp;
        
        for (int j = 0; j < thePlan.length; j++) {
            tmp = tmp + thePlan[j] + ' ';
        }
        tmp = tmp.trim();
        
        return tmp;
    }


}
