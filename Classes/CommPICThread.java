package FMG.Panda;

import java.awt.*;
import java.net.*;
import java.io.*;
import utils.*;
import java.util.*;
import ants.*;

import FMG.IPcept.*;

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
    String Port;
    ByteArray BA;
    SessionID SID;
    String Adaptations;
    String SrcAddress;
    String Data;



    public CommPICThread(int PORT,
                         int pinport,
                         int poutport,
		         Node na,
		         PA pa,
		         short port) {
        
        this.PORT=PORT;
        PINport=pinport;
        POUTport=poutport;
        p=pa;
        this.n=na;
        this.port=port;

        int count = 0;
        sequence_adaptations="";
        Port ="";

        //protected static int defaultPort=2000;
        int defaultBufferLength=512;
    }


    
    public void run() {
        // ACTIONS AS SENDER

        int defaultPort=4000;
        int defaultBufferLength=512;
        int PORT, PINPORT, POUTPORT;
        
        DatagramPacket PacketFromPIC;
        int len;
        Integer c = new Integer(0);
        PORT=defaultPort;   //Well known port for PIC-PA communication 
        PORT=PINport;
        
        len = defaultBufferLength;
        DatagramSocket withPIC;
        int signal = 1;
        int srcPort;
        
        Sessions S = new Sessions();
        
        try {
            withPIC=new DatagramSocket();	// Don't care what the address is
            
            if (PINport == 2500)
                DatagramSocketControl.addProxy(withPIC, 4001);
            
            byte[] buffer = new byte[len];
            while (true) {
                
                PacketFromPIC = new DatagramPacket(buffer, buffer.length);
                try {
                    withPIC.receive(PacketFromPIC);
                    
                    InetAddress iaDestAddr =
                        DatagramSocketControl.getLastRecvDestAddr(withPIC);
                    int iDestPort = DatagramSocketControl.getLastRecvDestPort(withPIC);
                    
                    srcPort = PacketFromPIC.getPort();
                    
                    // Check to see if it was a Close Message
                    byte[] bAddress = iaDestAddr.getAddress();
                    if (bAddress[0] == 0 && bAddress[1] == 0 &&  bAddress[2] == 0 &&
                        bAddress[3] == 0) {
                        
                        // Need to shut down the session here...
                        continue;
                    }
                    
                    
                    String destIPAddr = iaDestAddr.toString();
                    destIPAddr = destIPAddr.substring(destIPAddr.indexOf("/") + 1);
                    
                    String srcIPAddr = PacketFromPIC.getAddress().toString();
                    srcIPAddr = srcIPAddr.substring(srcIPAddr.indexOf("/") + 1);
                    
                    String Indata= new String(PacketFromPIC.getData(),0,
                        PacketFromPIC.getLength());
                    
                    StringTokenizer st = new StringTokenizer(Indata);
                    
                    StringTokenizer addrST = new StringTokenizer(iaDestAddr.getHostName(), ".");
                    String Address = addrST.nextToken();
                    String Port = Integer.toString(iDestPort);
                    String Data = st.nextToken();
                    
                    byte[] payload = new byte[Data.length()];
                    Data.getBytes(0, Data.length(), payload, 0);
                    
                    //Sequence of adaptations is found
                    sequence_adaptations = p.AskPOC(Address, 
                        Port, 
                        Data,
                        "");
                    // Session ID is detected
                    SessionID SID = S.getSessionID(
                        Integer.toString(n.getAddress()),
                        Address,Port);
                    
                    if(SID.getLastPacketNumber() % 100 == 0) 
                        signal = 1; 
                    else 
                        signal = 0;
                    // Sequence of adaptations is put into CACHE
                    
                    ByteArray Buf = new ByteArray(payload, 0, payload.length);
                    
                    // Sending fake capsule for the init. of the Node var.
                    // to be able to use Cache
                    DATACapsule cap=new DATACapsule(p.thisNode().getAddress(), port,
                        p.thisNode().getAddress(), port,
                        "", 0,
                        "", 0,
                        "",
                        0,
                        Buf);
                    p.send(cap);
                    
                    // Capsule created
                    // port is the port that PA uses
                    // Port is the port that UA uses
                    // YUK!! Have to fix this Port/port ambiguity
                    
                    InetAddress ia=InetAddress.getByName(Address);
                    String ad = ia.toString();
                    ad=ad.substring(ad.indexOf("/")+1);
                    SrcAddress=ia.getHostName();
                    int tar=n.routes.getAN_Dst(Address);
                    try {
                        tar=NodeAddress.fromString("18.31.12.3");
                    } catch(Exception e) {
                        System.err.println(e);
                    }
                    DATACapsule capsule = new DATACapsule(tar, port,
                        n.getAddress(), port,
                        destIPAddr, iDestPort,
                        srcIPAddr, srcPort,
                        SID.getSessionID(),
                        signal,
                        Buf);
                    p.thisNode().getCache().put(SID.getSessionID(), 
                        sequence_adaptations,
                        1000000);
                    //  Capsule is sent
                    p.send(capsule);
                    count++;
                    p.pokaz(count, 
                        SrcAddress, 
                        Address,
                        Integer.toString(n.getAddress()),
                        Port, 
                        Data, 
                        sequence_adaptations,
                        Adaptations);
                    
                    // Show on the screen capsule/Node data
                }
                catch (IOException e) {
                    System.err.println(e);
                }
            }//while
            
        } catch (SocketException se) {
            System.err.println(se);
        } catch (IOException se) {
            System.err.println(se);
            // END OF ACTIONS AS SENDER
        }
    }
}
