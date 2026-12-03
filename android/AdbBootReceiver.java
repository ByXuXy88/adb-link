package org.codex.workstatus;
import android.content.*;
public final class AdbBootReceiver extends BroadcastReceiver {
  public void onReceive(Context c,Intent i){AdbCore.schedule(c);PendingResult pending=goAsync();AdbCore.IO.execute(()->{try{if(AdbCore.enabled(c)&&AdbCore.ready())AdbCore.start(c);}finally{pending.finish();}});}
}
