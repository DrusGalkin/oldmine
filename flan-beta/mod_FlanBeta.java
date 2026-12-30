import java.io.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import forge.ITextureProvider;

// Standalone Beta adapter for the gun and magazine definitions of Flan's 2.1.
public final class mod_FlanBeta extends BaseMod {
    static final String SHEET="/flanbeta/items.png";
    static final Map<String,Magazine> ammo=new HashMap<String,Magazine>();
    static final class Def extends Properties {
        Def(){}
        Def(String name) throws IOException {
            try(BufferedReader r=new BufferedReader(new InputStreamReader(
                    mod_FlanBeta.class.getResourceAsStream("/flanbeta/"+name+".txt"),"UTF-8"))){
                for(String s;(s=r.readLine())!=null;){
                    s=s.trim();if(s.isEmpty()||s.startsWith("//"))continue;
                    String[] pair=s.split("\\s+",2);
                    if(pair.length==2)setProperty(pair[0],pair[1]);
                }
            }
        }
        int number(String key){return Integer.parseInt(getProperty(key,"0"));}
        float decimal(String key){return Float.parseFloat(getProperty(key,"0"));}
        int id(){
            int id=number("ItemID");
            if(id<256||id>=sv.f.length||sv.f[id]!=null)throw new IllegalStateException("FlanBeta occupied ID "+id);
            return id;
        }
    }
    static class Part extends sv implements ITextureProvider {
        Part(Def cfg,int icon){
            super(cfg.id()-256);d(icon);a("flanbeta."+cfg.getProperty("ShortName"));
            ModLoader.AddName(this,cfg.getProperty("Name"));
        }
        public String getTextureFile(){return SHEET;}
    }
    static class Magazine extends Part {
        final int rounds,explosion,power;
        final float search;
        Magazine(Def cfg,int icon){
            super(cfg,icon);search=cfg.containsKey("HitBoxSize")?cfg.decimal("HitBoxSize"):.1f;
            rounds=Math.max(1,cfg.number("RoundsPerItem"));explosion=cfg.number("Explosion");power=cfg.number("Damage");e(Math.max(1,cfg.number("MaxStackSize")));
            ammo.put(cfg.getProperty("ShortName"),this);
        }
        public ul a(ul stack,rv world,sz player){
            if(!world.I&&br>=8906&&br<=8909){
                if(player.j instanceof FlanRide)((FlanRide)player.j).launch(player,this,stack);
                else player.b(br==8908?"Нужен танк":"Нужен самолёт");
            }
            return stack;
        }
    }
    static final class Gun extends Part {
        final Magazine mag;
        final int damage,delay,reload,capacity,pellets,perRound,melee;
        final Magazine[] choices;
        final float spread,kick;
        final boolean auto;
        Gun(Def cfg,int icon){
            super(cfg,icon);
            String[] keys=cfg.getProperty("Ammo").split(",");
            choices=new Magazine[keys.length];
            int max=1;
            for(int i=0;i<keys.length;i++){
                choices[i]=Objects.requireNonNull(ammo.get(keys[i]),keys[i]);
                max=Math.max(max,choices[i].rounds);
            }
            mag=choices[0];
            perRound=cfg.number("LoadIntoGun");
            capacity=Math.max(max,perRound);
            pellets=Math.max(1,cfg.number("NumBullets"));
            melee=Math.max(1,cfg.number("MeleeDamage"));
            damage=cfg.number("Damage");delay=cfg.number("ShootDelay");reload=cfg.number("ReloadTime");
            spread=cfg.decimal("Accuracy");kick=cfg.decimal("Recoil");auto="FullAuto".equals(cfg.getProperty("Mode"));
            e(1);f(capacity);h();
        }
        public int a(kj target){return melee;}
        Magazine next(sz p){
            for(Magazine m:choices)if(p.as.d(m.br))return m;
            return null;
        }
        void fill(sz p,ul stack){
            if(p.aW.d){stack.b(0);return;}
            Magazine m=next(p);if(m==null)return;
            if(perRound>0){
                while(stack.i()>0&&p.as.c(m.br))stack.b(stack.i()-1);
            }else if(p.as.c(m.br))stack.b(capacity-m.rounds);
        }
        public ul a(ul stack,rv w,sz player){
            if(w.I)return stack;
            controls(player).trigger(stack,this);
            return stack;
        }
    }
    // Damage metadata stores spent rounds so magazine state survives saves.
    static final class State {
        final sz player;
        ul loading,held;
        int ready,finish;
        boolean right,wasR;
        State(sz p){player=p;ready=p.V;}
        void start(ul stack,Gun gun){
            if(loading!=null||stack.i()==0||player.aW.d)return;
            if(gun.next(player)==null){player.b("Нет подходящего магазина");return;}
            loading=stack;finish=player.V+gun.reload;
            player.k.a(player,"random.click",.6f,.7f);
        }
        void update(ul stack,boolean down,boolean r){
            if(stack!=held){held=stack;loading=null;right=false;}
            if(stack==null||!(stack.a() instanceof Gun)){wasR=r;return;}
            Gun gun=(Gun)stack.a();
            if(loading!=null&&player.V>=finish){
                if(player.aW.d||gun.next(player)!=null){
                    gun.fill(player,stack);player.k.a(player,"random.click",.6f,1.3f);
                }
                loading=null;
            }
            if(r&&!wasR)start(stack,gun);
            wasR=r;
            if(!down)right=false;
            if(down&&right&&gun.auto)trigger(stack,gun);
        }
        void trigger(ul stack,Gun gun){
            if(held!=stack){loading=null;held=stack;right=false;}
            if(player.k.I||loading!=null||player.V<ready||right&&!gun.auto)return;
            right=true;ready=player.V+gun.delay;
            if(!player.aW.d&&stack.i()>=gun.capacity){start(stack,gun);return;}
            if(!player.aW.d)stack.b(stack.i()+1);
            fire(player,gun);
            player.v=Math.max(-90,player.v-gun.kick);
            if(stack.i()==gun.capacity&&gun.next(player)!=null)start(stack,gun);
        }
    }
    static State state;
    static State controls(sz p){if(state==null||state.player!=p)state=new State(p);return state;}
    static void fire(sz p,Gun gun){
        rv w=p.k;
        ax look=p.h(1f),from=ax.b(p.o,p.p+p.B(),p.q);
        double noise=gun.spread*.0075;
        w.a(p,"random.explode",.42f,gun.auto?1.9f:1.55f);
        for(int pellet=0;pellet<gun.pellets;pellet++){
        ax to=from.c(48*(look.a+w.w.nextGaussian()*noise),48*(look.b+w.w.nextGaussian()*noise),48*(look.c+w.w.nextGaussian()*noise));
        ax impact=trace(w,p,from,to,gun.damage,gun.mag.search);
        if(gun.mag.explosion>0&&impact!=to)
            w.a(p,impact.a,impact.b,impact.c,(float)gun.mag.explosion);
        for(int i=1;i<=8;i++){
            double t=i/8.0;
            w.a("smoke",from.a+(impact.a-from.a)*t,from.b+(impact.b-from.b)*t,from.c+(impact.c-from.c)*t,0,0,0);
        }
    }
    }
    static ax trace(rv w,sz p,ax from,ax to,int damage){
        return trace(w,p,from,to,damage,.1f);
    }
    static ax trace(rv w,sz p,ax from,ax to,int damage,float search){
        // Beta mutates the vector passed to the world ray caster.
        ma wall=w.a(ax.b(from.a,from.b,from.c),ax.b(to.a,to.b,to.c));
        ax end=wall==null?to:wall.f;
        // Half the bullet width plus the pack's search margin, at least the hit padding.
        double m=Math.max(.3,.25+search);
        rp region=rp.b(Math.min(from.a,end.a)-m,Math.min(from.b,end.b)-m,Math.min(from.c,end.c)-m,
            Math.max(from.a,end.a)+m,Math.max(from.b,end.b)+m,Math.max(from.c,end.c)+m);
        kj target=null;
        for(Object obj:w.b(p,region)){
            if(!(obj instanceof wd)||obj==p||!((wd)obj).G())continue;
            wd mob=(wd)obj;
            ma hit=mob.y.b(.3,.3,.3).a(from,end);
            if(hit!=null&&from.d(hit.f)<from.d(end)){end=hit.f;target=mob;}
        }
        // Server players live in the player list outside the chunk entity index.
        for(Object obj:w.i){
            sz other=(sz)obj;
            if(other==p||!other.G())continue;
            ma hit=other.y.b(.3,.3,.3).a(from,end);
            if(hit!=null&&from.d(hit.f)<from.d(end)){end=hit.f;target=other;}
        }
        // The wing may cross the ray even when the cockpit is in another chunk.
        for(Object obj:w.a(FlanRide.class,region.b(14,4,14))){
            FlanRide ride=(FlanRide)obj;
            if(ride==p.j||ride.G)continue;
            ax hit=ride.impact(from,end);
            if(hit!=end){end=hit;target=ride;}
        }
        if(target!=null&&damage>0){
            if(target instanceof FlanRide)((FlanRide)target).damage(damage);
            else target.a(je.a(p),damage);
        }
        return end;
    }
    static class Suit extends mt implements ITextureProvider,forge.IArmorTextureProvider {
        final String skin;
        Suit(Def d,int icon){
            super(d.id()-256,2,2,d.number("Slot"));
            skin="/flanbeta/team"+d.getProperty("Team")+"_"+(d.number("Slot")==2?2:1)+".png";
            d(icon);a("flanbeta."+d.getProperty("ShortName"));
            ModLoader.AddName(this,d.getProperty("Name"));
        }
        public String getTextureFile(){return SHEET;}
        public String getArmorTextureFile(ul stack){return skin;}
    }
    static class Kit extends Part {
        final String key,kind;
        final int melee;
        Kit(Def d,int icon){
            super(d,icon);kind=d.getProperty("Kind");key=d.getProperty("ShortName");melee=d.number("MeleeDamage");
            e(kind.equals("parts")?Integer.parseInt(d.getProperty("StackSize","64")):1);
            if(melee>0)h();
        }
        public int a(kj victim){return Math.max(1,melee);}
        public ul a(ul stack,rv w,sz player){
            if(w.I)return stack;
            if(FlanShop.offers.containsKey(br))ModLoader.getMinecraftInstance().a(new FlanShop(br,player));
            else if(key.toLowerCase(Locale.ROOT).contains("binocular"))player.b("Удерживайте C для приближения");
            else if(kind.equals("core"))player.b(br>=9041?"Установка на верхнюю грань блока":"ПКМ по флагу или генератору");
            return stack;
        }
        public boolean a(ul stack,sz p,rv w,int x,int y,int z,int face){
            if(br>=9041&&!w.I&&face==1&&p.aW.d){
                FlanMarker point=new FlanMarker(w,br);point.c(x+.5,y+1,z+.5,0,0);
                return w.a(point,point.y).isEmpty()&&w.a(FlanMarker.class,point.y).isEmpty()&&w.a(point);
            }
            if(w.I||face!=1||(!kind.equals("vehicles")&&!kind.equals("planes")))return false;
            FlanRide ride=new FlanRide(w,br);ride.c(x+.5,y+1.01,z+.5,p.u,0);
            if(!ride.canPlace()||!w.a(ride))return false;
            if(!p.aW.d)stack.a--;
            return true;
        }
    }
    static final Map<Integer,Def> catalog=new LinkedHashMap<Integer,Def>();
    static List<String> lines(String file)throws IOException{
        List<String> lines=new ArrayList<String>();
        try(BufferedReader in=new BufferedReader(new InputStreamReader(mod_FlanBeta.class.getResourceAsStream("/flanbeta/"+file),"UTF-8"))){
            for(String line;(line=in.readLine())!=null;)if(!line.isEmpty())lines.add(line);
        }
        return lines;
    }
    static void register()throws IOException{
        for(String row:lines("catalog.tsv")){
            Def d=new Def();
            for(String field:row.split("\t")){
                int sep=field.indexOf('=');
                d.put(field.substring(0,sep),field.substring(sep+1));
            }
            if(catalog.put(d.id(),d)!=null)throw new IOException("Duplicate "+row);
        }
        for(Def d:catalog.values())if(d.getProperty("Kind").equals("bullets"))new Magazine(d,d.id()-8800);
        for(Def d:catalog.values()){
            String kind=d.getProperty("Kind");int icon=d.number("ItemID")-8800;
            if(kind.equals("bullets"))continue;
            if(kind.equals("armorFiles"))new Suit(d,icon);
            else if(d.containsKey("Ammo"))new Gun(d,icon);
            else new Kit(d,icon);
        }
        FlanShop.load();
        ModLoader.RegisterEntityID(FlanRide.class,"FlanBetaRide",ModLoader.getUniqueEntityId());
        ModLoader.RegisterEntityID(FlanMarker.class,"FlanBetaMarker",ModLoader.getUniqueEntityId());
    }
    public void AddRenderer(Map<Class<? extends kj>,px> map){map.put(FlanRide.class,new FlanRide.Render());map.put(FlanMarker.class,new FlanMarker.Render());}
    public mod_FlanBeta() throws IOException {
        for(int i=0;i<2;i++){
            String name=i==0?"K12":"V24";
            Magazine mag=new Magazine(new Def("bullets/"+name.toLowerCase(Locale.ROOT)+"mag"),2*i+1);
            Gun gun=new Gun(new Def("guns/"+name),2*i);
            ModLoader.AddRecipe(new ul(gun),i==0?"II ":"III"," RS","  S",'I',new ul(265,1,0),'R',new ul(331,1,0),'S',new ul(280,1,0));
            ModLoader.AddRecipe(new ul(mag),i==0?"IG":"IGI",'I',new ul(265,1,0),'G',new ul(289,1,0));
        }
        register();
        ModLoader.SetInGameHook(this,true,false);ModLoader.SetInGUIHook(this,true,false);
    }
    public void ModsLoaded(){
        // Avoid temporary ImageIO files during legacy LWJGL startup.
        boolean cache=javax.imageio.ImageIO.getUseCache();
        try{
            javax.imageio.ImageIO.setUseCache(false);
            Minecraft mc=ModLoader.getMinecraftInstance();
            forge.MinecraftForgeClient.preloadTexture(SHEET);
            for(Def def:catalog.values())if(sv.f[def.number("ItemID")] instanceof Suit)
                mc.p.b(((Suit)sv.f[def.number("ItemID")]).skin);
            FlanTextures.load(mc);
        }finally{javax.imageio.ImageIO.setUseCache(cache);}
    }
    boolean zoom;float original;
    void aim(Minecraft mc,ul stack){
        boolean use=stack!=null&&Keyboard.isKeyDown(Keyboard.KEY_C)&&
            (stack.a() instanceof Gun||stack.a() instanceof Kit&&((Kit)stack.a()).key.toLowerCase(Locale.ROOT).contains("binocular"));
        if(use&&!zoom){original=mc.z.L;mc.z.L=stack.a() instanceof Gun?-.75f:-1.35f;}
        if(!use&&zoom)mc.z.L=original;
        zoom=use;
    }
    public boolean OnTickInGUI(float t,Minecraft mc,qr screen){if(zoom)aim(mc,null);return true;}
    public boolean OnTickInGame(float t,Minecraft mc){
        if(mc.h==null||mc.f==null||mc.r!=null){state=null;return true;}
        State s=controls(mc.h);ul stack=mc.h.aj();
        aim(mc,stack);
        if(zoom)FlanTextures.scope(mc,stack.c);
        if(!mc.f.I)s.update(stack,Mouse.isButtonDown(1),Keyboard.isKeyDown(Keyboard.KEY_R));
        if(stack!=null&&stack.a() instanceof Gun){
            Gun gun=(Gun)stack.a();
            String title=s.loading!=null?"Перезарядка":mc.h.aW.d?"Креатив":(gun.capacity-stack.i())+" / "+gun.capacity;
            za size=new za(mc.z,mc.d,mc.e);
            mc.q.a(title,size.a()-mc.q.a(title)-8,size.b()-48,0xffdb87);
        }
        return true;
    }
    public String Version(){return "FlanBeta 0.4";}
}
