package FMG.Panda.Protocols.LFS21;

import FMG.Panda.*;
import ants.*;

public class ProtoLFS extends PandaProtocol {
    
    public static int applicationIPPort = 1450;
    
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

    protected int getAppIPPort_ProtoDep() {
        return applicationIPPort;
    }
    
}
