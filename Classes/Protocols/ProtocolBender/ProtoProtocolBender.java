package FMG.Panda.Protocols.ProtocolBender;

import FMG.Panda.*;
import ants.*;

public class ProtoProtocolBender extends PandaProtocol {
    
    public static int applicationIPPort = 8800;
    
    public ProtoProtocolBender() throws Exception {
        
        startProtocolDefn();
        startGroupDefn();
        addCapsule("FMG.Panda.PandaDataCapsule");
        addCapsule("FMG.Panda.PandaAdaptorCapsule");
        addCapsule("FMG.Panda.Protocols.ProtocolBender.ProtoProtocolBenderDataCapsule");
        addCapsule("FMG.Panda.Protocols.ProtocolBender.AdaptorCapsule1");
        endGroupDefn();
        endProtocolDefn();
        
    }

    protected String[] getCapsuleNames() {
        String cNames[] = {
            "FMG.Panda.Protocols.ProtocolBender.ProtoProtocolBenderDataCapsule",
            "FMG.Panda.Protocols.ProtocolBender.AdaptorCapsule1"
        };
        return cNames;
    }
    
    protected int getAppIPPort_ProtoDep() {
        return applicationIPPort;
    }

    protected int getAppIPPort_ProtoDep(PandaDataCapsule cap) {
        return cap.srcIPPort;
    }

    protected int getAppReqIPPort_ProtoDep() {
        return applicationIPPort;
    }
}
