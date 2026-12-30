import java.util.*;

final class FlanShop extends qr {
    static final Map<Integer,List<Offer>> offers=new HashMap<Integer,List<Offer>>();
    static int recipes;
    static ul stack(String key){
        String[] n=key.split(":");
        return new ul(Integer.parseInt(n[0]),n.length==3?Integer.parseInt(n[2]):1,Integer.parseInt(n[1]));
    }
    static void offer(int box,int result,String... cost){
        if(!offers.containsKey(box))offers.put(box,new ArrayList<Offer>());
        offers.get(box).add(new Offer(result,cost));
    }
    static void load()throws java.io.IOException{
        for(String row:mod_FlanBeta.lines("recipes.txt")){
            String[] fields=row.split(" "),out=fields[0].split(":");
            ul result=new ul(Integer.parseInt(out[0]),Integer.parseInt(out[1]),0);
            if(fields[1].equals("SmeltableFrom"))ModLoader.AddSmelting(stack(fields[2]).c,result);
            else{
                List<Object> parts=new ArrayList<Object>();
                if(fields[1].equals("ShapelessRecipe")){
                    for(int i=2;i<fields.length;i++)parts.add(stack(fields[i]));
                    ModLoader.AddShapelessRecipe(result,parts.toArray());
                }else{
                    for(String line:fields[1].replace('_',' ').split("[|]"))parts.add(line);
                    for(int i=2;i<fields.length;i+=2){parts.add(fields[i].charAt(0));parts.add(stack(fields[i+1]));}
                    ModLoader.AddRecipe(result,parts.toArray());
                }
            }
            recipes++;
        }
        for(String row:mod_FlanBeta.lines("offers.txt")){
            String[] f=row.split(" ");
            offer(Integer.parseInt(f[0]),Integer.parseInt(f[1]),Arrays.copyOfRange(f,2,f.length));
        }
        survival();
        for(int id=9022;id<=9029;id++){
            boolean wooden=id>=9028||id==9023||id==9024;
            if(wooden)offer(9034,id,"9009:0:1","9010:0:1","9011:0:1","9012:0:2","8999:0:1");
            else offer(9035,id,"8992:0:1","8993:0:1","8994:0:1","8995:0:2","9007:0:1");
        }
        for(int id=9030;id<=9033;id++){
            if(id<9032)offer(9036,id,"9000:0:1","9008:0:4","9005:0:1");
            else offer(9036,id,"9002:0:1","9003:0:1","8989:0:2","9007:0:1");
        }
        for(int i=0;i<3;i++)ModLoader.AddRecipe(new ul(9034+i,1,0),"BBB","ITI",'B',new ul(new int[]{5,265,42}[i],1,0),'I',new ul(265,1,0),'T',new ul(58,1,0));
    }
    // Extra Beta offers cover gear previously available only from the team loadouts.
    static void survival(){
        offer(9013,8807,"265:0:4","20:0:4","8981:0:2");
        offer(9013,8813,"265:0:2","280:0:1");
        offer(9013,8839,"265:0:3","280:0:2");
        offer(9013,8840,"265:0:12","17:0:4","331:0:2");
        offer(9013,8841,"265:0:8","17:0:4");
        offer(9013,8910,"265:0:1","289:0:1");
        offer(9015,8844,"265:0:4","20:0:4","334:0:2");
        offer(9015,8851,"265:0:2","280:0:1");
        offer(9018,8871,"265:0:10","17:0:10","20:0:4");
        offer(9014,8904,"8983:0:1");
        offer(9016,8914,"265:0:9","289:0:6");
        offer(9017,8925,"265:0:20","289:0:16");
        int[] box={9013,9013,9014,9014,9015,9016,9016,9017,9017,9018,9019};
        for(int id=8942;id<=8979;id++){
            mod_FlanBeta.Def gear=mod_FlanBeta.catalog.get(id);
            int team=gear.number("Team"),slot=gear.number("Slot");
            int leather=new int[]{3,5,4,2}[slot],iron=new int[]{2,3,3,2}[slot];
            if(team==2||team==3)offer(box[team],id,"334:0:3","351:"+(team==2?4:1)+":1");
            else if(team==6||team==8)offer(box[team],id,"334:0:"+leather,"265:0:"+iron,"12:0:2");
            else if(team<2)offer(box[team],id,"334:0:"+leather,"265:0:"+iron,(team==0?"8981":"331")+":0:1");
            else offer(box[team],id,"334:0:"+leather,"265:0:"+iron);
        }
    }
    static class Offer {
        final int result;
        final List<ul> cost=new ArrayList<ul>();
        Offer(int id,String[] ingredients){
            result=id;
            for(String arg:ingredients){
                ul item=stack(arg);
                for(ul previous:cost)if(previous.c==item.c&&previous.i()==item.i()){
                    previous.a+=item.a;item=null;break;
                }
                if(item!=null)cost.add(item);
            }
        }
        boolean buy(sz p){
            if(p.k.I)return false;
            if(!p.aW.d){
                for(ul wanted:cost){
                    if(amount(p,wanted)<wanted.a)return false;
                }
                for(ul wanted:cost){
                    int left=wanted.a;
                    for(int i=0;i<p.as.a.length&&left>0;i++){
                        ul item=p.as.a[i];
                        if(item==null||item.c!=wanted.c||item.i()!=wanted.i())continue;
                        int take=Math.min(item.a,left);left-=take;item.a-=take;
                        if(item.a==0)p.as.a[i]=null;
                    }
                }
            }
            ul made=new ul(result,1,0);p.as.a(made);if(made.a>0)p.a(made);
            return true;
        }
    }
    // Keep the offer index stable for /fb buy. Each gun gets its own row, with
    // compatible magazines beside it as in the original weaponBox texture.
    final int box;
    final sz buyer;
    final List<Offer> list;
    final List<int[]> rows=new ArrayList<int[]>();
    final boolean bench;
    final int height,offset;
    final String texture;
    int pos,page,left,top;
    String status="",hint;
    FlanShop(int id,sz player){
        box=id;buyer=player;list=offers.get(id);
        bench=id>=9034;
        height=id==9034?202:id==9035?238:id==9036?184:204;
        offset=id==9035?18:0;
        texture="/flanbeta/original/gui/"+(id==9034?"planeCrafting":id==9035?"planeCraftingLarge":id==9036?"vehicleCrafting":"weaponBox")+".png";
        if(bench)return;
        boolean[] used=new boolean[list.size()];
        for(int i=0;i<list.size();i++){
            sv item=sv.f[list.get(i).result];
            if(!(item instanceof mod_FlanBeta.Gun))continue;
            int[] row={i,-1,-1,-1};int col=1;
            used[i]=true;
            for(mod_FlanBeta.Magazine mag:((mod_FlanBeta.Gun)item).choices)
                for(int j=0;j<list.size()&&col<4;j++)if(list.get(j).result==mag.br){
                    row[col++]=j;used[j]=true;break;
                }
            rows.add(row);
        }
        int col=0;
        for(int i=0;i<used.length;i++)if(!used[i]){
            if(col==0)rows.add(new int[]{-1,-1,-1,-1});
            rows.get(rows.size()-1)[col]=i;col=(col+1)%4;
        }
        pos=rows.get(0)[0];
    }
    static class Hit extends vj{
        Hit(int action,int x,int y,int w,int h){super(action,x,y,w,h,"");}
        public void a(net.minecraft.client.Minecraft mc,int x,int y){
            if(h&&c(mc,x,y))a(c,d,c+a,d+b,0x55ffffff);
        }
    }
    int pages(){return bench?(list.size()+2)/3:(rows.size()+2)/3;}
    int first(){return bench?page*3:rows.get(page*3)[0];}
    public void a(){
        o.clear();left=(m-176)/2;top=(n-height)/2;
        for(int i=0;i<3;i++){
            int index=page*3+i;
            if(bench){
                if(index<list.size())o.add(new Hit(10+index,left+109+i*18,top+18+offset,16,16));
            }else if(index<rows.size()){
                for(int j=0;j<4;j++){
                    int offer=rows.get(index)[j];
                    if(offer>=0)o.add(new Hit(10+offer,left+(j==0?9:11+19*j),top+44+i*22,16,16));
                }
            }
        }
        int x=left+(bench?124:77),y=top+(bench?38+offset:109);
        Hit back=new Hit(0,x,y,10,10),next=new Hit(1,x+12,y,10,10);
        back.h=page>0;next.h=page+1<pages();o.add(back);o.add(next);
        o.add(new vj(2,left+(bench?104:96),top+(bench?74+offset:82),62,box==9036?16:20,"Собрать"));
    }
    protected void a(vj button){
        status="";
        if(button.g==2){
            if(buyer.k.I){l.s().c(new yc("/fb buy "+pos));return;}
            if(buyer.aj()!=null&&buyer.aj().c==box)
                status=list.get(pos).buy(buyer)?"Готово":"Не хватает материалов";
            return;
        }
        if(button.g>=10)pos=button.g-10;
        else{page=Math.max(0,Math.min(pages()-1,page+(button.g==0?-1:1)));pos=first();}
        a();
    }
    static int amount(sz p,ul wanted){
        int count=0;
        for(ul item:p.as.a)if(item!=null&&item.c==wanted.c&&item.i()==wanted.i())count+=item.a;
        return count;
    }
    String fit(String name,int width){
        if(q.a(name)<=width)return name;
        while(name.length()>1&&q.a(name+"..")>width)name=name.substring(0,name.length()-1);
        return name+"..";
    }
    void icon(ul stack,int x,int y,int mx,int my){
        if(stack==null)return;
        org.lwjgl.opengl.GL11.glColor4f(1,1,1,1);
        em.a.a(q,l.p,stack,x,y);
        em.a.b(q,l.p,stack,x,y);
        if(mx>=x&&mx<x+16&&my>=y&&my<y+16)hint=TMIUtils.itemDisplayName(stack);
    }
    static final int[] CAR={4,6,5},TANK={4,1,6,5},PLANE={12,14,10,7,13};
    public void a(int x,int y,float frame){
        k();hint=null;
        Offer choice=list.get(pos);
        org.lwjgl.opengl.GL11.glColor4f(1,1,1,1);
        org.lwjgl.opengl.GL11.glBindTexture(3553,l.p.b(texture));
        b(left,top,0,0,176,height);
        String title=mod_FlanBeta.catalog.get(box).getProperty("Name");
        String label=mod_FlanBeta.catalog.get(choice.result).getProperty("Name");
        q.b(fit(title,136),left+7,top+6,0x404040);
        String pages=(page+1)+"/"+pages();
        q.b(pages,left+168-q.a(pages),top+6,0x404040);
        if(!bench){
            q.b(fit(label,75),left+10,top+23,0xffffff);
            q.b("Материалы",left+99,top+23,0xffffff);
        }else if(box!=9036)q.b(fit(label,68),left+101,top+offset+101,0x404040);
        boolean enough=true;
        for(ul item:choice.cost)if(amount(buyer,item)<item.a)enough=false;
        ((vj)o.get(o.size()-1)).h=buyer.aW.d||enough;
        super.a(x,y,frame);
        org.lwjgl.opengl.GL11.glPushAttrib(org.lwjgl.opengl.GL11.GL_ALL_ATTRIB_BITS);
        org.lwjgl.opengl.GL11.glPushMatrix();
        org.lwjgl.opengl.GL11.glRotatef(120,1,0,0);
        ow.b();
        org.lwjgl.opengl.GL11.glPopMatrix();
        for(Object entry:o){
            vj button=(vj)entry;
            if(button.g<10)continue;
            int id=list.get(button.g-10).result;
            if(button.g==pos+10)a(button.c,button.d,button.c+16,button.d+16,0x80eaffb5);
            icon(new ul(id,1,0),button.c,button.d,x,y);
        }
        if(bench)icon(new ul(choice.result,1,0),left+127,top+54+offset,x,y);
        for(int i=0;i<36;i++){
            int row=i/9;
            icon(buyer.as.a[(i+9)%36],left+8+i%9*18,top+height-82+row*18+(row==3?4:0),x,y);
        }
        for(int i=0;i<choice.cost.size();i++){
            ul cost=choice.cost.get(i);
            int have=amount(buyer,cost);
            int u=left+94+i%2*38,v=top+37+i/2*22;
            if(bench){
                int cell=box==9036?(choice.cost.size()==3?CAR:TANK)[i]:PLANE[i]+(box==9035?5:0);
                int cols=box==9036?3:5;
                u=left+(box==9036?32:8)+cell%cols*18;
                v=top+18+cell/cols*18;
            }
            icon(cost,u,v,x,y);
            if(x>=u&&x<u+16&&y>=v&&y<v+16)hint+="  "+have+"/"+cost.a;
            if(!bench)q.a(""+Math.min(have,99),u+18,v+4,have>=cost.a?0x99ff99:0xff9999);
        }
        org.lwjgl.opengl.GL11.glPopAttrib();
        if(!status.isEmpty()){
            int w=q.a(status)/2;
            a(left+84-w,top+height-58,left+92+w,top+height-43,0xe0121212);
            a(q,status,left+88,top+height-54,0xffee88);
        }
        if(hint!=null){
            int start=Math.max(4,Math.min(x+8,m-6-q.a(hint))),yy=Math.max(4,y-15);
            a(start-3,yy-3,start+q.a(hint)+3,yy+11,0xf00c1016);
            b(q,hint,start,yy,0xffffff);
        }
    }
}
