import ants.*;


/**
 * Ping protocol definition
 *
 * @author David Wetherall
 */

public class PingProtocol extends Protocol {
    
  
  public PingProtocol() throws Exception {
    startProtocolDefn();

    startGroupDefn();
    addCapsule("FMG.Panda.LoadMethodCapsule");
    endGroupDefn();

    startGroupDefn();
    addCapsule("PingCapsule");
    addCapsule("mCapsule");
    endGroupDefn();

    startGroupDefn();
    addCapsule("mCapsule");
    addCapsule("ModCapsule");
    addCapsule("ModCapsule2");
    endGroupDefn();
    
    endProtocolDefn();
  }
}
