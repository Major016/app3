package cn.caijiajia.collectioncore.feignclient;

import cn.caijiajia.collectioncore.common.ServiceConstant;
import cn.caijiajia.collectioncore.common.resp.AiCallCountResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * 输入项
 *
 * @author shijianpeng
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface InputItemFeignClient {
    /**
     * 昨日注册本人电话接通次数AC
     *
     * @param uid uid
     * @return String
     */
    @GetMapping(value = "/getCallsSelfCntAcYd")
    String getCallsSelfCntAcYd(@RequestParam("uid") String uid);

    /**
     * 今日注册本人电话接通次数AC
     *
     * @param uid uid
     * @return String
     */
    @GetMapping(value = "/getCallsSelfCntAcTd")
    String getCallsSelfCntAcTd(@RequestParam("uid") String uid);


    @GetMapping(value = "/getPhoneCallCnt")
    Map<String, Long> getPhoneCallCnt(@RequestParam(value = "phone", required = false) String phone);


    @GetMapping(value = "/getTotalCallCnt")
    Map<String, Long> getTotalCallCnt();


    @GetMapping(value = "/getPhoneIsSelf")
    Boolean getPhoneIsSelf(@RequestParam(value = "uid", required = false) String uid, @RequestParam(value = "phone", required = false) String phone);



    /**
     * 计算号码当天在AI新平台的外呼次数
     * @param phone
     * @return
     */
    @GetMapping(value = "/aicallcnt/{phone}")
    String aiCallCnt(@PathVariable("phone")  String phone);


    /**
     * 查询客户当日的AI外呼次数及接通次数
     * @param uid
     * @param outboundObjectType see cn.caijiajia.collectioncore.domain.enums.AiTaskOutboundObjectTypeEnum
     * @return
     */
    @GetMapping(value = "/getAiCallCount")
    AiCallCountResp getAiCallCount(@RequestParam(value = "uid") String uid, @RequestParam(value = "outboundObjectType") String outboundObjectType);
}
