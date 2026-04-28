package com.health.common.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class QRCodeUtil {

    private static final int WIDTH = 300;
    private static final int HEIGHT = 300;
    private static final String FORMAT = "png";
    private static final String CHARSET = "utf-8";

    public static String generateQRCodeBase64(String content) {
        return generateQRCodeBase64(content, WIDTH, HEIGHT);
    }

    public static String generateQRCodeBase64(String content, int width, int height) {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.CHARACTER_SET, CHARSET);
            hints.put(EncodeHintType.MARGIN, 1);

            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                    content,
                    BarcodeFormat.QR_CODE,
                    width,
                    height,
                    hints
            );

            BufferedImage image = MatrixToImageWriter.toBufferedImage(bitMatrix);
            
            BufferedImage outputImage = new BufferedImage(width, height + 40, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = outputImage.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, width, height + 40);
            g.drawImage(image, 0, 0, width, height, null);
            
            g.setColor(Color.BLACK);
            g.setFont(new Font("宋体", Font.PLAIN, 12));
            FontMetrics fm = g.getFontMetrics();
            String text = "扫码查看健康数据";
            int textWidth = fm.stringWidth(text);
            g.drawString(text, (width - textWidth) / 2, height + 25);
            
            g.dispose();

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(outputImage, FORMAT, outputStream);
            
            byte[] imageBytes = outputStream.toByteArray();
            String base64 = Base64.getEncoder().encodeToString(imageBytes);
            
            return "data:image/png;base64," + base64;
            
        } catch (Exception e) {
            log.error("生成二维码失败: {}", e.getMessage(), e);
            return null;
        }
    }

    public static byte[] generateQRCodeBytes(String content) throws IOException {
        return generateQRCodeBytes(content, WIDTH, HEIGHT);
    }

    public static byte[] generateQRCodeBytes(String content, int width, int height) throws IOException {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.CHARACTER_SET, CHARSET);
            hints.put(EncodeHintType.MARGIN, 1);

            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                    content,
                    BarcodeFormat.QR_CODE,
                    width,
                    height,
                    hints
            );

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, FORMAT, outputStream);
            
            return outputStream.toByteArray();
            
        } catch (Exception e) {
            log.error("生成二维码失败: {}", e.getMessage(), e);
            throw new IOException("生成二维码失败", e);
        }
    }
}
