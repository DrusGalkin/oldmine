import net.minecraft.client.Minecraft;

public class mod_SCPNet extends BaseModMp {
    private wt connection;
    private FlanClient flan;
    private static boolean scpWorld(rv world){
        return world.s()==173096L||world.s()==-2707487019955968212L;
    }
    public String Version(){return "SCPNet 0.18";}
    public mod_SCPNet(){ModLoader.SetInGameHook(this,true,false);ModLoader.SetInGUIHook(this,true,false);}
    public void ModsLoaded(){
        super.ModsLoaded();
        for(int i=0;i<SCPMobs.Kind.values().length;i++){
            try{
                Class<? extends kj> type=Class.forName("NetTypes$Mob"+i).asSubclass(kj.class);
                ModLoader.RegisterEntityID(type,"SCPNet"+i,-1-i);
            }catch(ClassNotFoundException e){throw new IllegalStateException(e);}
        }
    }
    public boolean OnTickInGame(float t,Minecraft mc){
        wt next=mc.s();
        if(next!=null&&next!=connection&&mc.f!=null&&scpWorld(mc.f)){
            next.c(new yc("/scpnet018"));
            connection=next;
            if(sv.f[8800]!=null&&sv.f[8800].getClass().getName().equals("mod_FlanBeta$Gun")){
                flan=new FlanClient();next.c(new yc("/flan04"));
            }else flan=null;
        }
        if(next!=null&&next==connection&&flan!=null)flan.input(mc,next);
        return true;
    }

    static final class LoginChat extends so {
        LoginChat(so previous){a=previous.a;cursorPosition=previous.cursorPosition;}
        private boolean password(){
            return a.matches("(?is)\\s*/(?:oldmineauth:)?pass(?:\\s.*)?");
        }
        protected void a(char ch,int key){
            if((key==28||key==156)&&password()){
                String command=a;
                a="";cursorPosition=0;
                if(l.s()!=null)l.s().c(new yc(command));
                l.a((qr)null);
                return;
            }
            super.a(ch,key);
        }
        public void a(int x,int y,float t){
            String original=a;
            try{
                if(password())a=a.replaceFirst("(?i)^(\\s*/(?:oldmineauth:)?pass\\s).*","$1")+
                    original.replaceFirst("(?i)^\\s*/(?:oldmineauth:)?pass(?:\\s|$)","").replaceAll(".","*");
                super.a(x,y,t);
            }finally{a=original;}
        }
    }

    public boolean OnTickInGUI(float t,Minecraft mc,qr screen){
        if(screen!=null&&screen.getClass()==so.class&&mc.r==screen&&mc.f!=null&&mc.f.I&&scpWorld(mc.f)){
            mc.a(new LoginChat((so)screen));return true;
        }
        if(mc.f!=null&&mc.f.I&&mc.s()==connection&&screen instanceof on&&((on)screen).d instanceof li)
            SCPInventory.attach((on)screen);
        return true;
    }
    public void HandlePacket(Packet230ModLoader packet){
        Minecraft mc=ModLoader.getMinecraftInstance();
        if(connection==null||mc.s()!=connection||mc.f==null)return;
        if(packet.packetType>=8800&&packet.packetType<=8803){if(flan!=null)flan.packet(mc,packet);return;}
        if(packet.packetType==1){
            float[] f=packet.dataFloat;
            if(f.length==5&&packet.dataString.length==1)
                mc.f.a(f[0],f[1],f[2],packet.dataString[0],f[3],f[4]);
            return;
        }
        int[] pos=packet.dataInt;
        if(packet.packetType==9100&&pos.length==5){
            int gui=pos[0],x=pos[2],y=pos[3],z=pos[4];
            ij tile=mc.f.b(x,y,z);
            qr screen=null;
            if(gui==-1)screen=new xq(mc.h.as,mc.f,x,y,z);
            else if(gui==0&&tile instanceof gl)screen=new tn(mc.h.as,(gl)tile);
            else if(gui>=4&&gui<=32)screen=ic2.platform.Ic2.getGuiForId(mc.h,gui,null);
            if(screen instanceof em){
                mc.a(screen);
                mc.h.au.f=pos[1];
            }else connection.c(new wl(pos[1]));
            return;
        }
        if(packet.packetType==9101&&pos.length%4==0){
            for(int i=0;i<pos.length;i+=4){
                ij raw=mc.f.b(pos[i],pos[i+1],pos[i+2]);
                if(!(raw instanceof ic2.common.TileEntityBlock))continue;
                ic2.common.TileEntityBlock t=(ic2.common.TileEntityBlock)raw;
                int bits=pos[i+3];
                t.setFacing((short)(bits&7));t.setActive((bits&8)!=0);
                if(t instanceof ic2.common.TileEntityCable){
                    ic2.common.TileEntityCable cable=(ic2.common.TileEntityCable)t;
                    cable.cableType=(short)((bits>>8)&255);
                    cable.color=(byte)(bits>>16);
                    cable.onNetworkUpdate("cableType");
                }
            }
            return;
        }
        if(pos.length!=3)return;
        int x=pos[0],y=pos[1],z=pos[2];
        if(packet.packetType==236){
            int id=mc.f.a(x,y,z);
            if(mc.h.j instanceof SCPDecor.Seat)mc.h.g(null);
            else if(mc.h.j==null&&(id==220||id>=236&&id<=238)&&!mc.f.g(x,y+1,z)){
                SCPDecor.Seat seat=new SCPDecor.Seat(mc.f,x,y,z);
                if(mc.f.a(seat))mc.h.g(seat);
            }
            return;
        }
        if(packet.packetType==1000)mc.a(new SCPExtras(mc.h,0,null));
        if(packet.packetType==1025)mc.a(new qr(){
            public void a(){
                for(int i=0;i<SCPExtras.illnesses.length;i++)
                    o.add(new vj(i,m/2-145+147*(i%2),n/2-48+i/2*24,143,20,SCPExtras.illnesses[i]));
            }
            public void a(int x,int y,float t){
                k();a(q,"SCP-1025   /   Энциклопедия болезней",m/2,n/2-68,0xffffff);super.a(x,y,t);
            }
            protected void a(vj button){connection.c(new yc("/select "+button.g));l.a((qr)null);}
        });
        if(packet.packetType==213)mc.a(new SCPExtras(mc.h,79,null));
        if(packet.packetType==225)mc.a(new NetCoffee(mc.f,x,y,z){
            boolean brew(sz p,int i){
                connection.c(new yc("/select "+i));
                return true;
            }
        });
        if(packet.packetType==192)mc.a(new SCPExtras.Dial(mc.h,x,y,z){
            protected void a(vj button){
                connection.c(new yc("/select "+button.g));
                l.a((qr)null);
            }
        });
    }
}
