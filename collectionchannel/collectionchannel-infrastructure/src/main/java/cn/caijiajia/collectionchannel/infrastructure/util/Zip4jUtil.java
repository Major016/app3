package cn.caijiajia.collectionchannel.infrastructure.util;

import lombok.extern.slf4j.Slf4j;
import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.EncryptionMethod;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * The type Zip 4 j util.
 *
 * @author changyong
 * @date 2019 /11/11 | 10:37 AM
 * @Description 处理密码的zip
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
        }
    }

    /**
     * Zip file with password.
     *
     * @param file        the file
     * @param zipFilePath the zip file path
     * @param password    the password
     */
    public static void zipFileWithPassword(String file,String zipFilePath,String password){
        try {
            ZipParameters parameters = new ZipParameters();
            parameters.setEncryptFiles(true);
            parameters.setEncryptionMethod(EncryptionMethod.ZIP_STANDARD);//加密方式
            //创建压缩文件
            ZipFile zipFile = new ZipFile(zipFilePath);
            zipFile.setPassword(password.toCharArray());
            //添加文件到压缩文件
            zipFile.addFile(new File(file), parameters);
        } catch (ZipException e) {
            e.printStackTrace();
        }
    }

    /**
     * Zip files with password.
     *
     * @param files       the files
     * @param zipFilePath the zip file path
     * @param password    the password
     */
    public static void zipFilesWithPassword(List<String> files, String zipFilePath, String password){
        try {
            ZipParameters parameters = new ZipParameters();
            parameters.setEncryptFiles(true);
            //加密方式
            parameters.setEncryptionMethod(EncryptionMethod.ZIP_STANDARD);
            //创建压缩文件
            ZipFile zipFile = new ZipFile(zipFilePath);
            zipFile.setPassword(password.toCharArray());
            //添加文件到压缩文件
            List<File> fileList = new ArrayList<>();
            files.forEach(file->{
                fileList.add(new File(file));
            });
            zipFile.addFiles(fileList, parameters);
        } catch (ZipException e) {
            e.printStackTrace();
        }
    }

}
