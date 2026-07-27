package cn.fintecher.fplms.service.utils;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.when;

/**
 * @author
 */
@RunWith(MockitoJUnitRunner.class)
public class ZipUtilTest {

    @Mock
    private MultipartFile multipartFile;

    @Test
    public void testZipFiles() throws Exception {
        List<MultipartFile> files = Collections.singletonList(multipartFile);

        when(multipartFile.getBytes()).thenReturn(new byte[]{});
        when(multipartFile.getOriginalFilename()).thenReturn("");

        byte[] result = ZipUtil.zipFiles(files);
    }
}