package cn.caijiajia.collectioncore.controller.aibot;

import cn.caijiajia.collectioncore.common.ServiceConstant;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AibotBase;
import cn.caijiajia.collectioncore.service.aibot.AiBotService;
import cn.caijiajia.feign.client.HttpClientForward;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * AI 机器人控制器
 * @author wangdayong
 * @date 2025/04/16
 */
@RestController
@RequestMapping("/aibot")
@Api(tags = "渠道账户服务")
public class AiBotController {
    @Autowired
    private AiBotService aiBotService;
    @Autowired
    private HttpClientForward httpClientForward;

    /**
     * 查询 AIBOT 基地
     *
     * @param aibotId aibot id
     * @return 结果 dto< aibot base>
     */
    @GetMapping("/getAibotBase")
    @ApiOperation("查询机器人配置")
    public ResultDto<AibotBase> queryAibotBase(@RequestParam("aibotId") String aibotId) {
        return ResultDto.success(aiBotService.queryAibotBase(aibotId));
    }
    /**
     * 获取 AI Bot 会话聊天
     *
     * @param request  请求
     * @param response 响应
     */
    @GetMapping("/{session_id}/chat_list")
    @ApiOperation("查询会话聊天记录")
    public void getAiBotSessionChat(HttpServletRequest request, HttpServletResponse response) {
        httpClientForward.forwardByServiceId(request, response, ServiceConstant.AIBOTENGINE_SERVICE_NAME, request.getRequestURI().replace(ServiceConstant.ROOT_URL, "/" + ServiceConstant.AIBOTENGINE_SERVICE_NAME));
    }
    /**
     * 执行 AI 机器人
     *
     * @param request  请求
     * @param response 响应
     */
    @PostMapping("/excute")
    @ApiOperation("机器人执行")
    public void excuteAiBot(HttpServletRequest request, HttpServletResponse response) {
        httpClientForward.forwardByServiceId(request, response, ServiceConstant.AIBOTENGINE_SERVICE_NAME, request.getRequestURI().replace(ServiceConstant.ROOT_URL, "/" + ServiceConstant.AIBOTENGINE_SERVICE_NAME));
    }
}
