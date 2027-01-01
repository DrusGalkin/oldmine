import java.util.*;

/** In-memory compound with native serialization for Alpha-compatible values. */
public class bq extends cd {
    private final Map<String,Object> fields=new LinkedHashMap<>();
    public bq() { this(""); }
    public bq(String name) { super(name); }
    public byte a() { return 10; }
    public void a(String key,cd tag) { fields.put(key,tag.p(key)); }
    public void a(String key,bq tag) { a(key,(cd)tag); }
    public void a(String key,byte value) { fields.put(key,value); }
    public void a(String key,short value) { fields.put(key,value); }
    public void a(String key,int value) { fields.put(key,value); }
    public void a(String key,long value) { fields.put(key,value); }
    public void a(String key,float value) { fields.put(key,value); }
    public void a(String key,double value) { fields.put(key,value); }
    public void a(String key,boolean value) { a(key,(byte)(value ? 1 : 0)); }
    public void a(String key,String value) { fields.put(key,value); }
    public boolean b(String key) { return fields.containsKey(key); }
    public byte c(String key) { return (Byte)fields.getOrDefault(key,(byte)0); }
    public short d(String key) { return (Short)fields.getOrDefault(key,(short)0); }
    public int e(String key) { return (Integer)fields.getOrDefault(key,0); }
    public long f(String key) { return (Long)fields.getOrDefault(key,0L); }
    public float g(String key) { return (Float)fields.getOrDefault(key,0f); }
    public double h(String key) { return (Double)fields.getOrDefault(key,0d); }
    public String i(String key) { return (String)fields.getOrDefault(key,""); }
    public bq l(String key) { return b(key) ? (bq)fields.get(key) : new bq(key); }
    public by m(String key) { return b(key) ? (by)fields.get(key) : new by(key); }
    public boolean n(String key) { return c(key)!=0; }
    public void o(String key) { fields.remove(key); }
    public boolean d() { return fields.isEmpty(); }
    public cd b() {
        bq copy=new bq(e());
        fields.forEach((key,value)->copy.fields.put(key,value instanceof cd ? ((cd)value).b() : value));
        return copy;
    }
    hm alpha() {
        hm result=new hm();
        fields.forEach((key,value)->{
            if (value instanceof cd) result.a(key,((cd)value).alpha());
            else if (value instanceof Byte) result.a(key,c(key));
            else if (value instanceof Short) result.a(key,d(key));
            else if (value instanceof Integer) result.a(key,e(key));
            else if (value instanceof Long) result.a(key,f(key));
            else if (value instanceof Float) result.a(key,g(key));
            else if (value instanceof Double) result.a(key,h(key));
            else if (value instanceof String) result.a(key,i(key));
            else throw new UnsupportedOperationException("Unsupported Alpha tag " + key);
        });
        return result;
    }
}
