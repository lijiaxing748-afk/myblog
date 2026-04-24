package com.myBlog.Util;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;
import cn.hutool.crypto.symmetric.AES;

import java.nio.charset.StandardCharsets;

public class EncryptUtil {
    // 使用符合AES要求的密钥长度（16、24或32字节）
    // 这里使用16字节的密钥
    private static final String AES_KEY="ljx6666666666666"; // 正好16个字符
    public static String encryptAES(String data){
        AES aes= SecureUtil.aes(AES_KEY.getBytes(StandardCharsets.UTF_8));
        return aes.encryptHex(data);
    }
    public static String decryptAES(String encryptedData){
        AES aes=SecureUtil.aes(AES_KEY.getBytes(StandardCharsets.UTF_8));
        return aes.decryptStr(encryptedData);
    }
    public static String encryptRSA(String data, String publicKey) {
        RSA rsa = SecureUtil.rsa(publicKey, null);
        return rsa.encryptBase64(data, KeyType.PublicKey);
    }


    public static String decryptRSA(String encryptedData, String privateKey) {
        RSA rsa = SecureUtil.rsa(null, privateKey);
        return rsa.decryptStr(encryptedData, KeyType.PublicKey);
    }

}