package FMG.Panda.Planning;

import ants.*;
import FMG.Panda.*;
import FMG.Panda.Protocols.Planning.UserPlan;

public abstract class Planner {
    Node n;
    PA pa;
    String args;

    Planner() {};

    Planner(Node n, PA pa, String args) {
        init(n, pa, args);
    }

    public void init(Node n, PA pa, String args) {
        this.n = n;
        this.pa = pa;
        this.args = args;
    }

    public Node thisNode() {
        return n;
    }

    public abstract void receivePlanningCapsule(UserPlan capsule);

    public abstract void changePlan(String newPlan);

    public abstract void planForCapsule(PandaDataCapsule cap, SessionID SID);

    public abstract void closeSessionID(SessionID sid);
}
