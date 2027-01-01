public class su extends up {
    final sv armor;
    final int slot, renderer;
    public su(int index, sv material, int render, int part) {
        super(index);
        gear = AlphaContent.Gear.ARMOR;
        armor = material;
        slot = part;
        renderer = render;
        ck = 1;
        e(material.a(part));
    }
}
