package cn.caijiajia.themis.application.utils;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.springframework.http.HttpHeaders;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * The type Feign client utils.
 */
@Slf4j
public class FeignClientUtils {

    /**
     * 文件下载
     * @param feignResponse feignResponse
     * @param response response
     */
    public static void feignRes2ServletRes2(Response feignResponse, HttpServletResponse response) {
        // 文件下载
        Response.Body body = feignResponse.body();
        try (InputStream inputStream = body.asInputStream();
             // 输出流
             OutputStream outputStream = response.getOutputStream()) {
            // 设置文件名
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION, feignResponse.headers().get(HttpHeaders.CONTENT_DISPOSITION).toString().replace("[", "").replace("]", ""));
            // 文件下载
            IOUtils.copy(inputStream, outputStream);
        } catch (Exception e) {
            log.info("feignClientRes转换httpServletRes失败:", e);
            throw new CjjClientException(ResponseCode.FEIGNCLIENT_RES_2_HTTPSERVLET_RES_ERROR.getCode(),
                    ResponseCode.FEIGNCLIENT_RES_2_HTTPSERVLET_RES_ERROR.getMsg());
        }
    }
}
