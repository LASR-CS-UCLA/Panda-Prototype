package FMG.Panda;

import java.util.*;
import utils.*;
import ants.*;

public class DLExtension extends Extension {
    public void log(String s) {
        System.out.println("FMG.Panda.DLExtenstion: " + s);
    }

    public void run() {
        // this extension is driven only via the node
        log("running and doing nothing");
    }

    public void start() {
        log("called start()");

        // Export classes to Capsules
        try {
            thisNode().exportClass("java.lang.Object");
            thisNode().exportClass("java.lang.Class");
            thisNode().exportClass("java.lang.Exception");
            thisNode().exportClass("java.lang.reflect.Method");
            thisNode().exportClass("FMG.Panda.DLExtension");
            thisNode().exportClass("ants.Extension");
        } catch (Exception e) {
            System.out.println(e);
            e.printStackTrace();
        }
        
        log("start() exiting");
    }
    

    public Class lookupMethodID(ByteArray midBA) {
        TypeID mid = new TypeID(midBA.toBytes(), 0);
        
        return lookupMethodID(mid);
    }

    public Class lookupMethodID(TypeID mid) {
        Method meth = thisNode().capsuleCode.lookup(mid);

        if (meth != null && meth.cl != null)
            return meth.cl;
        else
            return null;
    }

    public Class loadMethodID(ByteArray midBA, int nodeAddr) {
        Method meth;
        Class cl = null;
        TypeID mid = new TypeID(midBA.toBytes(), 0);
        
        log("loadMethodID() called with args: " +
            mid + " " + nodeAddr);
        
        // First check to see if it's already been loaded
        cl = lookupMethodID(mid);
        if (cl != null) {
            log("Method " + mid + " already loaded");
            return cl;
        }

        // Hasn't been loaded, so load it
        meth = new Method(mid);
        
        log("Sending DLBootstrapCapsule for method " + mid);
        Capsule r = new DLBootstrapCapsule(meth, (Xdr) null,
            thisNode().getAddress(), nodeAddr);
        
        r.evaluate(thisNode());

        // Might be loaded now, try it (might not be loaded
        // due to funnyness in Channel thread usage
        cl = lookupMethodID(mid);
        if (cl == null)
            log("Still haven't loaded method " + mid);
        else
            log("Method " + mid + " loaded");
        
        return cl;
    }
    
    public DLExtension() {
        super();
        log("created");
    }
}
