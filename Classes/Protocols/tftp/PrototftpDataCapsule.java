package FMG.Panda.Protocols.tftp;

import FMG.Panda.*;
import java.util.*;
import ants.*;

public class PrototftpDataCapsule
    extends PandaDataCapsule
{
    final private static byte[] MID = findMID("FMG.Panda.Protocols.tftp.PrototftpDataCapsule");
    protected byte[] mid() { return MID; }
    
    final private static byte[] PID = findPID("FMG.Panda.Protocols.tftp.PrototftpDataCapsule");
    protected byte[] pid() { return PID; }

    // tftp opcodes
    final public static int RRQ = 1;
    final public static int WRQ = 2;
    final public static int DATA = 3;
    final public static int ACK = 4;
    final public static int ERROR = 5;
  
    public int length() {
        return super.length();
    }

    public Xdr encode() {
        return super.encode();
    }

    
    public Xdr decode() {
        return super.decode();
    }
    
    public int getOpcode() {
        int opcode = 0;
        ByteArray payload = getData();

        opcode = payload.getByte(0);
        opcode <<= 8;
        opcode |= payload.getByte(1);

        return opcode;
    }

    public int getBlockNum() {
        int blockNum;
        int opcode = getOpcode();
        ByteArray payload = getData();

        switch (opcode) {
        case DATA:
        case ACK:
            blockNum = payload.getByte(2);
            blockNum <<= 8;
            blockNum |= payload.getByte(3);
        default:
            blockNum = -1;      // undefined for other types
        }
        
        return blockNum;
    }
    
    public ByteArray runAdaptorNumber(ByteArray data, int adaptorNum) {
        PandaAdaptorCapsule aCap;
        
        switch (adaptorNum) {
        case 1:
            aCap = new AdaptorCapsule1(data, theNode);
            break;
        case 2:
            aCap = new AdaptorCapsule2(data, theNode);
            break;
        default:
            return data;
        }
        
        aCap.runAdaptor();
        data = aCap.getData();
        return data;
    }

    public PrototftpDataCapsule() { }

    public PrototftpDataCapsule(int destAntsAddr,
        short destAntsPort,
        int srcAntsAddr,
        short srcAntsPort,
        String destIPAddr,
        int destIPPort,
        String srcIPAddr,
        int srcIPPort,
        String SID,
        int planning,
        boolean fromPA,
        ByteArray data) {

        super(destAntsAddr,
            destAntsPort,
            srcAntsAddr,
            srcAntsPort,
            destIPAddr,
            destIPPort,
            srcIPAddr,
            srcIPPort,
            SID,
            planning,
            fromPA,
            data);
    }
    
}

