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

    public Node theNode;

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
    public boolean fromPA;      // True if the capsule came into eval from the PA


    public int length() {
        int s = Xdr.SHORT +
            Xdr.SHORT +
            Xdr.INT +
            Xdr.BOOLEAN + 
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
        xdr.PUT(fromPA);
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
        fromPA = xdr.BOOLEAN();
        srcIPAddr = xdr.STRING();
        srcIPPort = xdr.INT();
        destIPAddr = xdr.STRING();
        destIPPort = xdr.INT();
        srcAntsAddr = xdr.INT();
        adaptations = xdr.BYTEARRAY();
        SID = xdr.STRING();
        data = xdr.BYTEARRAY();

        return xdr;
    }

    
    public boolean evaluate(Node n) {
        theNode = n;

        if (getDst() == theNode.getAddress()) {
            // Capsule has arrived at the destination
            
            // If a planning capsule
            //     send it to the PA, and the PA will take care of
            //     planning and running the adaptations
            // else
            //     Run the adaptations here, and then send it to the PA
            
            if (this.planning == 0) {
                runAdaptationsForward(theNode);
            }
            
            if (n.deliverToApp(this, destAntsPort) != true) {
                System.out.println("No PA at the dest. host!!!!");
                return false;
            } else {
                return true;
            }
            
        } else if (this.planning == 1 && this.fromPA == false) {
            // This is a planning packet that hasn't visited the
            // the PA for planning yet.  Send it up there before we
            // do any adaptations.
            
            if (theNode.deliverToApp(this, destAntsPort) == true) {
                return true;
            } else {
                // Whoops, no PA on this node, just route it
                fromPA = false;
                return theNode.routeForNode(this, getDst());
            }
            
        } else {
            // This is either a planning capsule that has visited
            // the PA for planning, or is a non-planning capsule
            // Either way, do the adaptations and route the capsule
            
            runAdaptationsForward(theNode);

            fromPA = false;
            return theNode.routeForNode(this, getDst());
        }
        
    }

    
    public ByteArray runAdaptorNumber(ByteArray data, int adapter) {
        return data;
    }
    

    public void mergeSeqAdp(String SeqAdp) {
        String S = adaptations.getString(0, 0, adaptations.length());
        
        if (S == null)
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
        boolean fromPA,
        ByteArray data) {

        setDst(destAntsAddr);           // Set the (ants) destination node address
        this.destAntsPort = destAntsPort;
        this.srcAntsAddr = srcAntsAddr;
        this.srcAntsPort = srcAntsPort;
        
        this.destIPAddr = destIPAddr;
        this.destIPPort = destIPPort;
        this.srcIPAddr = srcIPAddr;
        this.srcIPPort = srcIPPort;
        
        this.SID = SID;
        this.planning = planning;
        this.fromPA = fromPA;
        this.data = data;
        
        this.adaptations = new ByteArray(MAX_ADAPTATION_LENGTH);
        
        for(int i = 0; i < MAX_ADAPTATION_LENGTH; i++)
            adaptations.setByte(i, (byte) ' ');
    }

    
    public static Class[] getConstructorArgs() {
        Class[] tmp = new Class[12];

        try {
            tmp[0] = Integer.TYPE;
            tmp[1] = Short.TYPE;
            tmp[2] = Integer.TYPE;
            tmp[3] = Short.TYPE;
            tmp[4] = Class.forName("java.lang.String");
            tmp[5] = Integer.TYPE;
            tmp[6] = Class.forName("java.lang.String");
            tmp[7] = Integer.TYPE;
            tmp[8] = Class.forName("java.lang.String");
            tmp[9] = Integer.TYPE;
            tmp[10] = Boolean.TYPE;
            tmp[11] = Class.forName("ants.ByteArray");
        } catch (Exception e) {
            System.out.println(e);
            e.printStackTrace();
        }

        return tmp;
    }

    
    protected void runAdaptationsForward(Node n) {
        // Run the sequence of adaptors forward
        String sequence_adaptations = (String) n.getCache().get(SID);
    
        if (sequence_adaptations != null) {
            // Save all adaptations in the log
            mergeSeqAdp(sequence_adaptations);
      
            StringTokenizer st = new StringTokenizer(sequence_adaptations);
            String adapter;
            
            while (st.countTokens() > 0) {
                adapter = st.nextToken();
                int ad = Integer.parseInt(adapter);
                this.data = runAdaptorNumber(this.data, ad);
            }
        }
    }

    protected void runAdaptationsBackward(Node n) {
        // Run the sequence of adaptors in the cache backwards
        String sequence_adaptations = (String) n.getCache().get(SID);
        
        if (sequence_adaptations == null)
            return;

        String tmpStr = new String(sequence_adaptations);
        StringTokenizer st = new StringTokenizer(tmpStr);
        
        int count = st.countTokens();
        int [] adp = new int[count];
        
        for(int i = 0; i < count; i++) {
            String adapter = st.nextToken();
            if(adapter != null)
                adp[i] = Integer.parseInt(adapter);
        }

        tmpStr = "";
        
        for (int i = count - 1; i >= 0; i--) {
            this.data = runAdaptorNumber(this.data, adp[i]);

            tmpStr = tmpStr + adp[i] + ' ';
        }

        tmpStr = tmpStr.trim();

        // Save the "backwards" adaptations in the adaptation log
        mergeSeqAdp(tmpStr);
        
    }
}

