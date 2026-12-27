import forge.ITextureProvider;
import forge.IArmorTextureProvider;
import java.io.*;

final class SCPItems {
    static final int FIRST=8600;
    static final String[] names={"500 Панацея","063 Зубная щётка","1025 Энциклопедия болезней","109 Бездонная фляга","000-J Каталог","50-AE-J","420-J","458 Коробка с пиццей","217 Часовой вирус","427 Медальон"};
    static final int[] icons={37,38,55,56,27,53,20,18,50,34};
    static class Gear extends mt implements ITextureProvider,IArmorTextureProvider {
        final String skin;
        Gear(int i){
            super(FIRST+20+i-256,i<4?1:3,2,i%4);
            skin="/scpb/"+(i<4?"classd":"912")+"_"+(i%4==2?2:1)+".png";
            d((i%4)*16+i/4);a("scpSuit"+i);
        }
        public String getTextureFile(){return SCPMobs.SHEET;}
        public String getArmorTextureFile(ul stack){return skin;}
    }
    static boolean cache(ul stack,sz p,rv w,int x,int y,int z,int face,int index){
        if(w.I)return false;
        if(face==1)y++;if(face==0)y--;if(face==2)z--;if(face==3)z++;if(face==4)x--;if(face==5)x++;
        if(y<1||y>=127||!p.e(x,y,z)||w.a(x,y,z)!=0||!lr.m[54].e(w,x,y,z)||!w.g(x,y,z,54))return false;
        fh chest=(fh)w.b(x,y,z);
        if(index==20)for(int i=0;i<4;i++)chest.a(i,new ul(8624+i,1,0));
        else chest.a(0,new ul(FIRST+index-10,index==10?16:index==16?2:1,0));
        if(!p.aW.d)stack.a--;
        return true;
    }
    static class Item extends sv implements ITextureProvider{
        final int index;
        Item(int i){this(i,FIRST+i);}
        Item(int i,int id){
            super(id-256);index=i;a("scpUse"+i);
            d(i<10?icons[i]:i==18?255:i==13||i==15?254:253);
            e(i==0?16:1);if(i==9)f(500);
        }
        public String getTextureFile(){return SCPMobs.SHEET;}
        public float a(ul stack,lr block){return index==1?10F:super.a(stack,block);}
        public boolean a(lr block){return index==1||super.a(block);}
        public void a(ul stack,rv w,kj owner,int slot,boolean held){
            if(index==9&&stack.i()>0&&!w.I)stack.b(stack.i()-1);
        }
        public void a(ul stack,wd mob){
            if(index==8&&!mob.k.I&&SCPExtras.infect(mob))stack.a--;
        }
        public boolean a(ul stack,sz p,rv w,int x,int y,int z,int side){
            if(index>=10)return cache(stack,p,w,x,y,z,side,index);
            if(index!=3||w.I)return false;
            if(side==1)y++;if(side==0)y--;if(side==2)z--;if(side==3)z++;if(side==4)x--;if(side==5)x++;
            if(y<1||y>127||!p.e(x,y,z)||w.a(x,y,z)!=0&&w.a(x,y,z)!=51)return false;
            return w.g(x,y,z,8);
        }
        public ul a(ul stack,rv world,sz player){
            if(world.I)return stack;
            if(index==20){
                for(int i=0;i<4;i++)SCPExtras.give(player,new ul(8624+i,1,0));
                if(!player.aW.d)stack.a--;
                return stack;
            }
            if(index>=10)return new ul(FIRST+index-10,index==10?16:index==16?2:1,0);
            switch(index){
                case 0:SCPEffects.cure(player);player.e(20);player.X=0;stack.a--;break;
                case 2:SCPExtras.menu(player,1025,null);break;
                case 3:player.X=0;player.at().a(2,.1f);break;
                case 4:SCPExtras.menu(player,0,null);break;
                case 5:SCPExtras.summon(player,SCPMobs.Kind.MERC);break;
                case 6:player.a(new ade(ud.k.H,600,0));stack.a--;break;
                case 7:player.at().a(6,.6f);world.a(player,"scpb.munch",.4f,1);break;
                case 8:player.b("SCP-217: примените к животному, зомби, пауку или криперу.");break;
                case 9:if(stack.i()==0){player.e(20);stack.b(500);}else player.b("Медальон зарядится через "+((stack.i()+19)/20)+" с");break;
            }
            return stack;
        }
    }
    static final String[] tracks={"106","173","914","173E","789J","079"};
    static class Record extends aau implements ITextureProvider {
        Record(int i){super(8664+i-256,"scp"+tracks[i]+"record");a("scpRecord"+i);d(new int[]{26,42,28,42,43,59}[i]);}
        public String getTextureFile(){return SCPMobs.SHEET;}
    }
    static class Poster extends sv implements ITextureProvider {
        Poster(){super(8670-256);a("scpPoster");d(58);}
        public String getTextureFile(){return SCPMobs.SHEET;}
        public boolean a(ul s,sz p,rv w,int x,int y,int z,int side){
            if(w.I||side<2||side>5)return false;
            ul chosen=new ul(244+p.U.nextInt(5),1,0);
            if(!chosen.a().a(chosen,p,w,x,y,z,side))return false;
            if(!p.aW.d)s.a--;
            return true;
        }
    }
    static class Note extends sv implements ITextureProvider {
        static final String[] hints={"Лечит и снимает вредные эффекты.","Быстро добывает блоки.","Выберите страницу, чтобы вызвать болезнь.","Разливает воду без расхода заряда.","Открывает справочник фонда.","Вызывает наёмника на минуту.","Вызывает тошноту на 30 секунд.","Восстанавливает сытость. Можно кормить SCP-273.","Примените к животному или монстру.","Комплект брони защищает от SCP-409."};
        final int index;
        Note(int i){super(8671+i-256);index=i;a("scpNote"+i);d(29);e(1);}
        public String getTextureFile(){return SCPMobs.SHEET;}
        public ul a(ul s,rv w,sz p){if(!w.I)p.b(hints[index]);return s;}
    }
    static void extras(){
        for(int id=8664;id<=8680;id++)if(sv.f[id]!=null)throw new IllegalStateException("Item "+id);
        for(int i=0;i<6;i++)ModLoader.AddName(new Record(i),"Пластинка SCP-"+tracks[i]);
        ModLoader.AddName(new Poster(),"Случайный плакат SCP");
        for(int i=0;i<10;i++)ModLoader.AddName(new Note(i),"Памятка SCP-"+(i==9?"912":names[i].split(" ")[0]));
    }
    static void register(){
        extras();
        for(int i=0;i<28;i++){
            if(sv.f[FIRST+i]!=null)throw new IllegalStateException("Occupied SCP item "+(FIRST+i));
            if(i<20)ModLoader.AddName(new Item(i),(i>=10?"Документ ":"")+"SCP-"+names[i%10]);
            else ModLoader.AddName(new Gear(i-20),new String[]{"Шлем","Нагрудник","Поножи","Ботинки"}[i%4]+(i<24?" класса D":" SCP-912"));
        }
        if(sv.f[8663]!=null)throw new IllegalStateException("SCP-912 document");
        ModLoader.AddName(new Item(20,8663),"Документ SCP-912");
        mod_SCPBeta.recipe(8620,1,"AAA","A A",'A',191);
        mod_SCPBeta.recipe(8621,1,"A A","AAA","AAA",'A',191);
        mod_SCPBeta.recipe(8622,1,"AAA","A A","A A",'A',191);
        mod_SCPBeta.recipe(8623,1,"A A","A A",'A',191);
        try(BufferedReader reader=new BufferedReader(new InputStreamReader(SCPItems.class.getResourceAsStream("/scpb/pearls.txt"),"UTF-8"))){
            String line;
            while((line=reader.readLine())!=null){
                String[] parts=line.split(" ");
                int i=0;
                while(!SCPRooms.plans.get(i).code.equals(parts[0]))i++;
                int result=SCPRooms.PEARL+i;
                if(parts[0].equals("513"))mod_SCPBeta.recipe(result,1," I ","III","IXI",'I',265,'X',368);
                else {
                    ul edge=new ul(Integer.parseInt(parts[2]),1,parts[0].equals("151")?4:0);
                    ul corner=new ul(Integer.parseInt(parts[3]),1,parts[0].equals("009")?1:0);
                    mod_SCPBeta.recipe(result,1,"BAB","AXA","BAB",'X',368,'A',edge,'B',corner);
                }
            }
        }catch(IOException e){throw new IllegalStateException(e);}
    }
}
