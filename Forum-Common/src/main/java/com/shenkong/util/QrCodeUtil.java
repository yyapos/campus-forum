package com.shenkong.util;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
/**
 * 二维码生成工具类（唯一新增类，无其他依赖）
 */
public class QrCodeUtil {

    // 二维码宽度
    private static final int WIDTH = 300;
    // 二维码高度
    private static final int HEIGHT = 300;
    // 二维码格式
    private static final String FORMAT = "png";
    // 二维码编码
    private static final String CHARSET = "UTF-8";

    /**
     * 生成二维码并保存到本地
     * @param content 二维码内容（如：partnerId=1&tel=13333333333）
     * @param savePath 本地保存路径（如：D:\images\campus）
     * @param fileName 文件名（如：1_13333333333.png）
     * @throws WriterException 二维码生成异常
     * @throws IOException 文件保存异常
     */
    public static void generateQrCode(String content, String savePath, String fileName) throws WriterException, IOException {
        // 1. 创建保存目录（不存在则创建）
        File dir = new File(savePath);
        if (!dir.exists()) {
            dir.mkdirs(); // 递归创建目录
        }

        // 2. 二维码配置（容错级别、编码等）
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, CHARSET); // 编码
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H); // 高容错
        hints.put(EncodeHintType.MARGIN, 1); // 边距（0-4）

        // 3. 生成二维码矩阵
        BitMatrix bitMatrix = new MultiFormatWriter().encode(
                content, BarcodeFormat.QR_CODE, WIDTH, HEIGHT, hints
        );

        // 4. 保存二维码到本地
        File qrCodeFile = new File(savePath + File.separator + fileName);
        MatrixToImageWriter.writeToPath(bitMatrix, FORMAT, qrCodeFile.toPath());
    }
}
