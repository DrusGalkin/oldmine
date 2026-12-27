public class mod_SCPCheck extends BaseMod {
 public String Version(){return "smoke";}
 public void ModsLoaded(){
  try{
   if(javax.imageio.ImageIO.read(lr.class.getResource("/scp_beta.png")).getWidth()!=256)throw new Error();
   for(int id:new int[]{191,192,193,194,195,196,200,201,202,203,8274,8275,8276,8277})
    if(sv.f[id]==null || id<256 && !(lr.m[id] instanceof forge.ITextureProvider))throw new Error("Missing "+id);
   for(int[][] table:mod_SCPBeta.recipes)for(int[] row:table)
    if(sv.f[row[0]]==null || sv.f[row[1]]==null)throw new Error("Unsupported "+row[0]+" -> "+row[1]);
   java.lang.reflect.Field field=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
   field.setAccessible(true);
   qs dummy=(qs)((sun.misc.Unsafe)field.get(null)).allocateInstance(qs.class);
   dummy.as=new ui(dummy);
   li creative=new li(dummy);
   TMIConfig config=TMIConfig.getInstance();
   net.minecraft.client.Minecraft mc=TMIUtils.getMinecraft();
   rv previous=mc.f;
   try { mc.f=(rv)((sun.misc.Unsafe)field.get(null)).allocateInstance(rv.class); TMIUtils.loadItems(config); } finally { mc.f=previous; }
   mod_SCPBeta.promote(creative.a,false);
   creative.a(0F);
   mod_SCPBeta.promote(config.getItems(),true);
   field=on.class.getDeclaredField("f");field.setAccessible(true);jf slots=(jf)field.get(null);
   for(int i=0;i<mod_SCPBeta.catalog.length;i++){
       ul shown=i<72?slots.d_(i):(ul)creative.a.get(i), tmi=config.getItems().get(i);
       if(shown==null||shown.c!=mod_SCPBeta.catalog[i]||shown.c!=tmi.c)throw new Error("Slot "+i);
       System.out.println("SCP slot "+i+" "+shown.c+" "+TMIUtils.itemDisplayName(tmi));
   }
   System.out.println("SCP CHECK OK");
  }catch(Throwable e){e.printStackTrace();}
 }
}
