package FMG.Panda.Protocols.LFS21;

import FMG.Panda.*;
import ants.*;

public class ProtoLFS extends PandaProtocol {
    
    public static int applicationIPPort = 1450;
    public static int applicationReqIPPort = 1550;
    
    public ProtoLFS() throws Exception {
        
        startProtocolDefn();
        startGroupDefn();
        addCapsule("FMG.Panda.PandaDataCapsule");
        addCapsule("FMG.Panda.PandaAdaptorCapsule");
        addCapsule("FMG.Panda.Protocols.LFS21.ProtoLFS");
        addCapsule("FMG.Panda.Protocols.LFS21.ProtoLFSDataCapsule");
        addCapsule("FMG.Panda.Protocols.LFS21.AdaptorCapsule1");
        addCapsule("FMG.Panda.Protocols.LFS21.AdaptorCapsule2");
        endGroupDefn();
        endProtocolDefn();
        
    }

    protected String[] getCapsuleNames() {
        String cNames[] = {
            "FMG.Panda.Protocols.LFS21.ProtoLFSDataCapsule",
            "FMG.Panda.Protocols.LFS21.AdaptorCapsule1",
            "FMG.Panda.Protocols.LFS21.AdaptorCapsule2"
        };
        return cNames;
    }
    
    protected int getAppIPPort_ProtoDep() {
        return applicationIPPort;
    }
    
    protected int getAppReqIPPort_ProtoDep() {
        return applicationReqIPPort;
    }
}
