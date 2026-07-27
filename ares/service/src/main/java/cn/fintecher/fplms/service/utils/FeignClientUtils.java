package cn.fintecher.fplms.service.utils;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.springframework.http.HttpHeaders;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.io.OutputStream;

@Slf4j
public class FeignClientUtils {

    public static void feignResp2ServletResp(Response feignResponse, HttpServletResponse response) {
        Response.Body body = feignResponse.body();
        try (InputStream inputStream = body.asInputStream();
             OutputStream outputStream = response.getOutputStream()) {
            response.setContentType(feignResponse.headers().get(HttpHeaders.CONTENT_TYPE).stream().findFirst().get());
            IOUtils.copy(inputStream, outputStream);
        } catch (Exception e) {
            log.info("获取录音失败:", e);
            throw new CjjClientException(422, "获取录音失败");
        }
    }

    /**
     * 没有headers
     * @param feignResponse
     * @param response
     */
    public static void feignRes2ServletRes(Response feignResponse, HttpServletResponse response) {
        Response.Body body = feignResponse.body();
        try (InputStream inputStream = body.asInputStream();
             OutputStream outputStream = response.getOutputStream()) {
            IOUtils.copy(inputStream, outputStream);
        } catch (Exception e) {
            log.info("feignClientRes转换httpServletRes失败:", e);
            throw new CjjClientException(ErrorResponseConstant.FEIGNCLIENT_RES_2_HTTPSERVLET_RES_ERROR_CODE,
                    ErrorResponseConstant.FEIGNCLIENT_RES_2_HTTPSERVLET_RES_ERROR_MSG);
        }
    }

    /**
     * 文件下载
     * @param feignResponse
     * @param response
     */
    public static void feignRes2ServletRes2(Response feignResponse, HttpServletResponse response) {
        Response.Body body = feignResponse.body();
        try (InputStream inputStream = body.asInputStream();
             OutputStream outputStream = response.getOutputStream()) {
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION, feignResponse.headers().get(HttpHeaders.CONTENT_DISPOSITION).toString().replace("[", "").replace("]", ""));
            IOUtils.copy(inputStream, outputStream);
        } catch (Exception e) {
            log.info("feignClientRes转换httpServletRes失败:", e);
            throw new CjjClientException(ErrorResponseConstant.FEIGNCLIENT_RES_2_HTTPSERVLET_RES_ERROR_CODE,
                    ErrorResponseConstant.FEIGNCLIENT_RES_2_HTTPSERVLET_RES_ERROR_MSG);
        }
    }
}
