package FMG.Panda.VAN;

import java.net.*;
import java.io.*;
import java.util.*;
import java.lang.*;


/** 
 ** VanManager
 
 ** This is the Java manager for the VAN (Virtual Active Network.)
 ** This object provides an api for creating and manipulating a 2 node
 ** virtual network.  The private JNI api supports more nodes,
 ** however for simplicity this API only exports an API capable of dealing
 ** with two.
 ** 
 ** TODO: The correct way to do this is to have the VanManager
 **       extend some sort of QoS monitoring class. 
 **
 ** 
 ** @author <A href="mailto:kfe@cs.ucla.edu">Kevin Eustice</A>
 **
 */

public class VanManager { 
    
    private Integer MessageSize;
    private int Van, Vnode1, Vnode2, Vport1, Vport2, Vlink;    
    
    /** load the VanApi native library */
    static {
        System.loadLibrary("VanApi");
    }
    
    
    
    public VanManager () {
        MessageSize = new Integer(1024); //initialize message size to 1 K
        //initialize all of the van components to 0
        Van = Vnode1 = Vnode2 = Vport1 = Vport2 = Vlink = 0;
        
    }
    
    /**
       
       Initialize a VAN with "name" on "host" and become a member of the VAN
       pointed to by "parent" if "parent" is not 0; "parent" must be a valid
       pointer returned by an earlier call to van_init_vsrvr. If the creation of
       the VAN is successful, a handle will be returned which will be used for
       most VAN related API calls. Otherwise, 0 will be returned.
       
    **/
    
    private native int vanInitVsrvr (String host, String name, int parent); 
    
    private native int vanFreeVsrvr (int van);
    
    private native String vanQueryName (int van);
    
    private native int vanInitVnode (String host, String name, int van, String engine);

    private native int vanConfVnode(int vnode, String code);
    
    private native int vanFreeVnode (int vnode);
    
    private native int vanInitVport (String type, String name, int vnode);
    
    private native int vanConfVport (int vport, String code);
    
    private native int vanFreeVport (int vport);
    
    private native int vanQueryTxpkt (int vport);
    
    private native int vanQueryRxpkt (int vport);
    
    private native int vanQueryTxdrp (int vport);
    
    private native int vanQueryRxdrp (int vport);
    
    private native int vanInitVlink (int vport1, int vport2, String engine, String qospec);
    
    private native int vanFreeVlink (int vlink);
    
    private native String vanQueryStat(int vlink);
    
    
    
    public Integer getThroughput() {
        return getField(vanQueryStat(Vlink), 1);
    }
    
    public Integer getEndEndDelay() {
        return getField(vanQueryStat(Vlink), 2);
    }
    
    public Integer getInterMessageDelay() {
        return getField(vanQueryStat(Vlink), 3);
    }
    
    public Integer getLoss() {
        return getField(vanQueryStat(Vlink), 4);
    }
    
    
    
    public Integer getField(String sds, int which) {
        StringTokenizer st = new StringTokenizer(sds, new String(" "));
        if(which > st.countTokens()) return new Integer(-1);
        else {
            for (int i = 1;i<which;i++)
                st.nextToken();
        }
        return new Integer(st.nextToken());
    }
    
    public void setMessageSize(int msgSize) {
        MessageSize = new Integer(msgSize);
    }
    
