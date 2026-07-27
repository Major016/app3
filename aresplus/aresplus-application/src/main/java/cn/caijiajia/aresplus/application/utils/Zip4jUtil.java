package cn.caijiajia.aresplus.application.utils;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.EncryptionMethod;
/**
 * @author liuyafei
 */
@Slf4j
public class Zip4jUtil {

    /**
     *   解压文件
     File：目标zip文件
     password：密码，如果没有可以传null
     path：解压到的目录路径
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
            throw new CjjServerException(10001, "解压密码文件异常");
        }
    }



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





    public static void checkMkdir(String path){
        File folder = new File(path);
        if (!folder.exists()) {
            try {
                folder.mkdirs();
            } catch (Exception e) {
                throw new CjjServerException(e);
            }
        }
    }

}
