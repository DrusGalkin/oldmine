public class aww extends NativeModel {
    public aww() { this(0); }
    public aww(float expand) { this(expand,0,64,32); }
    public aww(float expand,float offset,int width,int height) {
        super(new cr(expand,offset)); t=width; u=height;
    }
    protected aww(cr model) { super(model); }
}
