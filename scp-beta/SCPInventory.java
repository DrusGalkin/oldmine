import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

// Keep Beta's container, player hotbar, click handling and scroll bar intact.
final class SCPInventory extends vj {
    private static int lastTab;
    private final on screen;
    private final li creative;
    private final List<ul> normal, scp;
    private final float[] scroll=new float[3];
    private final List<ul> weapons=new ArrayList<ul>();
    private int selected;

    static boolean weapon(ul item){
        return item.a()!=null&&item.a().getClass().getName().startsWith("mod_FlanBeta$");
    }

    @SuppressWarnings("unchecked")
    static void attach(on screen){
        for(Object button:screen.o)if(button instanceof SCPInventory)return;
        screen.o.add(new SCPInventory(screen));
    }

    @SuppressWarnings("unchecked")
    private SCPInventory(on screen){
        super(8274,(screen.m-screen.b)/2+7,(screen.n-screen.c)/2+3,162,13,"SCP");
        this.screen=screen;
        creative=(li)screen.d;
        Catalog old=creative.a instanceof Catalog?(Catalog)creative.a:null;
        normal=old==null?creative.a:old.normal;
        int before=normal.size();
        mod_SCPBeta.removeCatalog(normal);
        for(java.util.Iterator<ul> it=normal.iterator();it.hasNext();){
            if(weapon(it.next()))it.remove();
        }
        if(before!=normal.size())creative.a(0F);
        scp=new Catalog(normal,2);
        for(int id:mod_SCPBeta.catalog)scp.add(new ul(id,1,0));
        for(int id=8800;id<sv.f.length;id++){
            if(sv.f[id]!=null&&sv.f[id].getClass().getName().startsWith("mod_FlanBeta$"))weapons.add(new ul(id,1,0));
        }
        if(old!=null)selected=old.tab;
        else if(lastTab!=1||!weapons.isEmpty())select(lastTab);
    }

    private static final class Catalog extends ArrayList<ul>{
        final List<ul> normal;
        final int tab;
        Catalog(List<ul> normal,int tab){this.normal=normal;this.tab=tab;}
    }

    private void select(int next){
        if(next==selected)return;
        try{
            // on.g is the fractional position of the native scroll thumb.
            float current=ModLoader.<Float,on>getPrivateValue(on.class,screen,"g");
            scroll[selected]=current;
            float position=scroll[next];
            ModLoader.setPrivateValue(on.class,screen,"g",position);
            if(next==1){
                Catalog list=new Catalog(normal,1);
                list.addAll(weapons);
                creative.a=list;
            }else creative.a=next==2?scp:normal;
            creative.a(position);
            selected=lastTab=next;
        }catch(NoSuchFieldException ex){throw new IllegalStateException(ex);}
    }

    public boolean c(Minecraft mc,int x,int y){
        if(!super.c(mc,x,y))return false;
        select(weapons.isEmpty()?(x>=c+81?2:0):(x<c+64?0:x<c+111?1:2));
        return true;
    }

    public void a(Minecraft mc,int x,int y){
        if(weapons.isEmpty()){
            drawTab(mc,c,81,0,x,y);
            drawTab(mc,c+81,81,2,x,y);
        }else{
            drawTab(mc,c,64,0,x,y);
            drawTab(mc,c+64,47,1,x,y);
            drawTab(mc,c+111,51,2,x,y);
        }
    }

    private void drawTab(Minecraft mc,int x,int width,int tab,int mx,int my){
        boolean active=selected==tab;
        boolean isSCP=tab==2;
        boolean hover=mx>=x && mx<x+width && my>=d && my<d+b;
        int fill=active?0xffc6c6c6:hover?0xffa7afc4:0xff858585;
        a(x,d,x+width,d+b,0xff444444);
        a(x+1,d,x+width-1,d+b-1,active?0xffffffff:0xffbcbcbc);
        a(x+2,d+1,x+width-1,d+b-(active?0:1),fill);
        String label=tab==1?"Оружие":isSCP?"SCP":"Minecraft";
        if(tab==1||width<mc.q.a(label)+14){
            mc.q.b(label,x+(width-mc.q.a(label))/2,d+3,active?0x232323:0x101010);
            return;
        }
        int left=x+(width-12-mc.q.a(label))/2;
        int y=d+3;
        if(isSCP){
            a(left,y,left+9,y+7,0xff26313c);
            a(left+1,y+1,left+8,y+6,0xffe6ecee);
            a(left+1,y+2,left+8,y+4,0xffff982d);
            a(left+2,y+5,left+4,y+6,0xff384656);
        }else{
            a(left,y,left+8,y+8,0xff71472e);
            a(left,y,left+8,y+3,0xff549033);
            a(left,y,left+8,y+1,0xff90c555);
            a(left+2,y+3,left+3,y+5,0xff549033);
            a(left+5,y+5,left+7,y+6,0xffab7c53);
        }
        mc.q.b(label,left+12,y,active?0x232323:0x101010);
    }
}
