package cn.caijiajia.aresjob.util;

import cn.caijiajia.aresjob.error.ResponseCode;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.EncryptionMethod;

import java.io.File;
import java.util.List;


/**
 * The type Zip4j util.
 *
 * @author dengyuanshuai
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
                if (password != null && !password.isEmpty()) {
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
    public static void zipFileWithPassword(File file, String zipFilePath, String password) {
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
     */
    public static void zipFilesWithPassword(List<File> fileList, String zipFilePath, String password) {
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
        } catch (ZipException e) {
            e.printStackTrace();
        }
    }

    /**
     * Zip folder with password.
     *
     * @param folderToAdd the folder to add
     * @param zipFilePath the zip file path
     * @param password    the password
     */
    public static void zipFolderWithPassword(File folderToAdd, String zipFilePath, String password) {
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
        } catch (ZipException e) {
            e.printStackTrace();
        }
    }

}
