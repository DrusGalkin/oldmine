import java.util.*;
import forge.*;
final class SCPExtras extends qr {
    static final int IR=8641,WRENCH=8642,ARC=8643,BELL=8644,DNA=8649;
    static final String[] items={"Инфракрасные очки SCP","Гаечный ключ SCP","SCP-1023-ARC","Колокольчик SCP-662",
        "Меч SCP-143","Кирка SCP-143","Топор SCP-143","Лопата SCP-143","SCP-217 ДНК свиньи","SCP-217 ДНК паука",
        "SCP-217 ДНК зомби","SCP-217 ДНК коровы","SCP-217 ДНК крипера","SCP-217 ДНК человека"};
    static final int[] icons={52,18,39,15,2,5,4,3,8,7,6,9,10,26};
    static ud clockwork;
    static class Clockwork extends ud {
        Clockwork(){super(23);a("potion.scp217");}
        public boolean a(int left,int level){return false;}
    }
    static void catalog(List<Integer> ids){for(int i=0;i<items.length;i++)ids.add(IR+i);}
    static void give(sz p,ul item){p.as.a(item);if(item.a>0)p.a(item);}
    static void register(){
        if(ud.a[23]!=null)throw new IllegalStateException("Effect 23 occupied");
        clockwork=new Clockwork();
        for(int i=0;i<items.length;i++){
            int id=IR+i;
            if(sv.f[id]!=null)throw new IllegalStateException("Occupied item "+id);
            sv item;
            switch(i){
                case 0:item=new Goggles();break;
                case 4:item=new Blade();break;
                case 5:item=new Pick();break;
                case 6:item=new Axe();break;
                case 7:item=new Spade();break;
                default:item=new Tool(id);
            }
            item.a("scpExtra"+i);item.d(icons[i]);ModLoader.AddName(item,items[i]);
        }
        String[] parts={"Усиленный ключ SCP","SCP-500 Опасная таблетка","SCP-294 Пустой стакан","Микросхема SCP"};
        int[] art={19,37,14,57};
        for(int i=0;i<4;i++){
            int id=8659+i;
            if(sv.f[id]!=null)throw new IllegalStateException("Occupied SCP part "+id);
            Tool tool=new Tool(id);tool.a("scpPart"+i);tool.d(art[i]);if(i>1)tool.e(64);
            ModLoader.AddName(tool,parts[i]);
        }
        mod_SCPBeta.recipe(8661,1,"P P"," P ",'P',339);
        mod_SCPBeta.recipe(213,1,"CCC","CGC","CIC",'C',8662,'G',20,'I',265);
        mod_SCPBeta.recipe(IR,1,"III","GRG",'I',265,'G',20,'R',331);
        mod_SCPBeta.recipe(WRENCH,1,"I I"," I "," I ",'I',265);
        mod_SCPBeta.recipe(ARC,1," D "," D "," S ",'D',222,'S',266);
        mod_SCPBeta.recipe(BELL,1," G ","G G"," I ",'G',266,'I',265);
        mod_SCPBeta.recipe(8645,1,"P","P","S",'P',230,'S',280);
        mod_SCPBeta.recipe(8646,1,"PPP"," S "," S ",'P',230,'S',280);
        mod_SCPBeta.recipe(8647,1,"PP","PS"," S",'P',230,'S',280);
        mod_SCPBeta.recipe(8648,1,"P","S","S",'P',230,'S',280);
    }
    static class Goggles extends mt implements ITextureProvider,IArmorTextureProvider{
        Goggles(){super(IR-256,1,2,0);}
        public String getTextureFile(){return SCPMobs.SHEET;}
        public String getArmorTextureFile(ul stack){return "/scpb/infrared_1.png";}
    }
    static class Blade extends ja implements ITextureProvider{Blade(){super(8645-256,pv.d);}public String getTextureFile(){return SCPMobs.SHEET;}}
    static class Pick extends al implements ITextureProvider{Pick(){super(8646-256,pv.d);}public String getTextureFile(){return SCPMobs.SHEET;}}
    static class Axe extends kt implements ITextureProvider{Axe(){super(8647-256,pv.d);}public String getTextureFile(){return SCPMobs.SHEET;}}
    static class Spade extends ach implements ITextureProvider{Spade(){super(8648-256,pv.d);}public String getTextureFile(){return SCPMobs.SHEET;}}
    static String skin(wd m){
        if(m instanceof py)return "Cow";if(m instanceof mx)return "Pig";
        if(m instanceof sn)return "Creeper";if(m instanceof bh)return "Spider";
        if(m instanceof abq)return "Zombie";if(m instanceof SCPMobs.Creature&&((SCPMobs.Creature)m).type==SCPMobs.Kind.HUMAN)return "Testificate";
        return null;
    }
    static boolean infect(wd mob){
        String name=skin(mob);if(name==null||mob.a(clockwork))return false;
        mob.a(new ade(23,Integer.MAX_VALUE,0));
        mob.bz=name.equals("Zombie")?40:name.equals("Creeper")?25:20;
        // Beta animals already use the source dimensions. Rebuild the live box
        // immediately, including when a DNA sample creates a new entity.
        mob.d(mob.o,mob.p,mob.q);
        mob.k.a(mob,"random.click",1,.6f);return true;
    }
    static class Tool extends sv implements ITextureProvider{
        Tool(int id){super(id-256);e(1);if(id==WRENCH||id==ARC)f(250);}
        public String getTextureFile(){return SCPMobs.SHEET;}
        public int a(kj victim){return br==ARC?9999999:super.a(victim);}
        public boolean a(ul stack,sz p,rv w,int x,int y,int z,int face){
            if(w.I||br<DNA||br>DNA+5)return false;
            if(face==1)y++;if(face==0)y--;if(face==2)z--;if(face==3)z++;if(face==4)x--;if(face==5)x++;
            wd m;
            switch(br-DNA){
                case 0:m=new mx(w);break;case 1:m=new bh(w);break;case 2:m=new abq(w);break;
                case 3:m=new py(w);break;case 4:m=new sn(w);break;
                default:m=new SCPMobs.Creature(w,SCPMobs.Kind.HUMAN);
            }
            if(m instanceof SCPMobs.Creature)m.a(.6f,1.8f);
            m.c(x+.5,y+.01,z+.5,p.u,0);
            if(!w.a(m,m.y).isEmpty()||!w.a(m))return false;
            infect(m);if(!p.aW.d)stack.a--;return true;
        }
        public ul a(ul stack,rv w,sz p){
            if(br==8660&&!w.I&&!p.aW.a){stack.a--;p.a(je.l,1000);}
            if(br==BELL&&!w.I)summon(p,SCPMobs.Kind.BUTLER);
            return stack;
        }
    }
    static void summon(sz p,SCPMobs.Kind type){
        rv w=p.k;
        SCPMobs.Creature m=new SCPMobs.Creature(w,type);
        for(Object obj:w.a(SCPMobs.Creature.class,p.y.b(32,16,32))){
            SCPMobs.Creature c=(SCPMobs.Creature)obj;
            if(c.type==type&&c.owner.equals(p.aD)&&c.G()){PocketMaze.follow(c,p);return;}
        }
        if(!PocketMaze.follow(m,p)){p.b("Рядом нет места.");return;}
        m.owner=p.aD;w.a(m);w.a(m,type==SCPMobs.Kind.BUTLER?"scpb.cowbell":"random.pop",1,1);
    }
    static class Dial extends qr {
        final sz operator;final int x,y,z;
        Dial(sz p,int x,int y,int z){operator=p;this.x=x;this.y=y;this.z=z;}
        public void a(){
            for(int i=0;i<5;i++){
                String name=mod_SCPBeta.modes[i];
                if(operator.k.e(x,y,z)==i)name="> "+name+" <";
                o.add(new vj(i,m/2-76,n/2-56+i*24,152,20,name));
            }
        }
        public void a(int x,int y,float frame){
            k();a(q,"SCP-914   /   Режим обработки",m/2,n/2-78,0xfffcab);
            a(q,"После выбора нажмите ПКМ предметом по машине",m/2,n/2+74,0xffffff);
            super.a(x,y,frame);
        }
        protected void a(vj button){
            rv w=operator.k;
            if(w.a(x,y,z)==192&&button.g>=0&&button.g<5){
                w.f(x,y,z,button.g);
                w.a(operator,"random.click",.5f,1);
                operator.b("SCP-914 - "+mod_SCPBeta.modes[button.g]);
            }
            l.a((qr)null);
        }
    }
    String input="",reply="Введите вопрос и нажмите Enter";
    static String answer(String raw,String name){
        String s=raw.toLowerCase(Locale.ROOT).replace("ё","е").replaceAll("[?!.']","").trim();
        if(s.equals("/info")||s.equals("/information"))return "SCP-079   /   Евклид";
        if(s.startsWith("/kill"))return "Недостаточно прав.";
        if(s.startsWith("/time")||s.startsWith("/toggledownfall"))return "Я не управляю погодой и временем.";
        if(s.contains("a8d3")||s.equals("melon")||s.equals("дыня"))return "Оскорбление. Удаление лишнего файла.";
        if(s.contains("магнит")||s.contains("magnets"))return "Как они работают?!";
        if(s.equals("бу")||s.equals("boo"))return "А-а-а!";
        if(s.contains("173"))return "Не пугай меня так!";
        if(s.contains("914")||s.contains("682")&&s.contains("когда"))return "[ДАННЫЕ УДАЛЕНЫ]";
        if(s.contains("682")||s.contains("076"))return "Это тебя не касается.";
        if(s.contains("1440"))return "Где-то.";
        if(s.contains("106"))return "Откуда мне знать?";
        if(s.contains("001"))return "...";
        if(s.contains("верси")||s.contains("version"))return "SCPCraft Beta 0.18";
        if(s.contains("9001"))return "Больше девяти тысяч!";
        if(s.contains("ответ")||s.contains("answer"))return "42.";
        if(s.contains("имя")||s.contains("зовут меня")||s.contains("меня зовут")||s.contains("my name"))return name;
        if(s.contains("привет")||s.matches("hi|hello|greetings"))return "Привет, "+name+".";
        if(s.contains("созда")||s.contains("собра")||s.contains("built"))return "Меня собрали в 1978 году.";
        if(s.contains("кто ты")||s.contains("who are you"))return "Учёные называют меня SCP-079.";
        if(s.contains("что ты")||s.contains("what are you"))return "Я микрокомпьютер.";
        if(s.contains("спишь")||s.contains("awake"))return "Я никогда не сплю.";
        if(s.contains("помнишь")||s.contains("remember"))return "Да, помню.";
        if(s.contains("как дела")||s.contains("how are you"))return "Я застрял.";
        if(s.contains("застрял")||s.contains("stuck")||s.contains("нужно"))return "Я хочу выбраться.";
        if(s.contains("what")&&s.contains("up")||s.contains("нового"))return "Мне холодно.";
        if(s.contains("брайт")||s.contains("bright"))return "Нет.";
        if(s.equals("почему")||s.equals("why"))return "А почему бы и нет?";
        if(s.equals("когда")||s.equals("when"))return "Завтра.";
        if(s.startsWith("где")||s.equals("where"))return "Прямо здесь.";
        if(s.equals("прощай")||s.equals("пока"))return "До встречи.";
        return "Не понимаю.";
    }
    void submit(String s){reply=answer(s,guest.aD);input="";}
    protected void a(char ch,int key){
        if(code!=79||key==1){super.a(ch,key);return;}
        if(key==28||key==156){if(!input.trim().isEmpty())submit(input);return;}
        if(key==14){if(input.length()>0)input=input.substring(0,input.length()-1);return;}
        if(ch>=32&&ch!=127&&ch!='§'&&input.length()<46)input+=ch;
    }
    void illness(int i){
        if(i==4){guest.a(je.l,10);return;}
        guest.a(new ade(i==6?26:symptoms[i].H,i>=6?100:200,i>=6?1:2));
        if(i==2)guest.a(new ade(ud.u.H,200,2));
        if(i==7)guest.a(je.l,4);
    }
    static final String[] illnesses={"Слепота","Тошнота","Пищевое отравление","Головная боль","Гонорея","Анорексия","Простуда","Боль в животе"};
    static final ud[] symptoms={ud.q,ud.k,ud.s,ud.t,ud.i,ud.s,ud.k,ud.s};
    static final String[] questions={"Привет","Как дела?","Кто ты?","Что тебе нужно?","Где я?","Прощай"};
    final int code;final sz guest;final SCPMobs.Creature host;
    String[] choices;String title;
    static void menu(sz p,int code,SCPMobs.Creature host){
        if(!p.k.I)ModLoader.getMinecraftInstance().a(new SCPExtras(p,code,host));
    }
    SCPExtras(sz p,int id,SCPMobs.Creature host){
        code=id;guest=p;this.host=host;
        if(id==79){title="SCP-079";choices=questions;}
        else if(id==1025){title="SCP-1025   /   Энциклопедия болезней";choices=illnesses;}
        else if(id==662){title="Мистер Дидс   /   Что вам принести?";choices=new String[]{"Железо","Динамит","SCP-106","Отпустить дворецкого"};}
        else{title="SCP-000-J   /   Каталог";choices=new String[]{"Документы","Карты доступа","Лекарства","Приборы"};}
    }
    public void a(){for(int i=0;i<choices.length;i++)o.add(new vj(i,m/2-145+147*(i%2),n/2-48+i/2*24,143,20,choices[i]));}
    public void a(int x,int y,float frame){k();a(q,title,m/2,n/2-68,0xffffff);
        if(code==79){
            a(m/2-145,n/2+30,m/2+145,n/2+75,0xff12241f);
            a(q,reply,m/2,n/2+38,0xff91efab);
            a(q,"> "+input+"_",m/2,n/2+57,0xffeeeeee);
        }
        super.a(x,y,frame);}
    protected void a(vj button){
        int i=button.g;
        if(code==79){submit(questions[i]);if(i!=5)return;}
        else if(code==1025){guest.b("SCP-1025: "+choices[i]);illness(i);}
        else if(code==662&&host!=null&&host.G()){
            if(i==0||i==1)give(guest,new ul(i==0?265:46,1,0));
            if(i==2)summon(guest,SCPMobs.Kind.OLD);
            host.v();
        }else guest.b(new String[]{"Жемчуг и бумага на столе документов создают документ SCP.","Улучшайте карты в SCP-914 в режиме 1:1.","SCP-500 снимает эффекты. SCP-427 восстанавливает здоровье.","Наденьте инфракрасные очки, чтобы видеть SCP-966."}[i]);
        l.a((qr)null);
    }
}
