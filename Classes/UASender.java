import java.net.*;
import java.io.*;

public class UASender extends Thread{

  protected static int defaultPort = 4001;
  protected static String defaultLine = "0123456789";
  protected static String defaultAddress = "localhost";

  public static void main(String argv[]) {

    DatagramPacket incoming;
    String line = defaultLine;
    int port = defaultPort;
    String address = defaultAddress;
    int times=0;

    try {
      try {
	address = argv[0];
      }
      catch (Exception e) {
	address = defaultAddress;
      }

      try {
	port = Integer.parseInt(argv[1]);
      }
      catch (Exception e) {
	port = defaultPort;
      }

      try {
	line = argv[2];
      }
      catch (Exception e) {
	line = defaultLine;
      }

      try {
	times = Integer.parseInt(argv[3]);
      }
      catch (Exception e) {
	times=1;
      }
      System.out.println("Times "+times);
      InetAddress ia;
      if(address=="localhost")
	ia = InetAddress.getLocalHost(); 
      else
	ia = InetAddress.getByName(address);

      DatagramSocket theSocket = new DatagramSocket();

      System.out.println("UASender on Port:  " + theSocket.getLocalPort());
      
      // This stuff not needed anymore now that we've integrated with
      // Transparent proxy
//      String ad=ia.getHostName();
//      String po=Integer.toString(port);
//      line = ad+" "+po+" "+line;

      byte[] data = new byte[line.length()];
      line.getBytes(0, line.length(), data,0);
      DatagramPacket theOutput = new 
        DatagramPacket(data, data.length, ia, port);
      char c='0';
      for(int i=0;i<times ;i++) {
	theOutput = new DatagramPacket(data, data.length, ia, port);
	int j1=i%9;
	for(int j=0; j<data.length; j++) {
	  data[j]=(byte)(c+j1);
	}
 	System.out.println("Sent: "+ new String(data, 0)); 
 	theSocket.send(theOutput);
 	sleep(50);
      }


    } catch(Exception e) {
      e.printStackTrace();
    }
    
  } //end main
}// end class












