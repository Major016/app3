package cn.caijiajia.collection.service.sftp;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.collection.bo.sftp.SftpServer;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.util.SFTPUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.SftpException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.*;
import java.util.List;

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

    private CacheSftpSessionFactory sftpSessionFactory;

    @PostConstruct
    public void initBean() {
        initSession();
    }

    public void initSession() {
        SftpServer sftpServer = configs.getSftpServer();

        sftpSessionFactory = new CacheSftpSessionFactory(sftpServer.getUsername(),
                sftpServer.getPassword(), sftpServer.getHost(), sftpServer.getPort());
    }

    public void upload(InputStream inputStream, String folder, String fileName) {
        if (sftpSessionFactory == null) {
            initSession();
        }

        SftpSession session = sftpSessionFactory.getSftpSession();
        try {
            session.upload(inputStream, folder, fileName);
        } catch (Exception e) {
            log.warn("sftp上传文件异常：", e);
        } finally {
            sftpSessionFactory.returnSession(session);
        }
    }

    public void upload(String filePath, String folder, String fileName) {
        if (sftpSessionFactory == null) {
            initSession();
        }

        SftpSession session = sftpSessionFactory.getSftpSession();
        try {
            session.upload(filePath, folder, fileName);
        } catch (Exception e) {
            log.warn("sftp上传文件异常：", e);
        } finally {
            sftpSessionFactory.returnSession(session);
        }
    }

    public InputStream get(String filePath) {
        if (sftpSessionFactory == null) {
            initSession();
        }

        SftpSession session = sftpSessionFactory.getSftpSession();
        InputStream inputStream = null;
        try {
            inputStream = session.get(filePath);
        } catch (Exception e) {
            log.warn("sftp下载文件{}异常：", filePath, e);
        } finally {
            sftpSessionFactory.returnSession(session);
        }

        return inputStream;
    }

    public List<ChannelSftp.LsEntry> getFiles(String fileFolder) {
        if (sftpSessionFactory == null) {
            initSession();
        }

        SftpSession session = sftpSessionFactory.getSftpSession();
        List<ChannelSftp.LsEntry> files = null;
        try {
            files = session.getFiles(fileFolder);
        } catch (Exception e) {
            log.warn("sftp获取文件列表异常：", e);
        } finally {
            sftpSessionFactory.returnSession(session);
        }

        return files;
    }

    public void delete(String file) {
        if (sftpSessionFactory == null) {
            throw new CjjServerException(ErrorResponseConstants.UPLOAD_SERVER_ERROR_CODE,
                    ErrorResponseConstants.GET_UPLOAD_SESSION_FACTORY_ERROR_MSG);
        }

        SftpSession session = sftpSessionFactory.getSftpSession();
        try {
            session.delete(file);
        } catch (Exception e) {
            log.warn("sftp删除文件夹异常：", e);
        } finally {
            sftpSessionFactory.returnSession(session);
        }
    }

    public void tranSftp2S3(String folder, S3Service s3Service, String avayaBucketName) {
        if (sftpSessionFactory == null) {
            throw new CjjServerException(ErrorResponseConstants.UPLOAD_SERVER_ERROR_CODE,
                    ErrorResponseConstants.GET_UPLOAD_SESSION_FACTORY_ERROR_MSG);
        }

        SftpSession session = sftpSessionFactory.getSftpSession();
        try {
            session.tranSftp2S3(folder, s3Service, avayaBucketName);
        } catch (Exception e) {
            log.warn("sftp删除文件夹异常：", e);
        } finally {
            sftpSessionFactory.returnSession(session);
        }
    }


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
        try {
            sftp.login();
            return sftp.upload(sftpFolder, sftpFileName, inputStream);
        } finally {
            sftp.logout();
        }
    }

    /**
     * 新的调取方式，可以开启关闭连接，灵活使用，以上的调取方式只能一个连接，扩展性不好
     */
    /**
     * 目录不存在创建
     * 上传流到sftp中
     *
     * @param sftpServer
     * @param inputStream
     * @param sftpFolder
     * @param sftpFileName
     */
    public void uploadForIsByMk(SftpServer sftpServer, InputStream inputStream, String sftpFolder, String sftpFileName) {
        SFTPUtil sftp = new SFTPUtil(sftpServer);

        try {
            sftp.login();
            sftp.uploadMkDir(sftpFolder, sftpFileName, inputStream);
        } catch (Exception e) {
            throw new CjjClientException(1000100, "uploadForIsByMk上传文件到sftp异常：{}", JSONObject.toJSONString(sftpServer), e);
        } finally {
            sftp.logout();
        }

    }

    public boolean uploadForByte(SftpServer sftpServer, byte[] fileByte, String sftpFolder, String sftpFileName) {
        return uploadForIs(sftpServer, new ByteArrayInputStream(fileByte), sftpFolder, sftpFileName);
    }

    /**
     * 上传流到sftp中
     *
     * @param sftpServer
     * @param sftpFolder
     * @param sftpFileName
     */
    public void deleteForFile(SftpServer sftpServer, String sftpFolder, String sftpFileName) {
        SFTPUtil sftp = new SFTPUtil(sftpServer);
        try {
            sftp.login();
            sftp.delete(sftpFolder, sftpFileName);
        } catch (SftpException e) {
            e.printStackTrace();
        } finally {
            sftp.logout();
        }

    }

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
    public void uploadForIsV2(SftpServer sftpServer, InputStream inputStream, String sftpFolder, String sftpFileName) {
        SFTPUtil sftp = new SFTPUtil(sftpServer);
        try {
            sftp.login();
            sftp.uploadV2(sftpFolder, sftpFileName, inputStream);
        } catch (Exception e) {
            throw new CjjServerException(1000100, "uploadForIsByMk上传文件到sftp异常", e);
        } finally {
            sftp.logout();
        }
    }
}
