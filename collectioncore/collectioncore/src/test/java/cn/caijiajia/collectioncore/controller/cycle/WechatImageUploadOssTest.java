package cn.caijiajia.collectioncore.controller.cycle;

import com.aliyun.oss.common.utils.IOUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.test.context.ActiveProfiles;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 *微信图片上传oss测试
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@ActiveProfiles("local")
public class WechatImageUploadOssTest {



    @Test
    public void ossUploadTest() throws IOException {


        File outputFile = new File("/Users/andone1024/Downloads/668851464740705612.jpg");
        InputStream fileInputStream = new FileInputStream(outputFile);
        File file = new File("58de49d5304b7ea4279f14ee6c586177#58de49d5304b7ea4279f14ee6c586177");
        FileUtils.copyToFile(fileInputStream, file);
        boolean checkFile = IOUtils.checkFile(file);
        assert checkFile;
    }

    @Test
    public void weChatImageDownloa() {
        String recordFileUrl="/sfdf/fewef/fds#fdsfs";
        String fileName = StringUtils.substringAfterLast(recordFileUrl, "/");
        if (fileName.contains("#")) {
            recordFileUrl=StringUtils.substringBeforeLast(recordFileUrl,"#");
        }
        Assert.assertNotNull(recordFileUrl);
        assert(!recordFileUrl.contains("#"));
    }

}
