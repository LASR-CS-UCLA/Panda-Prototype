package FMG.Panda.Protocols.WaveVideo;

import FMG.Panda.*;
import ants.*;

public class ProtoWV extends PandaProtocol {
    
    // Fake request port
    public static int applicationIPPort = 44440;
    
    public ProtoWV() throws Exception {
        
        startProtocolDefn();
        startGroupDefn();
        addCapsule("FMG.Panda.PandaDataCapsule");
        addCapsule("FMG.Panda.PandaAdaptorCapsule");
        addCapsule("FMG.Panda.Protocols.WaveVideo.ProtoWVDataCapsule");
        addCapsule("FMG.Panda.Protocols.WaveVideo.AdaptorCapsule1");
        endGroupDefn();
        endProtocolDefn();
        
    }

    protected String[] getCapsuleNames() {
        String cNames[] = {
            "FMG.Panda.Protocols.WaveVideo.ProtoWVDataCapsule",
            "FMG.Panda.Protocols.WaveVideo.AdaptorCapsule1",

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






