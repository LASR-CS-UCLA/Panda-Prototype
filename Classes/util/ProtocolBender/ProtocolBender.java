import java.net.*;
import java.io.*;
import java.util.*;

public class ProtocolBender {
    int MYPORT = 8800;
    int ACKPORT = MYPORT + 10;
    DatagramSocket  socket = null;
    DatagramPacket recvPacket, sendPacket, lastPacket;
    int lastAckNum = -1;
    byte buffer[];
    URL site;
    boolean acked = false;
    int bytesread;
    byte []bytebuffertmp;
    int bytebufferlen;
    int stride = 50*1024;	// UDP Packet Size  (change in both files)
    int packetstosend;
    int i = 0;
    int ackTimeout = 1000;
    //int sleepTime = 50;
    int sleepTime = 0;
    InputStream sitestream;
    DatagramSocket acksocket;
    
    DataInputStream datasitestream;
    byte[] highByte;
    byte[] lowByte;
    byte[] highbuf;
    byte[] lowbuf;
    int highBytesize;
    int lowBytesize;
    
    
    
    
    public ProtocolBender() {
        while(true) {
            try {
                socket = new DatagramSocket(MYPORT);
                
                acksocket = new DatagramSocket(ACKPORT);
            } catch (SocketException se) { se.printStackTrace(); }
            
            while(socket != null) {
                try {
                    socket.setSoTimeout(0);
                    acksocket.setSoTimeout(ackTimeout);
                } catch (SocketException se) {se.printStackTrace();}
                
                bytebufferlen = 0;
                bytebuffertmp = null;
                buffer = new byte[1*1024]; 
                try {
                    recvPacket =  new DatagramPacket(new byte[512],512);      
                    
		    System.out.println("Waiting for request");
                    socket.receive(recvPacket);
		    System.out.println("Got request, parsing");

                    if (new String(recvPacket.getData()).charAt(0) == '/') {
                        site = new URL(new String(recvPacket.getData()).substring(1));
                    } else {
                        site = new URL(new String(recvPacket.getData()));
                    }
                    
                    System.out.println("retrieving: " + site);
                    
                    sitestream = site.openStream();
                    datasitestream = new DataInputStream(sitestream);
                    
                    highByte = new byte[4];
                    lowByte = new byte[4];
                    
                    while (datasitestream.available() > 0) {
                        //System.out.println("available: " +
                        //          datasitestream.available() + " bytes");
                        
                        datasitestream.readFully(highByte);
                        datasitestream.readFully(lowByte);
                        highBytesize = ( ((highByte[0] & 0xff) << 24) | ((highByte[1] & 0xff) << 16) 
                            | ((highByte[2] & 0xff) << 8) | (highByte[3] & 0xff) );
                        lowBytesize = ( ((lowByte[0] & 0xff) << 24) | ((lowByte[1] & 0xff) << 16) 
                            | ((lowByte[2] & 0xff) << 8) | (lowByte[3] & 0xff) );
                        highbuf = new byte[highBytesize];
                        lowbuf = new byte[lowBytesize];
                        datasitestream.readFully(highbuf);
                        datasitestream.readFully(lowbuf);
                        
                        //System.out.println("Read " + highBytesize + " high bytes.");
                        //System.out.println("Read " + lowBytesize + " low bytes.");
                        
                        bytebufferlen = 4 + 4 + highBytesize + lowBytesize;
                        buffer = new byte[bytebufferlen + 2];
                        System.arraycopy(highByte,0,buffer, 2, 4);
                        System.arraycopy(lowByte,0,buffer, 6, 4);
                        System.arraycopy(highbuf,0,buffer,
                            10, highBytesize);
                        System.arraycopy(lowbuf,0,buffer,
                            10 + highBytesize, lowBytesize);
			
			
                        //System.out.println("Sent packet # " + i +
			//    "; size: " + buffer.length);
                        
                        buffer[0] = (byte) ((i & 0xff00) >> 8);
                        buffer[1] = (byte) (i & 0xff);
                        
                        sendPacket = new DatagramPacket(buffer, buffer.length, 
                            recvPacket.getAddress(), recvPacket.getPort());

                        Thread.currentThread().sleep(sleepTime);
                        sendAndAck(sendPacket, i);
                        i++;
                        
                    }
                    
                    //System.out.println("fin: Read " + bytebuffer.length + " bytes.");
                    
                    sitestream.close();
                } catch (FileNotFoundException fe) {
                    System.out.println("File not found: " +
                        new String(recvPacket.getData()));
                    continue;
                } catch (Exception e) {
                    e.printStackTrace();
                }
                
                byte [] buffer = new byte[bytebufferlen + 2];
                
                System.arraycopy(buffer,0, buffer, 2, bytebufferlen);
                
                buffer[0] = (byte) 0xff;
                buffer[1] = (byte) 0xff;
                
                sendPacket = new DatagramPacket(buffer, buffer.length, 
                    recvPacket.getAddress(),recvPacket.getPort());
                
                sendAndAck(sendPacket, 0xffff);
                System.err.println("Sent final chunk.");
            } 
        }
        // } catch (Exception e) {e.printStackTrace();}
    }

    void sendAndAck(DatagramPacket dp, int count) {
        boolean gotAck = false;
        boolean recvDupAck = false;
        DatagramPacket ackpkt = new DatagramPacket(new byte[10], 10);
        int ackNum = -2;
        
        while (!gotAck) {
            try {
                
                if (recvDupAck) {
                    recvDupAck = false;
                    System.out.println("Received dup ack, not sending");
                } else {
                    socket.send(dp);
                }

                acksocket.receive(ackpkt);
                
                ackNum = (int) ((ackpkt.getData()[0] << 8) & 0xff00) |
                    (ackpkt.getData()[1] & 0xff);
                
                if (ackNum == count) {
                    gotAck = true;
                    //System.out.println("Got ACK for packet # " + count);
                } 

                recvDupAck = (ackNum <= lastAckNum);
                
            } catch(InterruptedIOException e) {
                System.out.println("Timeout on ACK for packet # " + count +
                    "; resending");
            } catch(Exception e) {
                e.printStackTrace();
            }
        }

        lastAckNum = ackNum;
    	lastPacket = dp;
    }
    
    
    public static void main(String args[]) {
        ProtocolBender pb = new ProtocolBender();
    }
}
