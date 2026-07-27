package cn.caijiajia.collectioncore.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Base64;

/**
 * 头像生成工具类
 * 用于生成基于机器人名称的默认头像
 *
 * @author caijiajia
 */
@Slf4j
public class AvatarGeneratorUtil {

    // 头像尺寸
    private static final int AVATAR_SIZE = 200;

    // 字体配置
    private static final int FONT_SIZE = 80;
    private static final String FONT_NAME = "Microsoft YaHei";

    // 预定义背景色
    private static final Color[] BACKGROUND_COLORS = {
            new Color(66, 133, 244),   // 蓝色
            new Color(52, 168, 83),    // 绿色
            new Color(251, 188, 5),    // 黄色
            new Color(234, 67, 53),    // 红色
            new Color(156, 39, 176),   // 紫色
            new Color(255, 112, 67),   // 橙色
            new Color(0, 172, 193),    // 青色
            new Color(121, 134, 203)   // 淡紫色
    };

    /**
     * 私有构造函数，防止实例化
     */
    private AvatarGeneratorUtil() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * 生成头像并返回Base64编码
     *
     * @param robotName 机器人名称
     * @return Base64编码的PNG图片，失败返回null
     */
    public static MultipartFile generateAvatar(String robotName) {
        if (StringUtils.isEmpty(robotName)) {
            log.warn("机器人名称为空，无法生成头像");
            return null;
        }

        try {
            BufferedImage image = generateAvatarImage(robotName);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image ,"png", baos);
            String contentType = "image/png";
            MultipartFile multipartFile = new MultipartImage(baos.toByteArray(), "icon", "file", contentType, baos.size());
            baos.flush();
            return multipartFile;
        } catch (Exception e) {
            log.error("生成头像Base64失败，机器人名称: {}", robotName, e);
            return null;
        }
    }

    /**
     * 生成头像并保存到文件
     *
     * @param robotName 机器人名称
     * @param outputPath 输出文件路径
     * @return 是否保存成功
     */
    public static boolean generateAvatarFile(String robotName, String outputPath) {
        if (StringUtils.isEmpty(robotName) || StringUtils.isEmpty(outputPath)) {
            log.warn("参数为空，机器人名称: {}, 输出路径: {}", robotName, outputPath);
            return false;
        }

        try {
            BufferedImage image = generateAvatarImage(robotName);
            File outputFile = new File(outputPath);

            // 确保父目录存在
            File parentDir = outputFile.getParentFile();
            if (parentDir != null && !parentDir.exists() && !parentDir.mkdirs()) {
                log.error("创建目录失败: {}", parentDir.getAbsolutePath());
                return false;
            }

            return ImageIO.write(image, "PNG", outputFile);
        } catch (Exception e) {
            log.error("保存头像文件失败，机器人名称: {}, 路径: {}", robotName, outputPath, e);
            return false;
        }
    }

    /**
     * 生成头像图片
     *
     * @param robotName 机器人名称
     * @return BufferedImage对象
     */
    private static BufferedImage generateAvatarImage(String robotName) {
        // 提取显示文本（前两个字符）
        String displayText = extractDisplayText(robotName);

        // 根据名称计算背景颜色
        Color backgroundColor = calculateBackgroundColor(robotName);

        // 创建图片
        BufferedImage image = new BufferedImage(AVATAR_SIZE, AVATAR_SIZE, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();

        try {
            // 开启抗锯齿
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // 绘制背景
            graphics.setColor(backgroundColor);
            graphics.fillRect(0, 0, AVATAR_SIZE, AVATAR_SIZE);

            // 绘制文字
            graphics.setColor(Color.WHITE);
            graphics.setFont(new Font(FONT_NAME, Font.BOLD, FONT_SIZE));

            // 计算文字居中位置
            FontMetrics fontMetrics = graphics.getFontMetrics();
            int textWidth = fontMetrics.stringWidth(displayText);
            int textHeight = fontMetrics.getAscent();

            int x = (AVATAR_SIZE - textWidth) / 2;
            int y = (AVATAR_SIZE + textHeight) / 2 - fontMetrics.getDescent();

            graphics.drawString(displayText, x, y);

        } finally {
            // 释放资源
            graphics.dispose();
        }

        return image;
    }

    /**
     * 提取显示文本（前2个字符）
     * 正确处理emoji和特殊字符
     *
     * @param robotName 机器人名称
     * @return 显示文本
     */
    private static String extractDisplayText(String robotName) {
        if (StringUtils.isEmpty(robotName)) {
            return "AI";
        }

        String trimmed = robotName.trim();
        if (trimmed.isEmpty()) {
            return "AI";
        }

        // 使用codePoint正确处理emoji
        int length = trimmed.codePointCount(0, trimmed.length());

        if (length >= 2) {
            int endIndex = trimmed.offsetByCodePoints(0, 2);
            return trimmed.substring(0, endIndex);
        }

        return trimmed;
    }

    /**
     * 根据名称计算背景颜色
     * 使用hashCode确保相同名称总是得到相同颜色
     *
     * @param robotName 机器人名称
     * @return 背景颜色
     */
    private static Color calculateBackgroundColor(String robotName) {
        if (StringUtils.isEmpty(robotName)) {
            return BACKGROUND_COLORS[0];
        }

        int hashCode = Math.abs(robotName.hashCode());
        int colorIndex = hashCode % BACKGROUND_COLORS.length;

        return BACKGROUND_COLORS[colorIndex];
    }

    /**
     * 将图片转换为Base64字符串
     *
     * @param image BufferedImage对象
     * @return Base64编码字符串
     * @throws IOException IO异常
     */
    private static String convertToBase64(BufferedImage image) throws IOException {
        if (image == null) {
            return null;
        }

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            ImageIO.write(image, "PNG", outputStream);
            byte[] imageBytes = outputStream.toByteArray();
            return Base64.getEncoder().encodeToString(imageBytes);
        }
    }
}