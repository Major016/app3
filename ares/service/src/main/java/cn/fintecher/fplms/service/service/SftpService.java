package cn.fintecher.fplms.service.service;


import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.SftpServer;
import cn.fintecher.fplms.service.utils.SFTPUtil;
import cn.hutool.core.util.RandomUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * @author changyong
 * @date 2018/9/11 | 下午2:24
 * @Description: avaya文件处理使用sftp 服务器上传下载功能实现
 */
@Service
@Slf4j
public class SftpService {

    @Autowired
    private Configs configs;


    /**
     * 新的调取方式，可以开启关闭连接，灵活使用，以上的调取方式只能一个连接，扩展性不好
     */
    /**
     * 上传流到sftp中
     *
     * @param sftpServer
     * @param inputStream
     * @param sftpFolder
     * @param sftpFileName
     */
    public boolean uploadForIs(SftpServer sftpServer, InputStream inputStream, String sftpFolder, String sftpFileName) {
        SFTPUtil sftp = new SFTPUtil(sftpServer);
        int tryNum = configs.getSftpUploadReTryNum();
        int execNum=tryNum+1;
        for(int i=1;i<execNum;i++){
            try {
                //随机停一段时间，减少并发
                try{
                    Thread.sleep(RandomUtil.randomLong(800l,8000l));
                }catch (InterruptedException e){

                }
                sftp.login();
                return sftp.upload(sftpFolder, sftpFileName, inputStream);
            }catch (Exception e){
                if (i < tryNum) {
                    log.warn("uploadForIs retryNum:{}",i,e);
                    continue;
                } else {
                    throw e;
                }
            }finally{
                sftp.logout();
            }
        }
        return true;
    }




    public boolean uploadForByte(SftpServer sftpServer, byte[] fileByte, String sftpFolder, String sftpFileName) {
        return uploadForIs(sftpServer, new ByteArrayInputStream(fileByte), sftpFolder, sftpFileName);
    }

}
