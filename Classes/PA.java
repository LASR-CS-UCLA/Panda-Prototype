package FMG.Panda;

import java.awt.*;
import java.net.*;
import java.io.*;
import utils.*;
import java.util.*;
import ants.*;

import FMG.IPcept.*;

/**
 * receiver
 *
 * 
 */

public class PA extends Application //implements Runnable
{

    int count = 1;
    String sequence_adaptations="";
    DATACapsule capsule;
    int Address;
    String Port ="";
    int PORT;//Port for comm. with UA
    ByteArray BA;
    SessionID SID;
    ByteArray Adaptations;
    String SrcAddress;
    String Data;
    DatagramSocket proxySock;

    int PINport, POUTport;

    Label n_capsules, src_address, dst_address, home_address, 
        string_data,UAPort, Local_adaptation, Accum_adaptation;

    synchronized public void receive(Capsule cap) {

        super.receive(cap);

        System.out.println("RECEIVED A ");

        if(cap instanceof DATACapsule) {
            count++;
            Integer c= new Integer(0);
            DATACapsule capsule = (DATACapsule)cap;
            Address = capsule.getDst();
            PORT = capsule.PORT;
            Port = c.toString(PORT);
            ByteArray B = new ByteArray(capsule.data,0);
            SID= new SessionID(capsule.SID);
            Adaptations = capsule.adaptations;
            SrcAddress = c.toString(capsule.ADDRESS);
            Data = B.getString(0,0,B.length());
            //System.out.println("NOW we are here"+Data);

            if(capsule.getDst() == thisNode().getAddress()) {
                // the capsule arrived to its destination
                //System.out.println("SSSSSSSSSSS");
                try {
                    Data = SrcAddress+" "+Port+" "+Data; // Packet for PIC
                    //System.out.println("A Teper "+Data);
                    InetAddress ia = InetAddress.getLocalHost();
                    byte[] data = new byte[Data.length()];
                    Data.getBytes(0, Data.length(), data,0);
                    //System.out.println(new String(data));

                    DatagramSocketControl.addMasqueradePair(proxySock,
                        ia, POUTport, InetAddress.getByName("iching"),
                        PORT);

                    System.out.println("Sending pkt to destination:  " + ia.toString() + POUTport);
                    
                    DatagramPacket toPIC = new 
                        DatagramPacket(data, data.length, ia, POUTport);

                    // Need to set masquerade...
                    proxySock.send(toPIC);
                }
                catch(IOException e) {
                    System.err.println(e);
                }

	
            } else {
                // the capsule visted this PA just for 
                // planning/adaptation
                //System.out.println("HERE HERE");
                sequence_adaptations = AskPOC(c.toString(Address), 
                    Port, 
                    Data, 
                    Adaptations.getString(0,0,Adaptations.length()));
                //We need to send fake capsule to initialize all variables
                //in the Node (that will allow us to use Cache
                //DataCapsule caps=new DataCapsule(port,port,
                //			thisNode().getAddress(),
                //			capsule.data);
                //send(caps);

                thisNode().getCache().put(SID.getSessionID(), 
                    sequence_adaptations,1000000);
                //System.out.println("SID ADAPT "+SID.getSessionID()+
                //			   " "+sequence_adaptations);
                //thisNode().ALEX.put(SID.getSessionID(), sequence_adaptations);

                DATACapsule capsule1 = new DATACapsule(port,
                    port,
                    capsule.getDst(),
                    capsule.data,
                    PORT,
                    capsule.ADDRESS,
                    SID.getSessionID(),
                    capsule.signal);


                capsule1.MergeSeqAdp(
                    capsule.adaptations.getString(0,0,capsule.adaptations.length()));
                //System.out.println("AABBAA "+capsule1.adaptations);
                send(capsule1);
            }
            //System.out.println("DATA DATA DATA "+Data);
            pokaz(count, 
                SrcAddress, 
                Integer.toString(Address),
                Integer.toString(thisNode().getAddress()),
                Port, 
                Data, 
                sequence_adaptations,
                Adaptations.getString(0,0,Adaptations.length()));
        }
    }

    public void pokaz(int count, 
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
        //System.out.println("AGAIN DATA "+Data);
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

    public void run() {

        ;
    }



    public void setArgs(KeyArgs k) 
        throws Exception
    {
        //super.setArgs(k);
        for (int i = 0; i < k.length(); i++) {
            if (k.key(i).equals("-PINport")) {
                PINport = Integer.parseInt(k.arg(i));
                k.strike(i);
            } else if (k.key(i).equals("-POUTport")) {
                POUTport = Integer.parseInt(k.arg(i));
                k.strike(i);
            }
        }
    }

    public void start() 
        throws Exception {

        //protected static int defaultPort=2000;
        int defaultBufferLength=512;
        
        proxySock = new DatagramSocket();
        DatagramSocketControl.setDontProxy(proxySock);
        
        thisNode().register(new Protocol1());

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
            ("String part of capsule data", 
                Label.LEFT));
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

        System.out.println("PANDA Application starts");
        thisNode().register(new Protocol1());

 
        CommPICThread rt = new CommPICThread(PORT, 
            PINport, 
            POUTport, 
            thisNode(),
            this,
            port);
        rt.start();

    }
  

    public PA() 
        throws Exception 
    {
        super();
    }

    public String AskPOC(String Address, 
        String Port, 
        String Data,
        String Adaptations) {
        if(Address=="11111111" && Port=="22222")
            return "1 2 3";
        else 
            return "1 2 3";
    }


}