    /** setupUDPLink **
     ** This method sets up a VAN link between nodes 1 and 2, without any QoS
     ** capability.  We take care of all the intermediate vnode/vport creation.
     ** This is not the right method to becalled if you wish to work with any 
     ** part of an already existent VAN.
     **/
    
    
    public int setupUDPLink(String node1, String node2) {
        String Vanname = new String("DemoVAN");
        String Vnode1name = new String(node1 + "node");
        String Vnode2name = new String(node2 + "node");
        
        Van = vanInitVsrvr(node1, Vanname, 0);
        if(Van == 0) return 0;
        Vnode1 = vanInitVnode(node1, Vnode1name, Van, new String("vnode_tap.so"));
        if(Vnode1 == 0) return 0;
        Vnode2 = vanInitVnode(node2, Vnode2name, Van, new String("vnode_tap.so"));
        if(Vnode2 == 0) return 0;
        Vport1 = vanInitVport(new String("eth"), new String("vport1"), Vnode1);
        if(Vport1 == 0) return 0;
        Vport2 = vanInitVport(new String("eth"), new String("vport1"), Vnode2);
        if(Vport2 == 0) return 0;
        
        if(vanConfVport(Vport1, new String("/sbin/ifconfig tap0 10.0.0.1")) == -1) return 0;
        
        if(vanConfVport(Vport2, new String("/sbin/ifconfig tap0 10.0.0.2")) == -1) return 0;
        
	/*	QoS Specs
	 * 	Old: 7 numbers
	 *	New: 8 numbers (message size)
        Vlink = vanInitVlink(Vport1, Vport2, new String("vlink_udp.so"), new String("-1 -1 -1 -1 -1 -1 -1"));
	 */
        Vlink = vanInitVlink(Vport1, Vport2, new String("vlink_udp.so"), new String("-1 -1 -1 -1 -1 -1 -1 -1"));
        if(Vlink == 0) return 0;
        
        return 1;
    }
    
    /** setupQOSLink **
     ** This method sets up a VAN link between nodes 1 and 2, with QoS
     ** metrics.  We take care of all the intermediate vnode/vport creation.
     ** This is not the right method to becalled if you wish to work with any 
     ** part of an already existent VAN.
     ** 
     ** @param node1
     ** @param node2 
     ** @param rate Message per sec rate specified in bytes per second.
     ** @param messagesize Message size specified in bytes.
     **/
    
    
    public int setupQOSLink(String node1, String node2, Integer rate, Integer messagesize) {
        String Vanname = new String("DemoVAN");
        String Vnode1name = new String(node1 + "node");
        String Vnode2name = new String(node2 + "node");
        
        Van = vanInitVsrvr(node1, Vanname, 0);
        if(Van == 0) return 0;
        
        Vnode1 = vanInitVnode(node1, Vnode1name, Van, new String("vnode_tap.so"));
        if(Vnode1 == 0) return 0;
        
        Vnode2 = vanInitVnode(node2, Vnode2name, Van, new String("vnode_tap.so"));
        if(Vnode2 == 0) return 0;
        
        Vport1 = vanInitVport(new String("eth"), new String("vport1"), Vnode1);
        if(Vport1 == 0) return 0;
        
        Vport2 = vanInitVport(new String("eth"), new String("vport1"), Vnode2);
        if(Vport2 == 0) return 0;
        
        if(vanConfVport(Vport1, new String("/sbin/ifconfig tap0 12.0.0.1")) == -1) return 0;
        
        if(vanConfVport(Vport2, new String("/sbin/ifconfig tap0 12.0.0.2")) == -1) return 0;
        
	/*	QoS Specs
	 * 	Old: 7 numbers
	 *	New: 8 numbers (message size)
	 * 	
	 * 	It's ready to inlcude messagesize
	 */

        // Don't forget the spaces between numbers in the qospec!!!
        Vlink = vanInitVlink(Vport1, Vport2, new String("vlink_qos.so"),
            new String("5" + " " +
                rate.toString() + " " +
                rate.toString() + " " +
                (new Integer(rate.intValue() * 2)).toString() + " "
                + "3 10 300" + " " +
                messagesize.toString()));
        
        if(Vlink == 0) return 0;
        
        MessageSize = new Integer(messagesize.intValue());
        return 1;
    }
    
    
    public static void main(String args[]) {
        VanManager vm = new VanManager();
        String node1 = new String("curly1");
        String node2 = new String("moe1");
        // vm.setupUDPLink(node2, node1);
        vm.setupQOSLink(node2, node1, new Integer(100), new Integer(4096));

        // vm.vanConfVnode(vm.Vnode2, "/sbin/route add default gw 12.0.0.1");
    }
}
