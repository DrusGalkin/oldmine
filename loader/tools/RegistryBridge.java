import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

/** javac cannot refer to default-package ur from the named FML package.
 * Generate just our own forwarding method at build time, never rewrite a mod. */
public final class RegistryBridge implements Opcodes {
    public static void main(String[] args) throws Exception {
        String base = "net/minecraftforge/event/", player = base+"entity/player/PlayerEvent";
        event(args[0],base+"entity/EntityEvent",base+"Event","","entity:Llq;");
        event(args[0],base+"entity/living/LivingEvent",base+"entity/EntityEvent","Llq;","entityLiving:Lmd;");
        event(args[0],player,base+"entity/living/LivingEvent","Lmd;","entityPlayer:Lqx;");
        event(args[0],base+"entity/player/BonemealEvent",player,"Lqx;","world:Lyc;","ID:I","X:I","Y:I","Z:I");
        event(args[0],base+"entity/player/UseHoeEvent",player,"Lqx;","current:Lur;","world:Lyc;","x:I","y:I","z:I");
        event(args[0],base+"entity/player/FillBucketEvent",player,"Lqx;","current:Lur;","world:Lyc;","target:Laoh;");
        event(args[0],base+"entity/player/ArrowNockEvent",player,"Lqx;","result:Lur;");
        event(args[0],base+"entity/player/ArrowLooseEvent",player,"Lqx;","bow:Lur;","charge:I");
        String sound = "net/minecraftforge/client/event/sound/";
        event(args[0],sound+"SoundEvent",base+"Event","");
        event(args[0],sound+"SoundLoadEvent",sound+"SoundEvent","","manager:Lbev;");
        String side = "(Lnet/minecraftforge/common/ForgeDirection;)I";
        contract(args[0], "net/minecraftforge/common/IPlantable",
                "getPlantType (Lyc;III)Lnet/minecraftforge/common/EnumPlantType;",
                "getPlantID (Lyc;III)I","getPlantMetadata (Lyc;III)I");
        contract(args[0], "net/minecraftforge/common/IShearable",
                "isShearable (Lur;Lyc;III)Z", "onSheared (Lur;Lyc;IIII)Ljava/util/ArrayList;");
        contract(args[0], "net/minecraftforge/common/ISidedInventory",
                "getStartInventorySide " + side, "getSizeInventorySide " + side);
        String itemType = "Lnet/minecraftforge/client/IItemRenderer$ItemRenderType;";
        contract(args[0], "net/minecraftforge/client/ItemRenderCallbacks",
                "handleRenderType (Lur;" + itemType + ")Z",
                "shouldUseRenderHelper (" + itemType + "Lur;Lnet/minecraftforge/client/IItemRenderer$ItemRendererHelper;)Z",
                "renderItem (" + itemType + "Lur;[Ljava/lang/Object;)V");
        contract(args[0], "cpw/mods/fml/client/registry/ISimpleBlockRenderingHandler",
                "renderInventoryBlock (Lamq;IILbbb;)V","renderWorldBlock (Lym;IIILamq;ILbbb;)Z",
                "shouldRender3DInInventory ()Z","getRenderId ()I");
        contract(args[0], "cpw/mods/fml/common/ICraftingHandler",
                "onCrafting (Lqx;Lur;Lla;)V", "onSmelting (Lqx;Lur;)V");
        contract(args[0], "cpw/mods/fml/common/IFuelHandler","getBurnTime (Lur;)I");
        contract(args[0], "cpw/mods/fml/common/IPlayerTracker","onPlayerLogin (Lqx;)V",
                "onPlayerLogout (Lqx;)V","onPlayerChangedDimension (Lqx;)V","onPlayerRespawn (Lqx;)V");
        contract(args[0], "cpw/mods/fml/common/network/IPacketHandler",
                "onPacketData (Lce;Ldi;Lcpw/mods/fml/common/network/Player;)V");
        contract(args[0], "cpw/mods/fml/common/network/IGuiHandler",
                "getServerGuiElement (ILqx;Lyc;III)Ljava/lang/Object;",
                "getClientGuiElement (ILqx;Lyc;III)Ljava/lang/Object;");
        generate(args[0], "net/minecraftforge/client/MinecraftForgeClient",
                "ForgeCatalog preloadTexture (Ljava/lang/String;)V",
                "ForgeCatalog registerItemRenderer (ILnet/minecraftforge/client/IItemRenderer;)V");
        generate(args[0], "cpw/mods/fml/client/registry/ClientRegistry",
                "ForgeCatalog registerTileEntity (Ljava/lang/Class;Ljava/lang/String;Lbdx;)V");
        event(args[0],"net/minecraft/client/Minecraft","LegacyClient","");
        event(args[0],"cpw/mods/fml/client/TextureFXManager","TextureService","");
        event(args[0],"net/minecraftforge/common/AchievementPage","java/lang/Object","",
                "name:Ljava/lang/String;","achievements:[Ljg;");
        String liquids="net/minecraftforge/liquids/";
        event(args[0],liquids+"LiquidStack","java/lang/Object","","block:Lamq;","amount:I");
        event(args[0],liquids+"LiquidContainerData","java/lang/Object","",
                "stillLiquid:L"+liquids+"LiquidStack;","filled:Lur;","container:Lur;");
        generate(args[0],liquids+"LiquidContainerRegistry",
                "ForgeCatalog registerLiquid (L"+liquids+"LiquidContainerData;)V");
        generate(args[0], "cpw/mods/fml/client/registry/RenderingRegistry",
                "ForgeRegistry addNewArmourRendererPrefix (Ljava/lang/String;)I",
                "ForgeRegistry registerEntityRenderingHandler (Ljava/lang/Class;Lbbv;)V");
        contract(args[0], "cpw/mods/fml/common/IWorldGenerator", "generate (Ljava/util/Random;IILyc;Lzw;Lzw;)V");
        contract(args[0], "net/minecraftforge/common/IArmorTextureProvider",
                "getArmorTextureFile (Lur;)Ljava/lang/String;");
        contract(args[0], "net/minecraftforge/common/ArmorCallbacks",
                "getProperties (Lmd;Lur;Llh;DI)Lnet/minecraftforge/common/ISpecialArmor$ArmorProperties;",
                "getArmorDisplay (Lqx;Lur;I)I", "damageArmor (Lmd;Lur;Llh;II)V");
        registries(args[0]);
    }

