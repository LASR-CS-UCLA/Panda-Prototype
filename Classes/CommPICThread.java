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
  short port;//ANTS port

  int count;
  String sequence_adaptations;
  DATACapsule capsule;
  int Address;
  String Port;
  //int PORT;//Port for comm. with UA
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
    PORT=defaultPort;   //Well known port for 
                          // PIC-PA communication 
    PORT=PINport;
    //System.out.println("PORT PINport"+PINport+"POUTport "+POUTport);
    len = defaultBufferLength;
    DatagramSocket withPIC;
    int signal=0;
    int srcPort;
  
    Sessions S = new Sessions();

    try {
//      withPIC=new DatagramSocket(PORT);
      withPIC=new DatagramSocket();	// Don't care what the address is
      
      if (PINport == 2500)
          DatagramSocketControl.addProxy(withPIC, 4001);
      
      byte[] buffer = new byte[len];
      while (true) {

	PacketFromPIC = new DatagramPacket(buffer, buffer.length);
	System.out.println("Wait for packet from UA");
	try {
	  withPIC.receive(PacketFromPIC);
          System.out.println("Got Packet");

          InetAddress iaDestAddr= DatagramSocketControl.getLastRecvDestAddr(withPIC);
          int iDestPort = DatagramSocketControl.getLastRecvDestPort(withPIC);

          srcPort = PacketFromPIC.getPort();


          // Check to see if it was a Close Message
          byte[] bAddress = iaDestAddr.getAddress();
          if (bAddress[0] == 0 && bAddress[1] == 0 &&  bAddress[2] == 0 &&
              bAddress[3] == 0) {
              System.out.println("Packet was close packet from: " +
                  PacketFromPIC.getAddress().toString() + ':' + PacketFromPIC.getPort());
              continue;
          }


          

	  String Indata= new String(PacketFromPIC.getData(),0,
				    PacketFromPIC.getLength());

	  System.out.println("Received URRA: "+Indata);

	  StringTokenizer st = new StringTokenizer(Indata);

          // Not necesary now that we've integrated with transparent, this
          // stuff is not necessary...
//	  String Address = st.nextToken();
//	  String Port = st.nextToken();
          StringTokenizer addrST = new StringTokenizer(iaDestAddr.getHostName(), ".");
	  String Address = addrST.nextToken();
	  String Port = Integer.toString(iDestPort);
	  String Data = st.nextToken();

          System.out.println("DestAddr is:  " + Address + ":" + Port);
	  
	  //String Data = st.nextToken();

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
	    signal=0; 
	  else 
	    signal=1;
	  // Sequence of adaptations is put into CACHE
	  //System.out.println
	  //	    ("AGA "+SID.getSessionID()+" "+sequence_adaptations);

	  //n.ALEX.put(SID.getSessionID(), sequence_adaptations);

	  ByteArray Buf = new ByteArray(payload, 0, payload.length);
          
	  //System.out.println(" BUF dlina "+Buf.length()+" NASHA DATA BEFORE "+
	  //	     Buf.getString(0,0,Buf.length()));
	  //System.out.println("("+new String(PacketFromPIC.getData())+") "+
	  //Integer.toString(PacketFromPIC.getLength()-
	  //Address.length()-Port.length()-2));
	  /*
	  for(int i=PacketFromPIC.getData().length-
		Address.length()-Port.length()-2;
	      i<Buf.length();
	      i++) {
	    Buf.setByte(i,(byte)' ');
	  }*/
	  //System.out.println("NASHA DATA "+
	  //	     Buf.getString(0,0,Buf.length()));
	  // Sending fake capsule for the init. of the Node var.
	  // to be able to use Cache
	  DATACapsule cap=new DATACapsule(port,port,
					p.thisNode().getAddress(),
					Buf,0,0,"",0);
	  p.send(cap);

	  //  p.thisNode().getCache().put(1, 
	  //		    sequence_adaptations,1000000);

	  // Capsule created
	  // port is the port that PA uses
	  // Port is the port that UA uses
	  //System.out.println("AAAAAAAAA "+Address);
	  InetAddress ia=InetAddress.getByName(Address);
	  String ad = ia.toString();
	  ad=ad.substring(ad.indexOf("/")+1);
	  SrcAddress=ia.getHostName();
	  //System.out.println(ad+" port "+port);
	  int tar=n.routes.getAN_Dst(Address);
	  try {
	    tar=NodeAddress.fromString("18.31.12.3");
	  } catch(Exception e) {
	    System.err.println(e);
	  }
	  //System.out.println("TAR "+tar);
	  DATACapsule capsule = new DATACapsule(port,
						port,
						tar,
						Buf,
//						PORT,
						srcPort,
						n.getAddress(),
						SID.getSessionID(),
						signal);
	  //  Capsule is sent
	  System.out.println("The packet is sent to the next PA "+capsule.length());
	  p.thisNode().getCache().put(SID.getSessionID(), 
				      sequence_adaptations,
				      1000000);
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

	    //n_capsules.setText(Integer.toString(count));
	    //src_address.setText(InetAddress.getLocalHost().
	    //		toString());
	//dst_address.setText(Address);
	//  UAPort.setText(Integer.toString(PORT));
      
	    //string_data.setText(Data);
	    //System.out.println("AAAAAAA "+adapt);
	    //Local_adaptation.setText(adapt);
	    //Accum_adaptation.setText("");

	}
	catch (IOException e) {
	  System.err.println(e);
	}
      }//while
    }//end try
    catch (SocketException se) {
      System.err.println(se);
    } catch (IOException se) {
        System.err.println(se);
        // END OF ACTIONS AS SENDER
    }
    
  }
}
