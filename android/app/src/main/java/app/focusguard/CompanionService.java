package app.focusguard;
import android.app.*;
import android.os.*;
import android.content.*;
import org.json.*;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;

public class CompanionService extends Service {
  private static final String CHANNEL="study_sync"; private static final int ID=51;
  private ScheduledExecutorService worker; private volatile String host="",token=""; private volatile boolean live=false;
  @Override public void onCreate(){super.onCreate();NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel(CHANNEL,"FocusGuard study sync",NotificationManager.IMPORTANCE_LOW));worker=Executors.newSingleThreadScheduledExecutor();}
  private PendingIntent action(String a,int id){return PendingIntent.getService(this,id,new Intent(this,CompanionService.class).setAction(a),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
  private Notification notification(String title,String text){return new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle(title).setContentText(text).setStyle(new Notification.BigTextStyle().bigText(text)).setOngoing(true).setOnlyAlertOnce(true).setContentIntent(PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT)).addAction(new Notification.Action.Builder(null,"Pause",action("pause",1)).build()).addAction(new Notification.Action.Builder(null,"Resume",action("resume",2)).build()).addAction(new Notification.Action.Builder(null,"Finish",action("finish",3)).build()).addAction(new Notification.Action.Builder(null,"Disconnect",action("disconnect",4)).build()).build();}
  @Override public int onStartCommand(Intent i,int flags,int startId){if(i==null){stopSelf();return START_NOT_STICKY;}String a=i.getAction();if("disconnect".equals(a)){stopSelf();return START_NOT_STICKY;}if(a!=null){if(live&&("pause".equals(a)||"resume".equals(a)||"finish".equals(a)))worker.execute(()->{try{request("POST","/"+a);}catch(Exception ignored){}poll();});return START_NOT_STICKY;}String h=i.getStringExtra("host"),t=i.getStringExtra("token");if(h==null||!MainActivity.validIp(h)||t==null||!t.matches("[0-9a-f]{32}")){stopSelf();return START_NOT_STICKY;}host=h;token=t;startForeground(ID,notification("FocusGuard connecting","Keep the phone supervisor open."));if(!live){live=true;worker.scheduleWithFixedDelay(this::poll,0,2,TimeUnit.SECONDS);}return START_NOT_STICKY;}
  private JSONObject request(String method,String path)throws Exception{HttpURLConnection c=(HttpURLConnection)new URL("http://"+host+":18765"+path).openConnection();try{c.setInstanceFollowRedirects(false);c.setConnectTimeout(2000);c.setReadTimeout(2000);c.setRequestMethod(method);c.setRequestProperty("Authorization","Bearer "+token);int status=c.getResponseCode();if(status<200||status>=300)throw new IOException("Connection rejected");try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[1024];int n;while((n=in.read(buf))!=-1){out.write(buf,0,n);if(out.size()>8192)throw new IOException("Response too large");}return new JSONObject(out.toString("UTF-8"));}}finally{c.disconnect();}}
  private void poll(){if(!live)return;Notification n;try{JSONObject s=request("GET","/state");String clock=s.optString("clock","--:--");n=notification("FocusGuard · "+clock,s.optString("subject","")+" · "+s.optString("status","Connected"));}catch(Exception e){n=notification("FocusGuard · reconnecting","Phone unavailable. Check Wi-Fi and keep supervisor open.");}if(live)getSystemService(NotificationManager.class).notify(ID,n);}
  @Override public void onDestroy(){live=false;if(worker!=null)worker.shutdownNow();stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
  @Override public IBinder onBind(Intent i){return null;}
}