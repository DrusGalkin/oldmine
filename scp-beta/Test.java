public class Test extends mod_SCPBeta {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        for(int i=0;i<4;i++)for(int j=-1;j<5;j++)check(allowed(READER+i,CARD+j)==(j>=i&&j<4));
        int count=0;
        for(int mode=0;mode<5;mode++)for(int[] r:recipes[mode]){
            check(process(mode,r[0])==r && r[2]>0); count++;
        }
        for(int i=0;i<3;i++)check(process(i+2,CARD+i)[1]==CARD+i+1);
        check(process(3,8545)[1]==8532&&process(3,8642)[1]==8659&&process(4,8600)[1]==8660);
        check(vend(265)[1]==257 && vend(4)==null);
        System.out.println(count+" conversions, 24 access checks, card upgrades and vending passed");
    }
}
