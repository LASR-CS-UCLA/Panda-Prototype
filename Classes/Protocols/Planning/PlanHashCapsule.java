package FMG.Panda.Protocols.Planning;

import java.util.*;
import ants.*;

public class PlanHashCapsule extends Capsule
{
    final private static byte[] MID = 
    findMID("FMG.Panda.Protocols.Planning.PlanHashCapsule");
    protected byte[] mid() { return MID; }

    final private static byte[] PID = 
    findPID("FMG.Panda.Protocols.Planning.PlanHashCapsule");
    protected byte[] pid() { return PID; }

    
    protected static int DEFAULT_HASH_SIZE = 15;

    Node theNode;
    String SID;

    /*
     * The hashtable contains the plan:
     *   Key = node addresses as Integers
     *   Element = the plan for a Node as a String
     */
    protected Hashtable thePlan;

    public PlanHashCapsule() { };

    public PlanHashCapsule(int len) {
        if (len < DEFAULT_HASH_SIZE) {
            thePlan = new Hashtable(DEFAULT_HASH_SIZE);
        } else {
            thePlan = new Hashtable(len);
        }
    }

    public PlanHashCapsule(Node n, String s) {
        this(n, s, DEFAULT_HASH_SIZE);
    }
    
    public PlanHashCapsule(Node n, String s, int len) {
        this(len);
        
        setNode(n);
        setSID(s);
    }

    public void setNode(Node n) {
        theNode = n;
    }
    
    public void setSID(String s) {
        SID = s;
    }
  

    /*
     * Encoding is as follows:
     * First an Interger stating the Number of entries in the Hashtable
     * Then each hash table Entry as : a Node Address as an Integer
     *                               : the Plan as a String
     */
    
    public int length() {
        int s = Xdr.INT;        // Size of Hashtable

        if (!(thePlan.isEmpty())) {

            s += (thePlan.size() * Xdr.INT); // Length of Keys
            
            Enumeration objs = thePlan.elements();
            while (objs.hasMoreElements()) {
		// Length of a node Plan                
                s += Xdr.STRING((String) objs.nextElement());
            }
        }
        
        return s;
    }

    public Xdr encode(Xdr xdr) {
        xdr.PUT(thePlan.size());

        if (!(thePlan.isEmpty())) {
            Enumeration keys = thePlan.keys();
            
            Integer tmpAddr;
            String tmpPlan;
            while (keys.hasMoreElements()) {
                tmpAddr = (Integer) keys.nextElement();
                tmpPlan = get(tmpAddr.intValue());
                
                xdr.PUT(tmpAddr.intValue());
                xdr.PUT(tmpPlan);
            }
        }
        
        return xdr;
    }

    public Xdr decode(Xdr xdr, String s) {
        setSID(s);

        return decode(xdr);
    }
    
    public Xdr decode(Xdr xdr) {
        int sz = xdr.INT();

        if (thePlan == null) {
            thePlan = new Hashtable(sz + 2);
        }

        int tmpAddr;
        String tmpPlan;
        while (sz-- > 0) {
            tmpAddr = xdr.INT();
            tmpPlan = xdr.STRING();

            put(tmpAddr, tmpPlan);
        }
        
        return xdr;
    }

    /**
     * Get the list of adaptors to be run at this node,
     * either already embedded in the capsule (from centralized
     * planning), or from the cache.
     *
     * The plan in the capsule should have higher precedence
     * than the plan in the the node cache...
     */
    public String getLocalPlan() {
        String locPlan;

        locPlan = get();
        
        if (locPlan != null) {
            put(locPlan);
        } else {
            locPlan = getFromCache();
        }
        
        return locPlan;     // Has precedence over plan in the node cache
    }

    public String getFromCache() {
        // Get the plan from the cache, put it into the Hashtable
        // Might be called from differnt capsule, so better specify
        // the pid when getting something from the cache
        String seqAdapts = (String) theNode.getCache().get(pid(), SID);

        if (seqAdapts == null) {
            return null;
        }

        // Put it into the Hashtable
        put(seqAdapts);

        return seqAdapts;
    }

    // For Fake Multicast routing
    public Integer getAltDestFromCache() {
        return (Integer) theNode.getCache().get(pid(), "altDest");
    }

    public String putInCache(String seqAdapts) {
        // Put a local plan into the cache

        // Save the old ones
        String oldAdapts = (String) theNode.getCache().get(SID);

        // Put it into cache
        theNode.getCache().put(SID, seqAdapts, Integer.MAX_VALUE,
            NodeCache.READSHARED|NodeCache.WRITESHARED);
        
        // for some reason, ANTS doesn't set access levels during
        // a put, although it should.  Set access now.
        if (!(theNode.getCache().setAccess(SID,
            NodeCache.READSHARED|NodeCache.WRITESHARED))) {
            
            System.out.println("setAccess on cache elem " +
                SID + " failed");
        }

        // Put it into the hashtable too
        put(seqAdapts);

        return oldAdapts;
    }

    public String get() {
        // Get local plan from the Hashtable
        return get(theNode.getAddress());
    }

    public String get(String remNode) throws Exception {
        // Get the plan from Hashtable for a remote Node
        return get(NodeAddress.fromString(remNode));
    }
    
    public String get(int remNode) {
        // Get the plan from Hashtable for a remote Node
        return get(new Integer(remNode));
    }

    public String get(Integer remNode) {
        return (String) thePlan.get(remNode);
    }

    public String put(String seqAdapts) {
        // Put a plan for this node in the Hashtable
        return put(theNode.getAddress(), seqAdapts);
    }
    
    public String put(String remNode, String seqAdapts) throws Exception {
        // Put the plan from Hashtable for a remote Node
        return put(NodeAddress.fromString(remNode), seqAdapts);
    }

    /** Put the plan from Hashtable for a remote Node
     * return the old set of adaptors
     */
    public String put(int remNode, String seqAdapts) {
        Integer rNode = new Integer(remNode);
        String oldAdapts = (String) thePlan.get(rNode);

        thePlan.put(rNode, seqAdapts);

        return oldAdapts;
    }

    public boolean evaluate(Node n) {
        // This is used to put a local plan into the cache from the Node level
        if (SID == null || thePlan == null) {
            return false;
        }
        
        setNode(n);
        putInCache(get());
        return true;
    }

    public String toString() {
        return thePlan.toString();
    }

}
