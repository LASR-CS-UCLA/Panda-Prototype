import java.net.*;
import java.io.*;
import java.util.*;

public class ProtocolBender {
    int MYPORT = 8800;
    int ACKPORT = 8810;
    DatagramSocket  socket = null;
    DatagramPacket recvPacket, sendPacket;
    byte buffer[];
    URL site;
    Vector fullbuff;
    boolean acked = false;
    int bytesread;
    byte []bytebuffer;
    byte []bytebuffertmp;
    int bytebufferlen;
    int stride = 25*1024;	// UDP Packet Size  (change in both files)
    int packetstosend;
    int i = 0;
    int sleepTime = 100;	// Sleep between packet send
    InputStream sitestream;
    DatagramSocket acksocket;

    
    public ProtocolBender() {
        while(true) {
            try {
                socket = new DatagramSocket(MYPORT);
                
                acksocket = new DatagramSocket(ACKPORT);
            } catch (SocketException se) { se.printStackTrace(); }
            while(socket != null) {
                try {
                    socket.setSoTimeout(0);
                } catch (SocketException se) {se.printStackTrace();}
                bytebufferlen = 0;
                bytebuffer = bytebuffertmp = null;
                fullbuff = new Vector(200);
                buffer = new byte[1*1024]; 
                try {
                    recvPacket =  new DatagramPacket(new byte[512],512);      
                    
                    socket.receive(recvPacket);
                    if (new String(recvPacket.getData()).charAt(0) == '/') {
                        site = new URL(new String(recvPacket.getData()).substring(1));
                    }
                    else {
                        site = new URL(new String(recvPacket.getData()));
                    }
                    
                    System.out.println("retrieving: " + new String(recvPacket.getData()));
                    
                    sitestream = site.openStream();
                    
                    
                    
                    while((bytesread = sitestream.read(buffer))!=-1) {
                        bytebuffertmp = bytebuffer;
                        bytebuffer = new byte[bytebufferlen + bytesread];
                        
                        if(bytebuffertmp != null) 
                            System.arraycopy(bytebuffertmp,0,bytebuffer,0,bytebufferlen);
                        System.arraycopy(buffer,0,bytebuffer,bytebufferlen,bytesread);
                        
                        bytebufferlen+=bytesread;
                        
                        if(bytebufferlen>=stride) {
                            System.out.println("Read " + bytebuffer.length + " bytes.");
                            
                            byte [] buffer = new byte[bytebufferlen + 2];
                            
                            System.arraycopy(bytebuffer,0, buffer, 2, bytebufferlen);
                            
                            buffer[0] = (byte) i;
                            buffer[1] = (byte) 0;
                            
                            sendPacket = new DatagramPacket(buffer, buffer.length, 
                                recvPacket.getAddress(), recvPacket.getPort());
                            try {
				Thread.sleep(sleepTime);
                                socket.send(sendPacket);
                            } catch (IOException ie) {ie.printStackTrace();}
                            bytebufferlen = 0;
                            bytebuffer = bytebuffertmp = null;
                            i++;
                            
                            
                        }
                        
                    }
                    
                    System.out.println("fin: Read " + bytebuffer.length + " bytes.");
                    
                    sitestream.close();
                } catch (FileNotFoundException fe) {System.out.println("File not found: " + new String(recvPacket.getData())); continue; }
                catch (Exception e) { continue; } //e.printStackTrace(); }	  	    
                byte [] buffer = new byte[bytebufferlen + 2];
                
                
                System.arraycopy(bytebuffer,0, buffer, 2, bytebufferlen);
                
                buffer[0] = (byte) i;
                buffer[1] = (byte) 1;
                
                sendPacket = new DatagramPacket(buffer, buffer.length, 
                    recvPacket.getAddress(),recvPacket.getPort());
                try {
                    socket.send(sendPacket);
                    
                    Thread.sleep(120);
                    
                    System.err.println("Sent final chunk.");
                    
                    socket.setSoTimeout(1000);      
                } catch (Exception e) { e.printStackTrace(); }	
                //	recvPacket = new DatagramPacket(new byte[512],512);
                while(!acked) {
                    
                    
                    try {
                        acked = true;
                        System.err.println("Waiting for ack.");
                        acksocket.receive(recvPacket);
                    } catch (Exception e) {
                        acked = false; 	
                        System.err.println("Resending final chunk."); 
                        try {
                            socket.send(sendPacket); 
                        } catch (Exception et) {et.printStackTrace();}
                    }  	
                    
                }
                System.err.println("Got ack.");
                
            } 
        }
        // } catch (Exception e) {e.printStackTrace();}
    }
    
    
    public static void main(String args[]) {
        ProtocolBender pb = new ProtocolBender();
    }
}







