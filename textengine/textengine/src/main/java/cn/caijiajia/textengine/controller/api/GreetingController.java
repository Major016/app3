package cn.caijiajia.textengine.controller.api;

import cn.caijiajia.textengine.common.req.api.GreetingReq;
import cn.caijiajia.textengine.common.resp.ResultResp;
import cn.caijiajia.textengine.common.resp.api.GreetingResp;
import cn.caijiajia.textengine.service.GreetingService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 开场白接口
 *
 * @author yaosongbing
 **/
@Slf4j
@RestController
@RequestMapping("/api/greeting")
@Api(tags = "开场白接口", description = "开场白接口")
public class GreetingController {

    @Resource
    private GreetingService greetingService;


    /**
     * 生成开场白
     *
     * @param req req
     * @return ResultResp<GreetingResp>
     */
    @PostMapping("/generate")
    public ResultResp<GreetingResp> generate(@RequestBody @Valid GreetingReq req) {
        return greetingService.generate(req);
    }


}
