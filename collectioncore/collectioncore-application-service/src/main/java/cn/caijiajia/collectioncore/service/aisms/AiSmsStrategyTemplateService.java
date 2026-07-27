package cn.caijiajia.collectioncore.service.aisms;

import cn.caijiajia.bizoperationconf.common.canvas.plan.bo.CanvasBaseDataBo;
import cn.caijiajia.bizoperationconf.common.canvas.plan.resp.CanvasBaseDataResp;
import cn.caijiajia.bizoperationconf.feign.CanvasBaseFeignClient;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsStrategyTemplateQueryRequest;
import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsStrategyTemplateResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.aisms.AiSmsStrategyTemplateStructMapper;
import cn.caijiajia.collectioncore.domain.constants.AiSmsConstants;
import cn.caijiajia.collectioncore.domain.enums.aisms.AiSmsCanvasEnum;
import cn.caijiajia.collectioncore.domain.enums.aisms.AiSmsSessionTypeEnum;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms.AiSmsStrategyTemplate;
import cn.caijiajia.collectioncore.repository.aisms.AiSmsStrategyTemplateBORepository;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 交互式短信策略模板服务
 * @author pengfeng
 * @version 1.0
 * @date 2024/4/22 16:38
 */

@Service
public class AiSmsStrategyTemplateService {

    @Autowired
    private AiSmsStrategyTemplateBORepository aiSmsStrategyTemplateBORepository;

    @Autowired
    private AiSmsStrategyTemplateStructMapper aiSmsStrategyTemplateStructMapper;

    @Autowired
    private CanvasBaseFeignClient canvasBaseFeignClient;

    @Autowired
    private Configs configs;

    /**
     * 新增交互式短信策略模板
     * @param aiSmsStrategyTemplate 模板
     * @return 新增量
     */
    public Integer addAiSmsStrategyTemplate(AiSmsStrategyTemplate aiSmsStrategyTemplate) {
        // 计划编号校验是否重复
        String bizKey = aiSmsStrategyTemplate.getBizKey();
        if(Objects.nonNull(aiSmsStrategyTemplateBORepository.getByBizKey(bizKey))){
            throw new CjjServerException(ErrorResponseConstant.AI_SMS_STRATEGY_TEMPLATE_BIZKEY_EXIST_EXCEPTION_CODE, ErrorResponseConstant.AI_SMS_STRATEGY_TEMPLATE_BIZKEY_EXIST_EXCEPTION_MSG);
        }
        if(AiSmsSessionTypeEnum.AI_SMS_SESSION_TYPE_ABSOLUTE.getField().equals(aiSmsStrategyTemplate.getPeriodType())){
            Date periodTime = DateUtil.convertStrToDate(aiSmsStrategyTemplate.getPeriodTime(), DateUtil.DATETIME_FORMAT);
            if(periodTime.before(new Date())){
                throw new CjjServerException(ErrorResponseConstant.AI_SMS_PERIOD_TIME_EXCEPTION_CODE, ErrorResponseConstant.AI_SMS_PERIOD_TIME_EXCEPTION_MSG);
            }
        }
        // 校验计划编号是否属于AI管理平台
        CanvasBaseDataResp dataResp = canvasBaseFeignClient.getCanvasBase(bizKey);
        if(dataResp != null){
            CanvasBaseDataBo baseDataBo =  dataResp.getCanvasBaseDataBo();
            if(baseDataBo != null){
                String platformCode = baseDataBo.getPlatformCode();
                if(!configs.getAiSmsPlanCode().equals(platformCode)){
                    throw new CjjServerException(ErrorResponseConstant.ADD_AI_SMS_STRATEGY_TEMPLATE_BIZKEY_CODE, ErrorResponseConstant.ADD_AI_SMS_STRATEGY_TEMPLATE_BIZKEY_MSG);
                }
            }
        }
        // 设置创建人
        aiSmsStrategyTemplate.setCreatedBy(ParameterThreadLocal.getName());
        int num = aiSmsStrategyTemplateBORepository.add(aiSmsStrategyTemplate);

        // 更新策略code(AI_AMS_+id)
        aiSmsStrategyTemplate.setStrategyTemplateCode(AiSmsConstants.AI_SMS_CODE_PREFIX+aiSmsStrategyTemplate.getId());
        aiSmsStrategyTemplateBORepository.updateStrategyTemplateById(aiSmsStrategyTemplate);
        return num;
    }

    /**
     * 编辑交互式短信策略模板
     * @param aiSmsStrategyTemplate 模板
     * @return 更新量
     */
    public Integer editAiSmsStrategyTemplate(AiSmsStrategyTemplate aiSmsStrategyTemplate) {
        // 设置更新人
        aiSmsStrategyTemplate.setUpdatedBy(ParameterThreadLocal.getName());
        return aiSmsStrategyTemplateBORepository.updateStrategyTemplateById(aiSmsStrategyTemplate);
    }

    /**
     * 删除交互式短信策略模板
     * @param id id
     * @return 删除数量
     */
    public Integer delAiSmsStrategyTemplate(Long id) {
        AiSmsStrategyTemplate temp = aiSmsStrategyTemplateBORepository.getDetailAiSmsStrategyTemplate(id);
        // 校验计划编号是否属于AI管理平台
        CanvasBaseDataResp dataResp =  canvasBaseFeignClient.getCanvasBase(temp.getBizKey());
        if(dataResp != null){
            CanvasBaseDataBo baseDataBo =  dataResp.getCanvasBaseDataBo();
            if(baseDataBo != null){
                String planStatus = baseDataBo.getPlanStatus();
                if(!AiSmsCanvasEnum.AI_SMS_CANVAS_OFFLINE.getField().equals(planStatus)){
                    throw new CjjServerException(ErrorResponseConstant.AI_SMS_CANVAS_STATUS_EXCEPTION_CODE, ErrorResponseConstant.AI_SMS_CANVAS_STATUS_EXCEPTION_MSG);
                }
            }
        }
        return aiSmsStrategyTemplateBORepository.deleteStrategyTemplateById(id);
    }

    /**
     * 根据主键查询数据详细信息
     * @param id id
     * @return 详细信息
     */
    public AiSmsStrategyTemplateResp getDetailAiSmsStrategyTemplate(Long id) {
        AiSmsStrategyTemplate data = aiSmsStrategyTemplateBORepository.getDetailAiSmsStrategyTemplate(id);
        if(Objects.nonNull(data)){
            return aiSmsStrategyTemplateStructMapper.mapStrategyTemplateResp(data);
        }
        return null;
    }

    /**
     * 交互式短信分页查询
     * @param condition 条件
     * @return 详细信息
     */
    public PageBean<AiSmsStrategyTemplateResp> getAiSmsStrategyTemplateRecord(AiSmsStrategyTemplateQueryRequest condition) {
        PageBean<AiSmsStrategyTemplateResp> aiSmsStrategyTemplateRecord = aiSmsStrategyTemplateBORepository.queryAiSmsStrategyTemplateRecord(condition);
        return aiSmsStrategyTemplateRecord;
    }

    /**
     * 查询租户下策略名称
     * @param tenent 租户
     * @return 策略名称
     */
    public List getAiSmsStrategyTemplateName(List<String> tenent) {
        return aiSmsStrategyTemplateBORepository.getAiSmsStrategyTemplateName(tenent);
    }


    /**
     * 查询交互式短信模板列表(全量)（交互式短信触发动作配置使用）
     * @return 交互式短信模板列表
     */
    public List<AiSmsStrategyTemplate> getAiSmsTemplates() {
        return aiSmsStrategyTemplateBORepository.getAiSmsTemplates();
    }
}
