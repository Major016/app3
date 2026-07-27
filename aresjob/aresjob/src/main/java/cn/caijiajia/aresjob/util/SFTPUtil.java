package cn.caijiajia.aresjob.util;


import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.jcraft.jsch.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.*;
import java.util.Objects;
import java.util.Properties;
import java.util.Vector;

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

    public InputStream getInputStream(String filePath) throws SftpException {
        return sftp.get(filePath);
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

    /**
     * 将输入流的数据上传到sftp作为文件。文件完整路径=basePath+directory
     * 自动创建目录
     *
     * @param directory    上传到该目录
     * @param sftpFileName sftp端文件名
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
            throw new CjjClientException(1000100, "uploadMkDir上传文件到sftp异常：{}", directory, e);
        }
    }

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

        File file = null;
        try {
            if (directory != null && !"".equals(directory)) {
                sftp.cd(directory);
            }
            file = new File(saveFile);
            sftp.get(downloadFile, new FileOutputStream(file));
        } catch (SftpException | FileNotFoundException e) {
            e.printStackTrace();
            if (file != null) {
                file.delete();
            }
        }

    }

    /**
     * 下载文件
     *
     * @param directory    下载目录
     * @param downloadFile 下载的文件名
     * @return 字节数组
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
     * @return java.io.File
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
     * @return 字节数组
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
     * @return 字节数组
     */
    public InputStream downloadForIs(String downloadFile) throws SftpException {
        return sftp.get(downloadFile);
    }


    /**
     * 删除文件
     *
     * @param directory  要删除文件所在目录
     * @param deleteFile 要删除的文件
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
     * 删除目录下，所有文件
     *
     * @param directory 目录
     */
    public void deleteDir(String directory) {
        try {
            Vector<ChannelSftp.LsEntry> files = sftp.ls(directory);
            for (ChannelSftp.LsEntry entry : files) {
                // 排除特殊目录
                String name = entry.getFilename();
                if (".".equals(name) || "..".equals(name)) {
                    // 跳过
                    continue;
                }
                if (entry.getAttrs().isDir()) {
                    String path = directory + "/" + entry.getFilename();
                    // 删除该目录下所有文件
                    this.deleteDir(path);
                    // 删除该目录
                    sftp.rmdir(path);
                } else {
                    sftp.rm(directory + "/" + entry.getFilename());
                    log.info("delete directory:{},fileName:{}", directory, entry.getFilename());
                }
            }
        } catch (SftpException e) {
            log.error("delete directory:{}", directory, e);
        }
    }

    /**
     * 列出目录下的文件
     *
     * @param directory 要列出的目录
     */
    public Vector<?> listFiles(String directory) throws SftpException {
        return sftp.ls(directory);
    }

    public String pwd() throws SftpException {
        return sftp.pwd();
    }

    public int countFilesByType(String directory, String type) throws SftpException {
        Vector<ChannelSftp.LsEntry> ls = sftp.ls(directory);
        int count = 0;
        if (CollectionUtils.isNotEmpty(ls)) {
            for (ChannelSftp.LsEntry lsEntry : ls) {
                String filename = lsEntry.getFilename();
                if (Objects.nonNull(filename) && filename.endsWith("." + type)) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * 将输入流上传到SFTP服务器，作为文件
     *
     * @param directory    上传到SFTP服务器的路径
     * @param sftpFileName 上传到SFTP服务器后的文件名
     * @param input        输入流
     * @throws SftpException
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
                ;
            }
            // 切换到指定文件夹
            if (isSuccess) {
                sftp.cd(directory);
            } else {
                throw new CjjClientException(1000100, "uploadMkDir目录创建异常!", directory);
            }
        } catch (SftpException e) {
            throw new CjjClientException(1000100, "uploadMkDir上传文件到sftp异常：{}", directory, e);
        }
        sftp.put(input, sftpFileName);
        log.info("文件上传成功！！ 耗时：{}ms", (System.currentTimeMillis() - start));
    }


    /**
     * 创建一个文件目录
     *
     * @param createPath 路径
     * @return
     */
    public boolean createDir(String createPath) {
        try {
            if (isDirExist(createPath)) {
                this.sftp.cd(createPath);
                return true;
            }
            String pathArry[] = createPath.split("/");
            StringBuffer filePath = new StringBuffer("/");
            for (String path : pathArry) {
                if (path.equals("")) {
                    continue;
                }
                filePath.append(path + "/");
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
     * @return
     */
    public boolean isDirExist(String directory) {
        boolean isDirExistFlag = false;
        try {
            SftpATTRS sftpATTRS = this.sftp.lstat(directory);
            isDirExistFlag = true;
            return sftpATTRS.isDir();
        } catch (Exception e) {
            if (e.getMessage().toLowerCase().equals("no such file")) {
                isDirExistFlag = false;
            }
        }
        return isDirExistFlag;
    }


    public void createDirV2(String sftpPath) throws SftpException {
        sftp.cd("/");
        String pathArry[] = sftpPath.split("/");
        for (String path : pathArry) {
            if (path.equals("")) {
                continue;
            }
            if (isDirExist(path)) {
                sftp.cd(path);
            } else {
                //建立目录
                sftp.mkdir(path);
                //进入并设置为当前目录
                sftp.cd(path);
            }
        }
        sftp.cd(sftpPath);
    }


    /**
     * 将输入流的数据上传到sftp作为文件。文件完整路径=basePath+directory
     *
     * @param directory    上传到该目录
     * @param sftpFileName sftp端文件名
     */
    public void uploadV2(String directory, String sftpFileName, InputStream inputStream) throws SftpException {
        if (StringUtils.isNotBlank(directory)) {
            // 如果路径不存在，创建目录
            createDirV2(directory);
            //上传文件
            sftp.put(inputStream, sftpFileName);
        }
    }


}
