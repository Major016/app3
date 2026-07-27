package cn.caijiajia.themis.application.utils;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import lombok.extern.slf4j.Slf4j;
import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.EncryptionMethod;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;


/**
 * The type Zip 4 j util.
 */
@Slf4j
public class Zip4jUtil {

    /**
     * 解压文件
     * File：目标zip文件
     * password：密码，如果没有可以传null
     * path：解压到的目录路径
     *
     * @param file     the file
     * @param password the password
     * @param path     the path
     */
    public static void unZip(File file, String password, String path) {
        try {
            ZipFile zipFile = new ZipFile(file);
            if (zipFile.isEncrypted()) {
                if(password != null && !password.isEmpty()) {
                    zipFile.setPassword(password.toCharArray());
                }
            }
            zipFile.extractAll(path);
        } catch (ZipException e) {
            log.error("解压密码文件异常：{}", path, e);
            throw new CjjServerException(ResponseCode.COMMON_ERROR.getCode(), "解压密码文件异常");
        }
    }

    /**
     * Zip file with password.
     *
     * @param file        the file
     * @param zipFilePath the zip file path
     * @param password    the password
     */
    public static void zipFileWithPassword(File file,String zipFilePath,String password){
        try {
            ZipParameters parameters = new ZipParameters();
            parameters.setEncryptFiles(true);
            parameters.setEncryptionMethod(EncryptionMethod.ZIP_STANDARD);//加密方式
            //创建压缩文件
            ZipFile zipFile = new ZipFile(zipFilePath);
            zipFile.setPassword(password.toCharArray());
            //添加文件到压缩文件
            zipFile.addFile(file, parameters);
        } catch (ZipException e) {
            e.printStackTrace();
        }
    }

    /**
     * Zip files with password.
     *
     * @param fileList    the file list
     * @param zipFilePath the zip file path
     * @param password    the password
     * @return boolean true 成功 false 失败
     */
    public static boolean zipFilesWithPassword(List<File> fileList, String zipFilePath, String password){
        try {
            ZipParameters parameters = new ZipParameters();
            parameters.setEncryptFiles(true);
            //加密方式
            parameters.setEncryptionMethod(EncryptionMethod.ZIP_STANDARD);
            //创建压缩文件
            ZipFile zipFile = new ZipFile(zipFilePath);
            zipFile.setPassword(password.toCharArray());
            //添加文件到压缩文件
            zipFile.addFiles(fileList, parameters);
            return true;
        } catch (ZipException e) {
            log.error("zip error,zipFilePath:{},password:{}", zipFilePath, password, e);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "ZIP压缩失败");
        }
    }

    /**
     * Zip folder with password.
     *
     * @param folderToAdd the folder to add
     * @param zipFilePath the zip file path
     * @param password    the password
     * @return boolean true 成功 false 失败
     */
    public static boolean zipFolderWithPassword(File folderToAdd, String zipFilePath, String password) {
        try {
            ZipParameters parameters = new ZipParameters();
            parameters.setEncryptFiles(true);
            //加密方式
            parameters.setEncryptionMethod(EncryptionMethod.ZIP_STANDARD);
            //不包含根目录 否则zip包内会多套一层目录
            parameters.setIncludeRootFolder(false);
            //创建压缩文件
            ZipFile zipFile = new ZipFile(zipFilePath);
            zipFile.setPassword(password.toCharArray());
            //添加文件到压缩文件
            zipFile.addFolder(folderToAdd, parameters);
            return true;
        } catch (ZipException e) {
            log.error("zip error,folderToAdd:{},zipFilePath:{},password:{}", folderToAdd, zipFilePath, password, e);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "ZIP压缩失败");
        }
    }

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
