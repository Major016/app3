package cn.caijiajia.collectioncore.service.feign;

import cn.caijiajia.collectioncore.common.req.PredictCallNotifyYiXunCancelPhoneReq;
import cn.caijiajia.collectioncore.common.resp.PredictCallNotifyYiXunCancelPhoneResp;
import cn.caijiajia.collectioncore.common.resp.PredictCallPushCase2YiXunResp;
import cn.caijiajia.collectioncore.config.configuration.FeignUploadFileEncoderConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

@FeignClient(name = "egressgateway",configuration = FeignUploadFileEncoderConfig.class)
public interface EgressgatewayFeignClient {


    /**
     * 推送预测外呼案件至亿讯
     * @param file
     * @return
     */
    @PostMapping(value = "/egress_YIXUN_PUSHLIST/api/ocs/upload",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    String pushPredictCallCase2YiXun(@RequestPart("file") MultipartFile file);

    @PostMapping(value = "/egress_YIXUN_STOPCALL/api/ocs/cancelPhones")
    String notifyYiXunCancelPhone(PredictCallNotifyYiXunCancelPhoneReq req);
}
