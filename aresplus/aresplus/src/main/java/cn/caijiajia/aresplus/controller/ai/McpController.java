package cn.caijiajia.aresplus.controller.ai;

import cn.caijiajia.aresplus.application.service.AiModelService;
import cn.caijiajia.aresplus.domain.bo.call.McpCallRecordBo;
import cn.caijiajia.aresplus.dto.req.ai.McpQueryRequest;
import cn.caijiajia.aresplus.dto.resp.ai.McpQueryResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

/**
 * MCP (Model Context Protocol) 控制器
 * <p>
 * 提供基于 MCP 协议的 AI 模型上下文管理相关接口,包括:
 * <ul>
 *   <li>会话上下文查询</li>
 *   <li>对话历史管理</li>
 *   <li>上下文数据检索</li>
 * </ul>
 *
 * @author caijiajia
 * @since 2021/12/27
 */
@RestController
@RequestMapping("/api/ai/mcp")
@Api(value = "MCP 相关接口", tags = "MCP 模型上下文协议")
public class McpController {

    @Resource
    private AiModelService aiModelService;


    /**
     * MCP 通话记录查询接口
     * <p>
     * 根据入催客户UID、时间范围、通话时长、电话码等条件,查询符合条件的通话记录。
     * <ul>
     *   <li>按自然日圈定时间范围</li>
     *   <li>按拨打时间降序排序,返回最新的N条记录</li>
     *   <li>支持通话时长过滤</li>
     *   <li>支持电话码过滤(可选)</li>
     * </ul>
     *
     * @param request MCP 通话查询请求参数
     * @return MCP 通话查询响应结果,包含通话记录列表
     */
    @PostMapping(value = "/queryFollowup")
    @ApiOperation(value = "MCP 通话记录查询", notes = "查询入催客户的通话记录,支持时间范围、通话时长、电话码等条件过滤")
    public McpQueryResponse queryFollowup(@RequestBody @Validated McpQueryRequest request) {

        List<McpCallRecordBo> callRecords = aiModelService.queryFollowup( request);
        int tatal = CollectionUtils.isEmpty(callRecords)?0:callRecords.size();

        // 构造响应对象
        return McpQueryResponse.builder()
                .code(200)
                .message("查询成功")
                .data(callRecords)
                .total(tatal)
                .build();
    }
}
