package FMG.Panda;

import java.util.*;
import ants.*;

public class PandaProtocol
    extends Protocol
{
    public int getAppIPPort() {
        return getAppIPPort_ProtoDep();
    }

    public PandaProtocol() throws Exception {
        startProtocolDefn();
        startGroupDefn();
        addCapsule("FMG.Panda.PandaDataCapsule");
        addCapsule("FMG.Panda.PandaAdaptorCapsule");
        endGroupDefn();
        endProtocolDefn();
    }

    protected int getAppIPPort_ProtoDep() {
        return 0;
    }
}
