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
        // Each mesh contains the body followed by one rotating group per propeller.
        static final class Mesh {
            final int first;
            final float base;
            final float[][] pivot;
            Mesh(int id)throws java.io.IOException{
                try(java.io.DataInputStream in=new java.io.DataInputStream(new java.io.BufferedInputStream(
                        FlanRide.class.getResourceAsStream("/flanbeta/rides/"+id+".mesh")))){
                    int count=in.readInt();
                    base=in.readFloat();
                    pivot=new float[count][3];
                    first=glGenLists(count);
                    for(int i=0;i<count;i++){
                        for(int j=0;j<3;j++)pivot[i][j]=in.readFloat();
                        float[] data=new float[in.readInt()*5];
                        for(int j=0;j<data.length;j++)data[j]=in.readFloat();
                        glNewList(first+i,GL_COMPILE);
                        glBegin(GL_QUADS);
                        for(int j=0;j<data.length;j+=5){
                            glTexCoord2f(data[j+3],data[j+4]);
                            glVertex3f(data[j],data[j+1],data[j+2]);
                        }
                        glEnd();glEndList();
                    }
                }
            }
        }
        final Mesh[] meshes=new Mesh[12];
        public void a(kj e,double x,double y,double z,float yaw,float frame){
            FlanRide ride=(FlanRide)e;
            int slot=ride.id-9022;
            try{
                if(meshes[slot]==null)meshes[slot]=new Mesh(ride.id);
            }catch(java.io.IOException ex){throw new IllegalStateException(ex);}
            Mesh mesh=meshes[slot];
            glPushAttrib(GL_ALL_ATTRIB_BITS);glPushMatrix();
            try{
                glTranslated(x,y+mesh.base/16,z);
                glRotatef((ride.plane()?90:-90)-yaw,0,1,0);
                glScalef(.0625f,.0625f,.0625f);
                glEnable(GL_TEXTURE_2D);glDisable(GL_LIGHTING);glDisable(GL_CULL_FACE);
                glEnable(GL_ALPHA_TEST);glAlphaFunc(GL_GREATER,.1f);
                glColor4f(1,1,1,1);
                glBindTexture(GL_TEXTURE_2D,ModLoader.getMinecraftInstance().p.b("/flanbeta/ride"+ride.id+".png"));
                glCallList(mesh.first);
                for(int i=1;i<mesh.pivot.length;i++){
                    float[] p=mesh.pivot[i];
                    glPushMatrix();glTranslatef(p[0],p[1],p[2]);
                    glRotatef(ride.i==null?0:(ride.V+frame)*50,1,0,0);
                    glCallList(mesh.first+i);glPopMatrix();
                }
            }finally{glPopMatrix();glPopAttrib();}
        }
    }
}
