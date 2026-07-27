package cn.caijiajia.collection.service;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collection.bo.sftp.SftpServer;
import cn.caijiajia.collection.common.req.FileMoveReq;
import cn.caijiajia.collection.common.resp.FileMoveResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.service.sftp.SftpService;
import cn.caijiajia.collection.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.InputStream;
import java.util.Date;
import java.util.Map;

/**
 * @author xiongzixuan
 * @date 2021/6/8 11:18 AM
 */
@Service
@Slf4j
public class FileService {


    @Autowired
    private OssService ossService;

    @Autowired
    private SftpService sftpService;

    @Autowired
    private Configs configs;



    /**
     * 文件搬运
     * @param fileMoveReq
     * @return
     */
    public FileMoveResp move(FileMoveReq fileMoveReq) {
        // oss 下载用户的文件
        InputStream inputStream = null;
        try {
            inputStream = ossService.downloadFile(fileMoveReq.getBucketName(), fileMoveReq.getOssPath());
        } catch (Exception e) {
            log.error("文件下载失败,桶名:{},路径:{}",fileMoveReq.getBucketName(),fileMoveReq.getOssPath(),e);
            return FileMoveResp.builder().code("500").message(e.toString()).build();
        }
        // 文件上传至sftp
        Map<String, SftpServer> supplierSftpServerMap = configs.getSupplierSftpServer();
        SftpServer sftpServer = supplierSftpServerMap.get(fileMoveReq.getSupplierSftpUserName());
        String folder="/home/"+fileMoveReq.getSupplierSftpUserName()+"/voice/records/"+ DateUtils.convert2Str(new Date(),DateUtils.YMD);
        String fileSuffix = StringUtils.substringAfterLast(fileMoveReq.getOssPath(), ".");
        String fileName=fileMoveReq.getUid()+"_"+System.currentTimeMillis()+"."+fileSuffix;
        try {
            sftpService.uploadForIsV2(sftpServer,inputStream,folder,fileName);
        } catch (Exception e) {
            log.error("文件上传sftp失败,uid:{}",fileMoveReq.getUid(),e);
            return FileMoveResp.builder().code("500").message(e.toString()).build();
        }
        return FileMoveResp.builder().code("200").build();
    }
}
