package FMG.Panda;

import java.util.*;
import ants.*;

public class PandaProtocol
    extends Protocol
{
    public int getAppIPPort() {
        return getAppIPPort_ProtoDep();
    }

    public int getAppIPPort(PandaDataCapsule c) {
        return getAppIPPort_ProtoDep(c);
    }
    
    public int getAppReqIPPort() {
        return getAppReqIPPort_ProtoDep();
    }

    public PandaProtocol() throws Exception {
        startProtocolDefn();
        startGroupDefn();
        addCapsule("FMG.Panda.PandaDataCapsule");
        addCapsule("FMG.Panda.PandaAdaptorCapsule");
        endGroupDefn();
        endProtocolDefn();
    }

    public PandaProtocol(PandaProtocol appProtocol) throws Exception {
        String cNames[] = appProtocol.getCapsuleNames();
        
        startProtocolDefn();
        startGroupDefn();

        System.out.println("Regestering Dynamic Protocol");
        
        addCapsule("FMG.Panda.Protocols.Planning.UserPlan");
        addCapsule("FMG.Panda.Protocols.Planning.PlanHashCapsule");

        addCapsule("FMG.Panda.PandaDataCapsule");
        addCapsule("FMG.Panda.PandaAdaptorCapsule");
        for (int i = 0; i < cNames.length; i++) {
            addCapsule(cNames[i]);
        }
        
        endGroupDefn();
        endProtocolDefn();
    }

    protected String[] getCapsuleNames() {
        // The capsules in this class are automatically registered...
        return null;
    }

    protected int getAppIPPort_ProtoDep() {
        return 0;
    }
    
    protected int getAppIPPort_ProtoDep(PandaDataCapsule c) {
        return 0;
    }
    
    protected int getAppReqIPPort_ProtoDep() {
        return 0;
    }
}
