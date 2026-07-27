package cn.caijiajia.aresplus.application.utils;

import cn.caijiajia.aresplus.dto.common.Constants;
import cn.hutool.core.util.IdUtil;
import org.junit.jupiter.api.Test;

import java.io.File;

class HttpClientUtilsTest {

    @Test
    void testDownloadFile() {
        // Setup
        // Run the test
        String pathName = Constants.TMP_ZIP_FOLDER + "/";
        String fileName = IdUtil.fastSimpleUUID() + ".zip";
        HttpClientUtils.downloadFile("https://www.baidu.com", pathName, fileName);

        // Verify the results
        File file = new File(pathName + fileName);
        assert file.delete();
    }
}
