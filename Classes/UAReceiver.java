import java.net.*;
import java.io.*;

public class UAReceiver {

  protected static int defaultPort = 4001;
  protected static int defaultBufferLength = 512;

  public static void main(String argv[]) {

    int port=defaultPort;
    int len=defaultBufferLength;
    DatagramPacket incoming;

    try {
      DatagramSocket ds=new DatagramSocket(port);
      byte[] buffer = new byte[len];
      while (true) {
	incoming = new DatagramPacket(buffer, buffer.length);
	System.out.println("UAReceiver-PIC: Wait for a message on port:  " + ds.getLocalPort());
	try {
	  ds.receive(incoming);
	  String S=new String(incoming.getData());
	  System.out.println("UAReceiver-PIC: Received "+S);
          System.out.println("UAReceiver packet from port:  " + incoming.getAddress().getHostName() + ':' + incoming.getPort());
	  System.out.println();
	}
	catch (IOException e) {
	  System.err.println(e);
	}
      }//while
    }//end try
    catch (SocketException se) {
      System.err.println(se);
    }

  } //end main
}// end class

