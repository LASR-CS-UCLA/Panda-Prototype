package FMG.Panda.Planning;

import ants.*;
import FMG.Panda.*;

/*
 * This class reads an adaptor deployment scheme
 * from a file and then sets the capsule to run
 * the correct adaptors.
 */

public class StaticCentralizedPlanner {
    public void receivePlanningCapsule();

    public void changePlan(String newPlan);

    public void planForCapsule(PandaDataCapsule cap, SessionID sid) {
        /*
         * If we were using centralized planning,
         * here's where we'd put the plan in the capsule.
         * In this example, run adaptors 1 then 2 on
         * the destination node:
         *
         * capsule.thePlan = new PlanHashCapsule(n, capsule.SID);
         * capsule.thePlan.put(destAntsAddr, "1 2");
         */
    }

    public void closeSessionID(SessionID sid);
}
