import static org.lwjgl.opengl.GL11.*;

// Creative map tools and supply points for a local world.
public final class FlanMarker extends kj {
    int id,team,supply,cooldown;
    boolean linked;int bx,by,bz;
    static FlanMarker pending;
    public FlanMarker(rv w){this(w,9041);}
    FlanMarker(rv w,int type){super(w);setup(type);}
    void setup(int type){
        id=type>=9041&&type<=9044?type:9041;
        a(.85f,id==9041?2.45f:.35f);d(o,p,q);
    }
    protected void b(){}
    public boolean d_(){return !G;}
    protected void b(xb t){
        t.a("Point",id);t.a("Team",team);t.a("Supply",supply);t.a("Delay",cooldown);
        t.a("Linked",linked);t.a("BaseX",bx);t.a("BaseY",by);t.a("BaseZ",bz);
    }
    protected void a(xb t){
        setup(t.e("Point"));team=t.e("Team");supply=t.e("Supply");cooldown=t.e("Delay");
        linked=t.m("Linked");bx=t.e("BaseX");by=t.e("BaseY");bz=t.e("BaseZ");
    }
    public void w_(){
        super.w_();
        if(cooldown>0)cooldown--;
        if(linked&&V%40==0){
            for(Object obj:k.a(FlanMarker.class,rp.b(bx,by,bz,bx+1,by+1,bz+1))){
                FlanMarker base=(FlanMarker)obj;
                if(base.id==9041){team=base.team;break;}
            }
        }
    }
    public boolean b(sz p){
        if(k.I)return true;
        int held=p.aj()==null?0:p.aj().c;
        if(p.aW.d&&held==9040){v();if(pending==this)pending=null;return true;}
        if(p.aW.d&&held==9037){team=(team+1)%3;linked=false;p.b("Сторона "+team);return true;}
        if(p.aW.d&&held==9038){
            if(id==9041){pending=this;p.b("Выберите генератор");}
            else if(pending!=null&&!pending.G&&pending.k==k){
                linked=true;team=pending.team;bx=(int)Math.floor(pending.o);by=(int)Math.floor(pending.p);bz=(int)Math.floor(pending.q);
                pending=null;p.b("Привязано к флагу");
            }else p.b("Сначала выберите флаг");
            return true;
        }
        if(held==9039){p.b("Точка "+(int)Math.floor(o)+" "+(int)Math.floor(this.p)+" "+(int)Math.floor(q)+" · сторона "+team+(linked?" · флаг "+bx+" "+by+" "+bz:""));return true;}
        if(id==9043){
            if(p.aW.d&&held==0&&p.P()){
                k.x().a((int)Math.floor(o),(int)Math.floor(this.p),(int)Math.floor(q));
                p.b("Точка появления мира изменена");
            }else p.b("Shift + ПКМ пустой рукой в творческом режиме меняет точку появления мира");
            return true;
        }
        if(id==9041){p.b("Флаг · сторона "+team);return true;}
        if(p.aW.d&&held!=0){
            if((id==9044&&held>=9022&&held<=9033)||(id==9042&&held>=8800&&held<9034)){
                supply=held;p.b("Выбрано: "+TMIUtils.itemDisplayName(p.aj()));
            }else p.b("Выберите подходящий предмет FlanBeta");
            return true;
        }
        if(supply==0){p.b("Настройте генератор в творческом режиме");return true;}
        if(cooldown>0){p.b("Осталось "+((cooldown+19)/20)+" с");return true;}
        if(id==9044){
            FlanRide ride=new FlanRide(k,supply);
            ride.c(o,this.p+.36,q,p.u,0);
            if(!ride.canPlace()||!k.a(ride))return true;
        }else{
            ul gift=new ul(supply,1,0);p.as.a(gift);if(gift.a>0)p.a(gift);
        }
        cooldown=400;return true;
    }
    static final class Render extends px {
        // Flan 2.1.1 uses a 64x32 skin, two rotated pole sections and a flat flag.
        final fo model=new fo(){};
        final yn mast=new yn(model,0,16),foot=new yn(model,0,20),cloth=new yn(model,0,0);
        Render(){
            mast.a(-24,-1,-1,24,2,2);
            foot.a(-2,-2,-2,4,2,4);
            cloth.a(0,-16,0,16,16,0);
        }
        void flag(int color){
            glEnable(GL_TEXTURE_2D);
            a("/flanbeta/original/teamsMod/Flagpole.png");
            glColor3f(1,1,1);
            glScalef(1,-1,1);
            foot.a(1/16f);
            glPushMatrix();glRotatef(90,0,0,1);
            mast.a(1/16f);glTranslatef(-1.5f,0,0);mast.a(1/16f);
            glPopMatrix();
            glTranslatef(0,-1.98f,0);
            glColor3f((color>>16&255)/255f,(color>>8&255)/255f,(color&255)/255f);
            cloth.a(1/16f);
        }
        void pad(int tile,float height,int color){
            glColor3f((color>>16&255)/255f,(color>>8&255)/255f,(color&255)/255f);
            float u=tile/16f;
            glBegin(GL_QUADS);
            glTexCoord2f(u,0);glVertex3f(-.5f,height,-.5f);
            glTexCoord2f(u+1/16f,0);glVertex3f(.5f,height,-.5f);
            glTexCoord2f(u+1/16f,1/16f);glVertex3f(.5f,height,.5f);
            glTexCoord2f(u,1/16f);glVertex3f(-.5f,height,.5f);
            glEnd();
        }
        public void a(kj e,double x,double y,double z,float yaw,float frame){
            FlanMarker marker=(FlanMarker)e;
            int color=marker.team==1?0xc94834:marker.team==2?0x3371b7:0xaaaaaa;
            glPushAttrib(GL_ALL_ATTRIB_BITS);glPushMatrix();glTranslated(x,y,z);
            glDisable(GL_TEXTURE_2D);glDisable(GL_LIGHTING);glDisable(GL_CULL_FACE);
            if(marker.id==9041)flag(color);
            else{
                FlanRide.Render.box(0,.06,0,1,.12,1,0x555555);
                glEnable(GL_TEXTURE_2D);glEnable(GL_ALPHA_TEST);glAlphaFunc(GL_GREATER,.1f);
                a("/flanbeta/original/spriteSheets/armour.png");
                int tile=(marker.id-9042)*2;
                pad(tile,.121f,0xffffff);
                pad(tile+1,.123f,marker.cooldown>0?0x383838:color);
            }
            glPopMatrix();glPopAttrib();
        }
    }
}
