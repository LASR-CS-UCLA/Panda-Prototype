package FMG.Panda;

import java.util.*;

public class SessionID
{
    Integer c;
    String SrcAddress;
    String DstAddress;
    String DstPort;
    int LastPacketNumber;
    int SessionNumber;
    long LastPacketTime;

    public void setLastPacketTime() {
        LastPacketTime = System.currentTimeMillis();
    }
    public void setSessionNumber(int num) {
        SessionNumber=num;
    }
    public void IncrementLastPacketNumber() {
        LastPacketNumber++;
    }
    public void setLastPacketNumber(int n) {
        LastPacketNumber=n;
    }
    public int getLastPacketNumber() {
        return LastPacketNumber;
    }
    public long getLastPacketTime() {
        return LastPacketTime;
    }
    public String getKeySessionID() {
        return SrcAddress+" "+DstAddress+" "+DstPort;
    }
    public String getSessionID() {
        /*
        return SrcAddress+" "+DstAddress+" "+
            DstPort+" "+c.toString(SessionNumber);
        */
        
        StringBuffer tmp = new StringBuffer(SrcAddress);
        tmp.append(' ');
        tmp.append(DstAddress);
        tmp.append(' ');
        tmp.append(DstPort);
        tmp.append(' ');
        tmp.append(SessionNumber);

        return tmp.toString();
    }

    public SessionID(String SID) {
        StringTokenizer st = new StringTokenizer(SID);
        c = new Integer(0);

        SrcAddress = st.nextToken();
        DstAddress = st.nextToken();
        DstPort =  st.nextToken();
        SessionNumber= c.parseInt(st.nextToken());
        LastPacketNumber=0;
        LastPacketTime=0;
    }

    public SessionID(String sAddress, 
        String dAddress, 
        String dPort,
        int sNumber) {
        
        c= new Integer(0);
        SrcAddress = sAddress;
        DstAddress = dAddress;
        DstPort = dPort;
        SessionNumber=sNumber;

        LastPacketNumber=0;
        LastPacketTime=0;
    }
}
