/* 
 *  $Id: W_IJ.java,v 1.1 1998/10/30 18:42:57 ferreria Exp $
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


package ants.wrapper;


/**
 * Wrapper for int, int, long -- see AutoNodeCache
 */

public class W_IJ {
  public int i1;
  public long j1;

  public final int hashCode() { 
    return i1+(int)(j1+(j1>>32));
  }

  public final boolean equals(Object obj) {
    if (obj instanceof W_IJ) {
      W_IJ k = (W_IJ)obj;
      return (k.i1==i1)&&(k.j1==j1);
    }
    return false;
  }

  public W_IJ() { }

  public W_IJ(int i1, long j1) {
    this.i1 = i1;
    this.j1 = j1;
  }
}

