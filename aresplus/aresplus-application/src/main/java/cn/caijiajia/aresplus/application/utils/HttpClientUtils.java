package cn.caijiajia.aresplus.application.utils;

import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.io.FileTypeUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.http.HttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * HttpClientUtils
 *
 * @author shijianpeng
 */
@Slf4j
public class HttpClientUtils {

    /**
     * 下载文件
     *
     * @param url      url
     * @param filePath 文件目录
     * @param filename 文件名称
     */
    public static void downloadFile(String url, String filePath, String filename) {
        HttpURLConnection httpConn = null;
        InputStream inputStream = null;
        FileOutputStream outputStream = null;
        try {
            URL targetUrl = new URL(url);
            httpConn = (HttpURLConnection) targetUrl.openConnection();
            int responseCode = httpConn.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                log.error("downloadFile error,url:{},filePath:{},responseCode:{}", url, filePath, responseCode);
                return;
            }
            inputStream = httpConn.getInputStream();
            // 如果目录不存在，则创建
            createFileIfNotExists(filePath);
            outputStream = new FileOutputStream(filePath + filename);
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
        } catch (IOException e) {
            log.error("downloadFile error,url:{},filePath:{}", url, filePath, e);
        } finally {
            try {
                if (outputStream != null) {
                    outputStream.close();
                }
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException e) {
                log.error("Error closing streams,url:{},filePath:{}", url, filePath, e);
            }
            if (httpConn != null) {
                httpConn.disconnect();
            }
        }
    }

    /**
     * 下载文件
     *
     * @param url      url
     * @param filePath 文件目录
     * @param filename 文件名称
     */
    public static void downloadFileForHttps(String url, String filePath, String filename) {
        InputStream inputStream = null;
        FileOutputStream outputStream = null;
        // 发送get请求
        CloseableHttpClient client = HttpClients.createDefault();
        HttpGet request = new HttpGet(url);
        try {
            // 请求
            CloseableHttpResponse response = client.execute(request);
            // 请求发送成功，并得到响应
            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                // 读取服务器返回过来的json字符串数据
                inputStream = response.getEntity().getContent();
                // 如果目录不存在，则创建
                createFileIfNotExists(filePath);
                // 读取并写入本地文件
                outputStream = new FileOutputStream(filePath + filename);
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }
        } catch (IOException e) {
            log.error("get error:{}", url, e);
        } finally {
            try {
                if (outputStream != null) {
                    outputStream.close();
                }
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException e) {
                log.error("Error closing streams,url:{},filePath:{}", url, filePath, e);
            }
            // 释放连接
            request.releaseConnection();
            try {
                // 关闭
                client.close();
            } catch (IOException e) {
                log.error("error", e);
            }
        }
    }

    /**
     * 下载文件再上传
     * @param url       url
     * @param filePath  filePath
     * @param fileName  filename
     * @return File
     */
    public static File downloadFileForHttpsWithFileType(String url, String filePath, String fileName) {
        InputStream inputStream = null;
        FileOutputStream outputStream = null;
        // 发送get请求
        CloseableHttpClient client = HttpClients.createDefault();
        HttpGet request = new HttpGet(url);
        try {
            // 请求
            CloseableHttpResponse response = client.execute(request);
            // 请求发送成功，并得到响应
            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                // 读取服务器返回过来的json字符串数据
                inputStream = response.getEntity().getContent();

                //判断文件名是否有后缀
                Map<String, List<String>> params = HttpUtil.decodeParams(url, "UTF-8");
                String newFileName = fileName;
                // 下载文件
                if(MapUtil.isNotEmpty(params)){
                    String filename = params.get("filename").get(0);
                    if(StringUtils.isNotEmpty(filename)){
                        String decodedStr = Base64.decodeStr(filename);
                        String[] split = decodedStr.split("\\.");
                        if(split.length > 1){
                            String type = split[split.length - 1];
                            newFileName = newFileName + "." + type;
                        }
                    }
                }
                // 如果目录不存在，则创建
                createFileIfNotExists(filePath);
                // 读取并写入本地文件
                outputStream = new FileOutputStream(filePath + newFileName);
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                return new File(filePath + newFileName);
            }
        } catch (IOException e) {
            log.error("get error:{}", url, e);
        } finally {
            try {
                if (outputStream != null) {
                    outputStream.close();
                }
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException e) {
                log.error("Error closing streams,url:{},filePath:{}", url, filePath, e);
            }
            // 释放连接
            request.releaseConnection();
            try {
                // 关闭
                client.close();
            } catch (IOException e) {
                log.error("error", e);
            }
        }
        return null;
    }

    /**
     * 如果目录不存在，则创建
     *
     * @param filePath 文件目录
     */
    public static void createFileIfNotExists(String filePath) {
        File file = new File(filePath);
        // 判断文件路径是否存在
        if (file.exists()) {
            return;
        }
        boolean result = file.mkdirs();
        if (!result) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.FILE_CREATE_ERROR_MSG);
        }
    }
}
