import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

// Keep Beta's container, player hotbar, click handling and scroll bar intact.
final class SCPInventory extends vj {
    private static boolean lastSCP;
    private final on screen;
    private final li creative;
    private final List<ul> normal, scp;
    private float normalScroll, scpScroll;
    private boolean selected;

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
        // A resize clears the button list but reuses the container.
        if(creative.a instanceof Catalog){
            Catalog old=(Catalog)creative.a;
            normal=old.normal;
            scp=old;
            selected=true;
        }else{
            // Beta automatically appends registered items after the vanilla blocks.
            normal=creative.a;
            int before=normal.size();
            mod_SCPBeta.removeCatalog(normal);
            if(normal.size()!=before)creative.a(0F);
            scp=new Catalog(normal);
            if(lastSCP)select(true);
        }
    }

    private static final class Catalog extends ArrayList<ul>{
        final List<ul> normal;
        Catalog(List<ul> normal){
            this.normal=normal;
            for(int id:mod_SCPBeta.catalog)add(new ul(id,1,0));
        }
    }

    private void select(boolean next){
        if(next==selected)return;
        try{
            // on.g is the fractional position of the native scroll thumb.
            float current=ModLoader.<Float,on>getPrivateValue(on.class,screen,"g");
            if(selected)scpScroll=current;else normalScroll=current;
            float position=next?scpScroll:normalScroll;
            ModLoader.setPrivateValue(on.class,screen,"g",position);
            creative.a=next?scp:normal;
            creative.a(position);
            selected=lastSCP=next;
        }catch(NoSuchFieldException ex){throw new IllegalStateException(ex);}
    }

    public boolean c(Minecraft mc,int x,int y){
        if(!super.c(mc,x,y))return false;
        select(x>=c+81);
        return true;
    }

    public void a(Minecraft mc,int x,int y){
        drawTab(mc,c,false,x,y);
        drawTab(mc,c+81,true,x,y);
    }

    private void drawTab(Minecraft mc,int x,boolean isSCP,int mx,int my){
        boolean active=selected==isSCP;
        boolean hover=mx>=x && mx<x+81 && my>=d && my<d+b;
        int fill=active?0xffc6c6c6:hover?0xffa7afc4:0xff858585;
        a(x,d,x+81,d+b,0xff444444);
        a(x+1,d,x+80,d+b-1,active?0xffffffff:0xffbcbcbc);
        a(x+2,d+1,x+80,d+b-(active?0:1),fill);
        String label=isSCP?"SCP":"Minecraft";
        int left=x+(81-12-mc.q.a(label))/2;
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
