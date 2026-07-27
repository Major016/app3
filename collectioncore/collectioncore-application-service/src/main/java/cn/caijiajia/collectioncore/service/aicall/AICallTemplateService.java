package cn.caijiajia.collectioncore.service.aicall;


import cn.caijiajia.collectioncore.common.resp.ActionTemplateResp;
import cn.caijiajia.collectioncore.common.resp.AiCallTemplateResp;
import cn.caijiajia.collectioncore.common.resp.ParamInfoResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.cycle.TemplateInfoResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.domain.enums.AiCallTenantEnum;
import cn.caijiajia.collectioncore.domain.enums.AiTaskOutboundObjectTypeEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallTemplateMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplate;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplateParams;
import cn.caijiajia.collectioncore.repository.AiCallTemplateBORepository;
import cn.caijiajia.collectioncore.repository.AiCallTemplateParamsBoRepository;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AICallTemplateService {
    @Autowired
    private AiCallTemplateBORepository aiCallTemplateBORepository;

    @Autowired
    private AiCallTemplateParamsBoRepository aiCallTemplateParamsBoRepository;
    @Autowired
    private AiCallTemplateMapper aiCallTemplateMapper;
    @Autowired
    private CollectionCoreService collectionCoreService;

    public Integer addTemplate(AiCallTemplate aiCallTemplate) {
        return aiCallTemplateBORepository.addTemplate(aiCallTemplate);
    }

    public Integer deleteTemplateById(Long id, String operatorName) {
        return aiCallTemplateBORepository.deleteTemplateById(id, operatorName);
    }

    public Integer updateTemplate(AiCallTemplate aiCallTemplate) {
        return aiCallTemplateBORepository.updateTemplate(aiCallTemplate);
    }

    public PageBean<AiCallTemplateResp> getTemplate(AiCallTemplate aiCallTemplate, Integer pageNo, Integer pageSize) {
        PageBean<AiCallTemplateResp> aiCallTemplateRespPageBean = aiCallTemplateBORepository.queryTemplate(aiCallTemplate, pageNo, pageSize);
        if (CollectionUtil.isNotEmpty(aiCallTemplateRespPageBean.getList())) {
            aiCallTemplateRespPageBean.getList().forEach(item -> {
                List<ParamInfoResp> paramInfoList = new ArrayList<>();
                if (StringUtils.isNotBlank(item.getParamList())) {
                    List<String> paramList = Arrays.asList(item.getParamList().split(","));
                    paramList.forEach(param -> {
                        List<AiCallTemplateParams> aiCallTemplateParamsList = aiCallTemplateParamsBoRepository.queryTemplateParamsByNames(param);
                        if (CollectionUtil.isNotEmpty(aiCallTemplateParamsList)) {
                            AiCallTemplateParams aiCallTemplateParams = aiCallTemplateParamsList.get(0);
                            ParamInfoResp paramInfoResp = ParamInfoResp.builder().
                                    apiField(aiCallTemplateParams.getParamKey())
                                    .fieldName(aiCallTemplateParams.getParamName())
                                    .fetchValueSource(aiCallTemplateParams.getFetchValueSource())
                                    .featureKey(aiCallTemplateParams.getFeatureKey())
                                    .updatedBy(aiCallTemplateParams.getCreatedBy())
                                    .required(aiCallTemplateParams.getRequired())
                                    .defaultValue(aiCallTemplateParams.getDefaultValue())
                                    .build();
                            paramInfoList.add(paramInfoResp);
                        }
                    });
                }
                item.setParamInfoList(paramInfoList);
            });
        }
        return aiCallTemplateRespPageBean;
    }

    /**
     * 获取指定租户下的外呼模板
     * @param tenant 租户
     * @return 外呼模板
     */
    public ActionTemplateResp getTemplateListWithAction(String tenant, String actionMode) {
        Condition<AiCallTemplate> graphCondition = new Condition<>(AiCallTemplate.class);
        graphCondition.and()
                .andEqual(AiCallTemplate::getActionMode,actionMode)
                .andEqual(AiCallTemplate::getTenant,tenant)
                .andEqual(AiCallTemplate::getStatus, "1")
                .andEqual(AiCallTemplate::getDelFlag, 1);
        List<AiCallTemplate> aiCallTemplates = aiCallTemplateMapper.findAllByCondition(graphCondition);
        if (CollectionUtils.isEmpty(aiCallTemplates)) {
            return ActionTemplateResp.builder()
                    .code("1001")
                    .msg("当前页面无数据")
                    .build();
        } else {
            List<ActionTemplateResp.Data> datas = aiCallTemplates.stream().map(template -> {
                return ActionTemplateResp.Data.builder().
                        key(template.getTemplateCode())
                        .name(template.getTemplateName()).build();
            }).collect(Collectors.toList());
            return ActionTemplateResp.builder().code("200").msg("ok").data(datas).build();
        }
    }



    /**
     * 获取指定租户下的外呼模板
     * @param tenant 租户
     * @return 外呼模板
     */
    public ActionTemplateResp getTemplateList(String tenant) {
        Condition<AiCallTemplate> graphCondition = new Condition<>(AiCallTemplate.class);
        graphCondition.and()
                .andEqual(AiCallTemplate::getTenant,tenant)
                .andEqual(AiCallTemplate::getDelFlag, 1);
        List<AiCallTemplate> aiCallTemplates = aiCallTemplateMapper.findAllByCondition(graphCondition);
        if (CollectionUtils.isEmpty(aiCallTemplates)) {
            return ActionTemplateResp.builder()
                    .code("1001")
                    .msg("当前页面无数据")
                    .build();
        } else {
            List<ActionTemplateResp.Data> datas = aiCallTemplates.stream().map(template -> {
                return ActionTemplateResp.Data.builder().
                        key(template.getTemplateCode())
                        .name(template.getTemplateName()).build();
            }).collect(Collectors.toList());
            return ActionTemplateResp.builder().code("200").msg("ok").data(datas).build();
        }
    }

    public Map<String, String> realTimeParam(List<String> templateRealTimeParamKeys, String uid,String bizSerial) {
        return collectionCoreService.getParam(templateRealTimeParamKeys, uid,bizSerial);
    }

    public ResultDto<List<TemplateInfoResp>> getTemplateList(String actionMode, List<String> channelCodes, List<String> templateCodes) {
        Condition<AiCallTemplate> graphCondition = new Condition<>(AiCallTemplate.class);
        graphCondition.and()
                .andEqual(AiCallTemplate::getTenant,AiCallTenantEnum.DH.name())
                .andEqual(AiCallTemplate::getDelFlag, 1);
        if (StringUtils.isNotBlank(actionMode)) {
            graphCondition.and().andEqual(AiCallTemplate::getActionMode, actionMode);
        }
        if (CollectionUtils.isNotEmpty(channelCodes)) {
            graphCondition.and().andIn(AiCallTemplate::getChannelCode, channelCodes);
        }
        if (CollectionUtils.isNotEmpty(templateCodes)) {
            graphCondition.and().andIn(AiCallTemplate::getTemplateCode, templateCodes);
        }
        List<AiCallTemplate> aiCallTemplates = aiCallTemplateMapper.findAllByCondition(graphCondition);
        List<TemplateInfoResp> data = aiCallTemplates.stream().map(template ->
                        TemplateInfoResp.builder()
                                .templateCode(template.getTemplateCode())
                                .templateName(template.getTemplateName())
                                .outbondTargetCode(template.getOutbondTarget())
                                .outbondTargetName(AiTaskOutboundObjectTypeEnum.getInstance(template.getOutbondTarget()).getDesc())
                                .build())
                .collect(Collectors.toList());
        return new ResultDto().setData(data);

    }
}
