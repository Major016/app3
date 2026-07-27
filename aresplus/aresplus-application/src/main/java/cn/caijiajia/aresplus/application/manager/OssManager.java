package cn.caijiajia.aresplus.application.manager;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.InputStream;

/**
 * OssManager
 *
 * @author shijianpeng
 */
@Component
public class OssManager {
    private static final Logger logger = LoggerFactory.getLogger(OssManager.class);
    @Resource
    private OssService ossService;


    /**
     * tryDownloadFile
     *
     * @param account    账户名
     * @param bucketName 桶名
     * @param keyName    keyName
     * @return InputStream input stream
     */
    public InputStream tryDownloadFile(String account, String bucketName, String keyName) {
        // 设置账户
        AliyunVaultContext.setAccount(account);
        try {
            // 下载
            return this.downloadFile(bucketName, keyName);
        } catch (Exception e) {
            logger.error("error,account:{},bucketName:{},keyName:{}", account, bucketName, keyName, e);
        } finally {
            // 移除账户
            AliyunVaultContext.removeAccount();
        }
        return null;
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
        // 下载文件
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
        // 下载文件
        logger.debug("bucketName:{},keyName:{}", bucketName, keyName);
        return ossService.downloadFile(bucketName, keyName);
    }

}
