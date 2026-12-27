import forge.ITextureProvider;
import net.minecraft.client.Minecraft;

final class Coffee extends qr {
    static final int FIRST=8630;
    static final String[] names={"Чёрный кофе","Яблочный сок","Энергетик","Лёгкое перо","Жидкое железо","Алмазный настой","Кровавый настой","Мицелий","Адский кофе","Угольный чай","Кактусовый сок","Жидкое золото","Золотой сок","Обсидиан","Песок душ","Светопыль","Жидкое стекло","Тыквенный сок","Грибной яд","Кристалл","Жидкая глина","Мёртвая вода","Разряд","Паутина","Костный отвар","Слизь"};
    static final String[] cost={"Без добавок","Яблоко","Сахар","Перо","Слиток железа","Алмаз","Камень крови","Бурый гриб","Адский камень","Уголь","Кактус","Золотой блок","Золотое яблоко","Обсидиан","Песок душ","Светокамень","Стекло","Тыква","Красный гриб","Камень","Комок глины","Гнилая плоть","Красная пыль","Нить","Кость","Сгусток слизи"};
    static final String[] bonus={"Скорость","Регенерация III","Скорость IV","Прыжок III","Сила III","Спешка VI","Камень крови","Тошнота III","Огнестойкость","Слабость III","Урон III","Скорость II","Лечение III","Защита VI","Медлительность","Слепота","Под водой","Тряска","Яд III","Кристаллизация","Яд II","Голод III","Разряд","Медлительность","Скелет","Липкость"};
    static final int[] need={0,260,353,288,265,264,204,39,87,263,81,41,322,49,88,89,20,86,40,1,337,367,331,287,352,341},seconds={20,30,30,30,30,50,600,30,30,30,30,10,30,30,30,30,30,5,30,3,17,50,5,8,30,30},level={0,2,3,2,2,5,0,2,2,2,2,1,2,5,2,2,2,1,2,0,1,2,1,1,0,0};
    static final ud[] effects={ud.c,ud.l,ud.c,ud.j,ud.g,ud.e,ud.k,ud.k,ud.n,ud.t,ud.i,ud.c,ud.h,ud.m,ud.d,ud.q,ud.o,ud.k,ud.u,null,ud.u,ud.s,null,ud.d,ud.t,ud.d};
    static final int[][] alternatives={{},{},{83,338},{},{15,191,196,221},{56},{},{110},{},{194},{},{},{},{206},{},{348},{102},{91},{},{98},{82,45,336},{207},{356,75,76,93,94,73,226},{30},{208},{}};
    static int id(int i){return i<6?FIRST+i:8700+i-6;}
    int page;
    final rv world;
    final int x,y,z;
    Coffee(rv w,int x,int y,int z){world=w;this.x=x;this.y=y;this.z=z;}
    static void register(){
        effects[6]=ud.a[28];effects[17]=ud.a[26];effects[24]=ud.a[29];effects[25]=ud.a[27];
        effects[19]=Anomalies.crystal;effects[22]=SCPFauna.electric;
        for(int i=0;i<names.length;i++){
            if(sv.f[id(i)]!=null)throw new IllegalStateException("Coffee ID "+(id(i)));
            ModLoader.AddName(new Cup(i),"SCP-294 "+names[i]);
        }
    }
    static class Cup extends sv implements ITextureProvider {
        final int index;
        Cup(int i){super(id(i)-256);index=i;a("scpDrink"+i);d(48+i);e(1);}
        public String getTextureFile(){return mod_SCPBeta.ATLAS;}
        public ul a(ul stack,rv w,sz player){
            if(!w.I&&stack.a>0){
                SCPEffects.apply(player,effects[index].H,seconds[index]*20,level[index]);
                player.b(Coffee.names[index]+" - "+bonus[index]+", "+seconds[index]+" с");
                w.a(player,"random.pop",.45f,.8f);
                stack.a--;
                if(!player.aW.d)SCPExtras.give(player,new ul(8661,1,0));
            }
            return stack;
        }
    }
    int ingredient(sz p,int i){
        if(need[i]==0||p.aW.d)return -1;
        for(int j=0;j<p.as.a.length;j++){
            ul item=p.as.a[j];
            if(item==null||item.a<1)continue;
            if(item.c==need[i])return j;
            for(int alt:alternatives[i])if(item.c==alt)return j;
        }
        return -2;
    }
    boolean brew(sz p,int i){
        if(world.I||p.k!=world||world.a(x,y,z)!=225||i<0||i>=names.length)return false;
        int slot=ingredient(p,i);
        if(slot==-2)return false;
        if(slot>=0)p.as.a(slot,1);
        ul cup=new ul(id(i),1,0);p.as.a(cup);if(cup.a>0)p.a(cup);
        world.a(x+.5,y+.7,z+.5,"scpb.294use",.8F,1F);
        return true;
    }
    public void a(){
        o.clear();
        for(int i=page*6;i<names.length&&i<page*6+6;i++)o.add(new vj(i,m/2-127+(i%2)*129,n/2-61+(i%6/2)*45,125,20,names[i]));
        vj prev=new vj(100,m/2-125,n/2+70,44,18,"<");
        vj next=new vj(101,m/2+81,n/2+70,44,18,">");
        prev.h=page>0;next.h=(page+1)*6<names.length;
        o.add(prev);o.add(next);
    }
    protected void a(vj button){
        if(button.g>=100){if(button.h){page+=button.g==100?-1:1;a();}return;}
        if(brew(l.h,button.g))l.a((qr)null);
    }
    public void a(int mx,int my,float partial){
        k();
        int left=m/2-134,top=n/2-94;
        a(left,top,left+268,top+188,0xff13171c);
        a(left+2,top+2,left+266,top+186,0xff424951);
        a(left+5,top+5,left+263,top+27,0xff122932);
        a(q,"SCP-294   /   Кофейный автомат",m/2,top+12,0xff9af5ff);
        for(int i=page*6;i<names.length&&i<page*6+6;i++){
            int cx=left+69+(i%2)*129,cy=top+55+(i%6/2)*45;
            boolean ok=ingredient(l.h,i)!=-2;
            ((vj)o.get(i%6)).h=ok;
            a(q,bonus[i]+"  "+seconds[i]+" с",cx,cy,0xffededed);
            a(q,l.h.aW.d?"Творческий режим":cost[i],cx,cy+10,ok?0xffa4efbb:0xffffa397);
        }
        a(q,"Страница "+(page+1)+" / "+((names.length+5)/6),m/2,top+169,0xffd7dce0);
        super.a(mx,my,partial);
    }
}
