import static org.lwjgl.opengl.GL11.*;

// Small single-seat Beta vehicles. Keep the item ID in NBT for pickup and rendering.
public final class FlanRide extends kj {
    int id,fuel,cooldown;
    public FlanRide(rv world){this(world,9030);}
    FlanRide(rv world,int id){super(world);setup(id);fuel=1000;}
    void setup(int n){
        id=n>=9022&&n<=9033?n:9030;
        loadShape();a(1,1);Q=0;d(o,p,q);
    }
    boolean remoteLift;
    int health;
    int[][] parts;
    double radius;
    void loadShape(){
        mod_FlanBeta.Def def=mod_FlanBeta.catalog.get(id);
        health=def.number("Health");
        String[] rows=def.getProperty("Bounds").split(";");
        parts=new int[rows.length][4];
        radius=1;
        for(int n=0;n<rows.length;n++){
            String[] fields=rows[n].split(",");
            for(int j=0;j<4;j++)parts[n][j]=Integer.parseInt(fields[j]);
            radius=Math.max(radius,Math.hypot(parts[n][0],parts[n][2])/16+.75);
        }
    }
    // Beta uses feet as the origin. Flan's driveable origin is 10 pixels higher.
    rp box(int n,double x,double y,double z,float heading){
        if(n>=0){
            int[] pt=parts[n];
            double yaw=Math.toRadians(heading),cs=Math.cos(yaw),sn=Math.sin(yaw);
            x+=(pt[0]*cs-pt[2]*sn)/16;
            y+=.625+pt[1]/16.0;
            z+=(pt[0]*sn+pt[2]*cs)/16;
        }
        return rp.b(x-.5,y,z-.5,x+.5,y+1,z+.5);
    }
    ax impact(ax from,ax end){
        ax nearest=end;
        for(int n=-1;n<parts.length;n++){
            ma hit=box(n,o,p,q,u).b(.3,.3,.3).a(from,nearest);
            if(hit!=null&&from.d(hit.f)<from.d(nearest))nearest=hit.f;
        }
        return nearest;
    }
    void damage(int amount){
        health-=amount;
        if(health<=0){if(i!=null)i.g(null);v();}
    }
    boolean clear(double x,double y,double z,float heading){
        for(int n=0;n<parts.length;n++)
            if(!k.a(this,box(n,x,y,z,heading)).isEmpty())return false;
        return true;
    }
    boolean canPlace(){
        if(!k.a(this,y).isEmpty()||!clear(o,p,q,u))return false;
        for(Object obj:k.a(FlanRide.class,y.b(radius+14,4,radius+14))){
            FlanRide other=(FlanRide)obj;
            if(other==this||other.G)continue;
            for(int n=-1;n<parts.length;n++){
                rp part=box(n,o,p,q,u);
                for(int m=-1;m<other.parts.length;m++)
                    if(part.a(other.box(m,other.o,other.p,other.q,other.u)))return false;
            }
        }
        return true;
    }
    void turn(float heading){
        float delta=((heading-u)%360+540)%360-180;
        int steps=(int)Math.ceil(Math.abs(Math.toRadians(delta))*radius*2);
        float start=u;
        for(int n=1;n<=steps;n++){
            float next=start+delta*n/steps;
            if(!clear(o,p,q,next))break;
            u=next;
        }
    }
    boolean plane(){return id<9030;}
    boolean tank(){return id>=9032;}
    protected void b(){}
    protected void a(xb tag){setup(tag.e("FlanItem"));fuel=tag.e("FlanFuel");if(tag.e("FlanHP")>0)health=tag.e("FlanHP");}
    protected void b(xb tag){tag.a("FlanItem",id);tag.a("FlanFuel",fuel);tag.a("FlanHP",health);}
    public boolean d_(){return !G;}
    public boolean e_(){return !G;}
    public double h(){return tank()?2.68:plane()?1.29:1.19;}
    public boolean b(sz p){
        if(k.I)return true;
        if(p.aj()!=null&&p.aj().c==8991){
            if(fuel<1000){if(!p.aW.d)p.as.c(8991);fuel=1000;}
            p.b("Топливо "+fuel);return true;
        }
        if(i==null||i==p)p.g(i==p?null:this);
        return true;
    }
    public boolean a(je hit,int damage){
        if(k.I||G||i!=null||!(hit.a() instanceof sz))return false;
        if(!((sz)hit.a()).aW.d)b(id,1);
        v();return true;
    }
    void launch(sz rider,mod_FlanBeta.Magazine ammo,ul stack){
        if(i!=rider||k.I||cooldown>0||stack.a<1)return;
        boolean shell=ammo.br==8908;
        if(shell?!tank():!plane()){rider.b(shell?"Нужен танк":"Нужен самолёт");return;}
        ax origin=ax.b(o,shell?rider.p+rider.B():p,q);
        ax look=rider.h(1);
        ax end=shell?origin.c(look.a*64,look.b*64,look.c*64):origin.c(0,-128,0);
        ax hit=mod_FlanBeta.trace(k,rider,origin,end,ammo.power,ammo.search);
        cooldown=shell?50:20;
        if(!rider.aW.d)stack.a--;
        k.a(this,"random.explode",.5f,.8f);
        if(hit!=end)k.a(this,hit.a,hit.b,hit.c,ammo.explosion,ammo.br==8907);
    }
    public void w_(){
        if(k.I)return;
        super.w_();if(cooldown>0)cooldown--;
        double forward=0;
        boolean flying=false;
        if(i instanceof sz){
            sz p=(sz)i;
            lp input=p instanceof qs?((qs)p).a:null;
            if(input!=null&&input.e){p.g(null);return;}
            if(p.aW.d||fuel>0){
                forward=input==null?p.cc:input.b;
                turn(p.u);
                if(Math.abs(forward)>.01&&!p.aW.d)fuel--;
                if(plane()&&forward>.1){
                    flying=true;
                    s=remoteLift||input!=null&&input.d?.24:Math.max(-.22,Math.min(.22,-p.v*.006));
                }
            }
        }
        double speed=forward*(plane()?.53:tank()?.19:.32),yaw=Math.toRadians(u);
        r=r*.65-Math.sin(yaw)*speed*.35;t=t*.65+Math.cos(yaw)*speed*.35;
        if(!flying)s=Math.max(-.35,s-.06);
        double dy=s;
        if(s!=0&&!clear(o,p+s,q,u))dy=0;
        b(0,dy,0);
        if(dy!=s&&dy==0){z=s<0;s=0;}
        if(r==0&&t==0)return;
        // Step up only if the entire vehicle fits above the ledge.
        if(z&&!flying&&(!clear(o+r,p,q+t,u)||!k.a(this,box(-1,o+r,p,q+t,u)).isEmpty())
            &&clear(o,p+1,q,u)&&clear(o+r,p+1,q,u)&&clear(o+r,p+1,q+t,u)
            &&k.a(this,box(-1,o,p+1,q,u)).isEmpty()&&k.a(this,box(-1,o+r,p+1,q+t,u)).isEmpty())
            b(0,1,0);
        if(r!=0&&!clear(o+r,p,q,u))r=0;
        b(r,0,0);
        if(t!=0&&!clear(o,p,q+t,u))t=0;
        b(0,0,t);
    }
    static final class Render extends px {
        static void box(double x,double y,double z,double w,double h,double l,int color){
            glPushMatrix();glTranslated(x,y,z);glScaled(w,h,l);
            int[][] faces={{0,1,3,2},{4,6,7,5},{0,4,5,1},{2,3,7,6},{0,2,6,4},{1,5,7,3}};
            glBegin(GL_QUADS);
            for(int i=0;i<6;i++){
                float shade=(i==3?1:i==2?.47f:i<2?.78f:.66f)/255;
                glColor3f((color>>16&255)*shade,(color>>8&255)*shade,(color&255)*shade);
                for(int v:faces[i])glVertex3f((v&1)-.5f,((v>>1)&1)-.5f,((v>>2)&1)-.5f);
            }
            glEnd();glPopMatrix();
        }
        static void beam(double x,double y,double z,double X,double Y,double Z,double height,double depth,int color){
            double horizontal=Math.hypot(X-x,Z-z);
            glPushMatrix();glTranslated((x+X)/2,(y+Y)/2,(z+Z)/2);
            glRotated(-Math.toDegrees(Math.atan2(Z-z,X-x)),0,1,0);
            glRotated(Math.toDegrees(Math.atan2(Y-y,horizontal)),0,0,1);
            box(0,0,0,Math.hypot(horizontal,Y-y)+.26,height,depth,color);
            glPopMatrix();
        }
        static void engine(FlanRide m,double x,double y,double z,float frame,int color){
            box(x,y,z-.48,.55,.55,1,color);
            glPushMatrix();glTranslated(x,y,z+.08);glRotatef(m.i==null?0:(m.V+frame)*50,0,0,1);
            box(0,0,0,1.8,.13,.1,0x31343b);glPopMatrix();
        }
        public void a(kj e,double x,double y,double z,float yaw,float frame){
            FlanRide m=(FlanRide)e;
            glPushAttrib(GL_ALL_ATTRIB_BITS);glPushMatrix();glTranslated(x,y,z);
            glRotatef(-yaw,0,1,0);glDisable(GL_TEXTURE_2D);glDisable(GL_LIGHTING);glDisable(GL_CULL_FACE);
            int c=new int[]{0x829290,0xb57345,0xc84836,0x536e59,0xabbac1,0x73845a,0xd39844,0x58999a,0x7d8b57,0xb3a074,0x848682,0x748554}[m.id-9022];
            if(m.plane()){
                boolean bomber=m.id==9025;
                double nose=1.6,tail=-2;
                for(int[] pt:m.parts){
                    if(pt[3]==0)nose=Math.max(nose,pt[2]/16.+.4);
                    if(pt[3]==3)tail=Math.min(tail,pt[2]/16.);
                }
                box(0,1.02,nose*.5,.92,.78,nose,c);
                box(0,1.55,.65,.76,.35,.15,0x8dbac4);
                beam(0,1.05,0,0,bomber?2.36:1.12,tail,.6,.7,c);
                box(0,bomber?2.36:1.14,tail,bomber?10.7:2.6,.15,.86,c);
                for(int side:new int[]{-1,1}){
                    box(bomber?side*5:0,bomber?2.8:1.51,tail,.16,1,.75,c);
                    double lx=0,ly=1,lz=bomber?4.7:0;
                    for(int[] pt:m.parts){
                        if(pt[3]!=(side<0?1:2))continue;
                        double nx=pt[0]/16.,ny=1.125+pt[1]/16.,nz=pt[2]/16.;
                        beam(lx,ly,lz,nx,ny,nz,.19,bomber?2.8:1.14,c);
                        if(bomber&&Math.abs(nx)<9)engine(m,nx,ny,nz+1.6,frame,c);
                        lx=nx;ly=ny;lz=nz;
                    }
                    if(m.id==9023||m.id==9024||m.id>=9028){
                        box(side*1.35,1.99,0,2.7,.12,1,c);
                        box(side*2.15,1.53,0,.09,.92,.09,0x483524);
                    }
                    box(side*.48,.6,.54,.11,.84,.12,0x555559);
                    box(side*.48,.24,.54,.18,.48,.48,0x262528);
                }
                if(!bomber)engine(m,0,1.02,nose,frame,c);
            }else{
                box(0,.88,0,2.12,.62,m.tank()?4.42:3.58,c);
                if(m.tank()){
                    for(int side:new int[]{-1,1})box(1.05*side,.5,0,.68,1,4.6,0x343936);
                    box(0,1.5,0,2.55,.65,4.33,c);
                    box(0,2.24,0,1.7,.88,1.86,c);
                    box(0,2.42,1.97,.24,.24,2.45,c);
                }else{
                    for(int[] pt:m.parts)box(pt[0]/16.,.51,pt[2]/16.,.5,1.02,1.02,0x21232a);
                    box(0,1.52,.68,1.93,.7,.09,0x85b2bd);
                    box(0,1.38,-1.23,1.9,.45,.44,c);
                    for(int side:new int[]{-1,1})box(.74*side,.92,1.8,.29,.28,.08,0xffde90);
                }
            }
            glPopMatrix();glPopAttrib();
        }
    }
}
