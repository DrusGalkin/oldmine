import net.minecraft.client.Minecraft;
public class mod_FlanCheck extends BaseMod {
    public String Version(){return "FlanCheck";}
    public mod_FlanCheck(){}
    static void verify(boolean ok,String name){if(!ok)throw new AssertionError(name);}
    static class TestWorld extends mod_RoomCheck.CheckWorld {
        int blasts;boolean fire;
        TestWorld(acq s){super(s);}
        public zf a(kj src,double x,double y,double z,float force,boolean flame){
            blasts++;fire=flame;return null;
        }
    }
    static void crafting(sz p)throws Exception{
        int errors=0;
        java.util.Set<Integer> found=new java.util.HashSet<Integer>();
        java.util.List<String> recipes=mod_FlanBeta.lines("recipes.txt");
        recipes.add("9034:1 BBB|ITI B 5:0 I 265:0 T 58:0");
        recipes.add("9035:1 BBB|ITI B 265:0 I 265:0 T 58:0");
        recipes.add("9036:1 BBB|ITI B 42:0 I 265:0 T 58:0");
        for(String row:recipes){
            String[] f=row.split(" ");
            int target=Integer.parseInt(f[0].split(":")[0]);
            ul made;
            if(f[1].equals("SmeltableFrom"))made=cx.a().getSmeltingResult(FlanShop.stack(f[2]));
            else{
                wn grid=new wn(new li(p),3,3);
                if(f[1].equals("ShapelessRecipe")){
                    for(int i=2;i<f.length;i++)grid.a(i-2,FlanShop.stack(f[i]));
                }else{
                    String[] rows=f[1].split("[|]");
                    for(int i=0;i<rows.length;i++)for(int x=0;x<rows[i].length();x++)
                        for(int k=2;k<f.length;k+=2)if(f[k].charAt(0)==rows[i].charAt(x))grid.a(3*i+x,FlanShop.stack(f[k+1]));
                }
                made=ef.a().a(grid);
            }
            if(made==null||made.c!=target){
                System.out.println("RECIPE MISMATCH "+row+" got "+(made==null?"null":made.c));
                errors++;
            }else found.add(target);
        }
        for(java.util.List<FlanShop.Offer> list:FlanShop.offers.values())
            for(FlanShop.Offer item:list)found.add(item.result);
        for(int id=8804;id<=9036;id++)if(!found.contains(id))System.out.println("MISSING SURVIVAL "+id);
        verify(errors==0&&found.size()==233,"recipes "+errors+" / "+found.size());
        System.out.println("SURVIVAL PASS "+found.size()+" items, "+recipes.size()+" recipes");
    }
    static void screenshot(Minecraft mc,int box)throws Exception{
        int w=mc.d,h=mc.e;
        java.nio.ByteBuffer buf=org.lwjgl.BufferUtils.createByteBuffer(w*h*4);
        org.lwjgl.opengl.GL11.glReadPixels(0,0,w,h,6408,5121,buf);
        java.awt.image.BufferedImage image=new java.awt.image.BufferedImage(w,h,1);
        for(int i=0;i<w*h;i++)image.setRGB(i%w,h-1-i/w,Integer.reverseBytes(buf.getInt())>>>8);
        javax.imageio.ImageIO.write(image,"png",new java.io.File(box==9013?"shop.png":"shop"+box+".png"));
    }
    static void bounds(rv w,sz player){
        int count=0,ammo=0;
        for(mod_FlanBeta.Def def:mod_FlanBeta.catalog.values())
            if(def.containsKey("HitBoxSize")){
                verify(((mod_FlanBeta.Magazine)sv.f[def.number("ItemID")]).search==def.decimal("HitBoxSize"),"ammo size");
                ammo++;
            }
        for(int id=9022;id<=9033;id++){
            FlanRide m=new FlanRide(w,id);
            count+=m.parts.length;
            for(int n=0;n<m.parts.length;n++){
                int[] pt=m.parts[n];
                double dx=pt[0]/16.,dz=pt[2]/16.;
                for(int a=0;a<360;a+=90){
                    rp bounds=m.box(n,0,0,0,a);
                    verify(Math.abs(bounds.a+.5-dx)<.0001&&Math.abs(bounds.c+.5-dz)<.0001
                        &&bounds.b==.625+pt[1]/16.&&bounds.e-bounds.b==1,"rotation "+id);
                    double tmp=dx;dx=-dz;dz=tmp;
                }
            }
        }
        verify(count==71&&ammo==67,"catalog bounds "+count+" "+ammo);
        FlanRide m=new FlanRide(w,9022);
        m.c(6.5,118,8.5,0,0);
        verify(m.canPlace(),"clear plane");
        w.b(10,119,9,1,0);
        verify(!m.canPlace(),"obstructed wing");
        w.b(10,119,9,0,0);
        verify(w.a(m),"spawn BF109");
        ax a=ax.b(10.875,119,4),b=ax.b(10.875,119,14);
        w.b(10,119,6,1,0);
        mod_FlanBeta.trace(w,player,a,b,10);
        verify(m.health==1800,"wall protects wing");
        w.b(10,119,6,0,0);
        m.b(player);mod_FlanBeta.trace(w,player,a,b,10);m.b(player);
        verify(m.health==1800,"own plane");
        mod_FlanBeta.trace(w,player,a,b,10);
        verify(m.health==1790,"wing damage "+m.health);
        xb tag=new xb();m.b(tag);FlanRide copy=new FlanRide(w);copy.a(tag);
        verify(copy.health==1790&&copy.parts.length==7,"saved health");
        m.v();
        System.out.println("BOUNDS PASS 71 parts x 4 rotations, 67 ammo, placement, wall, pilot, wing, NBT");
    }
    static void allItems(Minecraft mc,rv w,sz player)throws Exception{
        java.awt.image.BufferedImage atlas=javax.imageio.ImageIO.read(mod_FlanBeta.class.getResource(mod_FlanBeta.SHEET));
        int guns=0,magazines=0,armor=0,links=0;
        for(int id=8800;id<=9044;id++){
            ul stack=new ul(id,1,0);
            verify(SCPInventory.weapon(stack),"item "+id);
            String name=TMIUtils.itemDisplayName(stack);
            verify(name!=null&&!name.isEmpty()&&!name.contains("flanbeta."),"translation "+id);
            xb tag=new xb();stack.b(tag);
            verify(ul.a(tag).c==id,"NBT "+id);
            int slot=id-8800,n=0;
            for(int x=0;x<16;x++)for(int y=0;y<16;y++)if((atlas.getRGB(slot%16*16+x,slot/16*16+y)>>>24)>0)n++;
            verify(n>12,"blank icon "+id);
            if(stack.a() instanceof mod_FlanBeta.Suit){
                armor++;
                String texture=((mod_FlanBeta.Suit)stack.a()).getArmorTextureFile(stack);
                verify(mc.p.b(texture)>0&&mod_FlanBeta.class.getResource(texture)!=null,"armor "+name);
            }
            if(stack.a() instanceof mod_FlanBeta.Magazine)magazines++;
            if(stack.a() instanceof mod_FlanBeta.Gun){
                guns++;
                mod_FlanBeta.Gun gun=(mod_FlanBeta.Gun)stack.a();
                for(mod_FlanBeta.Magazine m:gun.choices){
                    links++;
                    java.util.Arrays.fill(player.as.a,null);
                    player.as.a[0]=stack;player.as.a[1]=new ul(m,Math.max(1,gun.perRound),0);
                    stack.b(gun.capacity);gun.fill(player,stack);
                    verify(stack.i()==gun.capacity-Math.max(gun.perRound,m.rounds)&&player.as.a[1]==null,"reload "+name);
                }
            }
        }
        verify(guns==70&&magazines==69&&armor==38,"class counts "+guns+" "+magazines+" "+armor);
        int offers=0;
        for(int box:FlanShop.offers.keySet()){
            FlanShop gui=new FlanShop(box,player);za viewport=new za(mc.z,mc.d,mc.e);gui.a(mc,viewport.a(),viewport.b());
            org.lwjgl.opengl.GL11.glClear(256);gui.a(0,0,0f);
            if(box==9013||box>=9034)screenshot(mc,box);
            java.util.Set<Integer> reachable=new java.util.HashSet<Integer>();
            for(int page=0;page<gui.pages();page++){
                if(page>0)gui.a(new vj(1,0,0,""));
                verify(gui.page==page,"page");
                for(Object entry:new java.util.ArrayList(gui.o)){
                    vj button=(vj)entry;
                    if(button.g<10)continue;
                    gui.a(button);
                    verify(gui.pos==button.g-10,"selection");
                    reachable.add(gui.pos);
                }
            }
            verify(reachable.size()==gui.list.size(),"missing offer "+box);
            for(FlanShop.Offer offer:FlanShop.offers.get(box)){
                offers++;
                java.util.Arrays.fill(player.as.a,null);
                verify(!offer.buy(player),"free purchase");
                int i=0;
                for(ul cost:offer.cost)player.as.a[i++]=new ul(cost.c,cost.a,cost.i());
                verify(offer.buy(player)&&player.as.d(offer.result),"build "+offer.result);
            }
        }
        crafting(player);
        verify(offers==204&&FlanShop.recipes==49,"offers");
        java.util.Arrays.fill(player.as.a,null);
        for(int id=9022;id<=9033;id++){
            FlanRide ride=new FlanRide(w,id);ride.c(8,108,8,0,0);ride.b(player);
            verify(player.j==ride,"mount "+id);
            player.cc=1;ride.w_();verify(ride.q>8,"movement "+id);
            ride.b(player);verify(player.j==null,"dismount");
            xb nbt=new xb();ride.b(nbt);FlanRide restored=new FlanRide(w);restored.a(nbt);
            verify(restored.id==id,"ride NBT");
            new FlanRide.Render().a(ride,0,0,0,0,1);
        }
        for(int ammo=8906;ammo<=8909;ammo++){
            FlanRide ride=new FlanRide(w,ammo==8908?9032:9025);ride.c(12.5,110,5.5,0,0);
            player.d(12.5,111.2,5.5);player.u=player.v=0;ride.b(player);
            w.b(12,101,5,1,0);w.b(12,111,12,1,0);
            ul payload=new ul(ammo,2,0);
            int blasts=((TestWorld)w).blasts;
            payload.a(w,player);payload.a(w,player);
            verify(payload.a==1&&((TestWorld)w).blasts==blasts+1&&((TestWorld)w).fire==(ammo==8907),"payload "+ammo);
            ride.b(player);
        }
        player.aW.d=true;
        FlanMarker base=new FlanMarker(w,9041),point=new FlanMarker(w,9042);
        player.as.a[0]=new ul(9037,1,0);base.b(player);
        player.as.a[0]=new ul(9038,1,0);base.b(player);point.b(player);
        verify(point.linked&&point.team==1,"teams");
        player.as.a[0]=new ul(8804,1,0);point.b(player);
        player.aW.d=false;player.as.a[0]=null;point.b(player);
        verify(player.as.d(8804)&&point.cooldown>0,"supply");
        java.util.Arrays.fill(player.as.a,null);
        System.out.println("CATALOG PASS 245 items, 38 armor, 69 ammo, "+links+" links, "+offers+" offers, 12 rides, 4 payloads, team points");
    }
    public boolean OnTickInGUI(float t,Minecraft mc,qr screen){
        if(screen==null)return true;
        try{
            TestWorld w=new TestWorld(mc.c().a("FlanTest"+System.currentTimeMillis(),true));
            w.c(0,0);
            mod_RoomCheck.Player p=new mod_RoomCheck.Player(w);
            p.c(4.5,105,4.5,0,0);p.aW.d=false;
            for(int i=0;i<4;i++)verify(sv.f[8800+i] instanceof mod_FlanBeta.Part,"registration");
            int count=0;
            for(Object stack:new li(p).a)if(SCPInventory.weapon((ul)stack))count++;
            verify(count==245,"creative inventory "+count);
            verify(mc.p.b(mod_FlanBeta.SHEET)>0,"atlas");
            mx near=new mx(w),far=new mx(w);
            near.c(4.5,105,8.5,0,0);far.c(4.5,105,12.5,0,0);
            verify(w.a(far)&&w.a(near),"spawn");
            int hp=near.bz,other=far.bz;
            ax from=ax.b(4.5,105.4,4.5),to=ax.b(4.5,105.4,15.5);
            w.b(4,105,6,1,0);
            mod_FlanBeta.trace(w,p,from,to,3);
            verify(near.bz==hp&&far.bz==other,"wall");
            w.b(4,105,6,0,0);
            mod_FlanBeta.trace(w,p,from,to,3);
            verify(near.bz==hp-3&&far.bz==other,"nearest hit "+near.bz);
            SCPMobs.Creature statue=new SCPMobs.Creature(w,SCPMobs.Kind.STATUE);
            statue.c(4.5,105,6.5,0,0);verify(w.a(statue),"statue");
            int health=statue.bz;
            mod_FlanBeta.trace(w,p,from,to,20);
            verify(statue.bz==health&&near.bz==hp-3,"173");
            mx dummy=new mx(w);dummy.c(8.5,105,7.5,0,0);verify(w.a(dummy),"dummy");
            p.d(8.5,105.3,4.5);p.u=p.v=0;
            int before=dummy.bz;
            ul pistol=p.as.a[0]=new ul(8800,1,0);
            pistol.a(w,p);
            verify(dummy.bz<before&&pistol.i()==1,"item use to hitbox");
            xb tag=new xb();pistol.b(tag);
            verify(ul.a(tag).i()==1,"saved magazine");
            for(int id:new int[]{8800,8802}){
                mod_FlanBeta.Gun gun=(mod_FlanBeta.Gun)sv.f[id];
                ul stack=p.as.a[0]=new ul(gun);p.as.a[1]=new ul(id+1,2,0);
                mod_FlanBeta.State s=mod_FlanBeta.controls(p);
                p.V+=60;
                gun.a(stack,w,p);gun.a(stack,w,p);
                verify(stack.i()==1,"cooldown");
                p.V+=gun.delay;s.update(stack,true,false);
                verify(stack.i()==(gun.auto?2:1),"mode");
                s.update(stack,false,true);p.V+=gun.reload-1;s.update(stack,false,false);
                verify(stack.i()>0,"premature reload");
                p.V++;s.update(stack,false,false);
                verify(stack.i()==0&&p.as.a[1].a==1,"reload");
                stack.b(gun.mag.rounds);p.as.a[1]=null;
                gun.a(stack,w,p);verify(stack.i()==gun.mag.rounds,"empty");
                p.aW.d=true;stack.b(0);p.V+=60;s.update(stack,false,false);gun.a(stack,w,p);
                verify(stack.i()==0,"creative");p.aW.d=false;
            }
            bounds(w,p);
            allItems(mc,w,p);
            System.out.println("FLAN PASS inventory, textures, walls, nearest target, 173, modes, cooldown, reload, empty, creative");
        }catch(Throwable e){System.err.println("FLAN FAILED");e.printStackTrace();}
        return false;
    }
}
