import java.io.*;
import java.util.*;

/** Exercise the two combat tabs of the supplied 1.3.0.4 jar in a disposable Alpha world. */
public final class WeaponCheck {
    private static void check(boolean ok,String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        File root=new File(args[0]);
        root.mkdirs();
        cn world=new cn(root,"Weapons",11812010L);
        dm player=new dm(world);
        int melee=0,bows=0,inert=0;
        Set<Integer> seen=new HashSet<>();
        try(Scanner input=new Scanner(new File(args[1]),"UTF-8");
            PrintWriter out=new PrintWriter(new File(root,"weapons.tsv"),"UTF-8")) {
            out.println("Ключ\tНазвание\tИсходный класс\tПоведение Alpha\tУрон по цели\tИзнос за применение");
            ev localSword=new ev(Realmite.SWORD,1);
            player.b.a[0]=localSword;
            mb dummy=new mb(world);
            dummy.E=100;
            check(dummy.a(player,player.b.a(dummy)) && dummy.E==92,"local Realmite damage");
            localSword.a(dummy);
            check(localSword.d==1 && localSword.d()==128,"local Realmite wear");
            out.println("Realmite.SWORD\tМеч из реалмита (местный рецепт)\tAlpha\tБлижний бой\t8\t1");
            while(input.hasNext()) {
                String tab=input.next(),type=input.next(),key=input.next();
                int id=Divine.lookup(key);
                check(id>0 && seen.add(id),key);
                ev stack=new ev(id,1);
                player.b.a[0]=stack;
                player.b.a[1]=null;
                int x=8+8*bows;
                world.a(x,100,8);
                player.c(x,100,8,0,0);
                mb target=new mb(world);
                target.E=100;
                target.c(x,100,11,0,0);
                int damage=player.b.a(target);
                int count=world.a.size();
                stack.a(world,player);
                check(world.a.size()==count,key+" free shot");
                player.b.a[1]=new ev(262,2);
                stack.a(world,player);
                String status;
                if(tab.equals("tabSword")) {
                    check(stack.a() instanceof iu && damage==10,key+" melee");
                    check(target.a(player,damage) && target.E==90,key+" hit");
                    stack.a(target);
                    check(stack.d==1 && stack.d()==1024,key+" wear");
                    ev copy=new ev(stack.a(new hm()));
                    check(copy.c==id && copy.d==1,key+" save");
                    copy.d=copy.d();
                    copy.a(target);
                    check(copy.a==0,key+" break");
                    copy=new ev(id,1);
                    copy.a(1,x,100,8);
                    check(copy.d==2,key+" block");
                    status="Ближний бой";
                    melee++;
                } else if(stack.a() instanceof jg) {
                    check(world.a.size()==count+1 && player.b.a[1].a==1,key+" ammo");
                    kg arrow=(kg)world.a.get(count);
                    check(world.a(target),key+" spawn");
                    // Remove random spread for a reproducible collision with the target.
                    arrow.c(x,101,8,0,0);
                    arrow.a(0,0,1,1.5F,0);
                    for(int i=0;i<4 && target.E==100;i++) arrow.e_();
                    check(target.E==96 && stack.d==0,key+" arrow "+target.E);
                    status="Обычный лук";
                    bows++;
                } else {
                    check(stack.a().getClass()==di.class && damage==1,key+" unexpected type");
                    check(!stack.a(player,world,x,99,8,1),key+" block use");
                    status="Экспонат";
                    inert++;
                }
                if(!(stack.a() instanceof jg))
                    check(world.a.size()==count && player.b.a[1].a==2,key+" use");
                out.println(key+"\t"+Divine.description(id)+"\t"+type+"\t"+status+"\t"+
                    (status.equals("Экспонат")?"—":100-target.E)+"\t"+stack.d);
            }
        }
        System.out.printf("melee=%d bows=%d inactive=%d%n",melee,bows,inert);
        check(seen.size()==188,"incomplete audit");
    }
}
