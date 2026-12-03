package org.codex.workstatus;

import android.app.*;
import android.app.job.JobScheduler;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

/** Local dashboard. No remote commands, accounts or message contents. */
public final class MainActivity extends Activity {
  LinearLayout page;TextView adbState;final Handler ui=new Handler(Looper.getMainLooper());
  int dp(float x){return Math.round(x*getResources().getDisplayMetrics().density);}
  TextView text(String value,int size){TextView v=new TextView(this);v.setText(value);v.setTextSize(size);v.setTextColor(0xffe6edf7);v.setPadding(0,dp(8),0,dp(8));return v;}
  LinearLayout card(String title){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(20),dp(16),dp(20),dp(16));GradientDrawable bg=new GradientDrawable();bg.setColor(0xff192235);bg.setCornerRadius(dp(24));c.setBackground(bg);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,dp(16));page.addView(c,p);TextView t=text(title,21);t.setTypeface(null,Typeface.BOLD);c.addView(t);return c;}
  void button(LinearLayout c,String label,Runnable task){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setOnClickListener(v->task.run());c.addView(b,new LinearLayout.LayoutParams(-1,-2));}
  public void onCreate(Bundle saved){super.onCreate(saved);
    ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(0xff0c1220);
    page=new LinearLayout(this);page.setOrientation(1);page.setPadding(dp(20),dp(20),dp(20),dp(24));
    page.setOnApplyWindowInsetsListener((v,w)->{android.graphics.Insets in=w.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(dp(20)+in.left,dp(20)+in.top,dp(20)+in.right,dp(24)+in.bottom);return w;});scroll.addView(page);setContentView(scroll);
    TextView title=text("ADB Link",32);title.setTypeface(null,Typeface.BOLD);page.addView(title);page.addView(text("Tu conexión y tu sesión, en una sola app",16));
    LinearLayout adb=card("ADB · estado real");adbState=text("Comprobando el puerto local 5555…",18);adb.addView(adbState);
    adb.addView(text("Un resultado positivo confirma una respuesta del protocolo ADB. No significa que un PC esté conectado. Ocultar este aviso no apaga la depuración.",15));
    button(adb,"Activar monitor y comprobar",()->enableMonitor());
    button(adb,"Ocultar solo el aviso ADB",()->{getSharedPreferences("adb_monitor",0).edit().putBoolean("enabled",false).commit();getSystemService(JobScheduler.class).cancel(1);getSystemService(JobScheduler.class).cancel(2);stopService(new Intent(this,AdbMonitorService.class));adbState.setText("Monitor oculto · ADB no se ha modificado");});
    LinearLayout codex=card("Codex · punto de actividad");
    String[] labels={"Azul · trabajando en segundo plano","Morado · usando la pantalla","Amarillo · necesita tu respuesta","Rojo · terminado, parado o sin señal"};int[] colors={0xff00aaff,0xffd820ff,0xffffff00,0xffff1830};for(int n=0;n<labels.length;n++){TextView t=text("●  "+labels[n],16);t.setTextColor(colors[n]);codex.addView(t);}
    codex.addView(text("El PC inicia la sesión y envía los cambios. Al terminar o perder la señal, el punto se apaga después del rojo. No interpreta tus mensajes ni distingue todos los motivos de una parada.",15));
    button(codex,"Permitir superposición",()->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))));
    button(codex,"Ver también en el bloqueo",()->new AlertDialog.Builder(this).setTitle("Solo dibujar el punto").setMessage("Activa manualmente «Punto de Codex en el bloqueo» en Accesibilidad si lo deseas. No lee ventanas, eventos, capturas ni gestos. Algunas pantallas protegidas pueden ocultar superposiciones.").setPositiveButton("Abrir accesibilidad",(d,w)->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))).setNegativeButton("Ahora no",null).show());
    button(codex,"Ocultar solo el punto",()->{getSharedPreferences("indicator",0).edit().putBoolean("enabled",false).putString("last_stop","hidden").commit();stopService(new Intent(this,StatusService.class));});
    LinearLayout help=card("Conexión privada");help.addView(text("Tailscale comunica tus dispositivos. ADB debe estar preparado antes; esta app no lo activa ni cambia Shizuku+, el DNS o la VPN. Tras reiniciar puede hacer falta una Wi-Fi de confianza. El uso posterior con datos depende de que ADB siga activo.",16));
    button(help,"Guía y esquema de conexión",()->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/ByXuXy88/adb-link#readme"))));
    help.addView(text("Android 14+ · versión preliminar 0.1.0 beta 2\nPuedes silenciar las notificaciones desde Android. La app respeta esa elección y no vuelve a pedirlas.",14));
    probe(false);
  }
  void enableMonitor(){getSharedPreferences("adb_monitor",0).edit().putBoolean("enabled",true).putLong("enabled_since",System.currentTimeMillis()).commit();AdbCore.schedule(this);probe(true);}
  void probe(boolean start){AdbCore.IO.execute(()->{boolean ready=AdbCore.ready();ui.post(()->{if(isDestroyed())return;adbState.setText(ready?"ADB responde en este móvil":"ADB TCP no responde ahora");adbState.setTextColor(ready?0xff75dcbd:0xffffcf70);if(start&&ready)AdbCore.start(this);});});}
}
