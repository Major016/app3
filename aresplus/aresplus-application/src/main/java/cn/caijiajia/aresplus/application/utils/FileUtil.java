package cn.caijiajia.aresplus.application.utils;

import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;


/**
 * FileUtil
 *
 * @author qiumingli
 */
public class FileUtil {

    // 文件签名与后缀的映射表
    private static final Map<String, String> fileHeaderMap = new HashMap<>();

    static {
        fileHeaderMap.put("89504E47", "png");
        fileHeaderMap.put("FFD8FF", "jpg");
        fileHeaderMap.put("25504446", "pdf");
        fileHeaderMap.put("504B0304", "zip");
        fileHeaderMap.put("47494638", "gif");
        fileHeaderMap.put("424D", "bmp");
        fileHeaderMap.put("3C3F786D6C", "xml");
        fileHeaderMap.put("38425053", "psd");
        fileHeaderMap.put("41433130", "dwg");
        fileHeaderMap.put("7B5C727466", "rtf");
        fileHeaderMap.put("44454C494D49544544", "eml");
    }
    /**
     * 判断文件名是否有后缀名
     *
     * @param fileName 文件名
     * @return 如果有后缀名返回 true，否则返回 false
     */
    public static boolean hasFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return false;
        }

        // 查找最后一个 '.' 的位置
        int lastDotIndex = fileName.lastIndexOf('.');

        // 判断条件：
        // 1. '.' 存在
        // 2. '.' 不是文件名的第一个字符
        // 3. '.' 后面有内容
        return lastDotIndex > 0 && lastDotIndex < fileName.length() - 1;
    }

    /**
     * 从输入流中获取文件后缀类型
     *
     * @param inputStream 文件输入流
     * @return 文件后缀名（如 png、jpg 等），如果无法识别则返回 null
     */
    public static String getFileType(InputStream inputStream) {
        try {
            if (inputStream == null || inputStream.available() <= 0) {
                return null;
            }

            byte[] buffer = new byte[12]; // 读取前 12 个字节
            int length = inputStream.read(buffer);

            if (length > 0) {
                StringBuilder hexString = new StringBuilder();
                for (int i = 0; i < length; i++) {
                    String hex = Integer.toHexString(buffer[i] & 0xFF).toUpperCase();
                    if (hex.length() == 1) {
                        hex = "0" + hex;
                    }
                    hexString.append(hex);
                }

                // 匹配文件签名
                for (Map.Entry<String, String> entry : fileHeaderMap.entrySet()) {
                    if (hexString.toString().startsWith(entry.getKey())) {
                        return entry.getValue();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

}
