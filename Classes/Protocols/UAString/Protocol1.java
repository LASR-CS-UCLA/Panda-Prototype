package FMG.Panda.Protocols.UAString;

import FMG.Panda.*;
import ants.*;

public class Protocol1 extends PandaProtocol {
    
    public static int applicationIPPort = 4001;
    
    public Protocol1() throws Exception {
        startProtocolDefn();
        startGroupDefn();
        
        addCapsule("FMG.Panda.PandaDataCapsule");
        addCapsule("FMG.Panda.PandaAdaptorCapsule");
        addCapsule("FMG.Panda.Protocols.UAString.Protocol1DataCapsule");
        addCapsule("FMG.Panda.Protocols.UAString.AdapterCapsule1");
        addCapsule("FMG.Panda.Protocols.UAString.AdapterCapsule2");
        addCapsule("FMG.Panda.Protocols.UAString.AdapterCapsule3");
        addCapsule("FMG.Panda.Protocols.UAString.AdapterCapsule4");
        addCapsule("FMG.Panda.Protocols.UAString.AdapterCapsule5");
        addCapsule("FMG.Panda.Protocols.UAString.AdapterCapsule6");
        
        endGroupDefn();
        endProtocolDefn();
    }

    
    protected String[] getCapsuleNames() {
        String cNames[] = {
            "FMG.Panda.Protocols.UAString.Protocol1DataCapsule",
            "FMG.Panda.Protocols.UAString.AdapterCapsule1",
            "FMG.Panda.Protocols.UAString.AdapterCapsule2",
            "FMG.Panda.Protocols.UAString.AdapterCapsule3",
            "FMG.Panda.Protocols.UAString.AdapterCapsule4",
            "FMG.Panda.Protocols.UAString.AdapterCapsule5",
            "FMG.Panda.Protocols.UAString.AdapterCapsule6"
        };
        return cNames;
    }


    protected int getAppIPPort_ProtoDep() {
        return applicationIPPort;
    }
    
    protected int getAppReqIPPort_ProtoDep() {
        return applicationIPPort - 1;
    }
}
