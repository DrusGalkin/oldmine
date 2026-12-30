// Server-only adapter for the registration calls in SCPBeta 0.18.
public final class ModLoader {
    public static void AddName(Object o,String name){}
    public static void AddRecipe(ul stack,Object... recipe){}
    public static int getUniqueBlockModelID(BaseMod m,boolean inventory){return 100;}
    public static void SetInGameHook(BaseMod m,boolean enabled,boolean clock){}
    public static void SetInGUIHook(BaseMod m,boolean enabled,boolean clock){}
    public static void RegisterTileEntity(Class<? extends ij> type,String name){try{java.lang.reflect.Method method=ij.class.getDeclaredMethod("a",Class.class,String.class);method.setAccessible(true);method.invoke(null,type,name);}catch(Exception e){throw new IllegalStateException(e);}}
    public static void RegisterBlock(lr block,Class<? extends qi> type){try{type.getConstructor(int.class).newInstance(block.bA-256);}catch(Exception e){throw new IllegalStateException(e);}}
    public static void RegisterBlock(lr block){new qi(block.bA-256);}
    private static int nextEntity=3000;
    public static int getUniqueEntityId(){return nextEntity++;}
    public static void AddSmelting(int id,ul result){}
    public static void AddShapelessRecipe(ul stack,Object... recipe){}
    public static void RegisterEntityID(Class<?> type,String name,int id){
        try {
            java.lang.reflect.Method register=um.class.getDeclaredMethod("a",Class.class,String.class,int.class);
            register.setAccessible(true);
            register.invoke(null,type,name,id);
        } catch(Exception e){throw new IllegalStateException(e);}
    }
    public static void PopulateChunk(bf provider,int x,int z,rv world){}
}
