/* 
 *  $Id: DLRequestCapsule.java,v 1.2 1999/07/13 19:08:03 ferreria Exp $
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

import java.util.Vector;


/**
 * Demand Load Request capsule and processing
 *
 * @author David Wetherall
 */


final class DLRequestCapsule extends Capsule {

  // WARNING: this is a builtin capsule, whose version number
  // must be manually kept in synch with  its functionality
  final public static String VERSION = "ants.DLRequestCapsule 10/22/97";

  final private static byte[] MID = findMID("ants.DLRequestCapsule");
  protected byte[] mid() { return MID; }

  final private static byte[] PID = findPID("ants.DLRequestCapsule");
  protected byte[] pid() { return PID; }

  private TypeID target;
  private int parts;
  
  public int length() {
    return super.length() + Xdr.TYPEID + Xdr.INT;
  }
  
  public Xdr encode() {
    Xdr xdr = super.encode();
    xdr.PUT(target);
    xdr.PUT(parts);

    return xdr;
  }

  public Xdr decode() {
    Xdr xdr = super.decode();
    target = xdr.TYPEID();
    parts = xdr.INT();

    return xdr;
  }

  public boolean evaluate(Node n) {
    if (n.getAddress() != getDst())
        return n.routeForNode(this, getDst());
    
    boolean ret = true;

    Method m = n.capsuleCode.lookup(target);
    if (m != null && m.cl != null) {
      
      if (Entity.LOGGING)
	n.log(Entity.L[0], "DLRequest "+ target
	      +" from "+ NodeAddress.toString(getSrc())
	      +" for parts "+ Integer.toHexString(parts));
      
      CodeGroup g = m.group;

      // test to see if this is builtin and non-transferable
      if (g.builtin > 0) {

	// bump the counter
	g.builtin++;
	if (g.builtin == 2) {

	  // initial message
	  Entity.info("DLRequest for builtin class "+ m._cn +" discarded");
	} else {

	  // test for power of two
	  int pow = g.builtin;
	  while ((pow % 2) == 0) { pow = pow / 2; }
	  if (pow == 1) {

	    // repeat message at decreasing frequency
	    int count = g.builtin - 1;
	    String rpt = " discarded ("+ count + " times)";
	    Entity.info("DLRequest for builtin class "+ m._cn + rpt);
	  }
	}
      }

      int idx = 0;
      for (int i = 0; i < g.meths.size(); i++) {
	Method mm = (Method)g.meths.elementAt(i);
	for (int p = 0; p < mm.code.length; p += CodeGroup.CHUNK) {
	  if ((parts | g.part(idx)) !=  parts) continue;
	  
	  int l = mm.code.length - p;
	  if (l > CodeGroup.CHUNK) l = CodeGroup.CHUNK;
	  
	  if (Entity.LOGGING)
	    n.log(Entity.L[0], "DLRequest: sending part "+ 
		  p/CodeGroup.CHUNK +" of "+ mm._cn 
		  +" ("+ Integer.toHexString(g.part(idx)) +")");
	  
	  Capsule dl = new DLResponseCapsule(mm, idx, p, l); 
	  dl.prime(this);
          dl.src = n.getAddress();
          dl.setDst(getSrc());
	  boolean sent = n.routeForNode(dl, getSrc());
	  ret = ret && sent;
	  idx++;
	}
      }

    } else if (Entity.LOGGING)
      n.log(Entity.L[0], "DLRequest: unanswerable "+
	    target +" from "+ NodeAddress.toString(getSrc()));
    
    return ret;
  }
  
  DLRequestCapsule() { }

  DLRequestCapsule(Method m) { 
    target = m.methodID;
    if (m.group != null)
      parts = ~m.group.parts;
    else
      parts = -1;
  }
}

