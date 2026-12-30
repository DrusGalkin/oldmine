import java.util.*;
import org.lwjgl.input.Keyboard;
import static org.lwjgl.opengl.GL11.*;

// Draw inside the current container. Switching screens would drop the carried stack.
public final class RecipeGuide {
    static final class Page {
        final String title;
        final ul[] grid=new ul[9];
        final ul output;
        Page(String name,ul result){title=name;output=result;}
    }
    static final class Book {
        final List<Page> pages=new ArrayList<Page>();
        final ul item;
        int index;
        Book(ul target) throws NoSuchFieldException {
            item=target;
            for(Object recipe:ef.a().b()){
                if(!(recipe instanceof ra))continue;
                ul out=((ra)recipe).b();
                if(!matches(out))continue;
                if(recipe instanceof ug){
                    ug shaped=(ug)recipe;
                    int width=ModLoader.getPrivateValue(ug.class,shaped,"b");
                    ul[] inputs=ModLoader.getPrivateValue(ug.class,shaped,"d");
                    Page page=new Page("Верстак",out);
                    for(int i=0;i<inputs.length;i++)page.grid[i/width*3+i%width]=inputs[i];
                    pages.add(page);
                }else if(recipe instanceof aaw){
                    List<?> inputs=ModLoader.getPrivateValue(aaw.class,(aaw)recipe,"b");
                    Page page=new Page("Крафт в любом порядке",out);
                    inputs.toArray(page.grid);
                    pages.add(page);
                }
            }
            cx furnace=cx.a();
            for(Object id:furnace.b().keySet())
                single("Печь + топливо",new ul((Integer)id,1,0),furnace.a((Integer)id));
            Map<List<Integer>,ul> variants=ModLoader.getPrivateValue(cx.class,furnace,"metaSmeltingList");
            for(Map.Entry<List<Integer>,ul> entry:variants.entrySet()){
                List<Integer> key=entry.getKey();
                single("Печь + топливо",new ul(key.get(0),1,key.get(1)),entry.getValue());
            }
            for(int mode=0;mode<mod_SCPBeta.recipes.length;mode++)
                for(int[] row:mod_SCPBeta.recipes[mode])
                    machine("SCP-914 / "+mod_SCPBeta.modes[mode],row);
            machine("SCP-261",mod_SCPBeta.vend(265));
            for(int i=0;i<Coffee.need.length;i++){
                if(item.c!=Coffee.id(i))continue;
                ul drink=new ul(item.c,1,0);
                if(Coffee.need[i]==0)single("SCP-294 / Без добавок",null,drink);
                else single("SCP-294",new ul(Coffee.need[i],1,0),drink);
                for(int alt:Coffee.alternatives[i])single("SCP-294",new ul(alt,1,0),drink);
            }
        }
        boolean matches(ul out){
            return out!=null && out.c==item.c && (item.e() || item.i()==out.i() || item.i()<0);
        }
        void machine(String title,int[] row){
            single(title,new ul(row[0],1,0),new ul(row[1],row[2],row[3]));
        }
        void single(String title,ul in,ul out){
            if(!matches(out))return;
            Page page=new Page(title,out);
            page.grid[4]=in;
            pages.add(page);
        }
        void turn(int by){
            if(!pages.isEmpty())index=Math.floorMod(index+by,pages.size());
        }
    }

    private static em owner;
    private static int mouseX,mouseY;
    static Book book;
    private static final Deque<Book> history=new ArrayDeque<Book>();

