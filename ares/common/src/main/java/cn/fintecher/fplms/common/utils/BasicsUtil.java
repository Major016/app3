package cn.fintecher.fplms.common.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * The type Basics util.
 */
public class BasicsUtil {
    private static final Logger logger = LoggerFactory.getLogger(BasicsUtil.class);


    /**
     * Get bytes byte [ ].
     *
     * @param in the in
     * @return the byte [ ]
     * @throws Exception the exception
     */
    public static byte[] getBytes(InputStream in) throws Exception {
        byte[] data = null;
        try {
            ByteArrayOutputStream swapStream = new ByteArrayOutputStream();
            byte[] buff = new byte[100];
            int rc = 0;
            while ((rc = in.read(buff, 0, 100)) > 0) {
                swapStream.write(buff, 0, rc);
            }
            data = swapStream.toByteArray();
        } catch (IOException e) {
            logger.error("文件流转换失败",e);
            e.printStackTrace();
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    logger.error("文件流关闭失败",e);
                    e.printStackTrace();
                }
            }
        }
        return data;
    }
}
