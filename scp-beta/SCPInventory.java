import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import static org.lwjgl.opengl.GL11.*;

// Keep Beta's container, player hotbar, click handling and scroll bar intact.
final class SCPInventory extends vj {
    private static final int SIZE=26, STEP=27;
    private static int lastTab;
    private final ul[] icons={new ul(2,1,0),null,new ul(mod_SCPBeta.CARD,1,0),null};
    private final on screen;
    private final li creative;
    private final List<ul> normal, scp;
    private final float[] scroll=new float[icons.length];
    private final List<ul> weapons=new ArrayList<ul>();
    private final Catalog industrial;
    private int selected;

    // IC2 1.23 uses the block IDs in IC2.cfg and adds 256 to configured item IDs.
    static boolean ic2(int id){
        return (id>=120&&id<=150&&id!=138)||(id>=30130&&id<=30256);
    }

    private void addVariants(int id,int count){
        if(sv.f[id]!=null)for(int meta=0;meta<count;meta++)industrial.add(new ul(id,1,meta));
    }

    private void loadIndustrial(){
        if(sv.f[30234]==null)return;
        icons[3]=new ul(30234,1,0); // Diamond drill
        addVariants(146,6);  // Generators
        addVariants(127,6);  // Storage and transformers
        addVariants(150,16); // Machines
        addVariants(123,2);  // Teleporter and Tesla coil
        addVariants(125,2);  // Personal blocks
        addVariants(30184,11); // Cables
        addVariants(124,4);  // Metal blocks
        // Use the inventory items for cables, doors and dynamite, not their placed blocks.
        // The miner tip and tree resin are also world-only states.
        ModLoader.AddName(lr.m[121],"Строительная стена");
        for(int id:new int[]{149,148,147,145,143,142,141,139,137,134,133,132,131,130,126,122,121,120})
            addVariants(id,1);
        for(int id=30256;id>=30130;id--)if(id!=30184)addVariants(id,1);
    }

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
        super(8274,(screen.m-screen.b)/2-SIZE+2,(screen.n-screen.c)/2+4,SIZE,4*STEP-1,"");
        this.screen=screen;
        creative=(li)screen.d;
        Catalog old=creative.a instanceof Catalog?(Catalog)creative.a:null;
        normal=old==null?creative.a:old.normal;
        int before=normal.size();
        mod_SCPBeta.removeCatalog(normal);
        for(java.util.Iterator<ul> it=normal.iterator();it.hasNext();){
            ul item=it.next();
            if(weapon(item)||ic2(item.c))it.remove();
        }
        if(before!=normal.size())creative.a(0F);
        scp=new Catalog(normal,2);
        for(int id:mod_SCPBeta.catalog)scp.add(new ul(id,1,0));
        for(int id=8800;id<sv.f.length;id++){
            if(sv.f[id]!=null&&sv.f[id].getClass().getName().startsWith("mod_FlanBeta$"))weapons.add(new ul(id,1,0));
        }
        if(!weapons.isEmpty())icons[1]=weapons.get(0);
        industrial=new Catalog(normal,3);
        loadIndustrial();
        for(ul icon:icons)if(icon==null)b-=STEP;
        if(old!=null)selected=old.tab;
        else if(icons[lastTab]!=null)select(lastTab);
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
            }else creative.a=next==3?industrial:next==2?scp:normal;
            creative.a(position);
            selected=lastTab=next;
        }catch(NoSuchFieldException ex){throw new IllegalStateException(ex);}
    }

    public boolean c(Minecraft mc,int x,int y){
        if(!super.c(mc,x,y)||(y-d)%STEP>=SIZE)return false;
        int row=(y-d)/STEP;
        for(int tab=0;tab<icons.length;tab++){
            if(icons[tab]!=null&&row--==0){select(tab);return true;}
        }
        return false;
    }

    public void a(Minecraft mc,int mx,int my){
        glPushAttrib(GL_ALL_ATTRIB_BITS);
        try{
            glPushMatrix();
            glRotatef(120,1,0,0);
            ow.b();
            glPopMatrix();
            int y=d;
            for(int tab=0;tab<icons.length;tab++){
                if(icons[tab]==null)continue;
                boolean active=selected==tab;
                boolean hover=mx>=c&&mx<c+a&&my>=y&&my<y+SIZE;
                int x=c,right=c+a+(active?2:0),bottom=y+SIZE;
                int fill=active?0xffc6c6c6:hover?0xffb5bbc5:0xff919191;
                glDisable(GL_LIGHTING);
                glDisable(GL_DEPTH_TEST);
                a(x+1,y,right,bottom,0xff121212);
                a(x,y+1,right,bottom-1,0xff121212);
                a(x+1,y+1,right,bottom-1,active?0xffffffff:0xffcccccc);
                a(x+2,y+2,right,bottom-1,0xff555555);
                a(x+2,y+2,right-(active?0:2),bottom-3,fill);
                glEnable(GL_DEPTH_TEST);
                glEnable(GL_LIGHTING);
                glColor4f(1,1,1,1);
                em.a.a(mc.q,mc.p,icons[tab],x+5,y+5);
                y+=STEP;
            }
        }finally{glPopAttrib();}
    }
}
