package org.codex.workstatus;
import android.content.*;

/** Protected by DUMP: only the authorized ADB shell/system can relay state.
 * Ordinary heartbeats never recreate a service the user stopped or hid. */
public final class UpdateReceiver extends BroadcastReceiver {
  public void onReceive(Context c,Intent i){
    if(i.hasExtra("enable_adb_monitor")){boolean enabled=i.getBooleanExtra("enable_adb_monitor",false);c.getSharedPreferences("adb_monitor",0).edit().putBoolean("enabled",enabled).putLong("enabled_since",System.currentTimeMillis()).commit();AdbCore.schedule(c);if(enabled){PendingResult pending=goAsync();AdbCore.IO.execute(()->{try{if(AdbCore.ready())AdbCore.start(c);}finally{pending.finish();}});}else c.stopService(new Intent(c,AdbMonitorService.class));setResultCode(1);return;}
    StatusService live=StatusService.current;
    if(live==null){android.content.SharedPreferences p=c.getSharedPreferences("indicator",0);String last=p.getString("last_stop","");String state=i.getStringExtra("state");boolean active="blue".equals(state)||"purple".equals(state)||"yellow".equals(state);setResultCode(p.getBoolean("enabled",false)&&active&&(last.equals("idle")||last.equals("signal_lost"))?2:0);return;}
    live.onStartCommand(i,0,0);setResultCode(1);
  }
}
