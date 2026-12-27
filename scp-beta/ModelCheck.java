import org.lwjgl.opengl.*;
public class ModelCheck {
 public static void main(String[] args)throws Exception{
    Display.setTitle("SCP model test"); Display.setDisplayMode(new DisplayMode(128,128));Display.create();
    try {
      
      SCPMobs.Model model=new SCPMobs.Model();
      int count=0;
      for(SCPMobs.Kind kind:SCPMobs.kinds){
        SCPMobs.Creature c=new SCPMobs.Creature(null,kind);
        c.c(10,65,10,180,0);
        xb tag=new xb();
        c.b(tag);
        SCPMobs.Creature copy=new SCPMobs.Creature(null);
        copy.a(tag);
        if(c.type!=copy.type||c.bz!=copy.bz)throw new Error(kind.toString());
        model.a(copy,1,.5F,0,0,0,.0625F);
        if(kind==SCPMobs.Kind.REPTILE){
            int moving=0;
            for(SCPMobs.Part part:model.shapes.get("682")){
                float angle=part.box.f,turn=part.box.g;
                part.reptile(-1,5,1,5,25,10);
                if(angle!=part.box.f||turn!=part.box.g)moving++;
            }
            if(moving<24)throw new Error("reptile animation "+moving);
            System.out.println("682 moving parts "+moving);
        }
        if(kind==SCPMobs.Kind.SHY){copy.rage=-45;model.a(copy,1,.5F,0,0,0,.0625F);copy.rage=5; model.a(copy,1,.5F,0,0,0,.0625F);}
        if(GL11.glGetError()!=0)throw new Error(kind.toString());
        count++;
      }
      System.out.println("NBT and OpenGL OK: "+count+" types, "+model.shapes.size()+" shapes");
    }finally{Display.destroy();}
 }
}
