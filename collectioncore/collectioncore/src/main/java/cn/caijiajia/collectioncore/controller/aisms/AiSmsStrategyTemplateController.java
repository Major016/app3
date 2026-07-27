package cn.caijiajia.collectioncore.controller.aisms;

import cn.caijiajia.collectioncore.common.req.aisms.AiSmsStrategyNluRequest;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsStrategyTemplateAddRequest;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsStrategyTemplateEditRequest;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsStrategyTemplateQueryRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsStrategyTemplateResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.aisms.AiSmsStrategyTemplateStructMapper;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aisms.AiSmsStrategyTemplateMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms.AiSmsStrategyTemplate;
import cn.caijiajia.collectioncore.service.aisms.AiSmsStrategyTemplateService;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 交互式短信策略模板控制器
 * @author pengfeng
 * @version 1.0
 * @date 2024/4/22 15:12
 */

@Api(tags = "交互式短信服务")
@RestController
public class AiSmsStrategyTemplateController {

    @Autowired
    private AiSmsStrategyTemplateStructMapper aiSmsStrategyTemplateStructMapper;

    @Autowired
    private AiSmsStrategyTemplateService aiSmsStrategyTemplateService;

    @Autowired
    private AiSmsStrategyTemplateMapper aiSmsStrategyTemplateMapper;
    @Autowired
    private Configs configs;

    /**
     * 新增短信策略模板
     * @param addRequest req
     * @return 新增信息
     */
    @PostMapping("/ai/sms/strategy/add")
    @ApiOperation("新增短信策略模板")
    public ResultDto addAiSmsStrategyTemplate(@RequestBody @Validated AiSmsStrategyTemplateAddRequest addRequest) {
        ResultDto resultDto=new ResultDto();
        AiSmsStrategyTemplate aiSmsStrategyTemplate=aiSmsStrategyTemplateStructMapper.mapStrategyTemplateBo(addRequest);

        if(aiSmsStrategyTemplateService.addAiSmsStrategyTemplate(aiSmsStrategyTemplate)<=0){
            resultDto.setCode(ErrorResponseConstant.ADD_AI_SMS_STRATEGY_TEMPLATE_EXCEPTION_CODE);
            resultDto.setMessage(ErrorResponseConstant.ADD_AI_SMS_STRATEGY_TEMPLATE_FAIL_EXCEPTION_MSG);
        }else {
            resultDto.setCode(ErrorResponseConstant.AI_SMS_STRATEGY_TEMPLATE_SUCCESS_CODE);
            resultDto.setMessage(ErrorResponseConstant.AI_SMS_STRATEGY_TEMPLATE_SUCCESS_MSG);
        }
        return resultDto;
    }

    /**
     * 编辑短信策略模板
     * @param editRequest req
     * @return 编辑信息
     */
    @PostMapping("/ai/sms/strategy/edit")
    @ApiOperation("编辑短信策略模板")
    public ResultDto editAiSmsStrategyTemplate(@RequestBody @Validated AiSmsStrategyTemplateEditRequest editRequest) {
        ResultDto resultDto=new ResultDto();
        AiSmsStrategyTemplate aiSmsStrategyTemplate=aiSmsStrategyTemplateStructMapper.mapStrategyTemplateUpdateBo(editRequest);

        if(aiSmsStrategyTemplateService.editAiSmsStrategyTemplate(aiSmsStrategyTemplate)<=0){
            resultDto.setCode(ErrorResponseConstant.UPDATE_AI_SMS_STRATEGY_TEMPLATE_EXCEPTION_CODE);
            resultDto.setMessage(ErrorResponseConstant.UPDATE_AI_SMS_STRATEGY_TEMPLATE_FAIL_EXCEPTION_MSG);
        }else {
            resultDto.setCode(ErrorResponseConstant.AI_SMS_STRATEGY_TEMPLATE_SUCCESS_CODE);
            resultDto.setMessage(ErrorResponseConstant.AI_SMS_STRATEGY_TEMPLATE_EDIT_MSG);
        }
        return resultDto;
    }

