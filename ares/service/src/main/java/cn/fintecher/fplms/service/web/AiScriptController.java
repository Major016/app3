package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.model.request.AIScriptPointDetailReq;
import cn.fintecher.fplms.common.model.request.ScriptRecommendQueryReq;
import cn.fintecher.fplms.common.model.response.AIScriptListResp;
import cn.fintecher.fplms.common.model.response.AIScriptPointDetailResp;
import cn.fintecher.fplms.common.model.response.AIScriptStatusResp;
import cn.fintecher.fplms.service.service.AiScriptService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ai剧本对接接口
 */
@RestController
@RequestMapping("/api/aiScript")
public class AiScriptController {

    @Autowired
    private AiScriptService aiScriptService;


    /**
     * 查询AI剧本状态信息(不包含scriptContent)
     *
     * @param req 查询请求
     * @return 剧本状态信息
     */
    @ApiOperation(value = "AI剧本状态信息")
    @PostMapping("/query/status")
    public AIScriptStatusResp queryAiScriptSummary(@RequestBody ScriptRecommendQueryReq req) {
        return aiScriptService.queryAiScriptSummary(req);
    }

    /**
     * 查询AI剧本列表(script内容截断30字符)
     *
     * @param req 查询请求
     * @return 剧本列表(script截断)
     */
    @ApiOperation(value = "AI剧本列表查询(script截断30字符)")
    @PostMapping("/query/list")
    public AIScriptListResp queryAiScriptList(@RequestBody ScriptRecommendQueryReq req) {
        return aiScriptService.queryAiScriptList(req);
    }

    /**
     * 查询AI剧本详情(根据uid流水号++point返回完整script)
     *
     * @param req 详情查询请求
     * @return 指定思路的完整话术
     */
    @ApiOperation(value = "AI剧本详情查询(根据uid+流水号+point返回完整script)")
    @PostMapping("/query/detail")
    public AIScriptPointDetailResp queryAiScriptDetail(@RequestBody AIScriptPointDetailReq req) {
        return aiScriptService.queryAiScriptPointDetail(req);
    }
}
