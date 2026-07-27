package cn.caijiajia.aresplus.application.feignclient;

import cn.caijiajia.aresplus.dto.req.ai.AiViewSimilarityReq;
import cn.caijiajia.aresplus.dto.resp.FeignCommonResult;
import cn.caijiajia.aresplus.dto.vo.ai.ViewSimilarityVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 证件识别
 */
@FeignClient(value = "certificatedetection", path = "certificatedetection")
public interface CertificatedetectionFeignClient {

    /**
     * 相似度搜索
     * @param  req req
     * @return FeignCommonResult<List<List<ViewSimilarityVo>>>
     */
    @PostMapping("/search")
    FeignCommonResult<List<List<ViewSimilarityVo>>> search(@RequestBody AiViewSimilarityReq req);

}
