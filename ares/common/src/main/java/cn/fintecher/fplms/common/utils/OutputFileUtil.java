package cn.fintecher.fplms.common.utils;

import org.apache.commons.io.FileUtils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * @Author: jian.li
 * @Description:
 * @Date 2018/11/27
 */
public class OutputFileUtil {


    /**
     * @param message
     * @return
     */
    public static String createLongFile(List<String> message) {

        String filePath = FileUtils.getTempDirectoryPath().concat(File.separator)
                .concat(ShortUUID.generateShortUuid()).concat("log.txt");

        Path fPath = Paths.get(filePath);
        if (!Files.exists(fPath)) {
            try {
                Files.createFile(fPath);
            } catch (IOException e) {
                e.printStackTrace();
                return null;
            }
        }

        //创建BufferedWriter
        try {
            BufferedWriter bfw = Files.newBufferedWriter(fPath);
            for (String s : message) {
                bfw.write(s);
                bfw.write("\r\n");
            }
            bfw.flush();
            bfw.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return filePath;
    }
}
