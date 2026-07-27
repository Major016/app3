package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.SftpServer;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class SftpServiceTest {
    @Mock
    Configs configs;
    @InjectMocks
    SftpService sftpService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testUploadForIs() throws Exception {
        when(configs.getSftpUploadReTryNum()).thenReturn(Integer.valueOf(0));

        boolean result = sftpService.uploadForIs(new SftpServer("username", "password", "host", Integer.valueOf(0), "path", "newpath"), null, "sftpFolder", "sftpFileName");
        Assert.assertEquals(true, result);
    }

    @Test
    public void testUploadForByte() throws Exception {
        when(configs.getSftpUploadReTryNum()).thenReturn(Integer.valueOf(0));

        boolean result = sftpService.uploadForByte(new SftpServer("username", "password", "host", Integer.valueOf(0), "path", "newpath"), new byte[]{(byte) 0}, "sftpFolder", "sftpFileName");
        Assert.assertEquals(true, result);
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme