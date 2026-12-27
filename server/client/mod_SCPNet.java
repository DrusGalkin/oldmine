import net.minecraft.client.Minecraft;

public class mod_SCPNet extends BaseModMp {
    private wt connection;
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
        if(next!=null&&next!=connection&&mc.f!=null&&mc.f.s()==173096L){
            next.c(new yc("/scpnet018"));
            connection=next;
        }
        return true;
    }

    public boolean OnTickInGUI(float t,Minecraft mc,qr screen){
        if(mc.f!=null&&mc.f.I&&mc.s()==connection&&screen instanceof on&&((on)screen).d instanceof li)
            SCPInventory.attach((on)screen);
        return true;
    }
    public void HandlePacket(Packet230ModLoader packet){
        Minecraft mc=ModLoader.getMinecraftInstance();
        if(connection==null||mc.s()!=connection||mc.f==null)return;
        if(packet.packetType==1){
            float[] f=packet.dataFloat;
            if(f.length==5&&packet.dataString.length==1)
                mc.f.a(f[0],f[1],f[2],packet.dataString[0],f[3],f[4]);
            return;
        }
        int[] pos=packet.dataInt;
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
