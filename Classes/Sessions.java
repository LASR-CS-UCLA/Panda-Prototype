package FMG.Panda;

import java.util.*;

public class Sessions {

    protected static int TIMEOUT = 1000;

    Hashtable srcSessions;
    int numSessions;

    Sessions() {
        numSessions = 0;
        srcSessions = new Hashtable();
    }
    
    public SessionID getSessionID(String sAddress, 
        String dAddress, 
        String dPort) {
        
        SessionID tempSID1 = new SessionID(sAddress, 
            dAddress, 
            dPort,
            0);
        
        String key = tempSID1.getKeySessionID();
        if (AllSessions.containsKey(key) && 
            (CurrentTime() - ((SessionID) AllSessions.get(key)).getLastPacketTime()) <
            TIMEOUT) {

            SessionID tempSID2 = (SessionID) AllSessions.get(key);
            // Session is going on OK
            tempSID2.setLastPacketTime();
            tempSID2.IncrementLastPacketNumber();
            AllSessions.put(key, tempSID2);
            return tempSID2;

        } else {
            tempSID1.setSessionNumber(++NUMBER);
            tempSID1.setLastPacketTime();
            tempSID1.setLastPacketNumber(0);
            AllSessions.put(key, tempSID1);
            return tempSID1;
        }
    }
    
    long currentTime() {
        return System.currentTimeMillis();
    }
    
}

