package FMG.Panda;

import java.util.*;
import ants.*;

import FMG.Panda.Protocols.Planning.*;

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

    // Types of capsules, used in the planning field
    final public static int DATA = 0;
    final public static int PLANNING = 1;
    final public static int CLOSE = 2;
  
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
    public int planning;        // 1 if is this a planning packet, 0 otherwise
    public boolean fromPA;      // True if the capsule came into eval from the PA
    public Vector pathList;     // The list of nodes that this capsule has visited
    public PlanHashCapsule thePlan; // The plan of adapts that have been performed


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
            Xdr.BYTEARRAY(data);

        /* Length of Pathlist:
           One int to describe the size of pathList,
           plus the number of ints in pathList */
        s += (Xdr.INT * (1 + pathList.size()));
        
        s += thePlan.length();
    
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
        xdr.PUT(SID);
        xdr.PUT(data);

        // Encode the pathlist
        xdr.PUT(pathList.size());
        if (!(pathList.isEmpty())) {
            Enumeration visitedNodes = pathList.elements();
            
            Integer tmpAddr;
            while (visitedNodes.hasMoreElements()) {
                tmpAddr = (Integer) visitedNodes.nextElement();
                xdr.PUT(tmpAddr.intValue());
            }
        }

        // Encode thePlan
        thePlan.encode(xdr);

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
        SID = xdr.STRING();
        data = xdr.BYTEARRAY();

        // Decode the pathlist
        int tmpSz = xdr.INT();
        if (pathList == null) {
            pathList = new Vector(tmpSz + 1); // Add one for this node
        }

        while (tmpSz-- > 0) {
            pathList.addElement(new Integer(xdr.INT()));
        }

        // Decode thePlan
        if (thePlan == null) {
            thePlan = new PlanHashCapsule();
        }
        thePlan.decode(xdr, SID);

        return xdr;
    }

    
    public boolean evaluate(Node n) {
        theNode = n;

        if (thePlan == null) {
            thePlan = new PlanHashCapsule(theNode, SID);
        } else {
            thePlan.setSID(SID);
            thePlan.setNode(theNode);
        }

        // Add this node into the end of the history
        if (pathList == null) {
            pathList = new Vector(1);
        }
        pathList.addElement(new Integer(theNode.getAddress()));

        // Run the Adaptations
        runAdaptationsForward(theNode);
        
        if (getDst() == theNode.getAddress()) {
            // Capsule has arrived at the destination

            // Print out the path history
            // System.out.println("pathList contains: " + pathList);
            // System.out.println("thePlan contains: " + thePlan);
            
            if (n.deliverToApp(this, destAntsPort) != true) {
                System.out.println("No PA at the dest. host!!!!");
                return false;
            } else {
                return true;
            }
            
        } else {
            fromPA = false;

            // Fake multicast routing...
            Integer altDest = thePlan.getAltDestFromCache();
            if (altDest != null) {
                int origDest = getDst();

                // Need to fix addresses in the capsule
                // Both here and in UserPlan.java
                setDst(altDest.intValue());
                // System.out.println("Got Alternate Destination: " + altDest);
                theNode.routeForNode(this, altDest.intValue());
                setDst(origDest);
            }
            
            return theNode.routeForNode(this, getDst());
        }
        
    }

    
    public ByteArray runAdaptorNumber(ByteArray data, int adapter) {
        // This should be overriden by subclasses
        return data;
    }
    
    public String getAdpHist() {
        // Return the ordered list of adaptors that have been run on this capsule
        Enumeration visitedNodes = pathList.elements();
        StringBuffer tmp = new StringBuffer();
        Integer tmpNode;

        while (visitedNodes.hasMoreElements()) {
            tmpNode = (Integer) visitedNodes.nextElement();
            tmp.append(thePlan.get(tmpNode));
            tmp.append(' ');
        }
        
        return tmp.toString().trim();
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
        String sequence_adaptations = thePlan.getFromCache();
        // System.out.print("SID " + SID + ": ");
        // System.out.println("Running adaptors " + sequence_adaptations);
    
        if (sequence_adaptations != null) {
            StringTokenizer st = new StringTokenizer(sequence_adaptations);
            String adapter;
            
            while (st.countTokens() > 0) {
                adapter = st.nextToken();
                this.data = runAdaptorNumber(this.data, Integer.parseInt(adapter));
            }
        }
    }
}
