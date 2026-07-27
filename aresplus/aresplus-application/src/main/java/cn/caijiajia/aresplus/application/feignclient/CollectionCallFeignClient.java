package cn.caijiajia.aresplus.application.feignclient;

import cn.caijiajia.aresplus.dto.req.AIStopCallRequest;
import cn.caijiajia.collection.common.resp.amque.QuerySocialRelationResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * collection
 */
@FeignClient(name = "collection", path = "/collection")
public interface CollectionCallFeignClient {
    /**
     * 停止指定案件编号的呼叫。
     *
     * @param request 包含案件编号等信息的请求体，类型为AIStopCallRequest。
     *                该请求体用于指定要停止呼叫的案件。
     * @return 返回一个String类型的结果，通常为操作的结果信息或标识。
     */
    @PostMapping("/record/stopCallByCaseNumber")
    public String stopCallByCaseNumber(@RequestBody AIStopCallRequest request);

    /**
     * 查询社会关系-是否本人
     * @param customerCode 客户编号
     * @param phone 手机号
     * @return 是否本人
     */
    @GetMapping(value = "/amque/historyCust/querySocialRelation")
    public QuerySocialRelationResp querySocialRelation(@RequestParam("customerCode") String customerCode, @RequestParam("phone") String phone);

}
