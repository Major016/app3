package cn.caijiajia.collectionmeasure.application.utils;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.collectionmeasure.application.config.Configs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * OssUtil
 *
 * @author shijianpeng
 */
@Component
public class OssUtil {
    private static final Logger logger = LoggerFactory.getLogger(OssUtil.class);
    @Resource
    private OssService ossService;
    @Resource
    private Configs configs;

    /**
     * 读取文件内容
     *
     * @param account    账户名
     * @param bucketName 桶名
     * @param keyName    文件key
     * @return List<String>
     */
    public List<String> tryReadAllContent(String account, String bucketName, String keyName) {
        InputStream inputStream = this.tryDownloadFile(account, bucketName, keyName);
        if (inputStream == null) {
            return null;
        }
        try {
            return FileUtil.readFileInput(inputStream);
        } catch (Exception e) {
            logger.error("error", e);
        } finally {
            try {
                inputStream.close();
            } catch (IOException e) {
                logger.error("error", e);
            }
        }
        return null;
    }

    /**
     * tryListObjects
     *
     * @param account    账户名
     * @param bucketName 桶名
     * @param prefix     prefix
     * @return ObjectListing
     */
    public ObjectListing tryListObjects(String account, String bucketName, String prefix) {
        AliyunVaultContext.setAccount(account);
        try {
            return this.listObjects(bucketName, prefix);
        } catch (Exception e) {
            logger.error("error,account:{},bucketName:{},prefix:{}", account, bucketName, prefix, e);
        } finally {
            AliyunVaultContext.removeAccount();
        }
        return null;
    }

    /**
     * tryListObjectsByMarker
     * @param account       账户名
     * @param bucketName    桶名
     * @param prefix        prefix
     * @param marker        marker
     * @return ObjectListing
     */
    public ObjectListing tryListObjectsByMarker(String account, String bucketName, String prefix, String marker) {
        AliyunVaultContext.setAccount(account);
        try {
            return ossService.listObjects(bucketName, prefix, marker, null, configs.getCollectionmeasureOssMaxKeys());
        } catch (Exception e) {
            logger.error("error,account:{},bucketName:{},prefix:{}", account, bucketName, prefix, e);
        } finally {
            AliyunVaultContext.removeAccount();
        }
        return null;
    }

    /**
     * tryDownloadFile
     *
     * @param account    账户名
     * @param bucketName 桶名
     * @param keyName    keyName
     * @return InputStream
     */
    public InputStream tryDownloadFile(String account, String bucketName, String keyName) {
        AliyunVaultContext.setAccount(account);
        try {
            return this.downloadFile(bucketName, keyName);
        } catch (Exception e) {
            logger.error("error,account:{},bucketName:{},keyName:{}", account, bucketName, keyName, e);
        } finally {
            AliyunVaultContext.removeAccount();
        }
        return null;
    }

    /**
     * tryDownloadFileForHuanBei
     *
     * @param account    账户名
     * @param bucketName 桶名
     * @param folderName 文件名
     * @param keyName    keyName
     * @return InputStream
     */
    public InputStream tryDownloadFile(String account, String bucketName, String folderName, String keyName) {
        AliyunVaultContext.setAccount(account);
        try {
            return this.downloadFile(bucketName, folderName, keyName);
        } catch (Exception e) {
            logger.error("error,account:{},bucketName:{},folderName:{},keyName:{}", account, bucketName, folderName, keyName, e);
        } finally {
            AliyunVaultContext.removeAccount();
        }
        return null;
    }

    /**
     * tryUploadFile
     *
     * @param account    账户名
     * @param bucketName 桶名
     * @param folderName 文件名
     * @return boolean true 上传成功 false 上传失败
     */
    public boolean tryUploadFile(String account, String bucketName, String folderName, MultipartFile file) {
        AliyunVaultContext.setAccount(account);
        try {
            return this.uploadFile(bucketName, folderName, file.getOriginalFilename(), file.getInputStream(), file.getContentType());
        } catch (Exception e) {
            logger.error("error,account:{},bucketName:{},folderName:{}", account, bucketName, folderName, e);
        } finally {
            AliyunVaultContext.removeAccount();
        }
        return false;
    }

    /**
     * tryUploadFile
     *
     * @param account     账户名
     * @param bucketName  桶名
     * @param folderName  文件名
     * @param keyName     keyName
     * @param inputStream inputStream
     * @param contentType contentType
     * @return boolean true 上传成功 false 上传失败
     */
    public boolean tryUploadFile(String account, String bucketName, String folderName, String keyName, InputStream inputStream, String contentType) {
        AliyunVaultContext.setAccount(account);
        try {
            return this.uploadFile(bucketName, folderName, keyName, inputStream, contentType);
        } catch (Exception e) {
            logger.error("error,account:{},bucketName:{},folderName:{},keyName:{}", account, bucketName, folderName, keyName, e);
        } finally {
            AliyunVaultContext.removeAccount();
        }
        return false;
    }

    /**
     * tryUploadFile
     *
     * @param account    账户名
     * @param bucketName 桶名
     * @param keyNames   keyName
     */
    public void tryDeleteObjects(String account, String bucketName, List<String> keyNames) {
        AliyunVaultContext.setAccount(account);
        try {
            this.deleteObjects(bucketName, keyNames);
        } catch (Exception e) {
            logger.error("error,account:{},bucketName:{},keyNames:{}", account, bucketName, keyNames, e);
        } finally {
            AliyunVaultContext.removeAccount();
        }
    }

    /**
     * listObjects
     *
     * @param bucketName 桶名
     * @param prefix     prefix
     * @return ObjectListing
     */
    private ObjectListing listObjects(String bucketName, String prefix) {
        logger.debug("bucketName:{},prefix:{}", bucketName, prefix);
        return ossService.listObjects(bucketName, prefix, null, null, configs.getCollectionmeasureOssMaxKeys());
    }

    /**
     * uploadFile
     *
     * @param bucketName  桶名
     * @param folderName  文件名
     * @param keyName     keyName
     * @param inputStream inputStream
     * @param contentType contentType
     * @return boolean true 上传成功 false 上传失败
     */
    private boolean uploadFile(String bucketName, String folderName, String keyName, InputStream inputStream, String contentType) {
        logger.debug("uploadFile bucketName:{},folderName:{},keyName:{},contentType:{}", bucketName, folderName, keyName, contentType);
        return ossService.uploadFile(bucketName, folderName, keyName, inputStream, contentType);
    }

    /**
     * downloadFile
     *
     * @param bucketName 桶名
     * @param folderName 文件名
     * @param keyName    keyName
     * @return InputStream
     */
    private InputStream downloadFile(String bucketName, String folderName, String keyName) {
        logger.debug("bucketName:{},folderName:{},keyName:{}", bucketName, folderName, keyName);
        return ossService.downloadFile(bucketName, folderName, keyName);
    }

    /**
     * downloadFile
     *
     * @param bucketName 桶名
     * @param keyName    key
     * @return InputStream
     */
    private InputStream downloadFile(String bucketName, String keyName) {
        logger.debug("bucketName:{},keyName:{}", bucketName, keyName);
        return ossService.downloadFile(bucketName, keyName);
    }

    /**
     * deleteObjects
     *
     * @param bucketName 桶名
     * @param keyNames   key
     */
    private void deleteObjects(String bucketName, List<String> keyNames) {
        logger.debug("bucketName:{},keyNames:{}", bucketName, keyNames);
        ossService.deleteObjects(bucketName, keyNames);
    }

}
