import java.util.*;
import net.minecraft.client.Minecraft;

final class SCPCommands {
    static final String[] types={"","speed","slowness","haste","mining_fatigue","strength","instant_health","instant_damage","jump_boost","nausea","regeneration","resistance","fire_resistance","water_breathing","invisibility","blindness","night_vision","hunger","weakness","poison","crystal","electric","immobilized","clockwork","darkness","plague","shake","sticky","bloodstone","skeleton","vermin","control"};
    static final String[] labels={"","Скорость","Медлительность","Спешка","Усталость","Сила","Лечение","Урон","Прыгучесть","Тошнота","Регенерация","Сопротивление","Огнестойкость","Подводное дыхание","Невидимость","Слепота","Ночное зрение","Голод","Слабость","Отравление","Кристаллизация","Разряд","Обездвиживание","Часовой вирус","Темнота","Чума","Тряска","Липкость","Камень крови","Скелет","Носитель","Контроль"};
    static int mode(String s){
        if(s.matches("0|s|survival|выживание"))return 0;
        if(s.matches("1|c|creative|творческий"))return 1;
        return -1;
    }
    static void setTime(rv w,long time)throws ReflectiveOperationException{
        // Beta uses one clock for daylight and scheduled block updates.
        java.lang.reflect.Field queue=rv.class.getDeclaredField("N");queue.setAccessible(true);
        long shift=time-w.t();
        for(Object event:(TreeSet)queue.get(w))((jm)event).e+=shift;
        w.a(time);
    }
    static String[] parse(String raw){
        return raw.trim().toLowerCase(Locale.ROOT).replaceFirst("^/","").split("\\s+");
    }
    static boolean recognized(String[] args){
        return args[0].matches("gm|gamemode|effect")||args[0].equals("time")&&args.length>1&&args[1].matches("set|add|query");
    }
    static boolean run(Minecraft mc,sz p,String raw){
        String[] args=parse(raw);
        if(!recognized(args))return false;
        String usage="/gamemode 0 | /gamemode 1";
        try{
            if(args[0].equals("time")){
                usage="/time set 0 | day | noon | night | midnight";
                if(args[1].equals("query")){p.b("Время мира "+p.k.t()+" ("+p.k.t()%24000+")");return true;}
                if(args.length!=3)throw new IllegalArgumentException();
                String time=args[2];
                long t=time.equals("day")?1000:time.equals("night")?13000:time.equals("noon")?6000:time.equals("midnight")?18000:Long.parseLong(time);
                if(t<0||t>2147483647L)throw new IllegalArgumentException();
                if(args[1].equals("add"))t+=p.k.t();
                setTime(p.k,t);p.b("Время установлено на "+t);
            }else if(args[0].equals("effect")){
                usage="/effect give @s speed 30 1 | /effect clear";
                int i=1;
                boolean clear=i<args.length&&args[i].equals("clear");
                if(clear||i<args.length&&args[i].equals("give"))i++;
                if(i<args.length&&(args[i].equals("@s")||args[i].equals("@p")||args[i].equalsIgnoreCase(p.aD)))i++;
                if(clear&&i==args.length){
                    for(int n=1;n<ud.a.length;n++)if(ud.a[n]!=null&&p.a(ud.a[n]))p.f(n);
                    p.b("Эффекты сняты");return true;
                }
                if(i>=args.length)throw new IllegalArgumentException();
                String key=args[i++].replaceFirst("^minecraft:","");
                int id=Arrays.asList(types).indexOf(key);
                if(id<0)id=Integer.parseInt(key);
                if(id<=0||id>=types.length||ud.a[id]==null)throw new IllegalArgumentException();
                int sec=i<args.length?Integer.parseInt(args[i++]):30;
                int level=i<args.length?Integer.parseInt(args[i++]):0;
                if(i!=args.length||level<0||level>9||sec<0||sec>1638)throw new IllegalArgumentException();
                if(clear||sec==0){if(id==SCPEffects.PLAGUE&&p.a(ud.a[id]))for(ud part:new ud[]{ud.u,ud.d,ud.t,ud.f}){ade e=p.b(part),plague=p.b(ud.a[id]);if(e!=null&&e.c()==plague.c()&&Math.abs(e.b()-plague.b())<=1)p.f(part.H);}p.f(id);p.b("Снят эффект «"+labels[id]+"»");}
                else{SCPEffects.apply(p,id,sec*20,level);p.b("Эффект «"+labels[id]+"»");}
            }else{
                int mode=args.length==2?mode(args[1]):-1;
                if(mode<0)throw new IllegalArgumentException();
                if(mc!=null){
                    java.lang.reflect.Field game=rl.class.getDeclaredField("p");
                    game.setAccessible(true);game.setInt(p.k.x(),mode);
                    mc.c=mode==1?new yf(mc):new xu(mc);
                }
                if(mode==1)yf.d(p);else yf.e(p);
                p.M=0;p.b(mode==1?"Творческий режим":"Режим выживания");
            }
        }catch(IllegalArgumentException ex){p.b(usage);}
        catch(ReflectiveOperationException ex){p.b("Не удалось изменить параметры мира");ex.printStackTrace();}
        return true;
    }
    static final class Chat extends so {
        Chat(so previous){a=previous.a;cursorPosition=previous.cursorPosition;}
        protected void a(char ch,int key){
            if((key==28||key==156)&&l.f!=null&&!l.f.I&&l.h!=null&&run(l,l.h,a)){
                ImprovedChat.pastCommands.add(a);abj.commandScroll=0;l.a((qr)null);return;
            }
            super.a(ch,key);
        }
    }
}
