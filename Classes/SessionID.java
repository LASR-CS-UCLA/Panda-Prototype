package FMG.Panda;

import java.util.*;

public class SessionID
{
    // Should use class PandaAddr soon -- VEF
    public int srcAddr;             // Ants source address
    public short srcPort;           // Ants source port (the PA port)
    public String srcIPAddr;        // Source IP Addr
    public int srcIPPort;           // The source IP port
    public int destAddr;            // Ants destination address
    public short destPort;          // Ants destination port (the PA port)
    public String destIPAddr;       // Dest IP Addr
    public int destIPPort;          // Dest IP Port
    
    int lastPktNum;
    long lastPktTime;
    int sessionNum;

    
    public SessionID(String SID) {
        StringTokenizer st = new StringTokenizer(SID);

        srcAddr = Integer.parseInt(st.nextToken());
        srcPort = Short.parseShort(st.nextToken());
        srcIPAddr = st.nextToken();
        srcIPPort =  Integer.parseInt(st.nextToken());
        destAddr =  Integer.parseInt(st.nextToken());
        destPort =  Short.parseShort(st.nextToken());
        destIPAddr = st.nextToken();
        destIPPort =  Integer.parseInt(st.nextToken());
        sessionNum = Integer.parseInt(st.nextToken());
        
        lastPktNum = 0;
        lastPktTime = 0;
    }

    public SessionID(int srcAddr, 
        short srcPort,
        String srcIPAddr,
        int srcIPPort,
        int destAddr,
        short destPort,
        String destIPAddr,
        int destIPPort,
        int sessionNum) {
        
        this.srcAddr = srcAddr;
        this.srcPort = srcPort;
        this.srcIPAddr = srcIPAddr;
        this.srcIPPort = srcIPPort;
        this.destAddr = destAddr;
        this.destPort = destPort;
        this.destIPAddr = destIPAddr;
        this.destIPPort = destIPPort;
        this.sessionNum = sessionNum;

        lastPktNum = 0;
        lastPktTime = 0;
    }
    
    public void setLastPktTime() {
        lastPktTime = System.currentTimeMillis();
    }
    
    public void setSessionNum(int n) {
        sessionNum = n;
    }
    
    public void incrementLastPktNum() {
        lastPktNum++;
    }
    
    public void setLastPktNum(int n) {
        lastPktNum = n;
    }
    
    public int getLastPktNum() {
        return lastPktNum;
    }
    
    public long getLastPktTime() {
        return lastPktTime;
    }
    
    public String toString() {
        StringBuffer tmp = new StringBuffer();
        tmp.append(srcAddr).append(' ');
        tmp.append(srcPort).append(' ');
        tmp.append(srcIPAddr).append(' ');
        tmp.append(srcIPPort).append(' ');
        tmp.append(destAddr).append(' ');
        tmp.append(destPort).append(' ');
        tmp.append(destIPAddr).append(' ');
        tmp.append(destIPPort).append(' ');
        tmp.append(sessionNum);

        return tmp.toString();
    }

    public static String getSrcKey(int srcAddr, short srcPort, int srcIPPort) {
        StringBuffer tmp = new StringBuffer();
        tmp.append(srcAddr);
        tmp.append(' ');
        tmp.append(srcPort);
        tmp.append(' ');
        tmp.append(srcIPPort);

        return tmp.toString();
    }

    public String getSrcKey() {
        return getSrcKey(srcAddr, srcPort, srcIPPort);
    }

    public static String getDestKey(int destAddr, short destPort) {
        StringBuffer tmp = new StringBuffer();
        tmp.append(destAddr);
        tmp.append(' ');
        tmp.append(destPort);

        return tmp.toString();
    }

    public String getDestKey() {
        return getDestKey(destAddr, destPort);
    }
}
