/* 
 *  $Id: EntityList.java,v 1.1 1999/02/22 23:19:13 ferreria Exp $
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

/*
 * Class EntityList was in ants/Manager.java but was used in other
 * classes outside of this file, so I put Class EntityList in this
 * file.  VEF - 1999/1/27
 */


package ants;

import java.util.Date;

import utils.*;


class EntityList {
  Entity entity;
  EntityList next;

  public EntityList(Entity e) {
    this(e, null);
  }

  public EntityList(Entity e, EntityList el) {
    entity = e;
    next = el;
  }

  public int length() {
    int i = 1;
    EntityList c = next;
    while (c != null) { c = c.next; i++; }
    return i;
  }
}
