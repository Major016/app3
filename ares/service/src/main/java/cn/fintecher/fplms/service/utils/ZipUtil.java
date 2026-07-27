package cn.fintecher.fplms.service.utils;

import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;


/**
 * ZipUtil
 *
 * @author shijianpeng
 */
public class ZipUtil {
    /**
     * 压缩文件
     *
     * @param files 文件
     * @return byte[] byte [ ]
     * @throws IOException e
     */
    public static byte[] zipFiles(List<MultipartFile> files) throws IOException {
        // 创建压缩文件流
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        // 创建压缩文件流
        ZipOutputStream zipOutputStream = new ZipOutputStream(byteArrayOutputStream);
        for (MultipartFile file : files) {
            // 创建压缩文件
            ZipEntry zipEntry = new ZipEntry(Objects.requireNonNull(file.getOriginalFilename()));
            // 添加压缩文件
            zipOutputStream.putNextEntry(zipEntry);
            // 写入文件
            zipOutputStream.write(file.getBytes());
            // 关闭压缩文件
            zipOutputStream.closeEntry();
        }
        // 关闭压缩文件流
        zipOutputStream.close();
        // 返回压缩文件
        return byteArrayOutputStream.toByteArray();
    }

}
