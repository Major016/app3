package cn.caijiajia.aresplus.controller.aiassist;

import cn.caijiajia.aresplus.application.service.aiassist.AiAssistOperateService;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistOperateManualSubmitRequest;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistOperateStrategyRequest;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistOperateStrategySubmitRequest;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistOperateTypeRequest;
import cn.caijiajia.aresplus.dto.resp.aiassist.AiAssistOperateManualResponse;
import cn.caijiajia.aresplus.dto.resp.aiassist.AiAssistOperateStrategyResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;

/**
 * @description ai辅助操作
 * @author liuyafei
 */
@Slf4j
@RestController
@RequestMapping("/api/aiassist/operate")
@Api(value = "ai辅助-操作")
public class AiAssistOperateController {

    @Autowired
    private AiAssistOperateService aiAssistOperateService;

    @ApiOperation(value = "AI辅助返回辅助类型", notes = "AI辅助返回辅助类型")
    @PostMapping(value = "/getOptType")
    public List<String> getOptType(@Valid @RequestBody AiAssistOperateTypeRequest aiAssistOperateTypeRequest){
        return aiAssistOperateService.getOptType(aiAssistOperateTypeRequest);

    }


    @ApiOperation(value = "AI辅助手工选案", notes = "AI辅助手工选案")
    @PostMapping(value = "/manual")
    public List<AiAssistOperateManualResponse> manual(@Valid @RequestBody AiAssistOperateTypeRequest aiAssistOperateTypeRequest){
        return aiAssistOperateService.manual(aiAssistOperateTypeRequest);

    }

    @ApiOperation(value = "AI辅助手工选案", notes = "AI辅助手工选案")
    @PostMapping(value = "/manualSubmit")
    public String manualSubmit(@Valid @RequestBody AiAssistOperateManualSubmitRequest aiAssistOperateManualSubmitRequest){


        return aiAssistOperateService.manualSubmit(aiAssistOperateManualSubmitRequest);

    }


    @ApiOperation(value = "AI辅助策略选案", notes = "AI辅助策略选案")
    @PostMapping(value = "/strategy")
    public List<AiAssistOperateManualResponse> strategy(@Valid @RequestBody AiAssistOperateTypeRequest aiAssistOperateTypeRequest){
        return aiAssistOperateService.strategy(aiAssistOperateTypeRequest);

    }

    @ApiOperation(value = "AI辅助策略选案试算", notes = "AI辅助策略选案试算")
    @PostMapping(value = "/strategyTry")
    public List<AiAssistOperateStrategyResponse> strategyTry(@Valid @RequestBody AiAssistOperateStrategyRequest aiAssistOperateStrategyRequest){
        return aiAssistOperateService.strategyTry(aiAssistOperateStrategyRequest);

    }



    @ApiOperation(value = "AI辅助手工选案", notes = "AI辅助手工选案")
    @PostMapping(value = "/strategySubmit")
    public String strategySubmit(@Valid @RequestBody AiAssistOperateStrategySubmitRequest aiAssistOperateStrategySubmitRequest){


        return aiAssistOperateService.strategySubmit(aiAssistOperateStrategySubmitRequest);

    }

    @ApiOperation(value = "AI辅助任务分发", notes = "AI辅助任务分发")
    @GetMapping(value = "/taskDistribute")
    public void taskDistribute(@RequestParam String type){
        aiAssistOperateService.taskDistribute(type);
    }

















}
