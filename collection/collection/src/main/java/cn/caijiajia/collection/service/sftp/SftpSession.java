package cn.caijiajia.collection.service.sftp;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.util.FileUtils;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.SftpException;
import lombok.Cleanup;
import org.springframework.util.Assert;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.List;

/**
 * Created by admin on 17/6/21.
 */
public class SftpSession {

    private final com.jcraft.jsch.Session jschSession;

    private volatile ChannelSftp channel;

    public SftpSession(com.jcraft.jsch.Session jschSession) {
        Assert.notNull(jschSession, "jschSession must not be null");
        this.jschSession = jschSession;

        connect();
    }

    public void close() {
        if (this.jschSession.isConnected()) {
            this.jschSession.disconnect();
        }
    }

//    public void forceClose() {
//        this.channel.disconnect();
//        this.jschSession.disconnect();
//    }

    public boolean isOpen() {
        return this.jschSession.isConnected();
    }

    public void connect() {
        try {
            if (!this.jschSession.isConnected()) {
                this.jschSession.connect();
                this.channel = (ChannelSftp) this.jschSession.openChannel("sftp");
            }
            if (this.channel != null && !this.channel.isConnected()) {
                this.channel.connect();
            }
        } catch (JSchException e) {
            throw new IllegalStateException("failed to connect", e);
        }
    }

    public void upload(InputStream inputStream, String folder, String fileName) {
        try {
            mkdirs(folder);
            channel.put(inputStream, fileName);
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
    }

    public void upload(String filePath, String folder, String fileName) {

        try {
            mkdirs(folder);
            @Cleanup InputStream inputStream = new FileInputStream(filePath);
            channel.put(inputStream, fileName);
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
    }

    public InputStream get(String filePath) {
        try {
            return channel.get(filePath);
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
    }

    private void mkdirs(String path) throws Exception {
        String[] folders = path.split("/");
        channel.cd("/");

        for (String folder : folders) {
            if (folder.length() > 0 && !folder.contains(".")) {
                try {
                    channel.cd(folder);
                } catch (SftpException e) {
                    channel.mkdir(folder);
                    channel.cd(folder);
                }
            }
        }
    }

    public List<ChannelSftp.LsEntry> getFiles(String fileFolder) {
        try {
            return channel.ls(fileFolder);
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
    }

    public void deleteDir(String folder) {

        try {
            channel.rmdir(folder);
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
    }

    public void delete(String file) {

        try {
            channel.rm(file);
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
    }

    public void tranSftp2S3(String file, S3Service s3Service, String avayaBucketName) {
        try {
            channel.cd(file);
            List<ChannelSftp.LsEntry> files = channel.ls(".");
            for (ChannelSftp.LsEntry f : files) {
                if (!".".equals(f.getFilename())
                        && !"..".equals(f.getFilename()))
                if (f.getAttrs().isDir()) {
                    tranSftp2S3(f.getFilename(), s3Service, avayaBucketName);
                } else {
                    // 上传文件到s3
                    String pwd = channel.pwd();
                    InputStream fileStream = channel.get(f.getFilename());
                    File tempFile = new File(CollectionConstants.TMP_AVAYA_SFTP_FILE_2_s3_FOLDER+"/"+f.getFilename());
                    FileUtils.copyFile(fileStream, tempFile);
                    s3Service.uploadFile(avayaBucketName, CollectionConstants.AVAYA_SFTP+pwd, tempFile);

                    try {
                        tempFile.delete();
                    }catch (Exception e) {
                    }
                    // 删除该文件
                    channel.rm(f.getFilename());
                }
            }
            channel.cd("..");
            channel.rmdir(file);
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
    }

}
