package org.codex.workstatus;

import android.accessibilityservice.*;
import android.app.KeyguardManager;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.view.accessibility.AccessibilityEvent;

/** Display-only session overlay. No accessibility events, tree access, actions or gestures. */
public final class LockIndicatorService extends AccessibilityService {
  static LockIndicatorService current;
  final Handler handler=new Handler(Looper.getMainLooper());
  WindowManager wm; View dot; boolean attached; String placement;
  final Runnable tick=new Runnable(){public void run(){refresh();}};
  int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
  protected void onServiceConnected(){
    super.onServiceConnected();current=this;wm=getSystemService(WindowManager.class);
    AccessibilityServiceInfo info=getServiceInfo();info.eventTypes=0;info.flags=0;setServiceInfo(info);
    if(StatusService.current!=null)StatusService.current.render();else refresh();
  }
  void refresh(){
    handler.removeCallbacks(tick);
    StatusService live=StatusService.current;
    boolean locked=getSystemService(KeyguardManager.class).isKeyguardLocked();
    boolean show=live!=null && live.prefs().getBoolean("enabled",false);
    if(show){
      String next=live.prefs().getString("placement","top");
      if(attached && !next.equals(placement))remove();
      if(dot==null)dot=new View(this){final Paint p=new Paint(3);protected void onDraw(Canvas c){
        StatusService s=StatusService.current;if(s==null)return;
        float cx=getWidth()/2f,cy=getHeight()/2f;
        p.setColor(Color.BLACK);c.drawCircle(cx,cy,dp(4.5f),p);
        p.setColor(Color.WHITE);c.drawCircle(cx,cy,dp(3.8f),p);
        p.setColor(s.color());if(s.state.equals("purple"))p.setShadowLayer(dp(.6f),0,0,s.color());c.drawCircle(cx,cy,dp(3.2f),p);p.clearShadowLayer();
      }};
      dot.setForceDarkAllowed(false);
      dot.setLayerType(View.LAYER_TYPE_SOFTWARE,null);
      dot.setContentDescription("Estado de Codex");
      if(!attached){
        boolean top="top".equals(next);
        WindowManager.LayoutParams lp=new WindowManager.LayoutParams(dp(26),dp(26),WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
          WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,PixelFormat.TRANSLUCENT);
        lp.gravity=(top?Gravity.TOP:Gravity.BOTTOM)|Gravity.RIGHT;lp.x=dp(10);lp.y=dp(top?14:0);lp.alpha=1f;
        lp.setFitInsetsTypes(top?0:WindowInsets.Type.statusBars()|WindowInsets.Type.displayCutout());
        lp.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        lp.setTitle("Codex accessible status dot");
        try{wm.addView(dot,lp);attached=true;placement=next;}catch(RuntimeException ignored){}
      }
      dot.invalidate();
    }else remove();
    // No wake lock, screen wake, keyguard dismissal or subscriptions to user interaction.
    // Poll only while a requested Codex foreground session exists; dormant otherwise.
    if(live!=null)handler.postDelayed(tick,2000);
  }
  void remove(){if(attached){try{wm.removeView(dot);}catch(RuntimeException ignored){}attached=false;}}
  public void onAccessibilityEvent(AccessibilityEvent ignored){}
  public void onInterrupt(){}
  public void onDestroy(){handler.removeCallbacksAndMessages(null);remove();if(current==this)current=null;if(StatusService.current!=null)StatusService.current.render();super.onDestroy();}
}
