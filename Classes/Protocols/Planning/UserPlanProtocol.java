package FMG.Panda.Protocols.Planning;

import java.util.*;
import ants.*;

public class UserPlanProtocol
    extends Protocol
{
    public UserPlanProtocol() throws Exception {
        startProtocolDefn();
        startGroupDefn();
        addCapsule("FMG.Panda.PandaDataCapsule");
        addCapsule("FMG.Panda.Protocols.Planning.UserPlan");
        addCapsule("FMG.Panda.Protocols.Planning.PlanHashCapsule");
        endGroupDefn();
        endProtocolDefn();
    }
}
