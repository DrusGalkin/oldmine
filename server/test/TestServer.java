import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.util.Scanner;

// Only compiled into the temporary test directory. Never contacts real accounts.
class TestServer {
    public static void main(String[] args)throws Exception{
        HttpServer stub=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        stub.createContext("/",r->{
            String path=r.getRequestURI().getPath();
            int status=503;
            if("1".equals(r.getRequestHeaders().getFirst("X-Oldmine-Minecraft"))){
                if(path.startsWith("/registered/"))status=path.endsWith("/Missing")?404:204;
                if(path.startsWith("/login/")&&r.getRequestMethod().equals("POST")){
                    String body=new Scanner(r.getRequestBody(),"UTF-8").useDelimiter("\\A").next();
                    status=body.equals("password=test%2B%26+only")?204:401;
                }
            }
            r.sendResponseHeaders(status,-1);r.close();
        });
        if(!Boolean.getBoolean("test.seeded"))Server.loadWorld=root->new Arena(root,"arena",173096L);
        OldmineAuth.port=stub.getAddress().getPort();
        stub.start();
        try{Server.main(args);}finally{stub.stop(0);}
    }
}
