package FMG.Panda;

import ants.*;

public class Protocol1 extends PandaProtocol {
    
    public static int applicationIPPort = 4001;
    
    public Protocol1() throws Exception {
        
        startProtocolDefn();
        startGroupDefn();
        addCapsule("FMG.Panda.PandaDataCapsule");
        addCapsule("FMG.Panda.PandaAdaptorCapsule");
        addCapsule("FMG.Panda.DATACapsule");
        addCapsule("FMG.Panda.AdapterCapsule1");
        addCapsule("FMG.Panda.AdapterCapsule2");
        addCapsule("FMG.Panda.AdapterCapsule3");
        addCapsule("FMG.Panda.AdapterCapsule4");
        addCapsule("FMG.Panda.AdapterCapsule5");
        addCapsule("FMG.Panda.AdapterCapsule6");
        endGroupDefn();
        endProtocolDefn();
        
    }

    protected int getAppIPPort_ProtoDep() {
        return applicationIPPort;
    }
    
}
