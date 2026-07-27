package cn.caijiajia.collectioncore.service.feign;

import cn.caijiajia.collectioncore.common.ServiceConstant;
import cn.caijiajia.collectioncore.common.req.CallBackRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/27 21:31
 */
@FeignClient(name = "listhub", path = "/listhub")
public interface ListhubClient {

    @GetMapping(value = "/input/queryContentByUid")
    public String queryContentByUid(@RequestParam(value = "uid") String uid ,
                                       @RequestParam(value = "configCode") String configCode ,
                                       @RequestParam(value = "domain") String domain,
                                       @RequestParam(value = "content") String content);

}
