package org.codex.workstatus;
import android.app.job.*;
public final class AdbProbeJob extends JobService {
  public boolean onStartJob(JobParameters p){AdbCore.IO.execute(()->{try{if(AdbCore.enabled(this)&&AdbCore.ready())AdbCore.start(this);}finally{jobFinished(p,false);if(p.getJobId()==2)AdbCore.scheduleChanges(this);}});return true;}
  public boolean onStopJob(JobParameters p){return false;}
}
