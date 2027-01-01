import java.util.*;

/** Import only playable objects from the pinned DivineRPG Init and its unmodified recipe list. */
public final class RealmiteImport {
    public static void install(Class<?> mod) throws Exception {
        String[] keys={"realmiteIngot","realmiteSword","realmitePickaxe","realmiteAxe","realmiteShovel",
                "realmiteHead","realmiteBody","realmiteLegs","realmiteBoots","icicleBow","fruitCake"};
        int[] tiles={224,225,226,227,228,230,231,232,233,new ev(261,1).b(),new ev(260,1).b()};
        int[] outputs=new int[10];
        for (int i=0;i<keys.length;i++) {
            up item=(up)mod.getField(keys[i]).get(null);
            if (i<9) outputs[i]=item.cj;
            ForgeRegistry.registerItemAtTile(item,keys[i],tiles[i]);
        }
        amq ore=(amq)mod.getField("realmiteore").get(null);
        amq metal=(amq)mod.getField("realmite").get(null);
        ForgeRegistry.registerBlockAtTile(ore,"realmiteore",164);
        ForgeRegistry.registerBlockAtTile(metal,"realmite",ly.n[42].bb);
        outputs[9]=metal.cm;
        wn.a().begin(outputs);
        boolean commit=false;
        try {
            Class.forName("xolova.blued00r.divinerpg.misc.ModRecipes",true,mod.getClassLoader())
                    .getMethod("init").invoke(null);
            commit=true;
        } finally { wn.a().finish(commit); }
    }
}
