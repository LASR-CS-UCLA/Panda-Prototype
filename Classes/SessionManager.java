package FMG.Panda;

import java.util.*;

public class SessionManager {

    protected static int TIMEOUT = 1000;

    Hashtable srcSessions;
    int sessionNum;

    SessionManager() {
        sessionNum = 0;
        srcSessions = new Hashtable();
    }

    private boolean sessionExpired(SessionID sid) {
        if ((currentTime() - sid.getLastPktTime()) > TIMEOUT) {
            closeSessionID(sid);
            return true;
        } else {
            return false;
        }
    }

    public void closeSessionID(SessionID sid) {
        Hashtable destSessions = getDestSessions(sid.getSrcKey());

        if (destSessions == null) {
            return;
        } else {
            destSessions.remove(sid.getDestKey());
        }
    }

    public Hashtable getDestSessions(String srcKey) {
        return (Hashtable) srcSessions.get(srcKey);
    }

    public SessionID getSessionID(Hashtable destSessions, String destKey) {
        return (SessionID) destSessions.get(destKey);
    }

    public SessionID newPktSessionID(int srcAddr, short srcPort, String srcIPAddr,
        int srcIPPort, int destAddr, short destPort, String destIPAddr, int destIPPort) {
        
        SessionID sid;
        Hashtable destSessions = getDestSessions(SessionID.getSrcKey(
            srcAddr, srcPort, srcIPPort));

        if (destSessions == null) {
            return createNewSession(srcAddr, srcPort, srcIPAddr, srcIPPort,
                destAddr, destPort, destIPAddr, destIPPort);
        }

        sid = getSessionID(destSessions, SessionID.getDestKey(destAddr, destPort));

        if (sid == null || sessionExpired(sid)) {
            return createNewSession(srcAddr, srcPort, srcIPAddr, srcIPPort,
                destAddr, destPort, destIPAddr, destIPPort);
        }

        // Found a session, and it's going okay
        sid.setLastPktTime();
        sid.incrementLastPktNum();
        
        System.out.println("Found SessionID in SessionManager: " + sid);
        
        return sid;
    }

    public SessionID createNewSession(int srcAddr, short srcPort, String srcIPAddr,
        int srcIPPort, int destAddr, short destPort, String destIPAddr, int destIPPort) {

        SessionID sid = new SessionID(srcAddr, srcPort, srcIPAddr, srcIPPort,
            destAddr, destPort, destIPAddr, destIPPort, ++sessionNum);
        
        sid.setLastPktNum(0);
        
        System.out.println("Creating new SessionID: " + sid);
        
        return addSession(sid);
    }

    public SessionID addSession(SessionID sid) {
        Hashtable destSessions = getDestSessions(sid.getSrcKey());

        if (destSessions == null) {
            destSessions = new Hashtable();
        }

        destSessions.put(sid.getDestKey(), sid);
        srcSessions.put(sid.getSrcKey(), destSessions);

        sid.setLastPktTime();
        return sid;
    }

    
    long currentTime() {
        return System.currentTimeMillis();
    }
}
