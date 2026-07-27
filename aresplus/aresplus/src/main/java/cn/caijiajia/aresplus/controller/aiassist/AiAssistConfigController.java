package cn.caijiajia.aresplus.controller.aiassist;

import cn.caijiajia.aresplus.application.service.aiassist.AiAssistConfigService;
import cn.caijiajia.aresplus.domain.vo.aiassist.AiAssistConfigVo;
import cn.caijiajia.aresplus.domain.vo.aiassist.AiAssistQueueVo;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.aiassist.*;
import cn.caijiajia.aresplus.dto.resp.aiassist.AiAssistConfigCopyResponse;
import cn.caijiajia.aresplus.dto.resp.aiassist.AiAssistConfigGetResponse;
import cn.caijiajia.aresplus.dto.resp.aiassist.AiAssistConfigQueryStrategyResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * @description ai辅助配置
 * @author liuyafei
 */
@Slf4j
@RestController
@RequestMapping("/api/aiassist/config")
@Api(value = "ai辅助-配置")
public class AiAssistConfigController {

    @Autowired
    private AiAssistConfigService aiAssistConfigService;

    @ApiOperation(value = "AI辅助配置查询", notes = "AI辅助配置查询")
    @PostMapping(value = "/query")
    public PageResponse<AiAssistConfigVo> query(@RequestBody AiAssistConfigQueryRequest aiAssistConfigQueryRequest){
        return aiAssistConfigService.query(aiAssistConfigQueryRequest);
    }

    @ApiOperation(value = "AI辅助获取队列信息", notes = "AI辅助获取队列信息")
    @PostMapping(value = "/getQueue")
    public List<AiAssistQueueVo> getQueue(@Valid @RequestBody AiAssistQueueRequest aiAssistQueueRequest){
        return aiAssistConfigService.getQueue(aiAssistQueueRequest);
    }
    @ApiOperation(value = "AI辅助配置新增", notes = "AI辅助配置新增")
    @PostMapping(value = "/add")
    public void add(@Valid @RequestBody AiAssistConfigAddRequest aiAssistConfigAddRequest){

        aiAssistConfigService.add(aiAssistConfigAddRequest);
    }

    @ApiOperation(value = "AI辅助配置更新", notes = "AI辅助配置更新")
    @PostMapping(value = "/update")
    public void update(@Valid @RequestBody AiAssistConfigUpdateRequest aiAssistConfigUpdateRequest){

        aiAssistConfigService.update(aiAssistConfigUpdateRequest);
    }


    @ApiOperation(value = "AI辅助配置-获取AI策略", notes = "AI辅助配置-获取AI策略")
    @PostMapping(value = "/getStrategys")
    public List<AiAssistConfigQueryStrategyResponse> getStrategys(){

        return aiAssistConfigService.getStrategys();
    }

    @ApiOperation(value = "AI辅助电话类型", notes = "AI辅助电话类型")
    @GetMapping(value = "/getPhoneType")
    public List<Map<String,String>> getPhoneType(){

        return aiAssistConfigService.getPhoneType();
    }


    @ApiOperation(value = "AI辅助配置获取", notes = "AI辅助配置获取")
    @GetMapping(value = "/get")
    public AiAssistConfigGetResponse get(@RequestParam(value = "id", required = true) Long id){

        return aiAssistConfigService.get(id);
    }

    @ApiOperation(value = "AI辅助配置复制", notes = "AI辅助配置复制")
    @GetMapping(value = "/copy")
    public AiAssistConfigCopyResponse copy(@RequestParam(value = "id", required = true) Long id){

        return aiAssistConfigService.copy(id);
    }


}
