package FMG.Panda.POC;

import java.net.*;
import java.io.*;
import java.util.*;
import java.lang.*;

/**
** Observer
** This is the main component of the Panda Observation Component (POC).
** The POC is responsible for observing various conditions and reporting 
** to other Panda components (PAC and Adapters.)  In addition, an Inter-POC
** protocol will allow POC's to share information.  
** 
**
** @author <A href="mailto:kfe@cs.ucla.edu">Kevin Eustice</A>
**
*/

public class Observer extends Thread implements Runnable {
  Hashtable cache;
  VanManager vm;

  public Observer(VanManager vmarg) {
    cache = new Hashtable(); //initialize the cache
    vm = vmarg;
    
    }
  
  public String getResource(String key) {
    if(cache.containsKey(key)) return (String) cache.get(key);
    else return null;
  }

  public void putResource(String key, String resource) {
    cache.put(key,resource); //fix to remove duplicate entries...
  }
  
  

}



