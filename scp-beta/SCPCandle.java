import java.util.Random;

final class SCPCandle extends mod_SCPBeta.Machine {
    SCPCandle(int id,int icon){
        super(id,icon);
        a(.25f,0,.25f,.75f,.625f,.75f);
        a(true);
    }
    public String getTextureFile(){return mod_SCPBeta.ATLAS;}
    public int d(){return SCPVendor.model;}
    public boolean a(){return false;}
    public boolean b(){return false;}
    // Old worlds may still contain the full fire block placed by 0.16.
    public void a(rv w,int x,int y,int z,Random rng){
        if(!w.I&&y<127&&w.a(x,y,z)==216&&w.a(x,y+1,z)==51)w.g(x,y+1,z,0);
    }
    public void b(rv w,int x,int y,int z,Random rng){
        double u=x+.5+(rng.nextFloat()-.5)*.032,v=z+.5+(rng.nextFloat()-.5)*.032;
        w.a("flame",u,y+.675,v,0,.001,0);
        if(rng.nextInt(4)==0)w.a("smoke",u,y+.79,v,0,.008,0);
    }
    static final class Mesh {
        final double x,y,z,unit;
        final xe t=xe.a;
        Mesh(double x,double y,double z,double scale){
            this.x=x;this.y=y;this.z=z;unit=scale/16;
        }
        void poster(int index){
            double u=(index==4?160:index*32)/256d,v=32/256d;
            t.a(1f,1f,1f);
            for(int sign:new int[]{1,-1}){
                for(int n=0;n<4;n++){
                    double i=(n==0||n==3?8:-8)*sign,j=7.6,h=n<2?0:16;
                    t.a(x+(i*co-j*si)*unit,y+h*unit,z+(i*si+j*co)*unit,u+(n==0||n==3?.0001:v-.0001),n<2?v-.0001:.0001);
                }
            }
        }
        void furniture(int id,int meta){
            int rotation=id==228?0:meta&3;
            co=new int[]{1,0,-1,0}[rotation];si=new int[]{0,1,0,-1}[rotation];
            if(id>=244&&id<=248){poster(id-244);return;}
            if(id==213||id==249){
                int screen=id==213?0x90d6db:(meta&4)==0?0xfa7951:0x96ed89;
                box(-6,-6,6,5,0,3,0x535456);box(-5,-2,5,5,3,5,0x393a3b);
                box(-6,-4,6,6,5,15,0x9d9a89);box(-5,-4.2,5,-4,6,14,0x181e23);
                box(-4,-4.3,4,-4.2,7,13,0x25383d);
                for(int i=0;i<3;i++)box(-3,-4.4,2-i,-4.3,11-i,11.4-i,screen);
                box(3,-6.1,5,-6,1,2,screen);box(-4,-6.1,1,-6,1,1.6,0x161414);
            }else if(id==218){
                layer(3,0,1,0x33231b);layer(4,1,2,0xd78c3a);layer(3.4,2,5,0xaf6828);
                layer(2.8,5,7,0xf2ab4e);layer(2.5,7,7.6,0xffd072);
                for(int i:new int[]{-2,1})box(i,-.5,i+1,.5,7.6,10,0x62371b);
                box(-2,-.5,2,.5,9.5,10.5,0xcd8944);
            }else if(id==219||id==220){
                int white=0xe7e6da;
                box(-4,-3,4,5,0,5,white);box(-5,-5,5,5,5,8,white);
                box(-6,-6,6,5,8,9,0xfffdf3);box(-4,-4,4,3,9,9.1,id==219?0x40302b:0x629ba8);
                box(-6,4,6,7,5,14,white);box(-6.3,3.8,6.3,7.2,14,15,0xfffdf3);
                box(3,3.7,5,4,12,13,0x999999);
            }else if(id==228){
                int top=meta==15?15:6+meta/2;
                layer(4,0,top,0x508837);
                for(int i:new int[]{-3,0,3}){
                    box(i-1,-4.3,i+1,4.3,0,top,0x7ca647);
                    box(-4.3,i-1,4.3,i+1,0,top,0x7ca647);
                }
                for(int i=2;i<top;i+=4){box(-.4,-5,.4,5,i,i+.7,0xf1db9e);box(-5,-.4,5,.4,i,i+.7,0xf1db9e);}
                if(meta==15){layer(2.2,15,15.6,0xc93232);layer(1,15.6,16,0xffbd3f);}
            }else if(id>=232&&id<=238){
                int color=new int[]{0x979797,0xbc8e52,0x494950,0xe9e9eb,0xe9e9eb,0xbc8e52,0x979797}[id-232];
                int h=id<=235?12:6,r=id<=235?8:6;
                for(int i:new int[]{-1,1})for(int j:new int[]{-1,1}){
                    int a=i*(r-2),b=j*(r-2);
                    box(a-1,b-1,a+1,b+1,0,h,color);
                }
                layer(r,h,h+2,color);
                if(id==233&&(meta&4)!=0){
                    layer(2.4,14,17,0x964f34);layer(2.8,17,18,0xc96b42);layer(1.9,18,18.1,0x4c3021);
                    layer(.4,18,21,0x4f8130);layer(1.7,21,22.5,0xf5c63a);
                }
                if(id>235){
                    for(int i:new int[]{-6,4})box(i,4,i+2,6,8,16,color);
                    box(-4,4,4,6,12,16,color);
                }
            }else if(id>=239&&id<=243){
                int color=new int[]{0xa7acbc,0xc8955b,0x845431,0xe5cc8d,0xaf6341}[id-239];
                layer(8,0,2,color);layer(8,14,16,color);box(-8,6,8,8,2,14,color);
                for(int i:new int[]{-8,6})box(i,-8,i+2,6,2,14,color);
                if((meta&4)!=0){layer(3,2,8,0xf8e9bb);layer(3.1,4,5,0xcd5128);}
            }else if(id==252){
                for(int i=0;i<3;i++)box(-3+i,-2,1+i,2,2+i*4,5+i*4,0x89898b);
            }else if(id==253){
                layer(4,0,3,0xfc5012);layer(3,3,6,0xffa31a);layer(1.6,6,9,0xffcd39);
            }
        }
        int co=1,si=0;
        void vertex(double i,double h,double j){
            t.a(x+(i*co-j*si)*unit,y+h*unit,z+(i*si+j*co)*unit,248/256d,248/256d);
        }
        void tint(int rgb,float shade){
            t.a((rgb>>16)*shade/255,((rgb>>8)&255)*shade/255,(rgb&255)*shade/255);
        }
        void side(double a,double b,double c,double d,double lo,double hi){
            vertex(a,lo,b);vertex(c,lo,d);vertex(c,hi,d);vertex(a,hi,b);
        }
        void box(double a,double b,double c,double d,double lo,double hi,int rgb){
            tint(rgb,.84f);side(c,b,a,b,lo,hi);side(a,d,c,d,lo,hi);
            tint(rgb,.68f);side(a,b,a,d,lo,hi);side(c,d,c,b,lo,hi);
            tint(rgb,1);vertex(a,hi,b);vertex(a,hi,d);vertex(c,hi,d);vertex(c,hi,b);
            tint(rgb,.50f);vertex(a,lo,b);vertex(c,lo,b);vertex(c,lo,d);vertex(a,lo,d);
        }
        void layer(double r,double lo,double hi,int rgb){box(-r,-r,r,r,lo,hi,rgb);}
        void draw(){
            // Blackened brass foot, stem and raised lip.
            layer(3,0,.55,0x483126);
            layer(2.6,.55,.88,0xe6a652);
            layer(1.7,.88,1.55,0x906039);
            layer(3.4,1.55,2,0x70442a);
            layer(4,2,2.55,0xe8a54a);
            layer(3.6,2.55,2.67,0x835029);
            layer(2.7,2.67,2.85,0xf5c67a);
            layer(2,2.85,8.48,0xffe6ad);
            layer(2.08,8.48,9,0xfff3cf);
            // Wax runs down all four faces.
            box(-1.5,-2.16,-.74,-1.96,6.1,8.86,0xfff5dc);
            box(.35,-2.14,1.65,-1.96,7.63,8.89,0xfff5dc);
            box(-2.16,-1,-1.96,-.23,7.24,8.9,0xfff5dc);
            box(1.96,.28,2.16,1.11,5.87,8.85,0xfff5dc);
            box(-.23,1.96,.69,2.16,6.66,8.86,0xfff5dc);
            layer(1.33,9,9.08,0xffcb65);
            layer(.25,9.08,10.15,0x38251c);
            layer(.54,10.15,10.6,0xff6614);
            layer(.87,10.6,11.55,0xffae19);
            layer(.56,11.55,12.24,0xffd73c);
            box(-.17,-.28,.4,.28,12.24,12.85,0xff9622);
            box(-.34,-.9,.34,.9,10.5,11.36,0xfffbd0);
            box(-.9,-.34,.9,.34,10.5,11.36,0xfffbd0);
        }
    }
}
