package cn.caijiajia.aresplus.feignclient;

import cn.caijiajia.aresplus.domain.vo.aiassist.AiAssistConfigVo;
import cn.caijiajia.aresplus.domain.vo.aiassist.AiAssistQueueVo;
import cn.caijiajia.aresplus.domain.vo.aiassist.AiAssistStrategyVo;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.aiassist.*;
import cn.caijiajia.aresplus.dto.resp.aiassist.*;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@FeignClient(name = "aresplus", path = "/aresplus")
public interface AresPlusAiAssistFeignClient {

    @ApiOperation(value = "AI辅助配置查询", notes = "AI辅助配置查询")
    @PostMapping(value = "/api/aiassist/config/query")
    public PageResponse<AiAssistConfigVo> configQuery(@RequestBody AiAssistConfigQueryRequest aiAssistConfigQueryRequest);

    @ApiOperation(value = "AI辅助获取队列信息", notes = "AI辅助获取队列信息")
    @PostMapping(value = "/api/aiassist/config/getQueue")
    public List<AiAssistQueueVo> getQueue(@Valid @RequestBody AiAssistQueueRequest aiAssistQueueRequest);
    @ApiOperation(value = "AI辅助配置新增", notes = "AI辅助配置新增")
    @PostMapping(value = "/api/aiassist/config/add")
    public void configAdd(@Valid @RequestBody AiAssistConfigAddRequest aiAssistConfigAddRequest);

    @ApiOperation(value = "AI辅助配置更新", notes = "AI辅助配置更新")
    @PostMapping(value = "/api/aiassist/config/update")
    public void configUpdate(@Valid @RequestBody AiAssistConfigUpdateRequest aiAssistConfigUpdateRequest);


    @ApiOperation(value = "AI辅助配置-获取AI策略", notes = "AI辅助配置-获取AI策略")
    @PostMapping(value = "/api/aiassist/config/getStrategys")
    public List<AiAssistConfigQueryStrategyResponse> getStrategys();

    @ApiOperation(value = "AI辅助电话类型", notes = "AI辅助电话类型")
    @GetMapping(value = "/api/aiassist/config/getPhoneType")
    public List<Map<String,String>> getPhoneType();


    @ApiOperation(value = "AI辅助配置获取", notes = "AI辅助配置获取")
    @GetMapping(value = "/api/aiassist/config/get")
    public AiAssistConfigGetResponse configGet(@RequestParam(value = "id", required = true) Long id);

    @ApiOperation(value = "AI辅助配置复制", notes = "AI辅助配置复制")
    @GetMapping(value = "/api/aiassist/config/copy")
    public AiAssistConfigCopyResponse configCopy(@RequestParam(value = "id", required = true) Long id);



    @ApiOperation(value = "AI辅助策略查询", notes = "AI辅助策略查询")
    @PostMapping(value = "/api/aiassist/strategy/query")
    public PageResponse<AiAssistStrategyVo> strategyQuery(@RequestBody AiAssistStrategyQueryRequest aiAssistStrategyQueryRequest);


    @ApiOperation(value = "AI辅助策略新增", notes = "AI辅助策略新增")
    @PostMapping(value = "/api/aiassist/strategy/add")
    public void strategyAdd(@Valid @RequestBody AiAssistStrategyAddRequest aiAssistStrategyAddRequest);

    @ApiOperation(value = "获取AI外呼模版", notes = "获取AI外呼模版")
    @GetMapping(value = "/api/aiassist/strategy/getAiTemplate")
    public List<Map<String,String>> getAiTemplate();

    @ApiOperation(value = "根据id查询", notes = "根据id查询")
    @GetMapping(value = "/api/aiassist/strategy/get")
    public AiAssistStrategyVo strategyGet(@RequestParam(value = "id", required = true) Long id);

    @ApiOperation(value = "AI辅助策略更新", notes = "AI辅助策略更新")
    @PostMapping(value = "/api/aiassist/strategy/update")
    public void strategyUpdate(@Valid @RequestBody AiAssistStrategyUpdateRequest aiAssistStrategyUpdateRequest);

    @ApiOperation(value = "AI辅助策略复制", notes = "AI辅助策略复制")
    @GetMapping(value = "/api/aiassist/strategy/copy")
    public AiAssistStrategyCopyResponse strategyCopy(@RequestParam(value = "id", required = true) Long id);



    @ApiOperation(value = "AI辅助返回辅助类型", notes = "AI辅助返回辅助类型")
    @PostMapping(value = "/api/aiassist/operate/getOptType")
    public List<String> getOptType(@Valid @RequestBody AiAssistOperateTypeRequest aiAssistOperateTypeRequest);


    @ApiOperation(value = "AI辅助手工选案", notes = "AI辅助手工选案")
    @PostMapping(value = "/api/aiassist/operate/manual")
    public List<AiAssistOperateManualResponse> manual(@Valid @RequestBody AiAssistOperateTypeRequest aiAssistOperateTypeRequest);

    @ApiOperation(value = "AI辅助手工选案", notes = "AI辅助手工选案")
    @PostMapping(value = "/api/aiassist/operate/manualSubmit")
    public String manualSubmit(@Valid @RequestBody AiAssistOperateManualSubmitRequest aiAssistOperateManualSubmitRequest);


    @ApiOperation(value = "AI辅助策略选案", notes = "AI辅助策略选案")
    @PostMapping(value = "/api/aiassist/operate/strategy")
    public List<AiAssistOperateManualResponse> strategy(@Valid @RequestBody AiAssistOperateTypeRequest aiAssistOperateTypeRequest);

    @ApiOperation(value = "AI辅助策略选案试算", notes = "AI辅助策略选案试算")
    @PostMapping(value = "/api/aiassist/operate/strategyTry")
    public List<AiAssistOperateStrategyResponse> strategyTry(@Valid @RequestBody AiAssistOperateStrategyRequest aiAssistOperateStrategyRequest);



    @ApiOperation(value = "AI辅助手工选案", notes = "AI辅助手工选案")
    @PostMapping(value = "/api/aiassist/operate/strategySubmit")
    public String strategySubmit(@Valid @RequestBody AiAssistOperateStrategySubmitRequest aiAssistOperateStrategySubmitRequest);

    @ApiOperation(value = "AI辅助任务分发", notes = "AI辅助任务分发")
    @GetMapping(value = "/api/aiassist/operate/taskDistribute")
    public void taskDistribute(@RequestParam("type") String type);
}
