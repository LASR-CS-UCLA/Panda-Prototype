package FMG.Panda;

import java.util.*;
import ants.*;

 /**
  * Capsule is same as PAC or calls PAC from the Node
  * All adapeters are in Capsule
  */

public class DATACapsule
    extends DataCapsule
{
    final private static byte[] MID = 
    findMID("FMG.Panda.DATACapsule");
    protected byte[] mid() { return MID; }

    final private static byte[] PID = 
    findPID("FMG.Panda.DATACapsule");
    protected byte[] pid() { return PID; }
  
    protected int ADAPTATION_LENGTH=100;

    //public int number;
    public ByteArray data;
    public String SID;
    public ByteArray adaptations;
    public int signal;
    public int PORT;
    public int ADDRESS;
    short tmp_sa;

    
    public int length() {
        int s = Xdr.INT+Xdr.INT+Xdr.INT+Xdr.STRING(SID)+
            Xdr.BYTEARRAY(adaptations)+Xdr.BYTEARRAY(data);
    
        return super.length() + s;
    }

  
    public Xdr encode() {
        Xdr xdr = super.encode();

        xdr.PUT(signal);
        xdr.PUT(PORT);
        xdr.PUT(ADDRESS);
        xdr.PUT(adaptations);
        xdr.PUT(SID);
        xdr.PUT(data);

        return xdr;
    }

    
    public Xdr decode() {
        Xdr xdr = super.decode();

        signal = xdr.INT();
        PORT = xdr.INT();
        ADDRESS = xdr.INT();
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
        } else if(this.signal == 0) {
            // Intermediate node, and this is not a planning capsule
            AdaptationForward(n);
        }

        if(n.getAddress() == getSrc()) {
            // Send towards destination
            return n.routeForNode(this,getDst());
        } else if(n.getAddress() == getDst()) {
            // This is the destination, deliver to PA
            if (n.deliverToApp(this, dpt) != true) {
                System.out.println("No PA at the dest. host!!!!");
                return false;
            } else {
                return true;
            }
        } else if(this.signal == 1) {
            // Deliver to PA for planning
            if (n.deliverToApp(this, dpt) == true) {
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

    
    ByteArray Adaptate(ByteArray data, int adapter, int flag) {

        switch(adapter) {
        case 0:
            break;
        case 1:
            AdapterCapsule1 A1 = new AdapterCapsule1(data,flag);
            data = A1.getData();
            break;
        case 2:
            AdapterCapsule2 A2 = new AdapterCapsule2(data, flag);
            data = A2.getData();
            break;
        case 3:
            AdapterCapsule3 A3 = new AdapterCapsule3(data, flag);
            data = A3.getData();
            break;
        }
    
        return data;
    }

    public void MergeSeqAdp(String SeqAdp) {
        String S=adaptations.getString(0,0,adaptations.length());
        if(S==null) return;
        S=S.trim();
        S+=" "+SeqAdp;
        S=S.trim();
        byte[] b=new byte[ADAPTATION_LENGTH];
        S.getBytes(0,S.length(),b,0);
        adaptations.setBytes(0,b,0,S.length());
    } 
  
    public DATACapsule() { }

    public DATACapsule(short sa, short da, int na, ByteArray d,
        int port, int address,
        String SID, 
        int signal) {
        super(sa, da, na, d);
        tmp_sa=sa;
        this.PORT=port;
        this.ADDRESS=address;
        this.SID=SID;
        this.signal=signal;
        this.data=d;
        this.adaptations=new ByteArray(ADAPTATION_LENGTH);
        for(int i=0;i<ADAPTATION_LENGTH;i++)
            adaptations.setByte(i,(byte)' ');
        //System.out.println("DATA "+d.getString(0,0,d.length()));
    }

    
    protected void AdaptationForward(Node n) {
        Integer c=new Integer(0);
        String sequence_adaptations = (String)n.getCache().get(SID);
    
        if(sequence_adaptations!=null) {
            // Save all adaptations
            MergeSeqAdp(sequence_adaptations);
      
            StringTokenizer st = new StringTokenizer(sequence_adaptations);
            String adapter;
            
            while(st.countTokens()>0) {
                adapter=st.nextToken();
                int ad = c.parseInt(adapter);
                this.data=Adaptate(this.data, ad, 0);//0 - adaptate
            }
        }
    }

    protected void AdaptationBackward(Node n) {
        // The packet arrived to its dest.  
        // Need to be adapted "backward".
        Integer c=new Integer(0);
        
        if (signal == 1) {
            // If it is signal capsule, it knows better what was done
            // to the data (in adaptations)
            String S=adaptations.getString(0,0,adaptations.length());
            n.getCache().put(SID+"1", S,1000000);
        } else {
            // If it is not signal capsule, it "does not know" what
            // was done
            String S = (String)n.getCache().get(SID+"1");
            if(S!=null) {
                byte[] b=new byte[ADAPTATION_LENGTH];
                S.getBytes(0,S.length(),b,0);
                adaptations.setBytes(0,b,0,S.length());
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

