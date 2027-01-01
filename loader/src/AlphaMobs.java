import java.lang.reflect.*;
import java.util.*;
import org.objectweb.asm.*;

/** Alpha's entity save format looks up a stable name by exact runtime class. */
public final class AlphaMobs extends ClassLoader implements Opcodes {
    public interface Factory { Actor create(cn world,ge entity) throws Exception; }
    public interface Model { void draw(Object actor,float phase,float stride,float time,float yaw,float pitch,float scale); }
    public static final class Actor {
        final Object handle;
        final int health, damage;
        final String skin;
        public Actor(Object handle, int health, int damage, String skin) {
            if (health < 1 || health > Short.MAX_VALUE || damage < 0 || damage > Short.MAX_VALUE)
                throw new IllegalArgumentException("Invalid entity stats");
            this.handle=handle; this.health=health; this.damage=damage; this.skin=skin;
        }
    }
    public interface Living { Actor actor(); }
    private static final AlphaMobs loader = new AlphaMobs();
    private static final Map<Class<?>, Factory> factories = new HashMap<>();

    private AlphaMobs() { super(AlphaMobs.class.getClassLoader()); }

    public static class Sheep extends bo implements Living {
        private final Actor actor;
        public Actor actor() { return actor; }
        public Sheep(cn world) throws Exception {
            super(world);
            actor = factories.get(getClass()).create(world,this);
            E = actor.health;
            if (actor.skin != null) u = actor.skin;
        }
    }
    public static class Hostile extends dq implements Living {
        private final Actor actor;
        public Actor actor() { return actor; }
        public Hostile(cn world) throws Exception {
            super(world);
            actor = factories.get(getClass()).create(world,this);
            E = actor.health;
            e = actor.damage;
            u = actor.skin == null ? "/mob/zombie.png" : actor.skin;
        }
    }

    static final class WrappedModel extends fo {
        final Model model;
        Actor current;
        WrappedModel(Model model) { this.model=model; }
        @Override public void b(float phase,float stride,float time,float yaw,float pitch,float scale) {
            model.draw(current.handle,phase,stride,time,yaw,pitch,scale);
        }
    }
    static final class Renderer extends dn {
        final WrappedModel model;
        Renderer(WrappedModel model,float shadow) { super(model,shadow); this.model=model; }
        @Override public void a(ge mob,double x,double y,double z,float yaw,float tick) {
            model.current = ((Living)mob).actor();
            try { super.a(mob,x,y,z,yaw,tick); }
            finally { model.current = null; }
        }
    }
    @SuppressWarnings("unchecked")
    public static void render(Class<?> type, float shadow, Model callback) throws Exception {
        Field field = kx.class.getDeclaredField("o");
        field.setAccessible(true);
        Renderer renderer = new Renderer(new WrappedModel(callback),shadow);
        renderer.a(kx.a);
        ((Map<Class<?>,ak>)field.get(kx.a)).put(type,renderer);
    }

    private static Map<?,?> registry(String key) throws Exception {
        Field field = ew.class.getDeclaredField(key);
        field.setAccessible(true);
        return (Map<?,?>) field.get(null);
    }

    public static Class<?> register(String name, int local, boolean hostile, Factory factory) throws Exception {
        int id = 160;
        Map<?,?> ids = registry("c");
        while (id < 240 && ids.containsKey(id)) id++;
        String key = AlphaContent.mob(name, local, id);
        if (id == 240 || registry("a").containsKey(key)) throw new IllegalArgumentException("Occupied entity " + key);
        String base = hostile ? "Hostile" : "Sheep";
        Class<?> entity = loader.subtype("OldMine" + base + id, "AlphaMobs$" + base);
        factories.put(entity, factory);
        Method register = ew.class.getDeclaredMethod("a", Class.class, String.class, int.class);
        register.setAccessible(true);
        register.invoke(null, entity, key, id);
        return entity;
    }

    private Class<?> subtype(String name,String parent) {
        ClassWriter writer = new ClassWriter(0);
        writer.visit(V1_7, ACC_PUBLIC | ACC_FINAL | ACC_SUPER, name, null, parent, null);
        MethodVisitor init = writer.visitMethod(ACC_PUBLIC, "<init>", "(Lcn;)V", null, null);
        init.visitCode();
        init.visitVarInsn(ALOAD, 0);
        init.visitVarInsn(ALOAD, 1);
        init.visitMethodInsn(INVOKESPECIAL, parent, "<init>", "(Lcn;)V");
        init.visitInsn(RETURN);
        init.visitMaxs(2, 2);
        init.visitEnd();
        writer.visitEnd();
        byte[] bytes = writer.toByteArray();
        return defineClass(name, bytes, 0, bytes.length);
    }
}
