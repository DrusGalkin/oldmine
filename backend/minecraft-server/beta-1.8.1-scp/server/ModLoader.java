// Server-only adapter for the registration calls in SCPBeta, FlanBeta and IC2.
public final class ModLoader {
    public static void AddName(Object o,String name){}
    public static void AddRecipe(ul stack,Object... recipe){ef.a().a(stack,recipe);}
    public static int getUniqueBlockModelID(BaseMod m,boolean inventory){return 100;}
    public static void SetInGameHook(BaseMod m,boolean enabled,boolean clock){}
    public static void SetInGUIHook(BaseMod m,boolean enabled,boolean clock){}
    public static void RegisterTileEntity(Class<? extends ij> type,String name){try{java.lang.reflect.Method method=ij.class.getDeclaredMethod("a",Class.class,String.class);method.setAccessible(true);method.invoke(null,type,name);}catch(Exception e){throw new IllegalStateException(e);}}
    public static void RegisterBlock(lr block,Class<? extends qi> type){try{type.getConstructor(int.class).newInstance(block.bA-256);}catch(Exception e){throw new IllegalStateException(e);}}
    public static void RegisterBlock(lr block){new qi(block.bA-256);}
    private static int nextEntity=3000;
    public static int getUniqueEntityId(){return nextEntity++;}
    public static void AddSmelting(int id,ul result){cx.a().a(id,result);}
    public static void AddShapelessRecipe(ul stack,Object... recipe){ef.a().b(stack,recipe);}
    public static void RegisterEntityID(Class<?> type,String name,int id){
        try {
            java.lang.reflect.Method register=um.class.getDeclaredMethod("a",Class.class,String.class,int.class);
            register.setAccessible(true);
            register.invoke(null,type,name,id);
        } catch(Exception e){throw new IllegalStateException(e);}
    }
    public static void TakenFromCrafting(sz player,ul result,gl grid){}
    public static void TakenFromFurnace(sz player,ul result){}
    public static boolean DispenseEntity(rv w,double x,double y,double z,int dx,int dz,ul stack){
        return Industrial.mod!=null&&Industrial.mod.DispenseEntity(w,x,y,z,dx,dz,stack);
    }
    public static void OnItemPickup(sz player,ul stack){}
    public static int AddArmor(String name){return 0;}
    public static int AddAllFuel(int id,int meta){return mod_IC2.AddFuelCommon(id,meta);}
    public static java.util.logging.Logger getLogger(){return java.util.logging.Logger.getLogger("SCPNet");}
    public static Object getPrivateValue(Class<?> type,Object target,int index)throws Exception{
        java.lang.reflect.Field field=type.getDeclaredFields()[index];
        field.setAccessible(true);return field.get(target);
    }
    public static void PopulateChunk(bf provider,int x,int z,rv world){
        if(Industrial.mod==null||world.s()==173096L)return;
        java.util.Random random=new java.util.Random(world.s());
        long a=random.nextLong()/2*2+1,b=random.nextLong()/2*2+1;
        random.setSeed((a*x+b*z)^world.s());
        Industrial.mod.GenerateSurface(world,random,x*16,z*16);
    }
}