    static void close(em gui){
        if(owner==gui){owner=null;book=null;history.clear();}
    }
    private static ul hovered(em gui)throws NoSuchFieldException{
        int x=mouseX-(gui.m-gui.b)/2,y=mouseY-(gui.n-gui.c)/2;
        for(Object obj:gui.d.e){
            sx slot=(sx)obj;
            if(x>=slot.c-1 && x<slot.c+17 && y>=slot.d-1 && y<slot.d+17)return slot.a();
        }
        if(TMIConfig.getInstance().isEnabled()){
            TMIController ctl=ModLoader.getPrivateValue(em.class,gui,"tmi");
            TMIView view=ModLoader.getPrivateValue(TMIController.class,ctl,"view");
            if(view!=null && view.itemPanel!=null && view.itemPanel.contains(mouseX,mouseY))
                return ModLoader.getPrivateValue(_tmi_MgItemPanel.class,view.itemPanel,"hoverItem");
        }
        return null;
    }
    private static void open(ul item)throws NoSuchFieldException{
        if(item==null)return;
        Book next=new Book(item);
        if(book!=null){
            if(history.size()==32)history.removeLast();
            history.push(book);
        }
        book=next;
    }
    static boolean key(em gui,int key){
        if(gui!=owner)return false;
        try{
            if(book==null){
                if(key!=Keyboard.KEY_R)return false;
                open(hovered(gui));
                return book!=null;
            }
            if(key==Keyboard.KEY_LEFT)book.turn(-1);
            if(key==Keyboard.KEY_RIGHT)book.turn(1);
            if(key==Keyboard.KEY_ESCAPE || key==Keyboard.KEY_BACK)book=history.poll();
            if(key==Keyboard.KEY_R){
                ul ingredient=ingredient(gui,mouseX,mouseY);
                if(ingredient!=null)open(ingredient);
                else {history.clear();book=null;}
            }
        }catch(NoSuchFieldException ex){throw new IllegalStateException(ex);}
        return true;
    }
    static boolean click(em gui,int x,int y,int button){
        if(gui!=owner || book==null){
            // The side tabs are outside the container. Consume their clicks before
            // Beta interprets the empty space as a request to drop the cursor stack.
            if(gui instanceof on)for(Object entry:gui.o){
                if(!(entry instanceof vj))continue;
                vj tab=(vj)entry;
                if(tab.g!=8274||!tab.i||x<tab.c||x>=tab.c+tab.a||y<tab.d||y>=tab.d+tab.b)continue;
                if(button==0&&tab.c(gui.l,x,y))gui.l.B.a("random.click",1f,1f);
                return true;
            }
            return false;
        }
        if(button==1)book=history.poll();
        else if(button==0){
            int dx=x-gui.m/2,dy=y-gui.n/2;
            if(dy>=-60 && dy<-42 && Math.abs(dx)>=92 && Math.abs(dx)<112)
                book.turn(dx<0?-1:1);
            else try{open(ingredient(gui,x,y));}
            catch(NoSuchFieldException ex){throw new IllegalStateException(ex);}
        }
        return true;
    }
    private static ul ingredient(em gui,int x,int y){
        int dx=x-gui.m/2+68,dy=y-gui.n/2+34;
        if(book.pages.isEmpty() || dx<0 || dy<0 || dx>=66 || dy>=66)return null;
        return book.pages.get(book.index).grid[dy/22*3+dx/22];
    }
    private static void text(em gui,String line,int x,int y,int color){
        gui.q.b(line,x-gui.q.a(line)/2,y,color);
    }
    private static void slot(em gui,ul stack,int x,int y,boolean hover){
        gui.a(x,y,x+22,y+22,0xff141820);
        gui.a(x+1,y+1,x+21,y+21,hover?0xff94d3bc:0xff707984);
        if(stack==null)return;
        if(stack.i()<0)stack=new ul(stack.c,stack.a,0);
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_LIGHTING);
        glColor4f(1,1,1,1);
        em.a.a(gui.q,gui.l.p,stack,x+3,y+3);
        em.a.b(gui.q,gui.l.p,stack,x+3,y+3);
        glDisable(GL_LIGHTING);
        glDisable(GL_DEPTH_TEST);
    }
    static boolean draw(em gui,int mx,int my){
        if(owner!=gui){close(owner);owner=gui;}
        mouseX=mx;mouseY=my;
        if(book==null)return false;
        int x=gui.m/2,y=gui.n/2;
        glPushAttrib(GL_ALL_ATTRIB_BITS);
        try{
            gui.k();
            // Clear previous item depths before drawing icons over the inventory.
            glDepthMask(true);
            glClear(GL_DEPTH_BUFFER_BIT);
            glPushMatrix();
            glRotatef(120,1,0,0);
            ow.b();
            glPopMatrix();
            glDisable(GL_DEPTH_TEST);
            glDisable(GL_LIGHTING);
            gui.a(x-121,y-82,x+121,y+82,0xff88929e);
            gui.a(x-120,y-81,x+120,y+81,0xff222832);
            text(gui,TMIUtils.getValidItemDisplayName(book.item),x,y-73,0xffffff);
            if(book.pages.isEmpty()){
                slot(gui,book.item,x-11,y-35,false);
                text(gui,"Нет известного рецепта",x,y+1,0xffcd86);
                if(TMIUtils.itemDisplayName(book.item).startsWith("Документ SCP"))
                    text(gui,"Ищите во вкладке SCP в творчестве",x,y+18,0xffffff);
            }else{
                Page p=book.pages.get(book.index);
                int count=book.pages.size();
                if(count>1){
                    text(gui,"<",x-102,y-55,0xffffff);
                    text(gui,">",x+102,y-55,0xffffff);
                }
                text(gui,p.title+(count>1?"  "+(book.index+1)+"/"+count:""),x,y-55,0x93e2c6);
                for(int i=0;i<9;i++){
                    int left=x-68+i%3*22,top=y-34+i/3*22;
                    slot(gui,p.grid[i],left,top,mx>=left&&mx<left+22&&my>=top&&my<top+22);
                }
                text(gui,"-->",x+18,y-5,0xffffff);
                slot(gui,p.output,x+44,y-12,false);
                ul in=ingredient(gui,mx,my);
                String label=in==null?"Наведите на ингредиент":TMIUtils.getValidItemDisplayName(in.i()<0?new ul(in.c,1,0):in);
                if(in!=null && in.i()<0)label+=" (любой вид)";
                if(p.title.equals("SCP-294 / Без добавок"))label="Выберите напиток в автомате";
                text(gui,label,x,y+41,in==null?0xa9b6c4:0xffffff);
            }
            text(gui,"R: рецепт   Esc: назад"+(book.pages.size()>1?"   < >: листать":""),x,y+64,0xd4e0ea);
        }finally{glPopAttrib();}
        return true;
    }
}