    // Generate event constructors whose signatures refer to obfuscated default-package types.
    private static void event(String root,String name,String parent,String superArg,String... fields) throws Exception {
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        writer.visit(V1_7,ACC_PUBLIC|ACC_SUPER,name,null,parent,null);
        boolean playerEvent = parent.endsWith("/PlayerEvent");
        if (name.endsWith("/FillBucketEvent")) writer.visitField(ACC_PUBLIC,"result","Lur;",null,null).visitEnd();
        StringBuilder args = new StringBuilder(playerEvent ? "(Lqx;" : "(");
        for (String field : fields) {
            String[] parts = field.split(":");
            writer.visitField(ACC_PUBLIC,parts[0],parts[1],null,null).visitEnd();
            args.append(parts[1]);
        }
        MethodVisitor init = writer.visitMethod(ACC_PUBLIC,"<init>",args.append(")V").toString(),null,null);
        init.visitCode();
        init.visitVarInsn(ALOAD,0);
        if (!superArg.isEmpty()) init.visitVarInsn(ALOAD,1);
        init.visitMethodInsn(INVOKESPECIAL,parent,"<init>","("+superArg+")V");
        int index=playerEvent ? 2 : 1;
        for (String field : fields) {
            String[] parts=field.split(":");
            init.visitVarInsn(ALOAD,0);
            init.visitVarInsn(Type.getType(parts[1]).getOpcode(ILOAD),index++);
            init.visitFieldInsn(PUTFIELD,name,parts[0],parts[1]);
        }
        init.visitInsn(RETURN);
        init.visitMaxs(0,0);
        init.visitEnd();
        if (name.endsWith("/TextureFXManager")) {
            String self="L"+name+";";
            writer.visitField(ACC_PRIVATE|ACC_STATIC|ACC_FINAL,"manager",self,null,null).visitEnd();
            MethodVisitor create=writer.visitMethod(ACC_STATIC,"<clinit>","()V",null,null);
            create.visitCode();
            create.visitTypeInsn(NEW,name);
            create.visitInsn(DUP);
            create.visitMethodInsn(INVOKESPECIAL,name,"<init>","()V");
            create.visitFieldInsn(PUTSTATIC,name,"manager",self);
            create.visitInsn(RETURN);
            create.visitMaxs(0,0);
            create.visitEnd();
            MethodVisitor get=writer.visitMethod(ACC_PUBLIC|ACC_STATIC,"instance","()"+self,null,null);
            get.visitCode();
            get.visitFieldInsn(GETSTATIC,name,"manager",self);
            get.visitInsn(ARETURN);
            get.visitMaxs(0,0);
            get.visitEnd();
        }
        if (name.endsWith("/AchievementPage")) {
            String desc="(L"+name+";)V";
            MethodVisitor register=writer.visitMethod(ACC_PUBLIC|ACC_STATIC,"registerAchievementPage",desc,null,null);
            register.visitCode();
            register.visitVarInsn(ALOAD,0);
            register.visitMethodInsn(INVOKESTATIC,"ForgeCatalog","registerAchievementPage",desc);
            register.visitInsn(RETURN);
            register.visitMaxs(0,0);
            register.visitEnd();
        }
        writer.visitEnd();
        Path file=Paths.get(root,name+".class");
        Files.createDirectories(file.getParent());
        Files.write(file,writer.toByteArray());
    }

