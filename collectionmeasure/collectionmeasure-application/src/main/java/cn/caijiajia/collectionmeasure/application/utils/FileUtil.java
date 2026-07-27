package cn.caijiajia.collectionmeasure.application.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * FileUtil
 *
 * @author shijianpeng
 */
public class FileUtil {
    private static final Logger logger = LoggerFactory.getLogger(FileUtil.class);

    /**
     * 读取
     *
     * @param inputStream inputStream
     * @return List<String>
     */
    public static List<String> readFileInput(InputStream inputStream) {
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        List<String> lineContentList = new ArrayList<>();
        String line;
        try {
            while ((line = reader.readLine()) != null) {
                lineContentList.add(line);
            }
        } catch (IOException e) {
            logger.error("error", e);
        } finally {
            try {
                reader.close();
            } catch (IOException e) {
                logger.error("error", e);
            }
        }
        return lineContentList;
    }

}
