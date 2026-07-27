package cn.caijiajia.collectionengine.feign;

import cn.caijiajia.collectionengine.req.SendELayerLetterReq;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2021/11/15
 */
@FeignClient(name = "collection" , path = "/collection")
public interface CollectionFeignClient {

    @PostMapping("/electronic/lawyerLetter")
    String sendELawyerLetter(SendELayerLetterReq sendELayerLetterReq);

    /**
     * 获取amq委外客户信息
     */
    @GetMapping("/outsource/queryAmqOutCaseInfo")
    Map<String,Object> queryAmqOutCaseInfo(@RequestParam("uid") String uid);
}
