/* 
 *  $Id: MobileClientApplication.java,v 1.1 1998/10/30 18:43:05 ferreria Exp $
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


package apps;

import java.awt.*;

import ants.*;
import utils.*;


class MCAUpdate
  implements Runnable 
{
  MobileClientApplication mapp;

  public void run() {
    int loop = 0;
    while (true) {
      try {
	Thread.sleep(mapp.udelay+10);
      } catch (InterruptedException e) {
	continue;
      }
      
      if (!mapp.away) continue;
      
      mapp.send(new MobileUpdateCapsule(mapp.home,
					       mapp.foreign,
					       mapp.alternate));
      loop++;
      mapp.slabel.setText(loop + " updates");
    }
  }
  
  MCAUpdate(MobileClientApplication mapp) {
    this.mapp = mapp;
  }
}

/**
 * primitive Mobile test application
 *
 * @author David Wetherall
 */


public class MobileClientApplication
  extends Application
{
  Button act;
  Label plabel;
  Label slabel;
  int pcount;
  int mobile;
  int home;
  int foreign;
  int alternate;
  int udelay;
  volatile boolean away;
  int rTotCount = 0, thruInterval = 100;
  final int oneLess = 99;
  long beginTime;
    
  final public static String[] defaults = { "-update", "1000" };

  synchronized public void receive(Capsule cap) {
    super.receive(cap);

    if (cap instanceof MobileCapsule) {
      switch ((rTotCount % thruInterval)) {
	//case 0:
	//beginTime = System.currentTimeMillis();
	//break;
      case oneLess:
	double diff = 
	  (double) (System.currentTimeMillis() - beginTime) / 1000.0;
	double thru = ((double) thruInterval) / diff;
	beginTime = System.currentTimeMillis();
	System.out.println("Received the " + (rTotCount + 1) + "th capsule");
	System.out.println("Throughput for last " + thruInterval + 
			   " capsules is " + thru + " caps/sec");
	System.out.flush();
	break;
      }
      
      //MobileCapsule mcap = (MobileCapsule)cap;
      //slabel.setText("via "+ NodeAddress.toString(mcap.next));
      rTotCount++;
    }
  }
  

  public boolean handleEvent(Event evt) {
    if (evt.id == Event.ACTION_EVENT && evt.target == act) {
      if (thisNode().getAddress() == mobile) {
	away = !away;
	plabel.setText(away ? "away" : "home");
      }
      return true;
    }
    else
      return super.handleEvent(evt);
  }

  public void setArgs(KeyArgs k) 
    throws Exception
  {
    k.merge(defaults);

    for (int i = 0; i < k.length(); i++) {
      if (k.key(i).equals("-mobile")) {
	mobile = NodeAddress.fromString(k.arg(i));
	k.strike(i);
      } else if (k.key(i).equals("-home")) {
	home = NodeAddress.fromString(k.arg(i));
	k.strike(i);
      } else if (k.key(i).equals("-foreign")) {
	foreign = NodeAddress.fromString(k.arg(i));
	k.strike(i);
      } else if (k.key(i).equals("-alternate")) {
	alternate = NodeAddress.fromString(k.arg(i));
	k.strike(i);
      } else if (k.key(i).equals("-update")) {
	udelay = Integer.parseInt(k.arg(i));
	k.strike(i);
      }
    }

    super.setArgs(k);
  }

  public void start() 
    throws Exception 
  {
    thisNode().register(new MobileProtocol());

    resize(200, 200);
    
    act = new Button("Move");
    add("North", act);
    
    plabel = new Label(away ? "away" : "home", Label.CENTER);
    add("Center", plabel);
    
    slabel = new Label("no updates", Label.CENTER);
    add("South", slabel);
    
    new Thread(new MCAUpdate(this)).start();

    beginTime = System.currentTimeMillis();
    show();
  }

  public MobileClientApplication() {
    super();
  }
}


