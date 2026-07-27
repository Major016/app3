package cn.caijiajia.collectioncore.controller;


import cn.caijiajia.collectioncore.common.req.AiCallTemplateAddRequest;
import cn.caijiajia.collectioncore.common.req.AiCallTemplateQueryRequest;
import cn.caijiajia.collectioncore.common.req.AiCallTemplateUpdateRequest;
import cn.caijiajia.collectioncore.common.req.TemplateRealTimeParamRequest;
import cn.caijiajia.collectioncore.common.resp.ActionTemplateResp;
import cn.caijiajia.collectioncore.common.resp.AiCallTemplateResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.cycle.TemplateInfoResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.config.structmap.AiCallTemplateStructMapper;
import cn.caijiajia.collectioncore.domain.enums.AiCallTaskPushTypeEnum;
import cn.caijiajia.collectioncore.domain.enums.AiCallTenantEnum;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplate;
import cn.caijiajia.collectioncore.service.aicall.AICallTemplateService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping
@Api(tags = "外呼模板服务")
public class AiCallTemplateController {

    @Autowired
    private AICallTemplateService aiCallTemplateService;

    @Autowired
    private AiCallTemplateStructMapper aiCallTemplateStructMapper;

    /**
     * 添加模板
     *
     * @param aiCallTemplateAddRequest AI 调用模板添加请求
     * @return 结果 DTO
     */
    @PostMapping("/aiCallTemplate")
    @ApiOperation(value = "外呼模板添加")
    public ResultDto addTemplate(@RequestBody @Validated AiCallTemplateAddRequest aiCallTemplateAddRequest) {

        ResultDto resultDto = new ResultDto();
        AiCallTemplate aiCallTemplate = aiCallTemplateStructMapper.mapTemplateBO(aiCallTemplateAddRequest);
        aiCallTemplate.setUpdatedBy(ParameterThreadLocal.getName());
        aiCallTemplate.setCreatedBy(ParameterThreadLocal.getName());
        if (aiCallTemplateService.addTemplate(aiCallTemplate) <= 0) {
            resultDto.setCode(ErrorResponseConstant.ADD_CHANNEL_FAIL_EXCEPTION_CODE);
            resultDto.setMessage(ErrorResponseConstant.ADD_CHANNEL_FAIL_EXCEPTION_MSG);
        }
        return resultDto;
    }

    /**
     * 删除模板
     *
     * @param id 身份证
     * @return 结果 DTO
     */
    @DeleteMapping("/aiCallTemplate/{id}")
    @ApiOperation(value = "模板删除")
    public ResultDto deleteTemplate(@PathVariable Long id) {

        ResultDto resultDto = new ResultDto();
        int count = aiCallTemplateService.deleteTemplateById(id, ParameterThreadLocal.getName());
        if (count <= 0) {
            resultDto.setCode(ErrorResponseConstant.DELETE_TEMPLATE_FAIL_EXCEPTION_CODE);
            resultDto.setMessage(ErrorResponseConstant.DELETE_TEMPLATE_FAIL_EXCEPTION_MSG);
        }
        return resultDto;
    }


    /**
     * 更新模板
     *
     * @param aiCallTemplateUpdateRequest AI 调用模板更新请求
     * @return 结果 DTO
     */
    @PutMapping("/aiCallTemplate")
    @ApiOperation(value = "模板编辑")
    public ResultDto updateTemplate(@RequestBody @Validated AiCallTemplateUpdateRequest aiCallTemplateUpdateRequest) {

        ResultDto resultDto = new ResultDto();
        AiCallTemplate aiCallTemplate = aiCallTemplateStructMapper.mapTemplateBOWithTemplateUpdateRequest(aiCallTemplateUpdateRequest);
        aiCallTemplate.setUpdatedBy(ParameterThreadLocal.getName());
        if (aiCallTemplateService.updateTemplate(aiCallTemplate) <= 0) {
            resultDto.setCode(ErrorResponseConstant.UPDATE_TEMPLATE_FAIL_EXCEPTION_CODE);
            resultDto.setMessage(ErrorResponseConstant.UPDATE_TEMPLATE_FAIL_EXCEPTION_MSG);
        }
        return resultDto;
    }


