package FMG.Panda.Planning;

import java.util.*;
import ants.*;
import FMG.Panda.*;
import FMG.Panda.Protocols.Planning.*;

public class Sept1999DemoPlanner extends Planner {
    int[] thePlan;
    String sequence_adaptations = "";

    public void init(Node n, PA pa, String args) {
        super.init(n, pa, args);
        
        System.out.println("Initializing Sept1999DemoPlanner");
        changePlan(this.args);
    }

    public void receivePlanningCapsule(UserPlan capsule) {
        SessionID SID = new SessionID(capsule.SID);

        // Increment packet counter...
        pa.count++;
        pa.sessions.addSession(SID);
        System.out.println("Got planning Capsule");

        // For Local Planning (non-centralized)
        // If centralized planning is used, the plan is embedded
        // in the data capsule, and this plan is not used...
        sequence_adaptations = getLocalPlan(SID, null, 
            capsule.getAdpHist());

        // Put the adaptations in the cache
        setLocalPlan(sequence_adaptations, SID);
        capsule.thePlan.put(sequence_adaptations);

        // Forward the Capsule on
        if (capsule.getDst() != thisNode().getAddress()) {
            UserPlan capsule1 = new UserPlan(capsule.getDst(), pa.getPAPort(),
                capsule.srcAntsAddr, pa.getPAPort(),
                capsule.destIPAddr, capsule.destIPPort,
                capsule.srcIPAddr, capsule.srcIPPort,
                SID.toString(),
                capsule.planning,
                true,
                capsule.data);
            
            capsule1.thePlan = capsule.thePlan;
            capsule1.pathList = capsule.pathList;
            
            System.out.println("Sending Planning Capsule");
            pa.send(capsule1);
        }

        // Update the display
        if (pa.gui != null) {
            pa.gui.updateDisplay(pa.count, 
                Integer.toString(capsule.srcAntsAddr),
                Integer.toString(capsule.getDst()),
                Integer.toString(thisNode().getAddress()),
                Integer.toString(capsule.srcIPPort),
                capsule.thePlan.get(),
                capsule.getAdpHist());
        }
    }
    
    public void changePlan(String newPlan) {
        StringTokenizer planST = new StringTokenizer(newPlan);
        int numAdapts = planST.countTokens();
        
        if (numAdapts < 1) {
            System.out.println("Error changing plan; " + newPlan +
                " is invalid, will change to '0' instead");
            
            thePlan = new int[1];
            thePlan[0] = 0;
            return;
        } else {
            System.out.println("Changing plan to: " + newPlan);
        }
        
        thePlan = new int[numAdapts];
        for (int j = 0; j < numAdapts; j++) {
            thePlan[j] = Integer.parseInt(planST.nextToken());
        }
    }

    public void planForCapsule(PandaDataCapsule cap, SessionID SID) {
        // Every 100 packets, we want to send a planning capsule
        if (SID.getLastPktNum() % 100 == 0) {
            // Get sequence of adaptations from the POC
            sequence_adaptations = getLocalPlan(SID, cap.getData(), "");
            
            setLocalPlan(sequence_adaptations, SID);
            
            UserPlan upCap = new UserPlan(
                cap.getDst(), cap.destAntsPort,
                cap.srcAntsAddr, cap.srcAntsPort,
                cap.destIPAddr, cap.destIPPort,
                cap.srcIPAddr, cap.srcIPPort,
                SID.toString(),
                PandaDataCapsule.PLANNING,
                true,
                new ByteArray(1));
            
            /*
             * Have to do this because of differences
             * in evaluation on source and intermediate nodes...
             * On intermediate nodes, the capsule passes through
             * evaluate twice (coming up to the application, going
             * down from the application).  On source, only goes
             * through evaluate once (going down from application).
             */
            upCap.thePlan = new PlanHashCapsule(n, cap.SID);
            upCap.thePlan.put(sequence_adaptations);
            upCap.pathList = new Vector(1);
            upCap.pathList.addElement(new Integer(n.getAddress()));
            
            System.out.println("Sending planning Capsule to " +
                cap.destIPAddr + ":" + cap.destIPPort);
            pa.send(upCap);
        }
    }

    public void closeSessionID(SessionID sid) {
        // Should be able to remove from cache...
        setLocalPlan("0", sid);

        if (sid.srcAddr == n.getAddress()) {
            // Use the SID to get all info...
            UserPlan cap = new UserPlan(
                sid.destAddr, sid.destPort,
                sid.srcAddr, sid.srcPort,
                sid.destIPAddr, sid.destIPPort,
                sid.srcIPAddr, sid.srcIPPort,
                sid.toString(),
                PandaDataCapsule.CLOSE,
                true,
                new ByteArray(1));
            
            /*
             * Have to do this because of differences
             * in evaluation on source and intermediate nodes...
             * On intermediate nodes, the capsule passes through
             * evaluate twice.  On source, the cpasule only goes through
             * evaluate once.
             */
            cap.thePlan = new PlanHashCapsule(n, cap.SID);
            cap.thePlan.put("0");
            cap.pathList = new Vector(1);
            cap.pathList.addElement(new Integer(sid.srcAddr));
            
            System.out.println("Sending planning/CLOSE Capsule");
            pa.send(cap);
        }
    }

    // Get the local plan that was given on the command line
    private String getLocalPlan(SessionID sid, 
        ByteArray Data,
        String Adaptations) {

        StringBuffer tmp = new StringBuffer();
        
        if (thePlan == null)
            return new String("0");
        
        for (int j = 0; j < thePlan.length; j++) {
            tmp.append(thePlan[j]);
            tmp.append(' ');
        }
        
        return tmp.toString().trim();
    }

    // Set the local plan in the cache
    private boolean setLocalPlan(PlanHashCapsule cap) {
        boolean ret;
        if (cap == null) {
            return false;
        }

        // Set the plan in the node cache
        ret = pa.send(cap);

        // Special case for fake multicast routing
        if (pa.altDest != 0) {
            System.out.println("Putting altDest in cache");
            thisNode().getCache().put("altDest", new Integer(pa.altDest),
                Integer.MAX_VALUE, NodeCache.READSHARED|NodeCache.WRITESHARED);
            thisNode().getCache().setAccess("altDest",
                NodeCache.READSHARED|NodeCache.WRITESHARED);
        }

        return ret;
    }

    // Set the local plan in the cache
    private boolean setLocalPlan(String locPlan, SessionID SID) {
        PlanHashCapsule cap = new PlanHashCapsule(thisNode(), SID.toString());

        cap.put(locPlan);
        return setLocalPlan(cap);
    }
}
