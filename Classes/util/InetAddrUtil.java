package FMG.Panda.util;

import java.lang.*;
import java.net.*;
import java.io.*;
import java.util.*;

public class InetAddrUtil {
    public static String getHostAddress(InetAddress addr) {
        return byteAddrToString(addr.getAddress());
    }

    protected static String byteAddrToString(byte bAddr[]) {
        String addr = "";

        addr = addr +
            (bAddr[0] & 0xff) + '.' + 
            (bAddr[1] & 0xff) + '.' + 
            (bAddr[2] & 0xff) + '.' + 
            (bAddr[3] & 0xff);

        return addr;
    }

    
    public static void main(String argv[]) {
        try {
            InetAddress blah = InetAddress.getByName("hinge");
        
            System.out.println("Hinge IP addr:  " + getHostAddress(blah));
            
        } catch (IOException e) {
            System.err.println(e);
        }
    }
}
