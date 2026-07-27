package cn.caijiajia.themis.application.utils;

import com.alibaba.fastjson.util.IOUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * FileUtil
 *
 * @author shijianpeng
 */
@Slf4j
public class FileUtil {
    private static final Logger logger = LoggerFactory.getLogger(FileUtil.class);

    /**
     * 读取
     *
     * @param inputStream inputStream
     * @return List<String> list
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

    /**
     * 输入流转为Base64
     *
     * @param inputStream inputStream
     * @return String string
     */
    public static String tryConvertToBase64(InputStream inputStream) {
        try {
            return convertToBase64(inputStream);
        } catch (Exception e) {
            log.error("error", e);
            return StringUtils.EMPTY;
        }
    }

    /**
     * 输入流转为Base64
     *
     * @param inputStream 输入流
     * @return String base64后的文件内容
     * @throws IOException e
     */
    public static String convertToBase64(InputStream inputStream) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
        }
        byte[] data = outputStream.toByteArray();
        return Base64.getEncoder().encodeToString(data);
    }

    /**
     * 输入流转为byte[]
     *
     * @param inputStream inputStream
     * @return String byte [ ]
     */
    public static byte[] tryConvertToByte(InputStream inputStream) {
        try {
            return convertToByte(inputStream);
        } catch (Exception e) {
            log.error("error", e);
            return null;
        }
    }

    /**
     * 输入流转为byte[]
     *
     * @param inputStream 输入流
     * @return String base64后的文件内容
     * @throws IOException e
     */
    public static byte[] convertToByte(InputStream inputStream) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
        }
        return outputStream.toByteArray();
    }

    /**
     * Copy file.
     *
     * @param in  the in
     * @param dst the dst
     * @throws IOException the io exception
     */
    public static final void copyFile(final InputStream in, final File dst) throws IOException {
        final OutputStream out = new FileOutputStream(dst);
        copyFile(in, out);
    }

    /**
     * Copy file.
     *
     * @param in  the in
     * @param dst the dst
     * @throws IOException the io exception
     */
    public static final void copyFile(final InputStream in,  String dst) throws IOException {
        File file = new File(dst);
        if (!file.exists()) {
            File parentFile = file.getParentFile();
            if (!parentFile.exists()) {
                parentFile.mkdirs();
            }
            file.createNewFile();
        }
        final OutputStream out = new FileOutputStream(file);
        copyFile(in, out);
    }

    /**
     * Write file to output.
     *
     * @param file the file
     * @param os   the os
     */
    public static void writeFileToOutput(File file,OutputStream os) {
        FileInputStream is =null;
        try {
            is = new FileInputStream(file);
            copyFile(is,os);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            IOUtils.close(is);
        }
    }

    /**
     * Copy file.
     *
     * @param in  the in
     * @param out the out
     * @throws IOException the io exception
     */
    public static void copyFile(final InputStream in, final OutputStream out)
            throws IOException {
        final byte[] buf = new byte[1024];
        int len;
        while ((len = in.read(buf)) > 0) {
            out.write(buf, 0, len);
        }
        in.close();
        out.close();
    }

}
