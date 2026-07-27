package cn.fintecher.fplms.service.utils;


import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.service.model.SftpServer;
import com.jcraft.jsch.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.*;
import java.nio.file.Files;
import java.util.Objects;
import java.util.Properties;
import java.util.Vector;

/**
 * @author changyong
 * @date 2020/3/8 | 6:58 PM
 * @Description
 */
@Slf4j
public class SFTPUtil {

    private ChannelSftp sftp;

    private Session session;
    /**
     * SFTP 登录用户名
     */
    private String username;
    /**
     * SFTP 登录密码
     */
    private String password;
    /**
     * 私钥
     */
    private String privateKey;
    /**
     * SFTP 服务器地址IP地址
     */
    private String host;
    /**
     * SFTP 端口
     */
    private int port;


    /**
     * 构造基于密码认证的sftp对象
     */
    public SFTPUtil(String username, String password, String host, int port) {
        this.username = username;
        this.password = password;
        this.host = host;
        this.port = port;
    }

    /**
     * 构造基于秘钥认证的sftp对象
     */
    public SFTPUtil(String username, String host, int port, String privateKey) {
        this.username = username;
        this.host = host;
        this.port = port;
        this.privateKey = privateKey;
    }

    public SFTPUtil(SftpServer sftpServer) {
        this.username = sftpServer.getUsername();
        this.password = sftpServer.getPassword();
        this.host = sftpServer.getHost();
        this.port = sftpServer.getPort();
    }

    public SFTPUtil() {
    }


    /**
     * 连接sftp服务器
     */
    public void login() {
        try {
            JSch jsch = new JSch();
            // 设置私钥
            if (privateKey != null) {
                jsch.addIdentity(privateKey);
            }

            session = jsch.getSession(username, host, port);

            if (password != null) {
                session.setPassword(password);
            }
            Properties config = new Properties();
            config.put("StrictHostKeyChecking", "no");

            session.setConfig(config);
            session.connect();

            Channel channel = session.openChannel("sftp");
            channel.connect();

            sftp = (ChannelSftp) channel;
        } catch (JSchException e) {
            log.warn("sftp服务初始化失败，用户名：{}，{}，{}，{}", host, port, username, password, e);
            throw new CjjClientException(40000, "sftp登录失败，用户名：" + username);
        }
    }

    /**
     * 关闭连接 server
     */
    public void logout() {
        if (sftp != null) {
            if (sftp.isConnected()) {
                sftp.disconnect();
            }
        }
        if (session != null) {
            if (session.isConnected()) {
                session.disconnect();
            }
        }
    }


    /**
     * 将输入流的数据上传到sftp作为文件。文件完整路径=basePath+directory
     *
     * @param directory    上传到该目录
     * @param sftpFileName sftp端文件名
     */
    public boolean upload(String directory, String sftpFileName, InputStream input) {
        try {
            if (StringUtils.isNotBlank(directory)) {
                // 如果路径不存在，创建目录
                String[] split = directory.split("/");
                boolean isFile;
                StringBuilder filePath = new StringBuilder("/");
                for (int i = 0; i < split.length; i++) {
                    String dir = split[i];
                    if ("".equals(dir)) {
                        continue;
                    }
                    filePath.append(dir).append("/");
                    try {
                        sftp.cd(filePath.toString());
                        isFile = true;
                    } catch (SftpException e) {
                        log.warn("当前目录不存在，{}", filePath);
                        isFile = false;
                    }
                    if (!isFile) {
                        sftp.mkdir(dir);
                        sftp.cd(filePath.toString());
                    }
                }
            }
            //上传文件
            sftp.put(input, sftpFileName);
            return true;
        } catch (SftpException e) {
            log.warn("上传sftp文件失败", e);
            return false;
        }
    }

















    






















}
