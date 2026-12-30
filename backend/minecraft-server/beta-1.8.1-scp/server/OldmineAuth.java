import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

// HTTP work stays off the tick thread. Only poll() can commit a successful login.
final class OldmineAuth {
    static final long DAY=TimeUnit.HOURS.toMillis(24);
    static final long LOGIN=TimeUnit.SECONDS.toMillis(60);
    static int port=8124;
    static Path sessions;
    private static final ExecutorService workers=new ThreadPoolExecutor(3,3,0,TimeUnit.SECONDS,
        new ArrayBlockingQueue<Runnable>(16),task->{
            Thread t=new Thread(task,"OldmineAuth");t.setDaemon(true);return t;
        });
    final Server.Peer peer;
    String name;
    private Path file;
    private Future<Integer> pending;
    private long deadline,expires,nextAttempt;
    OldmineAuth(Server.Peer peer){this.peer=peer;}
    boolean active(){return !peer.closing&&expires>System.currentTimeMillis();}
    private static int request(String name,String password){
        HttpURLConnection conn=null;
        try{
            String path=password==null?"/registered/":"/login/";
            conn=(HttpURLConnection)new URL("http://127.0.0.1:"+port+path+name).openConnection(Proxy.NO_PROXY);
            conn.setConnectTimeout(1000);conn.setReadTimeout(2000);
            conn.setUseCaches(false);conn.setInstanceFollowRedirects(false);
            conn.setRequestProperty("X-Oldmine-Minecraft","1");
            if(password!=null){
                byte[] form=("password="+URLEncoder.encode(password,"UTF-8")).getBytes(StandardCharsets.UTF_8);
                conn.setRequestMethod("POST");conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type","application/x-www-form-urlencoded");
                conn.setFixedLengthStreamingMode(form.length);
                try(OutputStream out=conn.getOutputStream()){out.write(form);}
                finally{Arrays.fill(form,(byte)0);}
            }
            return conn.getResponseCode();
        }catch(IOException e){return 503;}
        finally{if(conn!=null)conn.disconnect();}
    }
    void begin(String nick){
        if(name!=null)return;
        if(!peer.socket.getInetAddress().isLoopbackAddress()||!nick.matches("[A-Za-z0-9_]{3,16}")){
            peer.kick("Invalid Oldmine username or address.");return;
        }
        for(Server.Peer other:Server.online)if(nick.equalsIgnoreCase(other.auth.name)){
            peer.kick("Nickname already in use");return;
        }
        name=nick;
        file=sessions.resolve(name.toLowerCase(Locale.ROOT)+".properties");
        try{pending=workers.submit(()->request(nick,null));}
        catch(RejectedExecutionException e){peer.kick("Oldmine is busy. Reconnect.");}
    }
    private long load(long now){
        Properties props=new Properties();
        try(InputStream in=Files.newInputStream(file,LinkOption.NOFOLLOW_LINKS)){
            props.load(in);
            if(!peer.socket.getInetAddress().getHostAddress().equals(props.getProperty("address")))return 0;
            long end=Long.parseLong(props.getProperty("expiresAt"));
            return end>now&&end<=now+DAY?end:0;
        }catch(IOException|IllegalArgumentException e){return 0;}
    }
    private void save(long end)throws IOException{
        Files.createDirectories(sessions);
        Path tmp=Files.createTempFile(sessions,"session-",".tmp");
        try{
            Properties props=new Properties();
            props.setProperty("address",peer.socket.getInetAddress().getHostAddress());
            props.setProperty("expiresAt",Long.toString(end));
            try(OutputStream out=Files.newOutputStream(tmp)){props.store(out,null);}
            Files.move(tmp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        }finally{Files.deleteIfExists(tmp);}
    }
    boolean command(String text){
        String line=text.replaceFirst("^\\s+","");
        String label=line.split("\\s",2)[0];
        if(!label.equalsIgnoreCase("/pass")&&!label.equalsIgnoreCase("/oldmineauth:pass"))return false;
        if(active()){peer.player.b("Вы уже вошли в Oldmine.");return true;}
        String password=line.length()>label.length()?line.substring(label.length()+1):"";
        long now=System.currentTimeMillis();
        if(password.isEmpty()||password.getBytes(StandardCharsets.UTF_8).length>72){
            peer.player.b("Введите /pass <пароль Oldmine>");return true;
        }
        if(pending!=null||now<nextAttempt){peer.player.b("Повторите через секунду.");return true;}
        nextAttempt=now+1000;
        try{pending=workers.submit(()->request(name,password));}
        catch(RejectedExecutionException e){peer.player.b("Oldmine занят. Повторите позже.");}
        return true;
    }
    void poll(long now){
        if(peer.closing)return;
        if(deadline!=0&&now>=(expires==0?deadline:expires)){
            peer.kick("Authentication expired. Reconnect and use /pass.");return;
        }
        if(pending==null||!pending.isDone())return;
        int code;
        try{code=pending.get();}catch(Exception e){code=503;}
        pending=null;
        if(peer.player==null){
            if(code!=204){
                peer.kick(code==404?"Register this username on the Oldmine website.":"Oldmine authentication unavailable.");return;
            }
            deadline=now+LOGIN;
            expires=load(now);
            peer.welcome();
            if(expires!=0)peer.enter("Сессия Oldmine восстановлена.");
            else peer.player.b("Войдите за 60 секунд через /pass <пароль Oldmine>");
        }else if(code==204){
            try{save(now+DAY);}catch(IOException e){peer.player.b("Ошибка сохранения сессии Oldmine.");return;}
            expires=now+DAY;
            peer.enter("Вход в Oldmine на 24 часа.");
        }else if(code==400||code==401)peer.player.b("Неверный пароль Oldmine.");
        else if(code==429)peer.player.b("Слишком много попыток. Повторите позже.");
        else peer.player.b("Служба Oldmine недоступна.");
    }
}
