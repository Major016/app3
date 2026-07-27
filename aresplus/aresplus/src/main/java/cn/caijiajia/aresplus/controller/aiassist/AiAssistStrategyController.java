package cn.caijiajia.aresplus.controller.aiassist;

import cn.caijiajia.aresplus.application.service.aiassist.AiAssistStrategyService;
import cn.caijiajia.aresplus.domain.vo.aiassist.AiAssistStrategyVo;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistStrategyAddRequest;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistStrategyQueryRequest;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistStrategyUpdateRequest;
import cn.caijiajia.aresplus.dto.resp.aiassist.AiAssistStrategyCopyResponse;
import cn.caijiajia.aresplus.dto.resp.notary.NotaryOrderInfoResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * @description ai辅助策略
 * @author liuyafei
 */
@Slf4j
@RestController
@RequestMapping("/api/aiassist/strategy")
@Api(value = "ai辅助-策略配置")
public class AiAssistStrategyController {

    @Autowired
    private AiAssistStrategyService aiAssistStrategyService;
    @ApiOperation(value = "AI辅助策略查询", notes = "AI辅助策略查询")
    @PostMapping(value = "/query")
    public PageResponse<AiAssistStrategyVo> query(@RequestBody AiAssistStrategyQueryRequest aiAssistStrategyQueryRequest){
        return aiAssistStrategyService.query(aiAssistStrategyQueryRequest);

    }


    @ApiOperation(value = "AI辅助策略新增", notes = "AI辅助策略新增")
    @PostMapping(value = "/add")
    public void add(@Valid @RequestBody AiAssistStrategyAddRequest aiAssistStrategyAddRequest){
        aiAssistStrategyService.add(aiAssistStrategyAddRequest);
    }

    @ApiOperation(value = "获取AI外呼模版", notes = "获取AI外呼模版")
    @GetMapping(value = "/getAiTemplate")
    public List<Map<String,String>> getAiTemplate(){
        return aiAssistStrategyService.getAiTemplate();

    }

    @ApiOperation(value = "根据id查询", notes = "根据id查询")
    @GetMapping(value = "/get")
    public AiAssistStrategyVo get(@RequestParam(value = "id", required = true) Long id){
        return aiAssistStrategyService.get(id);
    }

    @ApiOperation(value = "AI辅助策略更新", notes = "AI辅助策略更新")
    @PostMapping(value = "/update")
    public void update(@Valid @RequestBody AiAssistStrategyUpdateRequest aiAssistStrategyUpdateRequest){
        aiAssistStrategyService.update(aiAssistStrategyUpdateRequest);
    }

    @ApiOperation(value = "AI辅助策略复制", notes = "AI辅助策略复制")
    @GetMapping(value = "/copy")
    public AiAssistStrategyCopyResponse copy(@RequestParam(value = "id", required = true) Long id){
        return aiAssistStrategyService.copy(id);
    }







}
