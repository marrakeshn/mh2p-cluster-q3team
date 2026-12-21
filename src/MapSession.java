package de.audi.app.terminalmode.smartphone.carplay;
import java.io.*;
// Only for the map companion supplied in ClusterIntegration Audi beta 6.
final class MapSession implements Runnable {
 private static final Object lock=new Object();
 private static final String tool="/eso/bin/apps/cluster/cluster";
 private static final File endpoint=new File("/tmp/cluster_ctl");
 private static Process child;
 private static boolean busy;
 private static String pending;
 private static CarPlayClusterIntegration target;
 private static boolean running(){
  if(child==null)return false;
  try{child.exitValue();child=null;return false;}
  catch(IllegalThreadStateException active){return true;}
 }
 static void send(CarPlayClusterIntegration app,String cmd){
  synchronized(lock){
   if(busy){pending=cmd;target=app;return;}
   if(!endpoint.exists()){
    if(!cmd.startsWith("start"))return;
    target=app; pending=cmd;
    Thread worker=new Thread(new MapSession(),"MapSession");
    worker.setDaemon(true);
    busy=true;
    try{worker.start();}catch(Throwable failure){busy=false;target=null;pending=null;throw failure;}
    return;
   }
  }
  app.mapSendReady(cmd);
 }
 private static boolean existing() throws IOException{
  File pid=new File("/tmp/cluster_daemon.pid");
  if(!pid.exists())return false;
  BufferedReader in=new BufferedReader(new FileReader(pid));
  try{
   int id=Integer.parseInt(in.readLine().trim());
   return id>0 && new File(new File("/proc"),Integer.toString(id)).isDirectory();
  }finally{in.close();}
 }
 public void run(){
  CarPlayClusterIntegration app;
  synchronized(lock){app=target;}
  boolean ready=false;
  try{
   if(!endpoint.exists() && !running() && !existing()){
    if(!new File(tool).isFile()){app.logCluster("MAP1: companion missing");return;}
    app.logCluster("MAP1: starting companion");
    child=Runtime.getRuntime().exec(new String[]{tool,"daemon"});
   }
   for(int i=0;i<80;i++){
    if(endpoint.exists()){ready=true;break;}
    if(child!=null && !running()){app.logCluster("MAP1: companion exited");return;}
    Thread.sleep(100);
   }
   app.logCluster(ready?"MAP1: endpoint ready":"MAP1: timeout");
  }catch(Exception ex){app.logCluster(new StringBuffer("MAP1: ").append(ex.toString()).toString());}
  finally{
   boolean sent=false;
   try{
    while(true){
     String command;
     synchronized(lock){
      if(!ready || pending==null || (!sent && pending.equals("stop"))){
       target=null;pending=null;busy=false;return;
      }
      command=pending;pending=null;app=target;
     }
     app.mapSendReady(command);sent=true;
    }
   }catch(Throwable t){
    synchronized(lock){target=null;pending=null;busy=false;}
   }
  }
 }
}
