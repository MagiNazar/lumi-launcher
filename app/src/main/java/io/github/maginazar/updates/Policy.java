package io.github.maginazar.updates;

final class Policy {
    static final String LAUNCHER="io.github.maginazar.lumi";
    static final String COMPANION="io.github.maginazar.companion";
    static final String PIN="026eefc747667d5e5226759de2939c90ad15a4748b00de5fc9f0cdcb8d2cc570";
    static final int LIMIT=64*1024*1024;

    // The Android version code is authoritative even for RC -> stable promotions.
    static int candidate(String pkg,String name,boolean preview,boolean opted,int installed,int skip) {
        String prefix=LAUNCHER.equals(pkg)?"Lumi-":COMPANION.equals(pkg)?"MyLumi-":
            (LAUNCHER+".preview").equals(pkg)?"LumiPreview-":null;
        if(prefix==null || !name.startsWith(prefix) || (preview&&!opted)) return -1;
        String tail=name.substring(prefix.length());
        if(!tail.matches("[0-9]+\\.[0-9]+\\.[0-9]+(?:-[A-Za-z0-9.]+)?-vc[1-9][0-9]{0,9}\\.apk")) return -1;
        if(!preview && tail.indexOf('-')!=tail.lastIndexOf('-')) return -1;
        try {
            int n=Integer.parseInt(tail.substring(tail.lastIndexOf("-vc")+3,tail.length()-4));
            return n>installed && n!=skip?n:-1;
        } catch(NumberFormatException e) {return -1;}
    }

    static boolean trusted(String pkg,String archive,int installed,int expected,int actual,
                           String localSigner,String remoteSigner) {
        return pkg.equals(archive) && expected>installed && expected==actual &&
            localSigner!=null && localSigner.equals(remoteSigner) &&
            (!LAUNCHER.equals(pkg) || PIN.equals(localSigner));
    }
}
