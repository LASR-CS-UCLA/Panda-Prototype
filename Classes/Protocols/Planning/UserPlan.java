package FMG.Panda.Protocols.Planning;

import FMG.Panda.*;
import java.util.*;
import ants.*;

public class UserPlan extends PandaDataCapsule
{
    final private static byte[] MID = 
    findMID("FMG.Panda.Protocols.Planning.UserPlan");
    protected byte[] mid() { return MID; }

    final private static byte[] PID = 
    findPID("FMG.Panda.Protocols.Planning.UserPlan");
    protected byte[] pid() { return PID; }

    public UserPlan() { };

    public UserPlan(int destAntsAddr,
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

        super(destAntsAddr,
            destAntsPort,
            srcAntsAddr,
            srcAntsPort,
            destIPAddr,
            destIPPort,
            srcIPAddr,
            srcIPPort,
            SID,
            planning,
            fromPA,
            data);
    }

    public boolean evaluate(Node n) {
        theNode = n;

        if (thePlan == null) {
            thePlan = new PlanHashCapsule(theNode, SID);
        } else {
            thePlan.setSID(SID);
            thePlan.setNode(theNode);
        }

        if (fromPA == false) {
            if (pathList == null)
                pathList = new Vector(1);
            
            pathList.addElement(new Integer(theNode.getAddress()));
        }

        if (getDst() == theNode.getAddress()) {
            // Capsule has arrived at the destination
            System.out.println("thePlan contains: " + thePlan.toString());
            
            if (n.deliverToApp(this, destAntsPort) != true) {
                System.out.println("No PA at the dest. host!!!!");
                return false;
            } else {
                return true;
            }
            
        } else if (fromPA == false) {
            // This is a planning packet that hasn't visited the
            // the PA for planning yet.
            
            if (theNode.deliverToApp(this, destAntsPort) == true) {
                return true;
            } else {
                // Whoops, no PA on this node, just route it
                fromPA = false;
                return theNode.routeForNode(this, getDst());
            }
            
        } else {
            // This is a planning capsule that has visited
            // the PA for planning.  Route it on
            
            fromPA = false;
            thePlan.getFromCache();

            // Fake multicast routing...
            Integer altDest = thePlan.getAltDestFromCache();
            if (altDest != null) {
                int origDest = getDst();

                // Need to fix addresses in the capsule
                // Both here and in PandaDataCapsule.java
                setDst(altDest.intValue());
                System.out.println("Got Alternate Destination: " + altDest);
                theNode.routeForNode(this, altDest.intValue());
                setDst(origDest);
            }
            
            return theNode.routeForNode(this, getDst());
        }
    }
}



