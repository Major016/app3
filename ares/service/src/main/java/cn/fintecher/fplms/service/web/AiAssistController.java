package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.domain.vo.aiassist.AiAssistConfigVo;
import cn.caijiajia.aresplus.domain.vo.aiassist.AiAssistQueueVo;
import cn.caijiajia.aresplus.domain.vo.aiassist.AiAssistStrategyVo;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.aiassist.*;
import cn.caijiajia.aresplus.dto.resp.aiassist.*;
import cn.caijiajia.aresplus.feignclient.AresPlusAiAssistFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import cn.fintecher.fplms.service.service.AiAssistService;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * ai辅助
 */
@RestController
@RequestMapping("/api/aiassist")
public class AiAssistController {

    @Autowired
    private AresPlusAiAssistFeignClient aresPlusAiAssistFeignClient;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private MsgNoticeService msgNoticeService;

    @Autowired
    private AiAssistService aiAssistService;
    @ApiOperation(value = "AI辅助配置查询", notes = "AI辅助配置查询")
    @PostMapping(value = "/config/query")
    public PageResponse<AiAssistConfigVo> configQuery(@RequestBody AiAssistConfigQueryRequest aiAssistConfigQueryRequest){

        return aresPlusAiAssistFeignClient.configQuery(aiAssistConfigQueryRequest);
    }

    @ApiOperation(value = "AI辅助获取队列信息", notes = "AI辅助获取队列信息")
    @PostMapping(value = "/config/getQueue")
    public List<AiAssistQueueVo> getQueue(@Valid @RequestBody AiAssistQueueRequest aiAssistQueueRequest){
        return aresPlusAiAssistFeignClient.getQueue(aiAssistQueueRequest);
    }
    @ApiOperation(value = "AI辅助配置新增", notes = "AI辅助配置新增")
    @PostMapping(value = "/config/add")
    public void configAdd(@Valid @RequestBody AiAssistConfigAddRequest aiAssistConfigAddRequest,@ApiIgnore @CurrentOperator UserModel userModel){
        aiAssistConfigAddRequest.setOperatorId(userModel.getUserId());
        aresPlusAiAssistFeignClient.configAdd(aiAssistConfigAddRequest);
    }

    @ApiOperation(value = "AI辅助配置更新", notes = "AI辅助配置更新")
    @PostMapping(value = "/config/update")
    public void configUpdate(@Valid @RequestBody AiAssistConfigUpdateRequest aiAssistConfigUpdateRequest,@ApiIgnore @CurrentOperator UserModel userModel){
        aiAssistConfigUpdateRequest.setOperatorId(userModel.getUserId());
        aresPlusAiAssistFeignClient.configUpdate(aiAssistConfigUpdateRequest);
    }


    @ApiOperation(value = "AI辅助配置-获取AI策略", notes = "AI辅助配置-获取AI策略")
    @PostMapping(value = "/config/getStrategys")
    public List<AiAssistConfigQueryStrategyResponse> getStrategys(){
        return aresPlusAiAssistFeignClient.getStrategys();
    }

    @ApiOperation(value = "AI辅助电话类型", notes = "AI辅助电话类型")
    @GetMapping(value = "/config/getPhoneType")
    public List<Map<String,String>> getPhoneType(){

        return aresPlusAiAssistFeignClient.getPhoneType();
    }


    @ApiOperation(value = "AI辅助配置获取", notes = "AI辅助配置获取")
    @GetMapping(value = "/config/get")
    public AiAssistConfigGetResponse configGet(@RequestParam(value = "id", required = true) Long id){
        return aresPlusAiAssistFeignClient.configGet(id);
    }

    @ApiOperation(value = "AI辅助配置复制", notes = "AI辅助配置复制")
    @GetMapping(value = "/config/copy")
    public AiAssistConfigCopyResponse configCopy(@RequestParam(value = "id", required = true) Long id){
        return aresPlusAiAssistFeignClient.configCopy(id);
    }



    @ApiOperation(value = "AI辅助策略查询", notes = "AI辅助策略查询")
    @PostMapping(value = "/strategy/query")
    public PageResponse<AiAssistStrategyVo> strategyQuery(@RequestBody AiAssistStrategyQueryRequest aiAssistStrategyQueryRequest){
        return aresPlusAiAssistFeignClient.strategyQuery(aiAssistStrategyQueryRequest);
    }


    @ApiOperation(value = "AI辅助策略新增", notes = "AI辅助策略新增")
    @PostMapping(value = "/strategy/add")
    public void strategyAdd(@Valid @RequestBody AiAssistStrategyAddRequest aiAssistStrategyAddRequest,@ApiIgnore @CurrentOperator UserModel userModel){
        aiAssistStrategyAddRequest.setOperatorId(userModel.getUserId());
        aresPlusAiAssistFeignClient.strategyAdd(aiAssistStrategyAddRequest);
    }

    @ApiOperation(value = "获取AI外呼模版", notes = "获取AI外呼模版")
    @GetMapping(value = "/strategy/getAiTemplate")
    public List<Map<String,String>> getAiTemplate(){
        return aresPlusAiAssistFeignClient.getAiTemplate();
    }

    @ApiOperation(value = "根据id查询", notes = "根据id查询")
    @GetMapping(value = "/strategy/get")
    public AiAssistStrategyVo strategyGet(@RequestParam(value = "id", required = true) Long id){
        return aresPlusAiAssistFeignClient.strategyGet(id);
    }

