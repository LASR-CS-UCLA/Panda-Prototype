package FMG.Panda;

import java.util.*;
import ants.*;

 /**
  * Capsule is same as PAC or calls PAC from the Node
  * All adapeters are in Capsule
  */

public class PandaDataCapsule extends Capsule
{
    final private static byte[] MID = 
    findMID("FMG.Panda.PandaDataCapsule");
    protected byte[] mid() { return MID; }

    final private static byte[] PID = 
    findPID("FMG.Panda.PandaDataCapsule");
    protected byte[] pid() { return PID; }
  
    protected int MAX_ADAPTATION_LENGTH = 100;

    // public int number;

    public short destAntsPort;  // Destination ANTS application port (PA port)
    public int srcAntsAddr;     // Source ANTS address; don't use Capsule.getSrc()
    				// Get the ants dest using Capsule.getDst()
    public short srcAntsPort;   // Source ANTS application port (PA port)

    public String srcIPAddr;    // Source IP Addr (as a string)
    public int srcIPPort;       // Source IP Port
    public String destIPAddr;    // Dest IP Addr (as a string)
    public int destIPPort;       // Dest IP Port

    public String SID;          // The Session ID (as a string)
    public ByteArray data;      // Payload
    public ByteArray adaptations; // Adaptations that have been performed
    public int planning;        // 1 if is this a planning packet, 0 otherwise


    public int length() {
        int s = Xdr.SHORT +
            Xdr.SHORT +
            Xdr.INT +
            Xdr.STRING(srcIPAddr) +
            Xdr.INT +
            Xdr.STRING(destIPAddr) +
            Xdr.INT +
            Xdr.INT +
            Xdr.STRING(SID) +
            Xdr.BYTEARRAY(adaptations) +
            Xdr.BYTEARRAY(data);
    
        return super.length() + s;
    }

  
    public Xdr encode() {
        Xdr xdr = super.encode();

        xdr.PUT(srcAntsPort);
        xdr.PUT(destAntsPort);
        xdr.PUT(planning);
        xdr.PUT(srcIPAddr);
        xdr.PUT(srcIPPort);
        xdr.PUT(destIPAddr);
        xdr.PUT(destIPPort);
        xdr.PUT(srcAntsAddr);
        xdr.PUT(adaptations);
        xdr.PUT(SID);
        xdr.PUT(data);

        return xdr;
    }

    
    public Xdr decode() {
        Xdr xdr = super.decode();

        srcAntsPort = xdr.SHORT();
        destAntsPort = xdr.SHORT();
        planning = xdr.INT();
        srcIPAddr = xdr.STRING();
        srcIPPort = xdr.INT();
        destIPAddr = xdr.STRING();
        destIPPort = xdr.INT();
        srcAntsAddr = xdr.INT();
        adaptations=xdr.BYTEARRAY();
        SID=xdr.STRING();
        data = xdr.BYTEARRAY();

        return xdr;
    }

    
    public boolean evaluate(Node n) {
        Integer c=new Integer(0);

        // Do the Adaptations
        if(this.getSrc() == n.getAddress()){
            AdaptationForward(n);
        } else if(this.getDst() == n.getAddress()){
            AdaptationBackward(n);
        } else if(this.planning == 0) {
            // Intermediate node, and this is not a planning capsule
            AdaptationForward(n);
        }

        if(n.getAddress() == getSrc()) {
            // Send towards destination
            return n.routeForNode(this,getDst());
        } else if(n.getAddress() == getDst()) {
            // This is the destination, deliver to PA
            if (n.deliverToApp(this, destAntsPort) != true) {
                System.out.println("No PA at the dest. host!!!!");
                return false;
            } else {
                return true;
            }
        } else if(this.planning == 1) {
            // Deliver to PA for planning
            if (n.deliverToApp(this, destAntsPort) == true) {
                return true;
            } else {
                // Whoops, no PA on this node, just route it
                return n.routeForNode(this, getDst());
            }
        } else {
            // Just route the packet
            return n.routeForNode(this, getDst());
        }
    }

    
    public ByteArray Adaptate(ByteArray data, int adapter, int flag) {
        return data;
    }

    public void MergeSeqAdp(String SeqAdp) {
        String S = adaptations.getString(0, 0, adaptations.length());
        
        if (S==null)
            return;
        
        S = S.trim();
        S += " " + SeqAdp;
        S = S.trim();
        byte[] b = new byte[MAX_ADAPTATION_LENGTH];
        S.getBytes(0, S.length(), b, 0);
        adaptations.setBytes(0, b, 0, S.length());
    }

    public ByteArray getData() {
        return data;
    }

    public PandaDataCapsule() { }

    public PandaDataCapsule(int destAntsAddr,
        short destAntsPort,
        int srcAntsAddr,
        short srcAntsPort,
        String destIPAddr,
        int destIPPort,
        String srcIPAddr,
        int srcIPPort,
        String SID,
        int planning,
        ByteArray data) {

        setDst(destAntsAddr);             // Set the (ants) destination node address
        this.destAntsPort = destAntsPort;
        this.srcAntsAddr = srcAntsAddr;
        this.srcAntsPort = srcAntsPort;
        
        this.destIPAddr = destIPAddr;
        this.destIPPort = destIPPort;
        this.srcIPAddr = srcIPAddr;
        this.srcIPPort = srcIPPort;
        
        this.SID = SID;
        this.planning = planning;
        this.data = data;
        
        this.adaptations = new ByteArray(MAX_ADAPTATION_LENGTH);
        
        for(int i = 0; i < MAX_ADAPTATION_LENGTH; i++)
            adaptations.setByte(i, (byte) ' ');
    }

    
    protected void AdaptationForward(Node n) {
        Integer c=new Integer(0);
        String sequence_adaptations = (String)n.getCache().get(SID);
    
        if (sequence_adaptations != null) {
            // Save all adaptations
            MergeSeqAdp(sequence_adaptations);
      
            StringTokenizer st = new StringTokenizer(sequence_adaptations);
            String adapter;
            
            while(st.countTokens()>0) {
                adapter = st.nextToken();
                int ad = c.parseInt(adapter);
                this.data = Adaptate(this.data, ad, 0);	//0 - adaptate
            }
        }
    }

    protected void AdaptationBackward(Node n) {
        // The packet arrived to its dest.  
        // Need to be adapted "backward".
        Integer c = new Integer(0);
        
        if (planning == 1) {
            // If it is planning capsule, it knows better what was done
            // to the data (in adaptations)
            String S = adaptations.getString(0, 0, adaptations.length());
            n.getCache().put(SID + "1", S, 1000000);
        } else {
            // If it is not planning capsule, it "does not know" what
            // was done
            String S = (String)n.getCache().get(SID + "1");
            if (S != null) {
                byte[] b = new byte[MAX_ADAPTATION_LENGTH];
                S.getBytes(0, S.length(), b, 0);
                adaptations.setBytes(0, b, 0, S.length());
            }
        }
        
        if(adaptations.getByte(0) == (byte)' ') return;

        String Adaptat=adaptations.getString(0,0,adaptations.length());
        StringTokenizer st = new StringTokenizer(Adaptat);
        String adapter;
        int count=st.countTokens();
        int [] adp = new int[count];
        
        for(int i=0;i<count;i++) {
            adapter=st.nextToken();
            if(adapter!=null)
                adp[i] = c.parseInt(adapter);
        }
        
        // Unadaptate
        for(int i=count-1;i>=0;i--) {
            this.data=Adaptate(this.data, adp[i], 1);  //1 - Unadaptate
        }
    }
}

