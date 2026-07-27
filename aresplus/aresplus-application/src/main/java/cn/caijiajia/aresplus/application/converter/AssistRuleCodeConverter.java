package cn.caijiajia.aresplus.application.converter;

import cn.caijiajia.aresplus.dto.common.DictDTO;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeAddReq;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeUpdateReq;
import cn.caijiajia.aresplus.dto.vo.rule.AssistRuleCodeListVo;
import cn.caijiajia.aresplus.dto.vo.rule.AssistRuleCodeVo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcAssistRuleCode;
import cn.caijiajia.collectionbase.enums.*;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * AssistRuleCodeConverter
 * @author Vinson
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AssistRuleCodeConverter {

    /**
     * 协催规则码新增参数转实体类
     * @param assistRuleCodeAddReq assistRuleCodeAddReq
     * @return PlcAssistRuleCode
     */
    PlcAssistRuleCode addReqtoPlcAssistRuleCode(AssistRuleCodeAddReq assistRuleCodeAddReq);

    /**
     * 协催规则码更新参数转实体类
     * @param req req
     * @return PlcAssistRuleCode
     */
    PlcAssistRuleCode updateReqToPlcAssistRuleCode(AssistRuleCodeUpdateReq req);

    /**
     * 实体类转VO
     * @param plcAssistRuleCode PlcAssistRuleCode
     * @return AssistRuleCodeVo
     */
    AssistRuleCodeVo assistRuleCodeToAssistRuleCodeVo(PlcAssistRuleCode plcAssistRuleCode);

    /**
     * 实体类列表转VO列表
     * @param plcAssistRuleCodeList PlcAssistRuleCode
     * @return List<AssistRuleCodeListVo>
     */
    List<AssistRuleCodeListVo> assistRuleCodeToAssistRuleCodeListVoList(List<PlcAssistRuleCode> plcAssistRuleCodeList);

    /**
     * 实体类转VO
     * @param plcAssistRuleCode PlcAssistRuleCode
     * @return AssistRuleCodeListVo
     */
    AssistRuleCodeListVo assistRuleCodeToAssistRuleCodeListVo(PlcAssistRuleCode plcAssistRuleCode);

    /**
     * 实体类转VO后置处理
     * @param assistRuleCodeUpdateReq AssistRuleCodeUpdateReq
     * @param plcAssistRuleCode PlcAssistRuleCode
     */
    @AfterMapping
    default void updateReqToPlcAssistRuleCodeAfter(AssistRuleCodeUpdateReq assistRuleCodeUpdateReq, @MappingTarget PlcAssistRuleCode plcAssistRuleCode){
        //处理机构类型和人员类型
        addReqtoPlcAssistRuleCodeAfter(assistRuleCodeUpdateReq, plcAssistRuleCode);
    }

    /**
     * 实体类转VO后置处理
     * @param assistRuleCodeAddReq AssistRuleCodeAddReq
     * @param plcAssistRuleCode PlcAssistRuleCode
     */
    @AfterMapping
    default void addReqtoPlcAssistRuleCodeAfter(AssistRuleCodeAddReq assistRuleCodeAddReq, @MappingTarget PlcAssistRuleCode plcAssistRuleCode){
        //处理机构类型和人员类型
        if(Objects.nonNull(assistRuleCodeAddReq.getRuleCategories())){
            StringBuilder ruleCategory = new StringBuilder();
            for(DictDTO dictDTO : assistRuleCodeAddReq.getRuleCategories()){
                ruleCategory.append(dictDTO.getCode()).append(",");
            }
            ruleCategory.deleteCharAt(ruleCategory.length() - 1);
            plcAssistRuleCode.setRuleCategory(ruleCategory.toString());
        }
        if(Objects.nonNull(assistRuleCodeAddReq.getUserTypes())){
            StringBuilder userType = new StringBuilder();
            for(DictDTO dictDTO : assistRuleCodeAddReq.getUserTypes()){
                userType.append(dictDTO.getCode()).append(",");
            }
            userType.deleteCharAt(userType.length() - 1);
            plcAssistRuleCode.setUserType(userType.toString());
        }
    }

    /**
     * 实体类转VO后置处理
     * @param plcAssistRuleCode PlcAssistRuleCode
     * @param assistRuleCodeListVo AssistRuleCodeListVo
     */
    @AfterMapping
    default void assistRuleCodeToAssistRuleCodeListVoAfter(PlcAssistRuleCode plcAssistRuleCode, @MappingTarget AssistRuleCodeListVo assistRuleCodeListVo){
        String status = plcAssistRuleCode.getStatus();
        if(StringUtils.isNotEmpty(status)){
            CommonStateEnum commonStateEnum = CommonStateEnum.findByType(status);
            if(Objects.nonNull(commonStateEnum)){
                assistRuleCodeListVo.setStatusDesc(commonStateEnum.getDesc());
            }
        }
    }

    /**
     * 实体类转VO后置处理
     * @param plcAssistRuleCode PlcAssistRuleCode
     * @param assignRuleCodeVo AssistRuleCodeVo
     */
    @AfterMapping
    default void assistRuleCodeToAssistRuleCodeVoAfter(PlcAssistRuleCode plcAssistRuleCode, @MappingTarget AssistRuleCodeVo assignRuleCodeVo){
        String ruleCategory = plcAssistRuleCode.getRuleCategory();
        String schedulingType = plcAssistRuleCode.getSchedulingType();
        String distributionMode = plcAssistRuleCode.getDistributionMode();
        String amountType = plcAssistRuleCode.getAmountType();
        String status = plcAssistRuleCode.getStatus();
        if(StringUtils.isNotEmpty(ruleCategory)){
            //因为是逗号分割，所以需要转成数组
            String[] ruleCategoryArray = ruleCategory.split(",");
            List<DictDTO> ruleCategoryList = new ArrayList<>();
            for (String data: ruleCategoryArray) {
                RuleCategoryEnum ruleCategoryEnum = RuleCategoryEnum.findByType(data);
                if(Objects.nonNull(ruleCategoryEnum)){
                    DictDTO dictDTO = new DictDTO();
                    dictDTO.setCode(ruleCategoryEnum.getCode());
                    dictDTO.setName(ruleCategoryEnum.getDesc());
                    ruleCategoryList.add(dictDTO);
                }
            }
            assignRuleCodeVo.setRuleCategories(ruleCategoryList);
        }
        if(StringUtils.isNotEmpty(schedulingType)){
            SchedulingType schedulingTypeEnum = SchedulingType.findByType(schedulingType);
            if(Objects.nonNull(schedulingTypeEnum)){
                assignRuleCodeVo.setSchedulingTypeDesc(schedulingTypeEnum.getDesc());
            }
        }
        if(StringUtils.isNotEmpty(distributionMode)){
            AlgorithmTypeEnum algorithmTypeEnum = AlgorithmTypeEnum.findByType(distributionMode);
            if(Objects.nonNull(algorithmTypeEnum)){
                assignRuleCodeVo.setDistributionModeDesc(algorithmTypeEnum.getDesc());
            }
        }
        if(StringUtils.isNotEmpty(amountType)){
            AlgorithmAmountTypeEnum algorithmAmountType = AlgorithmAmountTypeEnum.findByType(amountType);
            if(Objects.nonNull(algorithmAmountType)){
                assignRuleCodeVo.setAmountTypeDesc(algorithmAmountType.getDesc());
            }
        }
        if(StringUtils.isNotEmpty(status)){
            CommonStateEnum commonStateEnum = CommonStateEnum.findByType(status);
            if(Objects.nonNull(commonStateEnum)){
                assignRuleCodeVo.setStatusDesc(commonStateEnum.getDesc());
            }
        }
    }
}