class LoginTimeout {
    public static void main(String[] args)throws Exception{
        try(Check user=new Check(Integer.parseInt(args[0]),"Timeout",false)){
            user.waitChat("/pass");
            long start=System.nanoTime();
            while(true){
                vl packet=vl.a(user.in,false);
                if(packet==null)throw new Error("Missing disconnect");
                if(packet instanceof adw){
                    long ms=(System.nanoTime()-start)/1000000;
                    if(ms<58500||ms>62500||!((adw)packet).a.contains("expired"))throw new Error("Timeout "+ms);
                    System.out.println("PASS timeout "+ms+" ms");break;
                }
            }
        }
    }
}
