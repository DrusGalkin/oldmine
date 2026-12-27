import net.minecraft.client.Minecraft;

public final class EffectRules {
    static int level(wd entity,ud type){
        if(entity==null||type==null||entity.bR==null)return 0;
        ade active=entity.b(type);
        return active==null||active.b()<=0?0:active.c()+1;
    }
    public static double jump(double velocity,wd who){return velocity+.1*level(who,ud.j);}
    public static float fall(float height,wd who){return Math.max(0,height-level(who,ud.j));}
    public static int attack(int base,sz who){
        return Math.max(0,base+3*level(who,ud.g)-4*level(who,ud.t));
    }
    public static int damage(wd who,je source,int amount){
        if(source==je.i||source==je.f)return amount;
        if((source==je.a||source==je.b||source==je.c)&&level(who,ud.n)>0){who.X=0;return 0;}
        if(level(who,ud.a[29])>0&&source.m.equals("arrow"))return 0;
        return Math.round(amount*Math.max(0,5-level(who,ud.m))/5f);
    }
    public static px visible(px renderer,kj entity){
        return entity instanceof wd&&level((wd)entity,ud.p)>0?null:renderer;
    }
    public static float light(float gamma,Minecraft mc){
        return mc.h!=null&&level(mc.h,ud.r)>0?Math.max(3f,gamma):gamma;
    }
}
