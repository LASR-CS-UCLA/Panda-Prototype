package FMG.Panda;

import ants.*;

public class PandaAdaptorCapsule
    extends Capsule
{
    final private static byte[] MID = findMID("FMG.Panda.PandaAdaptorCapsule");
    protected byte[] mid() { return MID; }

    final private static byte[] PID = findPID("FMG.Panda.PandaAdaptorCapsule");
    protected byte[] pid() { return PID; }

    public Node theNode;
    public ByteArray data;
    public long adaptTime = -1;

    // Main function to run adaptors.  The real work is done in
    // adapt(), but this function serves as a front end.
    public ByteArray runAdaptor() {
        long startTime, endTime;
        
        startTime = theNode.time();
        data = adapt();
        endTime = theNode.time();
            
        adaptTime = endTime - startTime;
        return data;
    }

    // Actual function that does adaptation
    // Subclasses should modify this function
    public ByteArray adapt() {
        return data;
    }
    
    public ByteArray getData() {
        return data;
    }

    // Set the data in the adaptor, returns the old data in adaptor
    public ByteArray setData(ByteArray newData) {
        ByteArray tmp = data;
        data = newData;
        adaptTime = -1;

        return tmp;
    }
    
    public boolean evaluate(Node n) {
        return true;
    }

    public PandaAdaptorCapsule(Node n) {
        theNode = n;
    };
    
    public PandaAdaptorCapsule(ByteArray newData, Node n) {
        data = newData;
        theNode = n;
    }
    
}
