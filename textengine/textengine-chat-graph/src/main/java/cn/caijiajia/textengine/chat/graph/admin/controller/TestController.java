package cn.caijiajia.textengine.chat.graph.admin.controller;

import cn.caijiajia.textengine.chat.graph.engine.FlowExecutionEngine;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecuteCommand;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecuteResult;
import cn.caijiajia.textengine.common.resp.ResultResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 流程引擎手动测试 Controller。
 *
 * @author AI
 * @since 2026-05-11
 */
@Slf4j
@RestController
@RequestMapping("/test")
@Api(tags = "流程引擎测试")
public class TestController {

    /**
     * 流程执行引擎，用于连接真实数据库、配置中心、LLM 与 API 调用链路执行手动测试。
     */
    @Autowired
    private FlowExecutionEngine flowExecutionEngine;

    /**
     * 执行生产流程测试。
     * <p>
     * 新流程调用时不传 flowInstanceId；续执行时传入上一次返回的 flowInstanceId。
     *
     * @param command 生产流程执行命令
     * @return 流程执行结果
     */
    @PostMapping("/flow/execute-prod")
    @ApiOperation(value = "执行生产流程测试")
    public ResultResp<FlowExecuteResult> executeProd(@RequestBody @Valid FlowExecuteCommand command) {
        FlowExecuteResult result = flowExecutionEngine.executeProd(command);
        return ResultResp.success(result);
    }
}
