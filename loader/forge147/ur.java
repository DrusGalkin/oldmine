/** Binary name of ItemStack in the production 1.4.7 client. */
public final class ur {
    public int a, c;
    public bq d;
    public bq b(bq data) {
        data.a("id",(short)c);
        data.a("Count",(byte)a);
        data.a("Damage",(short)damage);
        if (d!=null) data.a("tag",d);
        return data;
    }
    public static ur a(bq data) {
        ur stack=new ur(data.d("id"),data.c("Count"),data.d("Damage"));
        if (data.b("tag")) stack.d=data.l("tag");
        return stack;
    }
    public void d(bq tag) { d=tag; }
    public bq p() { return d; }
    int damage;
    private up item;
    public ur(up item) { this(item, 1, 0); }
    public ur(up item, int count) { this(item, count, 0); }
    public ur(up item, int count, int damage) { this(item.cj, count, damage); this.item = item; }
    public ur(amq block) { this(block, 1, 0); }
    public ur(amq block, int count) { this(block, count, 0); }
    public ur(amq block, int count, int damage) { this(block.cm, count, damage); }

    public static boolean b(ur left,ur right) {
        if (left==null || right==null) return left==right;
        if (left.d!=null || right.d!=null) throw new UnsupportedOperationException("Tagged stack comparison");
        return left.a==right.a && left.c==right.c && left.damage==right.damage;
    }
    public int i() { return damage; }
    public int j() { return damage; }
    public int d() { return item==null ? 64 : item.k(); }
    public boolean a(ur other) { return other!=null && c==other.c && damage==other.damage; }
    public ur l() {
        ur copy=new ur(c,a,damage);
        copy.item=item;
        if (d!=null) copy.d=(bq)d.b();
        return copy;
    }
    public ur a(int amount) {
        if (amount<=0 || amount>a) throw new IllegalArgumentException("Invalid split "+amount);
        ur copy=l();
        copy.a=amount;
        a-=amount;
        return copy;
    }
    public int k() { return item == null ? 0 : item.m(); }
    public int m() { return item instanceof tb ? ((tb)item).c_(this) : 0; }
    public void a(int wear, md entity) {
        if (k() <= 0 || a <= 0) return;
        damage += wear;
        if (damage > k()) {
            a--;
            damage = 0;
        }
    }

    public ur(int id, int count, int damage) {
        this.c = id;
        if (id >= 256 && id < up.e.length) item = up.e[id];
        this.a = count;
        this.damage = damage;
    }
}
