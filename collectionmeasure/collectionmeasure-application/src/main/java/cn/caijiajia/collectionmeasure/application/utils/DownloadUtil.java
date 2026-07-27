package cn.caijiajia.collectionmeasure.application.utils;

import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * DownloadUtil
 *
 * @author shijianpeng
 */
@Slf4j
public class DownloadUtil {

    /**
     * 通过HTTP响应下载文本文件
     *
     * @param response HTTP响应对象，用于设置响应头信息以及输出文件内容。
     * @param body     要下载的文本文件内容。
     */
    public static void downloadStringAsTxt(HttpServletResponse response, String fileName, String body) {
        // 设置响应头信息，指定响应内容类型为文本，以及设置附件下载的文件名
        response.setContentType("text/plain");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + ".txt\"");
        // 将字符串内容写入响应的输出流
        try (OutputStream outputStream = response.getOutputStream()) {
            outputStream.write(body.getBytes(StandardCharsets.UTF_8));
            outputStream.flush();
        } catch (IOException e) {
            log.error("download file error,fileName:{},body:{}", fileName, body, e);
        }
    }

}
