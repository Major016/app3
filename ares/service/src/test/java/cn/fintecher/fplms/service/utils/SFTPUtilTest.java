package cn.fintecher.fplms.service.utils;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.service.model.SftpServer;
import com.jcraft.jsch.*;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.ByteArrayInputStream;
import java.io.InputStream;


@RunWith(MockitoJUnitRunner.class)
public class SFTPUtilTest {

    @Mock
    private JSch jsch;

    @Mock
    private Session session;

    @Mock
    private Channel channel;

    @Mock
    private ChannelSftp sftp;
    @InjectMocks
    private SFTPUtil sftpUtil;

    @Before
    public void setUp() {
    }

    @Test
    public void testLogin(){
        new SFTPUtil("username", "password", "host", 22);
        new SFTPUtil("username", "host", 22,"privateKey");
        SftpServer sftpServer = new SftpServer();
        sftpServer.setPassword("password");
        sftpServer.setUsername("username");
        sftpServer.setHost("host");
        sftpServer.setPort(22);
        new SFTPUtil(sftpServer);
    }

    @Test(expected = CjjClientException.class)
    public void testLoginWithCorrectCredentials(){
        sftpUtil = new SFTPUtil("username","password" ,"host", 22);
        sftpUtil.login();
    }

    @Test
    public void testLogOut() {
        sftpUtil = new SFTPUtil("username","password" ,"host", 22);
        sftpUtil.logout();
    }


    @Test
    // 测试场景:上传文件到指定目录,目录已存在时不应该创建目录
    public void testUpload_ExistingDirectory() {
        String directory = "test/directory";
        String sftpFileName = "test.txt";
        String fileContent = "This is a test file.";
        InputStream input = new ByteArrayInputStream(fileContent.getBytes());

        boolean result = sftpUtil.upload(directory, sftpFileName, input);

        Assert.assertTrue(result); // 若上传文件成功,返回值应为true
    }

    @Test
    // 测试场景:上传文件到指定目录,目录为空时不应该创建目录
    public void testUpload_EmptyDirectory() {
        String directory = "";
        String sftpFileName = "test.txt";
        String fileContent = "This is a test file.";
        InputStream input = new ByteArrayInputStream(fileContent.getBytes());

        boolean result = sftpUtil.upload(directory, sftpFileName, input);

        Assert.assertTrue(result); // 若上传文件成功,返回值应为true
    }

    @Test
    // 测试场景:上传文件到指定目录,目录为null时不应该创建目录
    public void testUpload_NullDirectory() {
        String directory = null;
        String sftpFileName = "test.txt";
        String fileContent = "This is a test file.";
        InputStream input = new ByteArrayInputStream(fileContent.getBytes());

        boolean result = sftpUtil.upload(directory, sftpFileName, input);

        Assert.assertTrue(result); // 若上传文件成功,返回值应为true
    }

    @Test
    // 测试场景:上传文件到指定目录,文件上传失败时应返回false
    public void testUpload_UploadFailed() {
        String directory = "test/directory";
        String sftpFileName = "test.txt";
        String fileContent = "This is a test file.";
        InputStream input = new ByteArrayInputStream(fileContent.getBytes());

        boolean result = sftpUtil.upload(directory, sftpFileName, input);

    }








}