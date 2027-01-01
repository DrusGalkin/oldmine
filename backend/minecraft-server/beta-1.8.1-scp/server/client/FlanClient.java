import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

final class FlanClient {
    boolean enabled;
    int previous,last;
    void input(Minecraft mc,wt net){
        if(!enabled||mc.h==null)return;
        qs p=mc.h;
        ul stack=p.aj();
        int flags=0;
        if(mc.r==null){
            if(stack!=null&&stack.a() instanceof mod_FlanBeta.Gun){
                if(Mouse.isButtonDown(1))flags|=1;
                if(Keyboard.isKeyDown(Keyboard.KEY_R))flags|=2;
            }
            if(p.j instanceof FlanRide&&p.a!=null){
                if(p.a.b>0)flags|=4;
                if(p.a.b<0)flags|=8;
                if(p.a.d)flags|=16;
            }
        }
        if(flags!=previous||flags!=0&&Math.abs(p.V-last)>=4){
            net.c(new yc("/fb "+flags));last=p.V;previous=flags;
        }
    }
    void packet(Minecraft mc,Packet230ModLoader packet){
        if(!(mc.f instanceof gx)||mc.h==null)return;
        gx w=(gx)mc.f;
        int[] a=packet.dataInt;float[] f=packet.dataFloat;
        if(packet.packetType==8800){enabled=true;return;}
        if(!enabled)return;
        if(packet.packetType==8803&&a.length==1&&FlanShop.offers.containsKey(a[0])){
            if(!(mc.r instanceof FlanShop))mc.a(new FlanShop(a[0],mc.h));
        }else if(packet.packetType==8802&&a.length==2&&f.length==3){
            w.a(f[0],f[1],f[2],"random.explode",.42f,1.8f);
            if(a[0]==mc.h.f&&a[1]>=8800&&a[1]<=9044&&sv.f[a[1]] instanceof mod_FlanBeta.Gun)
                mc.h.v=Math.max(-90,mc.h.v-((mod_FlanBeta.Gun)sv.f[a[1]]).kick);
        }else if(packet.packetType==8801&&a.length==5&&f.length==4){
            boolean ride=a[1]>=9022&&a[1]<=9033;
            if(!ride&&(a[1]<9041||a[1]>9044))return;
            kj e=w.a(a[0]);
            if(e==null){
                e=ride?new FlanRide(w,a[1]):new FlanMarker(w,a[1]);
                e.c(f[0],f[1],f[2],f[3],0);
                w.a(a[0],e);
            }
            if(ride&&e instanceof FlanRide){
                FlanRide r=(FlanRide)e;
                r.health=a[2];r.fuel=a[3];r.c(f[0],f[1],f[2],f[3],0);
                kj driver=a[4]==-1?null:a[4]==mc.h.f?mc.h:w.a(a[4]);
                if(r.i!=driver){
                    if(r.i!=null)r.i.g(null);
                    if(driver instanceof sz)driver.g(r);
                }
            }else if(!ride&&e instanceof FlanMarker){
                FlanMarker marker=(FlanMarker)e;marker.team=a[2];marker.cooldown=a[3];
            }
        }
    }
}
