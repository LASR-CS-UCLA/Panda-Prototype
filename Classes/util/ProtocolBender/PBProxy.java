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
    
    public static void ServiceClient(Socket client) throws IOException {
        BufferedReader inbound = null;
        OutputStream outbound = null;
        BufferedOutputStream boutbound = null;
        StringTokenizer tokenizer;
        byte[] ele;
        int len;
        int counter = 0;
        try
        {
            // Acquire the streams for IO
            inbound = new BufferedReader(
                new InputStreamReader(client.getInputStream()) );
            outbound = client.getOutputStream();
            boutbound = new BufferedOutputStream(outbound);
            // Format the output (response header and tiny HTML document)
	    
            
            String inputLine;
            inputLine = inbound.readLine();
            tokenizer = new StringTokenizer(inputLine);
            tokenizer.nextToken();
            //System.out.println(inputLine);
            UDPtrans ut = new UDPtrans(host, hostPort, tokenizer.nextToken());
            //ut.setPriority(Thread.MAX_PRIORITY);
            ut.start();
            Thread.yield();
            boutbound.write(new String("HTTP/1.1 200 OK\nContent-Type: video/mpeg\n\n").getBytes());
            
            while (ut.isAlive() || ut.isFull()) {

                if (!ut.isFull()) {
		    Thread.currentThread().yield();
                    ut.resume();
                    continue;
                }
                
                if (ut.isFull()) {
                    boutbound.write(ut.buffer, 2, ut.buflen - 2);
                    ut.setEmpty();
                    
                    // System.err.println("Sent Length: " + (ut.buflen -2));
                }
	    }
            
        } catch (Exception e) {
		e.printStackTrace();
        } finally {
            // Cleanupb
            System.out.println("Cleaning up connection: " + client);
            boutbound.close();
            inbound.close();
            client.close();
        }
    }
}

class UDPtrans extends Thread implements Runnable {
    int recvTimeout = 0;
    DatagramSocket socket;
    DatagramPacket lastAckPkt = null;
    String host;
    String request;
    int hostPort;
    int CMDPORT;
    int stride = 100*1024;
    public byte[] buffer = new byte[stride + 2];
    public int buflen = 0;
    boolean buffull = false;
    int lastPktNum = -1;
    
    public UDPtrans (String hostarg, int hostPortarg, String requestarg) {
        host = hostarg;
        hostPort = hostPortarg;
        request = requestarg;
        CMDPORT = hostPort + 10;
    }

    public synchronized boolean isFull() {
        return buffull;
    }
    
    public synchronized void setEmpty() {
        buffull = false;
    }
    
    int recvAndAck(DatagramPacket dp) {
        DatagramPacket ackPkt = null;
        int pktNum = -1;
        
        boolean gotNew = false;
        byte[] ackPayload = new byte[2];
        
        while(!gotNew) {
            try {
                socket.receive(dp);
                
                ackPayload[0] = dp.getData()[0];
                ackPayload[1] = dp.getData()[1];
                
                pktNum = (int) (((ackPayload[0] << 8) & 0xff00) |
                    (ackPayload[1] & 0xff));
                
                ackPkt = new DatagramPacket(ackPayload, ackPayload.length,
                    dp.getAddress(), CMDPORT);
                
                socket.send(ackPkt);
                System.out.println("Sending Ack # " + pktNum);
                if (pktNum == (lastPktNum + 1)) {
                    System.err.println("Got packet # " + pktNum +
                        "; size: " + dp.getLength());
                    gotNew = true;
                }
            } catch(Exception e) {
            }
        }

        lastAckPkt = ackPkt;
        lastPktNum = pktNum;

        return pktNum;
    }
    
    public void run() {
        DatagramPacket recvPacket, sendPacket;
        int pktNum = -1;
        
        try {
            socket = new DatagramSocket();
            socket.setSoTimeout(recvTimeout);
            
            InetAddress hostAddress = InetAddress.getByName(host);
            byte sendbuf[] = request.getBytes();
	    System.out.println("Requesting " + request);
            sendPacket = new DatagramPacket(sendbuf,sendbuf.length,hostAddress,hostPort);
            socket.send(sendPacket);
            
            while (socket != null && (pktNum != 0xffff)) {
                if (isFull()) {
                    yield();
                    continue;
                }
                
                recvPacket = new DatagramPacket(buffer, stride + 2);
                
                pktNum = recvAndAck(recvPacket);
                
                buflen = recvPacket.getLength();
                buffull = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
