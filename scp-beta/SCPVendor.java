// Both vending machines use 64x64 mirrored ModelBox skins.
final class SCPVendor extends mod_SCPBeta.Machine {
    static int model;
    SCPVendor(int id,int icon){super(id,icon);bounds(0);}
    public String getTextureFile(){return bA==211?"/scpb/019.png":bA==215?"/scpb/151.png":bA==225?"/scpb/294.png":"/scpb/261.png";}
    public int d(){return model;}
    public boolean a(){return false;}
    public boolean b(){return false;}
    void bounds(int turn){
        if(bA==211){
            float dx=(turn&1)==0?.36f:.19f;
            a(.5f-dx,0,dx-.05f,.5f+dx,1,1.05f-dx);return;
        }
        if(bA==215){
            if((turn&1)==0)a(0,0,.45f,1,1,.55f);else a(.45f,0,0,.55f,1,1);
            return;
        }
        float x=(turn&1)==0?6:5,z=11-x;
        a(.5f-x/16,0,.5f-z/16,.5f+x/16,bA==225?25/16f:1.5f,.5f+z/16);
    }
    public void a(adg w,int x,int y,int z){bounds(w.e(x,y,z));}
    public rp c(rv w,int x,int y,int z){
        a((adg)w,x,y,z);return super.c(w,x,y,z);
    }
    public void a(rv w,int x,int y,int z,wd who){
        w.f(x,y,z,(int)Math.floor(who.u/90F+.5F)&3);
    }
    static final class Mesh {
        final xe t=xe.a;
        final double x,y,z;
        final int c,s;
        Mesh(double x,double y,double z,int turn){
            this.x=x;this.y=y;this.z=z;
            c=new int[]{1,0,-1,0}[turn];s=new int[]{0,1,0,-1}[turn];
        }
        double scale=1,textureWidth=64;
        void vertex(double i,double h,double j,double u,double v){
            t.a(x+scale*(i*c-j*s)/16,y+scale*h/16,z+scale*(i*s+j*c)/16,u/textureWidth,v/64);
        }
        double top,front,cos,sin;
        void point(double i,double down,double depth,double u,double v){
            vertex(i,top-down*cos+depth*sin,front+down*sin+depth*cos,u,v);
        }
        void wall(int i,int j,int k,int l,int u,int v,int width,int h,float shade){
            t.a(shade,shade,shade);
            point(i,h,j,u+.01,v+h-.01);point(k,h,l,u+width-.01,v+h-.01);
            point(k,0,l,u+width-.01,v+.01);point(i,0,j,u+.01,v+.01);
        }
        void box(int u,int v,int width,int h,int depth,int y0,int z0,double angle){
            top=24-y0;front=z0;cos=Math.cos(angle);sin=Math.sin(angle);
            int i=width/2;
            wall(i,0,i-width,0,u+depth,v+depth,width,h,1f);
            wall(i-width,0,i-width,depth,u+depth+width,v+depth,depth,h,.81f);
            wall(i-width,depth,i,depth,u+2*depth+width,v+depth,width,h,.87f);
            wall(i,depth,i,0,u,v+depth,depth,h,.81f);
            u+=depth;
            t.a(1f,1f,1f);
            point(i,0,0,u+.01,v+depth-.01);point(i-width,0,0,u+width-.01,v+depth-.01);
            point(i-width,0,depth,u+width-.01,v+.01);point(i,0,depth,u+.01,v+.01);
            u+=width;
            t.a(.58f,.58f,.58f);
            point(i,h,depth,u+.01,v+.01);point(i-width,h,depth,u+width-.01,v+.01);
            point(i-width,h,0,u+width-.01,v+depth-.01);point(i,h,0,u+.01,v+depth-.01);
        }
        void draw(int id){
            if(id==211){
                scale=.59;
                box(9,39,14,16,8,8,-4,0);box(13,25,12,7,6,1,-3,0);
                box(1,7,14,2,1,-1,3,0);box(1,21,14,2,1,-1,-4,0);
                box(1,11,14,2,6,-1,-3,0);
            }else if(id==215){scale=.5;textureWidth=128;box(0,0,32,32,3,-8,-1,0);}
            else if(id==225){
                box(0,0,12,25,8,-1,-3,0);
                box(2,35,8,5,3,8,-3,-.418879);
                box(2,44,8,11,2,13,-5,0);
            }else box(0,0,12,24,10,0,-5,0);
        }
    }
}
