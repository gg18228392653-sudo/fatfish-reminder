import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.cert.*;
import java.util.*;
import java.io.*;
import com.android.apksig.*;

class ReleaseSign {
    public static void main(String[] args) throws Exception {
        Path keys=Path.of(args[0]),input=Path.of(args[1]),output=Path.of(args[2]);
        Files.createDirectories(keys);
        Path storeFile=keys.resolve("fatfish-release.p12"),passwordFile=keys.resolve("store-pass.txt");
        if(!Files.exists(storeFile)){
            if(Files.exists(passwordFile))throw new IllegalStateException("Password file exists without keystore");
            byte[] entropy=new byte[36];new SecureRandom().nextBytes(entropy);
            Files.writeString(passwordFile,Base64.getUrlEncoder().withoutPadding().encodeToString(entropy),StandardCharsets.US_ASCII,StandardOpenOption.CREATE_NEW);
            String keytool=Path.of(System.getProperty("java.home"),"bin","keytool.exe").toString();
            int code=new ProcessBuilder(keytool,"-genkeypair","-keystore",storeFile.toString(),"-storetype","PKCS12","-storepass:file",passwordFile.toString(),"-keypass:file",passwordFile.toString(),"-alias","fatfish-release","-keyalg","RSA","-keysize","3072","-validity","10000","-dname","CN=Fatfish Reminder Release, O=Fatfish Reminder, C=CN","-noprompt").inheritIO().start().waitFor();
            if(code!=0)throw new IllegalStateException("keytool failed: "+code);
        }
        char[] password=Files.readString(passwordFile,StandardCharsets.US_ASCII).toCharArray();
        KeyStore store=KeyStore.getInstance("PKCS12");try(InputStream in=Files.newInputStream(storeFile)){store.load(in,password);}
        PrivateKey key=(PrivateKey)store.getKey("fatfish-release",password);
        java.security.cert.X509Certificate certificate=(X509Certificate)store.getCertificate("fatfish-release");
        ApkSigner.SignerConfig config=new ApkSigner.SignerConfig.Builder("fatfishrelease",key,List.of(certificate)).build();
        new ApkSigner.Builder(List.of(config)).setInputApk(input.toFile()).setOutputApk(output.toFile()).setMinSdkVersion(26).setV1SigningEnabled(false).setV2SigningEnabled(true).setV3SigningEnabled(true).setV4SigningEnabled(false).setDebuggableApkPermitted(false).setOtherSignersSignaturesPreserved(false).setCreatedBy("Fatfish Reminder Release").build().sign();
        Arrays.fill(password,'\0');
        ApkVerifier.Result result=new ApkVerifier.Builder(output.toFile()).setMinCheckedPlatformVersion(26).build().verify();
        if(!result.isVerified())throw new IllegalStateException("Signature verification failed: "+result.getAllErrors());
        String certDigest=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(certificate.getEncoded()));
        System.out.println("Verified release: v2="+result.isVerifiedUsingV2Scheme()+" v3="+result.isVerifiedUsingV3Scheme());
        System.out.println("Certificate subject="+certificate.getSubjectX500Principal());
        System.out.println("Certificate SHA256="+certDigest);
        Files.writeString(keys.resolve("certificate-sha256.txt"),certDigest+"\n",StandardCharsets.US_ASCII);
    }
}
