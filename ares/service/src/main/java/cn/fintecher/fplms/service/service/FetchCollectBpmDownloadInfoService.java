package cn.fintecher.fplms.service.service;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.entity.domain.FetchCollectBpmDownloadInfo;
import cn.fintecher.fplms.service.feign.CollectionFeignClient;
import cn.fintecher.fplms.service.repository.FetchCollectBpmDownloadInfoRepository;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.apache.commons.io.IOUtils;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;

/**
 * The type Fetch collect bpm download info service.
 */
@Slf4j
@Service
public class FetchCollectBpmDownloadInfoService {

    @Autowired
    private FetchCollectBpmDownloadInfoRepository fetchCollectBpmDownloadInfoRepository;
    @Value("${ares.oss.bucketName}")
    private String bucketName;
    @Autowired
    private OssService ossService;
    @Autowired
    private CollectionFeignClient collectionFeignClient;

    /**
     * Down load info by toekn.
     *
     * @param toekn    the toekn
     * @param response the response
     */
    public void downLoadInfoByToekn(String toekn,HttpServletResponse response) {
        String downloadId = collectionFeignClient.getDownloadIdByToken(toekn);
        log.info("下载文件信息：{}",downloadId);
        if (StringUtils.isBlank(downloadId)) {
            throw new CjjClientException(10001,"文件不存在");
        }
        FetchCollectBpmDownloadInfo bpmDownloadInfo = fetchCollectBpmDownloadInfoRepository.getDownLoadInfoById(downloadId);
        if(bpmDownloadInfo==null){
            throw new CjjClientException(10001,"文件不存在1");
        }
        InputStream inputStream = ossService.downloadFile(bucketName,bpmDownloadInfo.getFileUrl());
        try {
            response.setContentType("application/octet-stream; charset=utf-8");
            response.setHeader("Content-Disposition","attachment;filename="+ URLEncoder.encode(bpmDownloadInfo.getFileName(), "utf-8"));
            IOUtils.copy(inputStream,response.getOutputStream(),1024*1024);
        } catch (IOException e) {
            log.info("下载失败",e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }finally {
            // 确保资源关闭（静默关闭避免二次异常）
            IOUtils.closeQuietly(inputStream, null); // 自动处理null值
        }

    }

}
