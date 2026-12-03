package org.codex.workstatus;
import android.app.*;
import android.app.job.*;
import android.content.*;
import android.provider.Settings;
import java.net.*;
import java.io.*;
import java.nio.*;

final class AdbCore {
  static final java.util.concurrent.ExecutorService IO=java.util.concurrent.Executors.newSingleThreadExecutor();
  // A local ADB AUTH/CNXN response proves a native listener, not a settings switch. No keys are sent.
  static boolean probe(int port){return AdbProtocol.probe(port);}
  static boolean ready(){return probe(5555);}
  static boolean enabled(Context c){
    android.content.SharedPreferences p=c.getSharedPreferences("adb_monitor",0);
    if(!p.getBoolean("enabled",false))return false;
    // Respect the system Active apps Stop button. An explicit open of MainActivity re-enables it.
    long since=p.getLong("enabled_since",0);
    try{for(ApplicationExitInfo exit:c.getSystemService(ActivityManager.class).getHistoricalProcessExitReasons(c.getPackageName(),0,5))
      if(exit.getReason()==ApplicationExitInfo.REASON_USER_REQUESTED&&exit.getTimestamp()>since)return false;
    }catch(Exception ignored){}
    return true;
  }
  static void start(Context c){if(enabled(c))try{c.startForegroundService(new Intent(c,AdbMonitorService.class));}catch(RuntimeException ignored){}}
  static void schedule(Context c){
    JobScheduler jobs=c.getSystemService(JobScheduler.class);ComponentName service=new ComponentName(c,AdbProbeJob.class);
    if(!enabled(c)){jobs.cancel(1);jobs.cancel(2);return;}
    jobs.schedule(new JobInfo.Builder(1,service).setPeriodic(15*60*1000L).setPersisted(true).build());scheduleChanges(c);
  }
  static void scheduleChanges(Context c){
    if(!enabled(c))return;
    try{c.getSystemService(JobScheduler.class).schedule(new JobInfo.Builder(2,new ComponentName(c,AdbProbeJob.class))
      .addTriggerContentUri(new JobInfo.TriggerContentUri(Settings.Global.getUriFor("adb_enabled"),0))
      .addTriggerContentUri(new JobInfo.TriggerContentUri(Settings.Global.getUriFor("adb_wifi_enabled"),0))
      .setTriggerContentUpdateDelay(1000).setTriggerContentMaxDelay(2000).build());}catch(RuntimeException ignored){}
  }
}