    /**
     * 策略模板删除接口
     * @param id id
     * @return 删除信息
     */
    @GetMapping("/ai/sms/strategy/del")
    @ApiOperation("删除短信策略模板")
    public ResultDto delAiSmsStrategyTemplate(@RequestParam(value = "id", required = true) Long id) {
        ResultDto resultDto=new ResultDto();
        if(aiSmsStrategyTemplateService.delAiSmsStrategyTemplate(id)<=0){
            resultDto.setCode(ErrorResponseConstant.DEL_AI_SMS_STRATEGY_TEMPLATE_EXCEPTION_CODE);
            resultDto.setMessage(ErrorResponseConstant.DEL_AI_SMS_STRATEGY_TEMPLATE_FAIL_EXCEPTION_MSG);
        }else {
            resultDto.setCode(ErrorResponseConstant.AI_SMS_STRATEGY_TEMPLATE_SUCCESS_CODE);
            resultDto.setMessage(ErrorResponseConstant.AI_SMS_STRATEGY_TEMPLATE_DELETE_MSG);
        }
        return resultDto;
    }

    /**
     * 策略模板NLU列表查询
     * @param tenentList 租户
     * @return 租户NLU列表
     */
    @PostMapping("/ai/sms/nlu/list")
    @ApiOperation("租户NLU列表查询")
    public ResultDto getNluList(@RequestBody @Validated AiSmsStrategyNluRequest tenentList) {
        if(CollectionUtils.isEmpty(tenentList.getTenentList())){
            return null;
        }
        ResultDto resultDto=new ResultDto();
        List<JSONObject> returnData = new ArrayList<JSONObject>();
        Map<String, Map<String, String>> confData = configs.getNluTenentList();
        List tenentData =tenentList.getTenentList();
        tenentData.forEach(tenent -> {
            if(confData.containsKey(tenent)){
                Map<String, String> temp = confData.get(tenent);// 获取租户NLU数据
                temp.forEach((k, v) -> {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("name", v);
                    jsonObject.put("code", k);
                    returnData.add(jsonObject);
                });
            }
        });
        resultDto.setData(returnData);
        return resultDto;
    }

    /**
     * 交互式策略模板分页查询接口
     * @param condition 分页查询条件
     * @return 数据
     */
    @PostMapping("/ai/sms/strategy/page")
    @ApiOperation("交互短信策略模板分页查询")
    public ResultDto<PageBean<AiSmsStrategyTemplateResp>> getRecord(@RequestBody @Validated AiSmsStrategyTemplateQueryRequest condition) {
        ResultDto<PageBean<AiSmsStrategyTemplateResp>> resultDto = new ResultDto<>();
        PageBean<AiSmsStrategyTemplateResp> aiSmsRespPageBean = aiSmsStrategyTemplateService.getAiSmsStrategyTemplateRecord(condition);
        resultDto.setData(aiSmsRespPageBean);
        return resultDto;
    }


    /**
     * 依据主键查询数据详细信息
     * @param id id
     * @return 数据
     */
    @GetMapping("/ai/sms/strategy/detail")
    @ApiOperation("短信策略模板详细信息查询")
    public ResultDto<AiSmsStrategyTemplateResp> getDetailAiSmsStrategyTemplate(@RequestParam(value = "id", required = true) Long id) {
        ResultDto resultDto=new ResultDto();
        resultDto.setData(aiSmsStrategyTemplateService.getDetailAiSmsStrategyTemplate(id));
        return resultDto;
    }

    /**
     * 兼容原生态MyBatis
     * @param id id
     * @return 测试结果
     */
    @GetMapping("/test")
    public ResultDto testDao(@RequestParam(value = "id", required = true) Long id) {
        ResultDto resultDto=new ResultDto();
        resultDto.setData(aiSmsStrategyTemplateMapper.deleteTest(id));
        return resultDto;
    }

    /**
     * 查询租户下策略名称
     * @param tenentList 租户code
     * @return 数据
     */
    @PostMapping("/ai/sms/strategy/list/name")
    @ApiOperation("租户下策略名称列表")
    public ResultDto getAiSmsStrategyTemplateName(@RequestBody @Validated AiSmsStrategyNluRequest tenentList) {
        if(CollectionUtils.isEmpty(tenentList.getTenentList())){
            return null;
        }
        ResultDto resultDto=new ResultDto();
        resultDto.setData(aiSmsStrategyTemplateService.getAiSmsStrategyTemplateName(tenentList.getTenentList()));
        return resultDto;
    }

    /**
     * 查询交互式短信模板列表(全量)（交互式短信触发动作配置使用）
     * @return 交互式短信模板列表
     */
    @GetMapping("/ai/sms/strategy/all")
    @ApiOperation("租户下策略名称列表")
    public ResultDto getAiSmsTemplates() {
        ResultDto resultDto=new ResultDto();
        resultDto.setData(aiSmsStrategyTemplateService.getAiSmsTemplates());
        return resultDto;
    }
}
