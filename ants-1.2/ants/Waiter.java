/* 
 *  $Id: Waiter.java,v 1.1 1998/10/30 18:42:43 ferreria Exp $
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

import java.util.*;

/**
 * Encoded capsule held pending deserialization and
 * evaluation while its class code is demand loaded.
 *
 * @author David Wetherall
 */

class Waiter {
  Method meth;
  Xdr waiter;

  Waiter(Method meth, Xdr xdr) {
    this.meth = meth;
    // we copy the capsule's bytes before the xdr buffer is reused
    // this.waiter = new ByteArray(xdr.length());
    // this.waiter.setBytes(0, xdr, 0, xdr.length());
    this.waiter = xdr;
  }
}


