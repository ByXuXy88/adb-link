package org.codex.workstatus;
import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.os.*;
import java.io.*;
import java.util.concurrent.*;

public final class AdbMonitorService extends Service {
  static final int ID=5555;static volatile boolean verified;static volatile long checked;
  final ScheduledExecutorService worker=Executors.newSingleThreadScheduledExecutor();
  final BroadcastReceiver wake=new BroadcastReceiver(){public void onReceive(Context c,Intent i){worker.execute(()->check());}};
  Notification notification(String title){
    PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE);
    return new Notification.Builder(this,"adb_state").setSmallIcon(R.drawable.ic_adb)
      .setContentTitle(title).setContentText("Servicio de depuración activo. Detener esta app solo oculta el indicador.")
      .setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).setDefaults(0).setWhen(System.currentTimeMillis()).setShowWhen(true).build();
  }
  public void onCreate(){super.onCreate();
    NotificationManager manager=getSystemService(NotificationManager.class);NotificationChannel channel=new NotificationChannel("adb_state","Estado de ADB",NotificationManager.IMPORTANCE_LOW);channel.setSound(null,null);manager.createNotificationChannel(channel);
    startForeground(ID,notification("Comprobando ADB"),ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
    registerReceiver(wake,new IntentFilter(Intent.ACTION_SCREEN_ON),Context.RECEIVER_NOT_EXPORTED);
    worker.scheduleWithFixedDelay(()->check(),0,20,TimeUnit.SECONDS);
  }
  void check(){
    boolean result=AdbCore.enabled(this)&&AdbCore.ready();verified=result;checked=SystemClock.elapsedRealtime();
    if(!result){stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();return;}
    getSystemService(NotificationManager.class).notify(ID,notification("ADB"));
  }
  public int onStartCommand(Intent i,int flags,int id){return START_STICKY;}
  public IBinder onBind(Intent i){return null;}
  public void onDestroy(){worker.shutdownNow();try{unregisterReceiver(wake);}catch(Exception ignored){}verified=false;super.onDestroy();}
  protected void dump(FileDescriptor fd,PrintWriter out,String[] args){out.println("ADB_PROTOCOL_VERIFIED="+verified);out.println("LAST_CHECK_AGE_MS="+(checked==0?-1:SystemClock.elapsedRealtime()-checked));out.println("MONITOR_ONLY=true");}
}
