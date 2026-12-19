package com.demo.util;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordUtil {
    private static final int ITERATIONS=210000;
    private static final SecureRandom RANDOM=new SecureRandom();
    private PasswordUtil(){}
    private static byte[] derive(String password, byte[] salt, int iterations) {
        PBEKeySpec spec=new PBEKeySpec(password.toCharArray(),salt,iterations,256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (Exception e){ throw new IllegalStateException("Password hashing failed",e); }
        finally { spec.clearPassword(); }
    }
    public static String hash(String password){
        byte[] salt=new byte[16]; RANDOM.nextBytes(salt);
        return ITERATIONS+":"+Base64.getEncoder().encodeToString(salt)+":"+Base64.getEncoder().encodeToString(derive(password,salt,ITERATIONS));
    }
    public static boolean verify(String password,String stored){
        if(password==null||stored==null||password.length()>128) return false;
        try {
            String[] parts=stored.split(":");
            if(parts.length!=3)return false;
            int count=Integer.parseInt(parts[0]);
            if(count<100000||count>1000000)return false;
            return MessageDigest.isEqual(Base64.getDecoder().decode(parts[2]),
                    derive(password,Base64.getDecoder().decode(parts[1]),count));
        }catch(IllegalArgumentException e){return false;}
    }
}
