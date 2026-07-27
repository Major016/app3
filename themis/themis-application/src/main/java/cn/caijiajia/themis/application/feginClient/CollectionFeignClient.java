package cn.caijiajia.themis.application.feginClient;

import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/*
*CollectionFeignClient
*
 */
@FeignClient(
        name = "collection",
        path = "/collection"
)
public interface CollectionFeignClient {


    /**
     * 获取mediate
     *
     * @param uid
     * @return
     */
    @RequestMapping(value = "/feature/new/getMediateByUid", method = RequestMethod.GET)
    public Map<String, Object> getMediateByUid(@RequestParam("uid") String uid);

    /**
     * 根据uid查调解结案透传信息
     *
     * @param uid uid
     * @return Map<String, Object>
     */
    @ApiOperation(value = "根据uid查调解结案透传信息", notes = "根据uid查调解结案透传信息", httpMethod = "GET")
    @RequestMapping(value = "/feature/new/getMediateResolveInputByUid", method = RequestMethod.GET)
    Map<String, Object> getMediateResolveInputByUid(@RequestParam("uid") String uid);
}
