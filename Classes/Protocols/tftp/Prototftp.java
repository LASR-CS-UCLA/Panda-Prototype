package FMG.Panda.Protocols.tftp;

import FMG.Panda.*;
import ants.*;

public class Prototftp extends PandaProtocol {
    
    public static int applicationIPPort = 69;
    
    public Prototftp() throws Exception {
        
        startProtocolDefn();
        startGroupDefn();
        addCapsule("FMG.Panda.PandaDataCapsule");
        addCapsule("FMG.Panda.PandaAdaptorCapsule");
        addCapsule("FMG.Panda.Protocols.tftp.PrototftpDataCapsule");
        addCapsule("FMG.Panda.Protocols.tftp.AdaptorCapsule1");
//        addCapsule("FMG.Panda.Protocols.tftp.AdaptorCapsule2");
        endGroupDefn();
        endProtocolDefn();
        
    }

    protected String[] getCapsuleNames() {
        String cNames[] = {
            "FMG.Panda.Protocols.tftp.PrototftpDataCapsule",
            "FMG.Panda.Protocols.tftp.AdaptorCapsule1",
//            "FMG.Panda.Protocols.tftp.AdaptorCapsule2"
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
