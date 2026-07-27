package cn.caijiajia.collectioncore.util;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * MultipartFile 自定义实现类
 * 用于将 byte[] 数组包装成 MultipartFile 对象
 *
 * @author system
 * @date 2025/10/22
 */
@Slf4j
@Getter
@Setter
public class MultipartImage implements MultipartFile {

    /**
     * 文件字节数据
     */
    private byte[] bytes;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 内容类型（MIME类型）
     */
    private String contentType;

    /**
     * 表单字段名
     */
    private String fieldName;

    /**
     * 是否为空
     */
    private boolean empty;

    /**
     * 文件大小（字节）
     */
    private long size;

    /**
     * 构造函数
     *
     * @param bytes 文件字节数据，不能为null
     * @param fileName 文件名，不能为null
     * @param fieldName 表单字段名
     * @param contentType 内容类型
     * @param size 文件大小
     * @throws IllegalArgumentException 如果bytes或fileName为null
     */
    public MultipartImage(byte[] bytes, String fileName, String fieldName, String contentType, long size) {
        // 参数校验 - 防止NullPointerException
        if (bytes == null) {
            throw new IllegalArgumentException("文件字节数据不能为null");
        }
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        this.bytes = bytes;
        this.fileName = fileName;
        this.fieldName = fieldName;
        this.contentType = contentType;
        this.size = size;
        this.empty = false;
    }

    /**
     * 获取文件输入流
     * 将字节数组转换为InputStream
     *
     * @return 文件输入流
     * @throws IOException 如果发生IO错误
     */
    @Override
    public InputStream getInputStream() throws IOException {
        // 参数校验 - 防止NullPointerException
        if (bytes == null) {
            log.error("文件字节数据为null，无法创建输入流");
            throw new IOException("文件字节数据为null");
        }

        try {
            // 使用ByteArrayInputStream包装byte数组
            return new ByteArrayInputStream(bytes);
        } catch (Exception e) {
            log.error("创建输入流失败", e);
            throw new IOException("创建输入流失败: " + e.getMessage(), e);
        }
    }

    /**
     * 将文件传输到指定位置
     *
     * @param dest 目标文件，不能为null
     * @throws IOException 如果传输失败
     * @throws IllegalStateException 如果文件已经被移动
     */
    @Override
    public void transferTo(File dest) throws IOException, IllegalStateException {
        // 参数校验
        if (dest == null) {
            throw new IllegalArgumentException("目标文件不能为null");
        }

        if (bytes == null) {
            throw new IllegalStateException("文件字节数据为null，无法传输");
        }

        // 确保父目录存在
        File parentDir = dest.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            boolean created = parentDir.mkdirs();
            if (!created) {
                log.error("创建父目录失败: {}", parentDir.getAbsolutePath());
                throw new IOException("无法创建目标目录: " + parentDir.getAbsolutePath());
            }
        }

        // 写入文件
        try (FileOutputStream fos = new FileOutputStream(dest)) {
            fos.write(bytes);
            fos.flush();
            log.info("文件成功传输到: {}", dest.getAbsolutePath());
        } catch (IOException e) {
            log.error("传输文件失败: {}", dest.getAbsolutePath(), e);
            throw new IOException("传输文件失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取表单字段名
     *
     * @return 字段名
     */
    @Override
    public String getName() {
        return fieldName != null ? fieldName : fileName;
    }

    /**
     * 获取原始文件名
     *
     * @return 原始文件名
     */
    @Override
    public String getOriginalFilename() {
        return fileName;
    }

    /**
     * 获取内容类型
     *
     * @return MIME类型
     */
    @Override
    public String getContentType() {
        return contentType;
    }

    /**
     * 判断文件是否为空
     *
     * @return true表示为空
     */
    @Override
    public boolean isEmpty() {
        return empty || bytes == null || bytes.length == 0;
    }

    /**
     * 获取文件大小
     *
     * @return 文件大小（字节）
     */
    @Override
    public long getSize() {
        // 如果size未设置，返回实际字节数组长度
        if (size > 0) {
            return size;
        }
        return bytes != null ? bytes.length : 0;
    }

    /**
     * 获取文件字节数据
     *
     * @return 字节数组
     * @throws IOException 如果发生IO错误
     */
    @Override
    public byte[] getBytes() throws IOException {
        if (bytes == null) {
            throw new IOException("文件字节数据为null");
        }
        return bytes;
    }
}