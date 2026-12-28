package io.github.maginazar.updates;

public class UpdatePolicyTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        String l=Policy.LAUNCHER,m=Policy.COMPANION,p=Policy.PIN,a="Lumi-1.0.2-vc21.apk";
        check(Policy.candidate(l,a,false,false,20,0)==21);
        check(Policy.candidate(l,a,false,false,21,0)==-1);
        check(Policy.candidate(l,a,false,false,22,0)==-1);
        check(Policy.candidate(l,a,true,false,20,0)==-1);
        check(Policy.candidate(l,a,true,true,20,0)==21);
        check(Policy.candidate(m,a,false,false,2,0)==-1);
        check(Policy.candidate(m,"MyLumi-0.1.0-preview3-vc3.apk",true,true,2,0)==3);
        check(Policy.candidate(l,"Lumi-1.1.0-vc9999999999.apk",false,false,20,0)==-1);
        check(Policy.candidate(l,a,false,false,20,21)==-1);
        check(Policy.trusted(l,l,20,21,21,p,p));
        check(!Policy.trusted(l,l,20,21,21,"bad","bad"));
        check(!Policy.trusted(l,l,20,21,20,p,p));
        check(!Policy.trusted(l,m,20,21,21,p,p));
        check(!Policy.trusted(m,m,2,3,3,"a","b"));
        check(Policy.trusted(m,m,2,3,3,"a","a"));
        System.out.println("15 policy checks passed");
    }
}
