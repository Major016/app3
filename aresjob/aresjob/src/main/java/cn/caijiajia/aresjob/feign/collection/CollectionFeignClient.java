package cn.caijiajia.aresjob.feign.collection;


import cn.caijiajia.aresplus.dto.req.AIStopCallRequest;
import cn.caijiajia.collectionchannel.dto.req.repair.RepairResultQueryReq;
import cn.caijiajia.collectionchannel.dto.resp.repair.RepairResultQueryResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "collection", path = "/collection")
public interface CollectionFeignClient {

    /**
     * 获取客户专项标签
     */
    @GetMapping("/outsource/queryCustSpecialFlag")
    String queryCustSpecialFlag(@RequestParam("uid") String uid);

    /**
     * 获取客户投诉
     */
    @GetMapping("/outsource/queryCustComplainPoint")
    String queryCustComplainPoint(@RequestParam("uid") String uid);

    /**
     * ai停催
     */
    @PostMapping("/record/stopCall")
    String stopCall(@RequestBody AIStopCallRequest request);

    /**
     * 查询amque历史客户联系方式
     *//*
    @GetMapping(value = "/amque/historyCust/queryPhoneNumber")
    public QueryPhoneNumberResp queryPhoneNumber(@RequestParam("id") Long id, @RequestParam("isSelf")String isSelf);

    *//**
     * 查询社会关系-是否本人
     *//*
    @GetMapping(value = "/amque/historyCust/querySocialRelation")
    public QuerySocialRelationResp querySocialRelation(@RequestParam("customerCode") String customerCode, @RequestParam("phone") String phone);

    *//**
     * 查询系统自有标签
     *//*
    @PostMapping(value = "/queryValueListByUid")
    public Map<String,String> queryValueListByUid(@RequestBody QueryValueListReq req);*/

}
