import com.android.apksig.ApkSigner;
import java.io.*; import java.security.*; import java.security.cert.X509Certificate; import java.util.*;
public class Sign {
  // args: keystore propsFile in.apk out.apk
  public static void main(String[] a) throws Exception {
    Properties p = new Properties(); try (FileInputStream f = new FileInputStream(a[1])) { p.load(f); }
    char[] pw = p.getProperty("storePassword").toCharArray();
    String alias = p.getProperty("keyAlias");
    char[] kpw = p.getProperty("keyPassword", p.getProperty("storePassword")).toCharArray();
    KeyStore ks = KeyStore.getInstance(a[0].endsWith(".p12") ? "PKCS12" : "JKS");
    try (FileInputStream f = new FileInputStream(a[0])) { ks.load(f, pw); }
    PrivateKey key = (PrivateKey) ks.getKey(alias, kpw);
    X509Certificate cert = (X509Certificate) ks.getCertificate(alias);
    ApkSigner.SignerConfig sc = new ApkSigner.SignerConfig.Builder("BULAOJI", key, Collections.singletonList(cert)).build();
    new ApkSigner.Builder(Collections.singletonList(sc)).setInputApk(new File(a[2])).setOutputApk(new File(a[3]))
      .setMinSdkVersion(24).setV1SigningEnabled(false).setV2SigningEnabled(true).build().sign();
    System.out.println("signed " + a[3]);
  }
}
