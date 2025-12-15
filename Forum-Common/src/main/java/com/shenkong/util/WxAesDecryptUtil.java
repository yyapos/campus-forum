package com.shenkong.util;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.AlgorithmParameters;
import java.security.Security;
import java.util.Base64;

/**
 * 微信手机号解密工具类（适配Jakarta规范，替代javax）
 */
public class WxAesDecryptUtil {

    static {
        // 注册BouncyCastleProvider（处理PKCS7Padding）
        Security.addProvider(new BouncyCastleProvider());
    }

    /**
     * 解密微信加密数据（手机号）
     * @param encryptedData 加密数据（前端传递的encryptedData）
     * @param iv 加密向量（前端传递的iv）
     * @param sessionKey 微信返回的session_key
     * @return 解密后的JSON字符串（包含phoneNumber）
     * @throws Exception 解密异常
     */
    public static String decrypt(String encryptedData, String iv, String sessionKey) throws Exception {
        // 替换为JDK自带Base64解码（避免依赖Spring的Base64Utils）
        byte[] encryptedDataBytes = Base64.getDecoder().decode(encryptedData);
        byte[] ivBytes = Base64.getDecoder().decode(iv);
        byte[] sessionKeyBytes = Base64.getDecoder().decode(sessionKey);

        // 初始化AES/CBC/PKCS7Padding（Jakarta包名）
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS7Padding");
        SecretKeySpec keySpec = new SecretKeySpec(sessionKeyBytes, "AES");
        AlgorithmParameters params = AlgorithmParameters.getInstance("AES");
        params.init(new IvParameterSpec(ivBytes));

        // 解密
        cipher.init(Cipher.DECRYPT_MODE, keySpec, params);
        byte[] decryptBytes = cipher.doFinal(encryptedDataBytes);
        return new String(decryptBytes, StandardCharsets.UTF_8);
    }

    /**
     * 简化方法：直接解密出手机号（无需手动解析JSON）
     */
    public static String decryptPhoneNumber(String encryptedData, String iv, String sessionKey) {
        try {
            String decryptJson = decrypt(encryptedData, iv, sessionKey);
            // 简单截取手机号（无需引入JSON库）
            if (decryptJson.contains("\"phoneNumber\":\"")) {
                int start = decryptJson.indexOf("\"phoneNumber\":\"") + 15;
                int end = decryptJson.indexOf("\"", start);
                return decryptJson.substring(start, end);
            }
            return null;
        } catch (Exception e) {
            System.err.println("解密手机号失败：" + e.getMessage());
            return null;
        }
    }
}