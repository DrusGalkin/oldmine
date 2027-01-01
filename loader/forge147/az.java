/** Default dispenser behavior: drop one item in front of the supplied face. */
public class az implements bb {
    public final ur a(ax source,ur stack) { return b(source,stack); }
    protected ur b(ax source,ur stack) {
        if (stack.a<=0) return stack;
        if (stack.d!=null) throw new UnsupportedOperationException("Tagged drops");
        net.minecraftforge.common.ForgeDirection face=net.minecraftforge.common.ForgeDirection.getOrientation(source.h()&7);
        yc world=source.k();
        px drop=new px(world,source.a()+face.offsetX*.7,source.b()+face.offsetY*.7,
                source.c()+face.offsetZ*.7,new ur(stack.c,1,stack.j()));
        if (world.d(drop)) stack.a--;
        return stack;
    }
}
