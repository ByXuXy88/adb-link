package org.codex.workstatus;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.graphics.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import java.io.*;

public final class StatusService extends Service {
  static StatusService current;
  static final long EXPIRY_MS=100000;
  static final long FINISH_MS=15000;
  static final int ID=7142;
  final Handler handler=new Handler(Looper.getMainLooper());
  WindowManager wm; View dot; String state="red",reason="Sin sesión confirmada";
  long heartbeat,finishAt; boolean attached; String stopCause="running";
  final Runnable timer=new Runnable(){public void run(){
    long now=SystemClock.elapsedRealtime();
    if(finishAt>0 && now>=finishAt){prefs().edit().putString("last_stop",stopCause).commit();stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();return;}
    if(heartbeat>0 && now-heartbeat>EXPIRY_MS && finishAt==0){
      state="red";reason="Sin señal del PC";stopCause="signal_lost";finishAt=now+FINISH_MS;render();
    }
    handler.postDelayed(this,5000);
  }};
  int color(){return state.equals("purple")?Color.rgb(216,32,255):state.equals("blue")?Color.rgb(0,170,255):state.equals("yellow")?Color.rgb(255,255,0):Color.rgb(255,24,48);}
  android.content.SharedPreferences prefs(){return getSharedPreferences("indicator",0);}
  int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
  public void onCreate(){super.onCreate();
    current=this;AdbCore.schedule(this);AdbCore.IO.execute(()->{if(AdbCore.enabled(this)&&AdbCore.ready())AdbCore.start(this);});
    wm=getSystemService(WindowManager.class);
    NotificationChannel ch=new NotificationChannel("work","Sesión remota de Codex",NotificationManager.IMPORTANCE_LOW);
    ch.setSound(null,null);ch.enableVibration(false);ch.setShowBadge(false);getSystemService(NotificationManager.class).createNotificationChannel(ch);
    startForeground(ID,notification(),ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
    handler.post(timer);
  }
  Notification notification(){
    PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE);
    PendingIntent hide=PendingIntent.getService(this,1,new Intent(this,StatusService.class).setAction("hide"),PendingIntent.FLAG_IMMUTABLE);
    String title=state.equals("purple")?"Codex · usando la pantalla":state.equals("blue")?"Codex · trabajando en segundo plano":state.equals("yellow")?"Codex · necesita tu respuesta":"Codex · parado o terminado";
    return new Notification.Builder(this,"work").setSmallIcon(R.drawable.ic_status).setContentTitle(title).setContentText(reason)
      .setColor(color()).setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).setShowWhen(false)
      .addAction(new Notification.Action.Builder(null,"Ocultar indicador",hide).build()).build();
  }
  public int onStartCommand(Intent i,int flags,int id){
    if(i!=null && "hide".equals(i.getAction())){prefs().edit().putBoolean("enabled",false).putString("last_stop","hidden").commit();stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();return START_NOT_STICKY;}
    if(i!=null && i.getBooleanExtra("recover",false)){
      String last=prefs().getString("last_stop","");if(!prefs().getBoolean("enabled",false)||!(last.equals("idle")||last.equals("signal_lost"))){stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();return START_NOT_STICKY;}
    }
    if(i!=null && i.getBooleanExtra("arm",false))prefs().edit().putBoolean("enabled",true).putString("last_stop","running").commit();
    if(!prefs().getBoolean("enabled",false)){stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();return START_NOT_STICKY;}
    if(i!=null && i.hasExtra("placement")){
      String placement=i.getStringExtra("placement");
      if("top".equals(placement)||"bottom".equals(placement)){
        prefs().edit().putString("placement",placement).apply();
        if(attached){wm.removeView(dot);attached=false;}
      }
    }
    if(i!=null && i.hasExtra("state")){
      String value=i.getStringExtra("state");
      if("blue".equals(value)||"purple".equals(value)||"yellow".equals(value)||"red".equals(value)){
        state=value;heartbeat=SystemClock.elapsedRealtime();
        String text=i.getStringExtra("reason");reason=reasonText(text);
        if(!"red".equals(value)){finishAt=0;stopCause="running";prefs().edit().putString("last_stop","running").apply();}
        else if(i.getBooleanExtra("finish",false) && finishAt==0){stopCause="no_activity".equals(text)?"idle":"finished";finishAt=SystemClock.elapsedRealtime()+FINISH_MS;}
      }
    }
    render();return START_NOT_STICKY;
  }
  static String reasonText(String code){
    if("working".equals(code))return "Trabajando en segundo plano";
    if("foreground".equals(code))return "Usando la pantalla del móvil";
    if("question".equals(code))return "Necesito tu respuesta en Codex";
    if("stopped".equals(code))return "Sesión finalizada o interrumpida";
    if("no_activity".equals(code))return "Sin actividad reciente confirmada";
    if("limit".equals(code))return "Límite de Codex alcanzado";
    return "Sesión remota";
  }
  void render(){
    if(Settings.canDrawOverlays(this)&&LockIndicatorService.current==null){
      if(dot==null)dot=new View(this){final Paint p=new Paint(3);protected void onDraw(Canvas c){
        float cx=getWidth()/2f,cy=getHeight()/2f;
        p.setColor(Color.BLACK);c.drawCircle(cx,cy,dp(4.5f),p);
        p.setColor(Color.WHITE);c.drawCircle(cx,cy,dp(3.8f),p);
        p.setColor(color());if(state.equals("purple"))p.setShadowLayer(dp(.6f),0,0,color());c.drawCircle(cx,cy,dp(3.2f),p);p.clearShadowLayer();
      }};
      dot.setForceDarkAllowed(false);
      dot.setLayerType(View.LAYER_TYPE_SOFTWARE,null);
      dot.setContentDescription("Estado de Codex: "+state);
      if(!attached){
        // Never intercept taps. SystemUI privacy indicators retain the higher system layer.
        WindowManager.LayoutParams lp=new WindowManager.LayoutParams(dp(26),dp(26),WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
          WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE|WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED,PixelFormat.TRANSLUCENT);
        boolean top="top".equals(prefs().getString("placement","top"));
        lp.gravity=(top?Gravity.TOP:Gravity.BOTTOM)|Gravity.RIGHT;lp.x=dp(10);lp.y=dp(top?14:0);lp.alpha=1f;
        lp.setFitInsetsTypes(top?0:WindowInsets.Type.statusBars()|WindowInsets.Type.displayCutout());
        lp.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        lp.setTitle("Codex status dot");
        try{wm.addView(dot,lp);attached=true;}catch(RuntimeException ignored){}
      }
      dot.invalidate();
    }else if(attached){wm.removeView(dot);attached=false;}
    if(LockIndicatorService.current!=null)LockIndicatorService.current.refresh();
    getSystemService(NotificationManager.class).notify(ID,notification());
  }
  public IBinder onBind(Intent i){return null;}
  public void onDestroy(){if(current==this)current=null;if(LockIndicatorService.current!=null)LockIndicatorService.current.refresh();handler.removeCallbacksAndMessages(null);if(attached){try{wm.removeView(dot);}catch(RuntimeException ignored){}}super.onDestroy();}
  protected void dump(FileDescriptor fd,PrintWriter out,String[] args){
    out.println("STATE="+state);out.println("LAST_STOP="+prefs().getString("last_stop",""));out.println("REASON="+reason);out.println("OVERLAY_ATTACHED="+attached);
    out.println("HEARTBEAT_AGE_MS="+(heartbeat==0?-1:SystemClock.elapsedRealtime()-heartbeat));out.println("EXPIRY_MS="+EXPIRY_MS);
    out.println("AUTO_OFF_IN_MS="+(finishAt==0?-1:Math.max(0,finishAt-SystemClock.elapsedRealtime())));
    out.println("NOTIFICATIONS_ENABLED="+getSystemService(NotificationManager.class).areNotificationsEnabled());
    out.println("PLACEMENT="+prefs().getString("placement","top"));
    WindowInsets in=dot==null?null:dot.getRootWindowInsets();
    if(in!=null)out.println("PRIVACY_INDICATOR_BOUNDS="+in.getPrivacyIndicatorBounds());
    KeyguardManager keyguard=getSystemService(KeyguardManager.class);
    out.println("KEYGUARD_LOCKED="+keyguard.isKeyguardLocked());out.println("DEVICE_LOCKED="+keyguard.isDeviceLocked());
    out.println("SCREEN_INTERACTIVE="+getSystemService(PowerManager.class).isInteractive());
    out.println("LOCK_OVERLAY_SERVICE_CONNECTED="+(LockIndicatorService.current!=null));
    out.println("LOCK_OVERLAY_ATTACHED="+(LockIndicatorService.current!=null && LockIndicatorService.current.attached));
    out.println("DRAW_COLOR_ARGB="+Integer.toHexString(color()));
    if(attached){int[] xy=new int[2];dot.getLocationOnScreen(xy);out.println("DOT_BOUNDS="+xy[0]+","+xy[1]+","+dot.getWidth()+","+dot.getHeight());}
  }
}