    private static void contract(String root, String iface, String... methods) throws Exception {
        ClassWriter generator = new ClassWriter(0);
        String[] parents = iface.endsWith("/ISidedInventory") ? new String[]{"la"} : null;
        generator.visit(V1_7, ACC_PUBLIC | ACC_ABSTRACT | ACC_INTERFACE, iface, null, "java/lang/Object", parents);
        for (String method : methods) {
            String[] parts = method.split(" ");
            generator.visitMethod(ACC_PUBLIC | ACC_ABSTRACT, parts[0], parts[1], null, null).visitEnd();
        }
        generator.visitEnd();
        Path out = Paths.get(root, iface + ".class");
        Files.createDirectories(out.getParent());
        Files.write(out, generator.toByteArray());
    }

    private static void registries(String root) throws Exception {
        generate(root, "net/minecraftforge/common/DimensionManager",
            "ForgeDimensions registerProviderType (ILjava/lang/Class;Z)Z",
            "ForgeDimensions registerDimension (II)V",
            "ForgeDimensions getProviderType (I)I",
            "ForgeDimensions shouldLoadSpawn (I)Z",
            "ForgeDimensions createProviderFor (I)Laaq;");
        generate(root, "EntityRegistry",
                "ForgeCatalog registerGlobalEntityID (Ljava/lang/Class;Ljava/lang/String;III)V",
                "ForgeCatalog addSpawn (Ljava/lang/Class;IIILme;[Lyy;)V",
                "ForgeRegistry registerModEntity (Ljava/lang/Class;Ljava/lang/String;ILjava/lang/Object;IIZ)V");
        generate(root, "GameRegistry",
                "ForgeCatalog registerTileEntity (Ljava/lang/Class;Ljava/lang/String;)V",
                "ForgeCatalog registerBlock (Lamq;Ljava/lang/Class;Ljava/lang/String;)V",
                "ForgeDimensions addBiome (Lyy;)V",
                "ForgeRegistry registerCraftingHandler (Lcpw/mods/fml/common/ICraftingHandler;)V",
                "ForgeRegistry registerWorldGenerator (Lcpw/mods/fml/common/IWorldGenerator;)V",
                "AlphaRecipes addRecipe (Lur;[Ljava/lang/Object;)V",
                "AlphaRecipes addShapelessRecipe (Lur;[Ljava/lang/Object;)V",
                "AlphaRecipes addSmelting (ILur;F)V",
                "ForgeRegistry registerItem (Lup;Ljava/lang/String;)V",
                "ForgeRegistry registerBlock (Lamq;)V",
                "ForgeRegistry registerBlock (Lamq;Ljava/lang/String;)V");
        generate(root, "NameBridge", "ForgeRegistry addName (Ljava/lang/Object;Ljava/lang/String;)V");
        generate(root, "net/minecraftforge/common/EnumHelper",
                "ForgeRegistry addToolMaterial (Ljava/lang/String;IIFII)Luq;",
                "ForgeRegistry addArmorMaterial (Ljava/lang/String;I[II)Lsv;");
    }

    private static void generate(String root, String registry, String... signatures) throws Exception {
        String name = registry.contains("/") ? registry : "cpw/mods/fml/common/registry/" + registry;
        ClassWriter writer = new ClassWriter(0);
        writer.visit(V1_7, ACC_PUBLIC | ACC_FINAL | ACC_SUPER, name, null, "java/lang/Object", null);
        for (String signature : signatures) {
            String[] parts = signature.split(" ");
            String desc = parts[2];
            int flags = ACC_PUBLIC | ACC_STATIC;
            if (desc.endsWith("[Ljava/lang/Object;)V")) flags |= ACC_VARARGS;
            MethodVisitor method = writer.visitMethod(flags, parts[1], desc, null, null);
            method.visitCode();
            int slot = 0;
            for (Type type : Type.getArgumentTypes(desc)) {
                method.visitVarInsn(type.getOpcode(ILOAD), slot);
                slot += type.getSize();
            }
            method.visitMethodInsn(INVOKESTATIC, parts[0], parts[1], desc);
            method.visitInsn(Type.getReturnType(desc).getOpcode(IRETURN));
            method.visitMaxs(slot, slot);
            method.visitEnd();
        }
        writer.visitEnd();
        Path file = Paths.get(root, name + ".class");
        Files.createDirectories(file.getParent());
        Files.write(file, writer.toByteArray());
    }
}
