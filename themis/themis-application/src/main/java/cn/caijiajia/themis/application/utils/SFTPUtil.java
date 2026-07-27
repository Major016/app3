package cn.caijiajia.themis.application.utils;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.domain.system.SftpServer;
import com.jcraft.jsch.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Properties;

/**
 * The type Sftp util.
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
     * 连接超时时间(单位:毫秒)
     */
    private int connectTimeout = 5000;
    /**
     * Socket超时时间，数据传输超时控制(单位:毫秒)
     */
    private int socketTimeout = 300000;
    /**
     * 心跳间隔时间(单位:毫秒)
     */
    private int serverAliveInterval = 30000;
    /**
     * 心跳失败最大次数
     */
    private int serverAliveCountMax = 3;

    /**
     * 构造基于密码认证的sftp对象
     *
     * @param username the username
     * @param password the password
     * @param host     the host
     * @param port     the port
     */
    public SFTPUtil(String username, String password, String host, int port) {
        this.username = username;
        this.password = password;
        this.host = host;
        this.port = port;
    }

    /**
     * 构造基于秘钥认证的sftp对象
     *
     * @param username   the username
     * @param host       the host
     * @param port       the port
     * @param privateKey the private key
     */
    public SFTPUtil(String username, String host, int port, String privateKey) {
        this.username = username;
        this.host = host;
        this.port = port;
        this.privateKey = privateKey;
    }

    /**
     * Instantiates a new Sftp util.
     *
     * @param sftpServer the sftp server
     */
    public SFTPUtil(SftpServer sftpServer) {
        this.username = sftpServer.getUsername();
        this.password = sftpServer.getPassword();
        this.host = sftpServer.getHost();
        this.port = sftpServer.getPort();
        // 设置超时配置，如果未配置则使用默认值
        if (sftpServer.getConnectTimeout() != null) {
            this.connectTimeout = sftpServer.getConnectTimeout();
        }
        if (sftpServer.getSocketTimeout() != null) {
            this.socketTimeout = sftpServer.getSocketTimeout();
        }
        if (sftpServer.getServerAliveInterval() != null) {
            this.serverAliveInterval = sftpServer.getServerAliveInterval();
        }
        if (sftpServer.getServerAliveCountMax() != null) {
            this.serverAliveCountMax = sftpServer.getServerAliveCountMax();
        }
    }

    /**
     * Instantiates a new Sftp util.
     */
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
            // 配置心跳机制，防止长时间传输时连接被服务器断开
            config.put("ServerAliveInterval", String.valueOf(serverAliveInterval));
            config.put("ServerAliveCountMax", String.valueOf(serverAliveCountMax));
            session.setConfig(config);
            // 设置 session 连接超时时间
            session.connect(connectTimeout);

            Channel channel = session.openChannel("sftp");
            // 设置 channel 连接超时时间
            channel.connect(connectTimeout);

            sftp = (ChannelSftp) channel;

            // 设置 Socket 超时，防止数据传输时永久阻塞
            session.setTimeout(socketTimeout);

            log.debug("SFTP连接成功,host:{},port:{},connectTimeout:{}ms,socketTimeout:{}ms,serverAliveInterval:{}ms",
                    host, port, connectTimeout, socketTimeout, serverAliveInterval);
        } catch (JSchException e) {
            log.error("sftp服务初始化失败，用户名：{}，{}，{}，{}", host, port, username, password, e);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "sftp登录失败，用户名：" + username);
        }
    }

    /**
     * 关闭连接 server
     */
    public void logout() {
        if (sftp != null && sftp.isConnected()) {
                sftp.disconnect();
        }
        if (session != null && session.isConnected()) {
                session.disconnect();
        }
    }


    /**
     * 将输入流的数据上传到sftp作为文件。文件完整路径=basePath+directory
     *
     * @param directory    上传到该目录
     * @param sftpFileName sftp端文件名
     * @param input        the input
     * @return the boolean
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

    /**
     * 将输入流的数据上传到sftp作为文件。文件完整路径=basePath+directory
     * 自动创建目录
     *
     * @param directory    上传到该目录
     * @param sftpFileName sftp端文件名
     * @param input        the input
     */
    public void uploadMkDir(String directory, String sftpFileName, InputStream input) {
        try {
            try {
                sftp.ls(directory);
            } catch (Exception e) {
                sftp.mkdir(directory);
            }

            if (directory != null && !"".equals(directory)) {
                sftp.cd(directory);
            }
            //上传文件
            sftp.put(input, sftpFileName);
        } catch (Exception e) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "uploadMkDir上传文件到sftp异常：{}", directory, e);
        }
    }

    /**
     * Cd.
     *
     * @param directory the directory
     * @throws SftpException the sftp exception
     */
    public void cd(String directory) throws SftpException {
        if (directory != null && !"".equals(directory) && !"/".equals(directory)) {
            sftp.cd(directory);
        }

    }


    /**
     * 下载文件。
     *
     * @param directory    下载目录
     * @param downloadFile 下载的文件
     * @param saveFile     存在本地的路径
     */
    public void download(String directory, String downloadFile, String saveFile) {

        File file;
        try {
            if (directory != null && !"".equals(directory)) {
                sftp.cd(directory);
            }
            file = new File(saveFile);
            sftp.get(downloadFile, new FileOutputStream(file));
        } catch (SftpException | FileNotFoundException e) {
            log.error("sftp文件下载异常");
        }

    }

    /**
     * 下载文件
     *
     * @param directory    下载目录
     * @param downloadFile 下载的文件名
     * @return 字节数组 file
     * @throws IOException   the io exception
     * @throws SftpException the sftp exception
     */
    public File downloadFile(String directory, String downloadFile) throws IOException, SftpException {

        login();
        try {
            if (directory != null && !"".equals(directory)) {
                sftp.cd(directory);
            }
        } catch (SftpException e) {
            log.warn("进入文件目录: {}发生异常", directory, e);
            return null;
        }

        File file = new File(downloadFile);
        try (FileOutputStream outputStream = new FileOutputStream(file)) {
            sftp.get(downloadFile, outputStream);
            return file;
        } catch (SftpException e) {
            log.warn("下载文件发生异常", e);
            return null;
        } finally {
            logout();
        }
    }

    /**
     * 下载文件
     *
     * @param directory    下载目录
     * @param downloadFile 下载的文件名
     * @return java.io.File file
     * @throws IOException   the io exception
     * @throws SftpException the sftp exception
     */
    public File downloadFileWithoutLogin(String directory, String downloadFile) throws IOException, SftpException {

        try {
            if (directory != null && !"".equals(directory)) {
                sftp.cd(directory);
            }
        } catch (SftpException e) {
            log.warn("进入文件目录: {}发生异常", directory, e);
            return null;
        }

        File file = new File(downloadFile);
        try (FileOutputStream outputStream = new FileOutputStream(file)) {
            sftp.get(downloadFile, outputStream);
            return file;
        } catch (SftpException e) {
            log.warn("下载文件发生异常", e);
        }
        return null;
    }

    /**
     * 下载文件
     *
     * @param directory    下载目录
     * @param downloadFile 下载的文件名
     * @return 字节数组 byte [ ]
     * @throws SftpException the sftp exception
     * @throws IOException   the io exception
     */
    public byte[] download(String directory, String downloadFile) throws SftpException, IOException {
        if (directory != null && !"".equals(directory)) {
            sftp.cd(directory);
        }
        InputStream is = sftp.get(downloadFile);

        return IOUtils.toByteArray(is);
    }

    /**
     * 下载文件
     *
     * @param downloadFile 下载的文件名
     * @return 字节数组 input stream
     * @throws SftpException the sftp exception
     */
    public InputStream downloadForIs(String downloadFile) throws SftpException {
        return sftp.get(downloadFile);
    }


    /**
     * 删除文件
     *
     * @param directory  要删除文件所在目录
     * @param deleteFile 要删除的文件
     * @throws SftpException the sftp exception
     */
    public void delete(String directory, String deleteFile) throws SftpException {
        if (directory != null && !"".equals(directory)) {
            sftp.cd(directory);
        }
        sftp.rm(deleteFile);
    }

    /**
     * 删除目录
     *
     * @param directory 路劲
     * @param folder    目录
     * @throws SftpException sftp异常
     */
    public void deleteDir(String directory, String folder) throws SftpException {
        if (directory != null && !"".equals(directory)) {
            sftp.cd(directory);
        }
        sftp.rmdir(folder);
    }

    /**
     * 将输入流上传到SFTP服务器，作为文件
     *
     * @param directory    上传到SFTP服务器的路径
     * @param sftpFileName 上传到SFTP服务器后的文件名
     * @param input        输入流
     * @throws SftpException the sftp exception
     */
    public void uploadMkDirV2(String directory, String sftpFileName, InputStream input) throws SftpException {
        long start = System.currentTimeMillis();
        boolean isSuccess = false;
        try {
            // 如果文件夹不存在，则创建文件夹
            try {
                sftp.ls(directory);
                isSuccess = true;
            } catch (Exception e) {
                isSuccess = this.createDir(directory);
            }
            // 切换到指定文件夹
            if (isSuccess) {
                sftp.cd(directory);
            } else {
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "uploadMkDir目录创建异常:" + directory);
            }
        } catch (SftpException e) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "uploadMkDir上传文件到sftp异常:" + directory);
        }
        sftp.put(input, sftpFileName);
        log.debug("文件上传成功！！ 耗时：{}ms", (System.currentTimeMillis() - start));
    }


    /**
     * 创建一个文件目录
     *
     * @param createPath 路径
     * @return boolean
     */
    public boolean createDir(String createPath) {
        try {
            if (isDirExist(createPath)) {
                this.sftp.cd(createPath);
                return true;
            }
            String[] pathArry = createPath.split("/");
            StringBuilder filePath = new StringBuilder("/");
            for (String path : pathArry) {
                if (path.equals("")) {
                    continue;
                }
                filePath.append(path).append("/");
                if (isDirExist(filePath.toString())) {
                    sftp.cd(filePath.toString());
                } else {
                    // 建立目录
                    sftp.mkdir(filePath.toString());
                    // 进入并设置为当前目录
                    sftp.cd(filePath.toString());
                }
            }
            this.sftp.cd(createPath);
        } catch (SftpException e) {
            log.error("目录创建异常！", e);
            return false;
        }
        return true;
    }


    /**
     * 判断目录是否存在
     *
     * @param directory 路径
     * @return boolean
     */
    public boolean isDirExist(String directory) {
        boolean isDirExistFlag = false;
        try {
            SftpATTRS sftpATTRS = this.sftp.lstat(directory);
            isDirExistFlag = true;
            return sftpATTRS.isDir();
        } catch (Exception e) {
            if (e.getMessage().equalsIgnoreCase("no such file")) {
                isDirExistFlag = false;
            }
        }
        return isDirExistFlag;
    }


    /**
     * Create dir v 2.
     *
     * @param sftpPath the sftp path
     * @throws SftpException the sftp exception
     */
    public void createDirV2(String sftpPath) throws SftpException {
        // 设置路径从/开始
        if (!sftpPath.startsWith(Constants.SEPARATOR)) {
            sftpPath = Constants.SEPARATOR + sftpPath;
        }
        // 设置路径为根目录
        sftp.cd(Constants.SEPARATOR);
        // 遍历路径，并建立每个不存在的目录
        String[] pathArr = sftpPath.split(Constants.SEPARATOR);
        for (String path : pathArr) {
            // 空目录
            if (StringUtils.isBlank(path)) {
                continue;
            }
            // 是否目录存在
            if (!isDirExist(path)) {
                // 不存在，则建立目录
                sftp.mkdir(path);
            }
            // 继续下钻
            sftp.cd(path);
        }
        // 创建目录后,cd到指定路径
        sftp.cd(sftpPath);
    }

    /**
     * 将输入流的数据上传到sftp作为文件。文件完整路径=basePath+directory
     *
     * @param directory    上传到该目录
     * @param sftpFileName sftp端文件名
     * @param inputStream  the input stream
     * @throws SftpException the sftp exception
     */
    public void uploadV2(String directory, String sftpFileName, InputStream inputStream) throws SftpException {
        if (StringUtils.isNotBlank(directory)) {
            // 如果路径不存在，创建目录
            createDirV2(directory);
            //上传文件
            sftp.put(inputStream, sftpFileName);
        }
    }

    /**
     * 上传文件，支持断点续传
     *
     * @param localFileFullPath 本地文件全路径
     * @param remoteFilePath    远程文件路径
     * @param fileName          文件名称
     * @return boolean true 上传成功，false 上传失败
     * @throws SftpException SFTP 操作异常
     * @throws IOException   文件读写异常
     */
    public boolean uploadWithBreakContinue(String localFileFullPath, String remoteFilePath, String fileName) throws SftpException, IOException {
        // 设置路径从/开始
        if (!remoteFilePath.startsWith(Constants.SEPARATOR)) {
            remoteFilePath = Constants.SEPARATOR + remoteFilePath;
        }
        // 如果路径不存在，创建目录
        this.createDirV2(remoteFilePath);
        // 读取文件
        File file = new File(localFileFullPath);
        // 本地文件大小
        long localBytes = file.length();
        // 远程文件全路径
        String remoteFileFullPath = remoteFilePath + Constants.SEPARATOR + fileName;
        // 文件断点上传
        sftp.put(localFileFullPath, remoteFileFullPath, new ProgressMonitor(localBytes, remoteFileFullPath), ChannelSftp.RESUME);
        // 检查文件传输是否已经完成
        SftpATTRS sftpAttrs = sftp.lstat(remoteFileFullPath);
        long remoteBytes = sftpAttrs.getSize();
        // 文件传输是否已经完成
        boolean uploadSuc = remoteBytes == localBytes;
        log.debug("File upload completed,isSuc:{}", uploadSuc);
        return uploadSuc;
    }

    /**
     * 进度监控
     */
    public static class ProgressMonitor implements SftpProgressMonitor {
        /**
         * 总大小
         */
        private final long totalBytes;
        /**
         * 已传输的字节数
         */
        private long transferredBytes = 0;
        /**
         * 远程文件路径
         */
        private final String remoteFilePath;

        /**
         * 构造进度监控器
         *
         * @param totalBytes     文件总字节数
         * @param remoteFilePath 远程文件路径
         */
        public ProgressMonitor(long totalBytes, String remoteFilePath) {
            this.totalBytes = totalBytes;
            this.remoteFilePath = remoteFilePath;
        }

        @Override
        public void init(int op, String src, String dest, long max) {
            log.debug("init,op:{},src:{},dest:{},max:{}", op, src, dest, max);
        }

        @Override
        public boolean count(long bytes) {
            transferredBytes += bytes;
            // 计算进度
            BigDecimal percentage = new BigDecimal(transferredBytes).multiply(new BigDecimal(100))
                    .divide(new BigDecimal(totalBytes), 2, RoundingMode.HALF_UP);
            log.debug("Transferred:{},transferredBytes:{},totalBytes:{},percentage:{}%", remoteFilePath, transferredBytes, totalBytes, percentage);
            return true;
        }

        @Override
        public void end() {
            log.debug("end");
        }
    }

}