    @ApiOperation(value = "AI辅助策略更新", notes = "AI辅助策略更新")
    @PostMapping(value = "/strategy/update")
    public void strategyUpdate(@Valid @RequestBody AiAssistStrategyUpdateRequest aiAssistStrategyUpdateRequest,@ApiIgnore @CurrentOperator UserModel userModel){
        aiAssistStrategyUpdateRequest.setOperatorId(userModel.getUserId());
        aresPlusAiAssistFeignClient.strategyUpdate(aiAssistStrategyUpdateRequest);
    }

    @ApiOperation(value = "AI辅助策略复制", notes = "AI辅助策略复制")
    @GetMapping(value = "/strategy/copy")
    public AiAssistStrategyCopyResponse strategyCopy(@RequestParam(value = "id", required = true) Long id){
        return aresPlusAiAssistFeignClient.strategyCopy(id);
    }



    @ApiOperation(value = "AI辅助返回辅助类型", notes = "AI辅助返回辅助类型")
    @PostMapping(value = "/operate/getOptType")
    public List<String> getOptType(@ApiIgnore @CurrentOperator UserModel userModel){

        AiAssistOperateTypeRequest aiAssistOperateTypeRequest = new AiAssistOperateTypeRequest();
        aiAssistOperateTypeRequest.setUserId(userModel.getUserId());
        Department department = departmentRepository.findDepartmentById(userModel.getDeptId());
        aiAssistOperateTypeRequest.setDeptType(department.getDeptType().toString());
        return aresPlusAiAssistFeignClient.getOptType(aiAssistOperateTypeRequest);
    }


    @ApiOperation(value = "AI辅助手工选案", notes = "AI辅助手工选案")
    @PostMapping(value = "/operate/manual")
    public List<AiAssistOperateManualResponse> manual(@ApiIgnore @CurrentOperator UserModel userModel){

        AiAssistOperateTypeRequest aiAssistOperateTypeRequest = new AiAssistOperateTypeRequest();
        aiAssistOperateTypeRequest.setUserId(userModel.getUserId());
        Department department = departmentRepository.findDepartmentById(userModel.getDeptId());
        aiAssistOperateTypeRequest.setDeptType(department.getDeptType().toString());


        return aresPlusAiAssistFeignClient.manual(aiAssistOperateTypeRequest);
    }

    @ApiOperation(value = "AI辅助手工选案", notes = "AI辅助手工选案")
    @PostMapping(value = "/operate/manualSubmit")
    public String manualSubmit(@Valid @RequestBody AiAssistOperateManualSubmitRequest aiAssistOperateManualSubmitRequest,@ApiIgnore @CurrentOperator UserModel userModel){
        aiAssistOperateManualSubmitRequest.setUserId(userModel.getUserId());
        Department department = departmentRepository.findDepartmentById(userModel.getDeptId());
        aiAssistOperateManualSubmitRequest.setAgentId(aiAssistService.getAgentIdByUserModel(userModel));
        aiAssistOperateManualSubmitRequest.setDeptType(department.getDeptType().toString());
        return aresPlusAiAssistFeignClient.manualSubmit(aiAssistOperateManualSubmitRequest);
    }


    @ApiOperation(value = "AI辅助策略选案", notes = "AI辅助策略选案")
    @PostMapping(value = "/operate/strategy")
    public List<AiAssistOperateManualResponse> strategy(@ApiIgnore @CurrentOperator UserModel userModel){
        AiAssistOperateTypeRequest aiAssistOperateTypeRequest = new AiAssistOperateTypeRequest();
        aiAssistOperateTypeRequest.setUserId(userModel.getUserId());
        Department department = departmentRepository.findDepartmentById(userModel.getDeptId());
        aiAssistOperateTypeRequest.setDeptType(department.getDeptType().toString());

        return aresPlusAiAssistFeignClient.strategy(aiAssistOperateTypeRequest);
    }

    @ApiOperation(value = "AI辅助策略选案试算", notes = "AI辅助策略选案试算")
    @PostMapping(value = "/operate/strategyTry")
    public List<AiAssistOperateStrategyResponse> strategyTry(@Valid @RequestBody AiAssistOperateStrategyRequest aiAssistOperateStrategyRequest,@ApiIgnore @CurrentOperator UserModel userModel){
        aiAssistOperateStrategyRequest.setUserId(userModel.getUserId());
        Department department = departmentRepository.findDepartmentById(userModel.getDeptId());
        aiAssistOperateStrategyRequest.setDeptType(department.getDeptType().toString());
        return aresPlusAiAssistFeignClient.strategyTry(aiAssistOperateStrategyRequest);
    }



    @ApiOperation(value = "AI辅助手工选案", notes = "AI辅助手工选案")
    @PostMapping(value = "/operate/strategySubmit")
    public String strategySubmit(@Valid @RequestBody AiAssistOperateStrategySubmitRequest aiAssistOperateStrategySubmitRequest,@ApiIgnore @CurrentOperator UserModel userModel){
        Department department = departmentRepository.findDepartmentById(userModel.getDeptId());
        aiAssistOperateStrategySubmitRequest.setAgentId(aiAssistService.getAgentIdByUserModel(userModel));
        aiAssistOperateStrategySubmitRequest.setDeptType(department.getDeptType().toString());
        aiAssistOperateStrategySubmitRequest.setUserId(userModel.getUserId());
        return aresPlusAiAssistFeignClient.strategySubmit(aiAssistOperateStrategySubmitRequest);
    }





}