    /**
     * 获取模板
     *
     * @param aiCallTemplateQueryRequest AI 调用模板查询请求
     * @return 结果 dto< Page Bean< AI 调用模板 resp>>
     */
    @PostMapping("/aiCallTemplate/getTemplate")
    @ApiOperation("根据条件获取AI模板")
    public ResultDto<PageBean<AiCallTemplateResp>> getTemplate(@RequestBody AiCallTemplateQueryRequest aiCallTemplateQueryRequest) {
        ResultDto<PageBean<AiCallTemplateResp>> resultDto = new ResultDto<>();
        AiCallTemplate aiCallTemplate = aiCallTemplateStructMapper.mapTemplateBOWithTemplateQueryRequest(aiCallTemplateQueryRequest);
        PageBean<AiCallTemplateResp> aiCallTemplateRespPageBean = aiCallTemplateService.getTemplate(aiCallTemplate, aiCallTemplateQueryRequest.getPageNo(), aiCallTemplateQueryRequest.getPageSize());
        resultDto.setData(aiCallTemplateRespPageBean);
        return resultDto;
    }

    /**
     * 贷后经营计划下拉列表展示
     * @return 贷后外呼模板列表
     */
    @GetMapping("/dh/getCallTemplate")
    @ApiOperation("贷后AI外呼模板")
    public ActionTemplateResp getDhCallTemplateList() {
        return aiCallTemplateService.getTemplateListWithAction(AiCallTenantEnum.DH.name(), AiCallTaskPushTypeEnum.OUTBOUNDCALL_SEND.name());
    }

    /**
     * 贷后经营计划下拉列表展示
     * @return 贷后AI名单推送模板
     */
    @GetMapping("/dh/getSaveTemplate")
    @ApiOperation("贷后AI名单推送模板")
    public ActionTemplateResp getDhSaveTemplateList() {
        return aiCallTemplateService.getTemplateListWithAction(AiCallTenantEnum.DH.name(), AiCallTaskPushTypeEnum.LIST_SEND.name());
    }


    /**
     * 贷后经营计划下拉列表展示
     * @return 贷后模板列表
     */
    @GetMapping("/aiCallTemplate/getTemplate")
    @ApiOperation("贷后AI模板")
    public ActionTemplateResp getTemplateList() {
        return aiCallTemplateService.getTemplateList(AiCallTenantEnum.DH.name());
    }




    /**
     * 电销经营计划下拉列表展示
     * @return 贷后模板列表
     */
    @GetMapping("/dx/aiCallTemplate")
    @ApiOperation("电销AI模板")
    public ActionTemplateResp getDxTemplateList() {
        return aiCallTemplateService.getTemplateListWithAction(AiCallTenantEnum.DX.name(), AiCallTaskPushTypeEnum.OUTBOUNDCALL_SEND.name());
    }

    /**
     * 电销经营计划下拉列表展示
     * @return 贷后模板列表
     */
    @GetMapping("/dx/getCallTemplate")
    @ApiOperation("电销AI模板")
    public ActionTemplateResp getDxCallTemplate() {
        return aiCallTemplateService.getTemplateList(AiCallTenantEnum.DX.name());
    }


    /**
     * 实时参数
     *
     * @param req 要求
     * @return map<string 、 string>
     */
    @PostMapping("/aiCallTemplate/realTimeParam")
    @ApiOperation("获取模板实时参数")
    public Map<String, String> realTimeParam(@RequestBody @Validated TemplateRealTimeParamRequest req) {
        String bizSerial = UUID.randomUUID().toString();
        log.info("自生成的调用流水号bizSerial,{};realTimeParam TemplateRealTimeParamRequest:{}", bizSerial,JSON.toJSONString(req));
        Map<String, String> result = aiCallTemplateService.realTimeParam(req.getTemplateRealTimeParamKeys(), req.getUid(),bizSerial);
        log.info("realTimeParam result:{}", JSON.toJSONString(result));
        return result;
    }

    /**
     * 获取模板列表
     *
     * @param actionMode    操作模式
     * @param channelCodes  频道代码
     * @param templateCodes 模板代码
     * @return 结果 dto< list< template info resp>>
     */
    @GetMapping("/aiCallTemplate/list")
    @ApiOperation("AI三期模板列表查询接口")
    public ResultDto<List<TemplateInfoResp>> getTemplateList(@RequestParam(value = "actionMode", required = false) String actionMode, @RequestParam(value = "channelCodes", required = false) List<String> channelCodes, @RequestParam(value = "templateCodes", required = false) List<String> templateCodes) {
        return aiCallTemplateService.getTemplateList(actionMode, channelCodes, templateCodes);
    }

    /**
     * 获取模板详细信息
     *
     * @param templateCodes 模板代码
     * @return 结果 dto< list< template info resp>>
     */
    @GetMapping("/aiCallTemplate/details")
    @ApiOperation("查询模板详细")
    public ResultDto<List<TemplateInfoResp>> getTemplateDetails(@RequestParam(value = "templateCodes") List<String> templateCodes) {
        return aiCallTemplateService.getTemplateList(null, null, templateCodes);
    }


}
