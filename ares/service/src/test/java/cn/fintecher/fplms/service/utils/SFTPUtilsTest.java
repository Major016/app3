package cn.fintecher.fplms.service.utils;

import cn.hutool.extra.ssh.Sftp;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class SFTPUtilsTest {

    @InjectMocks
    private SFTPUtils sftpUtils;


    @Test
    public void testConnect() {
        String username = "testUser";
        String host = "testHost";
        int port = 22;
        String password = "testPassword";
        sftpUtils = new SFTPUtils(host,port,username,password);
        sftpUtils.connect();

    }
}
