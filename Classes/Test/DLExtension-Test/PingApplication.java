import java.awt.*;
import java.io.*;

import ants.*;
import utils.*;

import FMG.Panda.LoadMethodCapsule;

/**
 * test GUI application with ping buttons
 *
 * @author David Wetherall
 */

public class PingApplication
    extends Application
    implements Runnable
{

    int target;
  
    synchronized public void receive(Capsule cap) {
        super.receive(cap);

        System.out.println("received packet");
        
        if (cap instanceof LoadMethodCapsule) {
            // Check for nack or ack...
            LoadMethodCapsule lmc = (LoadMethodCapsule) cap;

            if (lmc.methLoaded) {
                System.out.println("Received LoadMethodCapsule ack, method loaded");
            } else {
                System.out.println("Received LoadMethodCapsule ack, method NOT LOADED, resending");
                ByteArray buf2 = new ByteArray(ModCapsule.getMID());
                LoadMethodCapsule c2 = new LoadMethodCapsule(port, port,
                    target, buf2);
                send(c2);
                return;
            }
        }
        
        ByteArray buf = new ByteArray(ModCapsule.getMID());
        PingCapsule c = new PingCapsule(port, port, target, buf);
        try {
            System.out.println("Waiting for <return> to send capsule");
            DataInputStream in = new DataInputStream(
                new BufferedInputStream(System.in));
            in.readLine();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        System.out.println("Sending PingCapsule");
        send(c);
    }
  
    public void run()
    {
        ByteArray buf = new ByteArray(ModCapsule.getMID());
        LoadMethodCapsule c = new LoadMethodCapsule(port, port, target, buf);
        send(c);
    }

    public void setArgs(KeyArgs k) 
        throws Exception
    {
        k.merge(defaults);
        
        for (int i = 0; i < k.length(); i++) {
            if (k.key(i).equals("-target")) {
                target = NodeAddress.fromString(k.arg(i));
                k.strike(i);
            }
        }
        
        super.setArgs(k);
    }

    
    public void start() 
        throws Exception 
    {
        thisNode().register(new PingProtocol());
        run();
    }

    public PingApplication() 
        throws Exception 
    {
        super();
    }
}
