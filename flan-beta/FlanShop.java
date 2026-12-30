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
    static final int PAGE=36;
    final int box;final sz buyer;int pos;
    String status="";
    FlanShop(int id,sz player){box=id;buyer=player;}
    public void a(){
        o.clear();
        int left=m/2-141,top=n/2-102;
        List<Offer> list=offers.get(box);
        for(int i=0;i<PAGE&&pos/PAGE*PAGE+i<list.size();i++)
            o.add(new vj(10+i,left+8+(i%6)*22,top+34+i/6*22,22,22,""));
        vj prev=new vj(0,left+8,top+174,34,20,"<");
        vj next=new vj(1,left+106,top+174,34,20,">");
        prev.h=pos>=PAGE;next.h=(pos/PAGE+1)*PAGE<list.size();
        o.add(prev);o.add(next);
        o.add(new vj(2,left+151,top+174,120,20,"Собрать"));
    }
    protected void a(vj button){
        List<Offer> list=offers.get(box);
        status="";
        if(button.g==2){
            if(buyer.k.I){l.s().c(new yc("/fb buy "+pos));return;}
            if(buyer.aj()!=null&&buyer.aj().c==box)
                status=list.get(pos).buy(buyer)?"Готово":"Не хватает материалов";
            return;
        }
        if(button.g>=10)pos=pos/PAGE*PAGE+button.g-10;
        else pos=Math.max(0,Math.min(list.size()-1,(pos/PAGE+(button.g==0?-1:1))*PAGE));
        a();
    }
    static int amount(sz p,ul wanted){
        int count=0;
        for(ul item:p.as.a)if(item!=null&&item.c==wanted.c&&item.i()==wanted.i())count+=item.a;
        return count;
    }
    void icon(int id,int x,int y){
        int slot=id-8800;
        org.lwjgl.opengl.GL11.glColor4f(1,1,1,1);
        org.lwjgl.opengl.GL11.glBindTexture(3553,l.p.b(mod_FlanBeta.SHEET));
        b(x,y,(slot%16)*16,(slot/16)*16,16,16);
    }
    String fit(String name,int width){
        if(q.a(name)<=width)return name;
        while(name.length()>1&&q.a(name+"..")>width)name=name.substring(0,name.length()-1);
        return name+"..";
    }
    public void a(int x,int y,float frame){
        k();List<Offer> list=offers.get(box);Offer choice=list.get(pos);
        int left=m/2-141,top=n/2-102,cx=left+211;
        a(left,top,left+282,top+204,0xff14191c);
        a(left+2,top+2,left+280,top+202,0xff41494c);
        a(left+6,top+6,left+276,top+27,0xff19242a);
        a(left+147,top+34,left+275,top+166,0xff232c31);
        a(q,mod_FlanBeta.catalog.get(box).getProperty("Name"),m/2,top+13,0xffdb87);
        a(q,(pos/PAGE+1)+" / "+((list.size()+PAGE-1)/PAGE),left+74,top+180,0xffffff);
        String label=mod_FlanBeta.catalog.get(choice.result).getProperty("Name");
        a(q,fit(label,122),cx,top+60,0xffffff);
        int row=top+80;
        boolean enough=true;
        for(ul item:choice.cost){
            int have=amount(buyer,item);
            if(have<item.a)enough=false;
            b(q,fit(TMIUtils.itemDisplayName(item),78),left+151,row,0xd1dde0);
            String qty=Math.min(999,have)+"/"+item.a;
            b(q,qty,left+271-q.a(qty),row,have>=item.a?0x93e2ac:0xff9a82);row+=13;
        }
        ((vj)o.get(o.size()-1)).h=buyer.aW.d||enough;
        a(q,fit(status.isEmpty()&&buyer.aW.d?"Творческий режим":status,122),cx,top+151,0xffdb87);
        super.a(x,y,frame);
        icon(choice.result,cx-8,top+39);
        String hover=null;
        for(int i=0;i<PAGE&&pos/PAGE*PAGE+i<list.size();i++){
            int u=left+8+(i%6)*22,v=top+34+i/6*22,id=list.get(pos/PAGE*PAGE+i).result;
            if(pos%PAGE==i)a(u+1,v+1,u+21,v+21,0xffefb75b);
            icon(id,u+3,v+3);
            if(x>=u&&x<u+22&&y>=v&&y<v+22)hover=mod_FlanBeta.catalog.get(id).getProperty("Name");
        }
        if(hover!=null){
            int start=Math.min(x+8,m-10-q.a(hover));
            a(start-3,y-17,start+q.a(hover)+3,y-4,0xf00c1016);
            b(q,hover,start,y-14,0xffffff);
        }
    }
}
