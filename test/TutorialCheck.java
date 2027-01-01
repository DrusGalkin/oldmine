import java.nio.file.*;
import java.util.*;

public final class TutorialCheck {
    private static void require(boolean value,String what) {
        if(!value) throw new AssertionError(what);
    }
    public static void main(String[] args) throws Exception {
        Path saves = Paths.get(args[0],"saves");
        boolean mod = ly.n[100] != null;
        if(mod) {
            ev raw=dw.a().a(new int[]{319,-1,-1,319,-1,-1,280,-1,-1});
            require(raw!=null && raw.c==Realmite.RAW_SKEWER,"skewer recipe");
            ke oven=new ke();
            oven.a(0,raw); oven.i();
            require(oven.c(2).c==Realmite.SHASHLIK && oven.c(2).a() instanceof oi,"shashlik");
        }
        Tutorial.prepare(saves);
        Path level=saves.resolve("Tutorial/level.dat");
        byte[] before=Files.readAllBytes(level);
        Tutorial.prepare(saves);
        require(Arrays.equals(before,Files.readAllBytes(level)),"tutorial overwritten");
        cn w=new cn(saves.toFile(),"Tutorial",11812010L);
        int x=w.o, y=w.p, z=w.q;
        require(((oa)w.b(x,y,z+3)).a[0].equals("Мир обучения"),"sign");
        require(((fe)w.b(x-1,y,z-3)).c(0).c==257,"pickaxe");
        if(mod) {
            require(((fe)w.b(x+6,y,z-2)).c(12).c==Realmite.SHASHLIK,"food");
            List<Integer> ids=Divine.exhibits();
            if(!ids.isEmpty()) {
                require(ids.size()==658, "collection incomplete");
                require(Divine.exhibits().stream().distinct().count()==658,"duplicate IDs");
                int rupee=Divine.lookup("rupee");
                ke furnace=new ke();
                furnace.a(0,new ev(Divine.lookup("rupeeore"),1));
                furnace.i();
                require(furnace.c(2).c==rupee,"rupee ore");
                int[] mix={Divine.lookup("enderSword"),-1,-1,-1,-1,-1,-1,-1,Divine.lookup("blackCrystallon")};
                require(dw.a().a(mix)!=null,"shapeless recipe");
                int bar=Divine.lookup("netheriteChunk"), shadow=Divine.lookup("shadowBar");
                require(dw.a().a(new int[]{bar,bar,bar,shadow,-1,shadow,bar,-1,bar}).c==Divine.lookup("netheriteHead"),"helmet recipe");
                for(int k=0;k<8;k++) {
                    ev token=new ev(DivineSummon.FIRST+k,1);
                    require(token.a().a(token,null,w,x+k-4,y-1,z+24,1) && token.a==0,"summon "+k);
                    ge mob=(ge)w.a.get(w.a.size()-1);
                    hm tag=new hm();
                    mob.a(tag);
                    require(tag.e("OldmineDivine")==k+1,"mob save");
                    ge restored=(ge)mob.getClass().getConstructor(cn.class).newInstance(w);
                    restored.b(tag);
                    require(restored.w().equals(mob.w()) && restored.E==mob.E,"mob load");
                }
            }
            for(int i=0;i<ids.size();i++) {
                int col=i/27%10;
                fe c=(fe)w.b(x+(col<5?-10:-8)+col*2,y,z+6+i/270*4);
                require(c.c(i%27).c==ids.get(i),"collection slot "+i);
            }
        }
        System.out.println("PASS tutorial "+x+" "+y+" "+z);
    }
}
