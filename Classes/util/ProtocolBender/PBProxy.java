import java.io.*;
import java.net.*;
import java.util.*;

/**
 * An application that listens for connections and serves a simpleb
 * HTML document.
 */
public class PBProxy {
    
    private static DatagramSocket socket = null;
    private static DatagramPacket recvPacket, sendPacket;
    private static int hostPort = 8800;
    private static int CMDPORT = 8810;
    private static String host;
    private static int lastpacket = -1;
    private static int thispacket = 0;    
    
    
    public static void main(String args[]) {
	ServerSocket serverSocket = null;
	Socket clientSocket = null;
	int connects = 0;
	host = args[0];
	try
        {
            // Create the server socket
            serverSocket = new ServerSocket(8801, 5);
            
            while (true)
            {
                // Wait for a connection
                clientSocket = serverSocket.accept();
                
                //Service the connection
                ServiceClient(clientSocket);
                connects++;
            }
//            serverSocket.close();
        }
        catch (IOException ioe)
        {
            System.out.println("Error in SimpleWebServer: " + ioe);
            ioe.printStackTrace();
        }
    }
    
    public static void ServiceClient(Socket client) throws IOException
    {
        BufferedReader inbound = null;
        OutputStream outbound = null;
	StringTokenizer tokenizer;
	byte[] ele;
	int len;
	Vector fullbuff = new Vector(200);
	int counter = 0;
        try
        {
            // Acquire the streams for IO
            inbound = new BufferedReader(
                new InputStreamReader(client.getInputStream()) );
	    outbound = client.getOutputStream();
            // Format the output (response header and tiny HTML document)
	    
            
            String inputLine;
	    inputLine = inbound.readLine();
	    tokenizer = new StringTokenizer(inputLine);
	    tokenizer.nextToken();
	    System.out.println(inputLine);
	    Thread  ut = new UDPtrans(fullbuff, host, hostPort, tokenizer.nextToken());
	    ut.setPriority(Thread.MAX_PRIORITY);
	    ut.start();
	    Thread.yield();
	    outbound.write(new String("HTTP/1.1 200 OK\nContent-Type: video/mpeg\n\n").getBytes());
	    while(ut.isAlive() || counter < fullbuff.size()) {
                Thread.yield();
                
		if(fullbuff.size() > counter) {
                    ele = ((DatagramPacket) (fullbuff.elementAt(counter))).getData();
                    len = ((DatagramPacket) (fullbuff.elementAt(counter))).getLength();
                    System.err.println("Length: " + len);
                    outbound.write(ele,2,len-2); 
                    counter++;
                    
                }
	    }
            
        } catch (Exception e) { e.printStackTrace(); }
        finally
        {
            // Cleanupb
            System.out.println("Cleaning up connection: " + client);
            outbound.close();
            inbound.close();
            client.close();
        }
    }
    
    private static void sleep(int a)
    {
        try
        {
            Thread.currentThread().sleep(a);
        }
        catch (InterruptedException e)
        {
        }
    }
    
}

class UDPtrans extends Thread implements Runnable {
    DatagramSocket socket;
    Vector buffer;
    String host;
    String request;
    int hostPort;
    int CMDPORT;
    int stride = 25*1024;
    
    public UDPtrans (Vector bufferarg, String hostarg, int hostPortarg, String requestarg) {
        buffer = bufferarg;
        host = hostarg;
        hostPort = hostPortarg;
        request = requestarg;
        CMDPORT = hostPort+10;
    }
    
    public void run() {
        DatagramPacket recvPacket, sendPacket;
        int thispacket, lastpacket;
        thispacket = -1;
        lastpacket = -1;
        try {
            socket = new DatagramSocket();
//      socket.setSoTimeout(2000);
            
            InetAddress hostAddress = InetAddress.getByName(host);
            byte sendbuf[] = request.getBytes();
            sendPacket = new DatagramPacket(sendbuf,sendbuf.length,hostAddress,hostPort);
            socket.send(sendPacket);
            
            while(socket != null) {
                recvPacket = new DatagramPacket(new byte[stride+ 2],stride + 2);
                socket.receive(recvPacket);
                
                thispacket = recvPacket.getData()[0];
//	  System.err.println("Got packet # " + thispacket + "; size: " + recvPacket.getData().length);
                
                buffer.addElement(recvPacket);  
                
                if((byte) lastpacket != (byte) (thispacket - 1))
                    System.out.println("Missed " + Math.abs(thispacket-lastpacket) + " packets.");
                lastpacket = thispacket;
                if(recvPacket.getData()[1] == (byte) 1) {
                    System.err.println("Got last packet.");
                    System.err.println("Sending ack.");
                    sendPacket = new DatagramPacket(sendbuf,sendbuf.length,hostAddress,CMDPORT);
                    socket.send(sendPacket);
                    throw new ThreadDeath();
                }
            }
        } catch (Exception e) {e.printStackTrace();}
    }
}
