package FMG.Panda;

import ants.*;

public class Protocol1 extends Protocol {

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

}
