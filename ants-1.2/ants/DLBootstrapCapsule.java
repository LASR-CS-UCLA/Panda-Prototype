/* 
 *  $Id: DLBootstrapCapsule.java,v 1.4 1999/07/13 19:08:03 ferreria Exp $
 *  
 *  Copyright 1996 Massachusetts Institute of Technology
 * 
 *  Permission to use, copy, modify, distribute, and sell this software and
 *  its documentation for any purpose is hereby granted without fee, provided
 *  that the above copyright notice appear in all copies and that both that
 *  copyright notice and this permission notice appear in supporting
 *  documentation, and that the name of M.I.T. not be used in advertising or
 *  publicity pertaining to distribution of the software without specific,
 *  written prior permission.  M.I.T. makes no representations about the
 *  suitability of this software for any purpose.  It is provided "as is"
 *  without express or implied warranty.
 * 
 */


package ants;


/**
 * Stand-in Capsule to initiate DL requests from Channels
 * This class is not a real capsule -- it is never sent/received.
 *
 * @author David Wetherall
 */

public final class DLBootstrapCapsule extends Capsule {

  // WARNING: this is a builtin capsule, whose version number
  // must be manually kept in synch with  its functionality
  final public static String VERSION = "ants.DLBootstrapCapsule 10/22/97";

  final private static byte[] MID = findMID("ants.DLBootstrapCapsule");
  protected byte[] mid() { return MID; }

  final private static byte[] PID = findPID("ants.DLBootstrapCapsule");
  protected byte[] pid() { return PID; }

//  final static int DLRESOURCES = 64; // will limit size of code group
  final static int DLRESOURCES = 512; // For LARGE code groups - VEF
  Method dload;
  Xdr buf;

  // Node address to download code from.  0 if previous node
  int destAddr = 0;

  final private static int RFCUTOFF = 16;
  private boolean reduceFreq(int repeat) {

    // linear reduction over a threshold
    if (repeat >= RFCUTOFF) {
      if ((repeat % RFCUTOFF) == 0) return true;
      else return false;
    }
    
    // exponential reduction to begin
    int pow = repeat;
    while ((pow % 2) == 0) { pow = pow / 2; }
    return (pow == 1);
  } 

  /** Send the indicated DL request */
  public boolean evaluate(Node n) {
    // place a new method in the cache the first time
    if (dload == null) {

      // channel reuses buf, so we must make a deep copy of the type
      Xdr xdr = new Xdr(buf, buf.index);
      TypeID methodID = xdr.TYPEID();

      dload = new Method(methodID);

      n.capsuleCode.enter(dload); 
    }

    dload.repeat++;

    // reduce frequency of triggers
    if (reduceFreq(dload.repeat)) {
      
      // want to enqueue in receive order on the code group
      // but place on the method for now if the code group
      // hasn't been identified; merge when it is.
      
      // note: this copies the buf before it is reused
      if (buf != null) {
        if (dload.group == null)
	  dload.enqueue(buf);
        else
  	  dload.group.enqueue(dload, buf);
      }
      
      DLRequestCapsule r = new DLRequestCapsule(dload);
      r.prime(this);
      if (destAddr == 0) {
          destAddr = Capsule.peekPrevious(buf);
      }

      r.src = n.getAddress();
      r.setDst(destAddr);
      
      if (Entity.LOGGING)
	Entity.info("DLBootstrapCapsule: sending DLRequestCapsule " +
		    dload.methodID +" to " + NodeAddress.toString(destAddr) +
		    " (" + dload.repeat +" trigger)");
      
      return n.routeForNode(r, destAddr);
    }

    // for excess triggers, just ignore
    return true;
  }

  /**
   * Constructor just holds the details.  All the work is moved
   * to evaluate so that DL appears as regular capsule processing.
   */

  public DLBootstrapCapsule(Method dload, Xdr buf, int node) {
    this.prime(node, DLRESOURCES); // priveleged version
    this.dload = dload; 
    this.buf = buf;
    saveBuffer = true;
  }


    /**
     * This constructor is used to load a Method from the node
     * destAddr.
     */
  public DLBootstrapCapsule(Method dload, Xdr buf, int node, int destAddr) {
    this(dload, buf, node);
    this.destAddr = destAddr;
  }
}
