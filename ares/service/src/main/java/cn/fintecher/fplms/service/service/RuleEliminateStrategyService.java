package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.response.TagResponse;
import cn.fintecher.fplms.common.model.strategy.StrategyDataKey;
import cn.fintecher.fplms.common.model.strategy.StrategyField;
import cn.fintecher.fplms.common.utils.EnumUtil;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordCommonRequest;
import cn.fintecher.fplms.service.model.request.RuleEliminateStrategyRequest;
import cn.fintecher.fplms.service.model.response.EntityStrategyDataModel;
import cn.fintecher.fplms.service.model.response.EntityStrategyFieldModel;
import cn.fintecher.fplms.service.repository.*;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.util.*;

/**
 * @ClassName: RuleEliminateStrategyService
 * @Description:
 * @Author: xixi.wang
 * @Date: 2020/11/23 15:24
 * @Version: 1.0
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class RuleEliminateStrategyService {

    @Resource
    RuleEliminateStrategyRepository ruleEliminateStrategyRepository;

    @Autowired
    CaseApplyRecordService caseApplyRecordService;

    @Resource
    RuleEliminateStrategyLogRepository ruleEliminateStrategyLogRepository;

    @Autowired
    UserTagService userTagService;

    /**
     * 查询规则剔除策略列表
     * @param pageable
     * @param request
     * @return
     */
    public Page<RuleEliminateStrategy> queryRuleEliminateStrategyPage(Pageable pageable, RuleEliminateStrategyRequest request) {
        return ruleEliminateStrategyRepository.findAll(request.getBuilder(), pageable);
    }

    /**
     * 通过ID查询规则剔除内容
     * @param id
     * @return
     */
    public RuleEliminateStrategy queryRuleEliminateStrategyById(Long id){
        Optional<RuleEliminateStrategy> ruleEliminateStrategy = ruleEliminateStrategyRepository.findById(id);
        return ruleEliminateStrategy.get();
    }

    /**
     * 通过规则剔除id查询审批记录
     * @param parentId
     * @return
     */
    public Page<RuleEliminateStrategyLog> queryRuleEliminateStrategyLogList(Long parentId, Pageable pageable){
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QRuleEliminateStrategyLog ruleEliminateStrategyLog = QRuleEliminateStrategyLog.ruleEliminateStrategyLog;
        booleanBuilder.and(ruleEliminateStrategyLog.parentId.eq(parentId));
        booleanBuilder.and(ruleEliminateStrategyLog.applyStatus.eq(ApplyStatus.PASS));
        Sort sort = Sort.by(Sort.Direction.DESC, "createTime");
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        return ruleEliminateStrategyLogRepository.findAll(booleanBuilder, pageable);
    }

    /**
     * 通过Id查询规则剔除策略日志
     * @param id
     * @return
     */
    public RuleEliminateStrategyLog queryRuleEliminateStrategyLog(Long id){
        Optional<RuleEliminateStrategyLog> ruleEliminateStrategyLog = ruleEliminateStrategyLogRepository.findById(id);
        if(Objects.isNull(ruleEliminateStrategyLog.get())){
            return null;
        }
        return ruleEliminateStrategyLog.get();
    }

    /**
     * 保存规则剔除策略
     * @param ruleEliminateStrategy
     * @param userModel
     * @return
     */
    public RuleEliminateStrategy saveRuleEliminateStrategy(RuleEliminateStrategy ruleEliminateStrategy, UserModel userModel){
        RuleEliminateStrategyLog ruleEliminateStrategyLog = new RuleEliminateStrategyLog();
        MyBeanUtils.copyPropertiesIgnoreNull(ruleEliminateStrategy, ruleEliminateStrategyLog);
        StringBuilder formula = new StringBuilder();
        if(Objects.nonNull(ruleEliminateStrategy.getFormulaJson()) &&
                !"".equals(ruleEliminateStrategy.getFormulaJson().trim()) &&
                !"[]".equals(ruleEliminateStrategy.getFormulaJson().trim())){
            try {
                analysisFormula(ruleEliminateStrategy.getFormulaJson(), formula);
            } catch (Exception e) {
                throw new CjjServerException(ErrorResponseConstant.RULE_ELIMINATE_PARSE_ERROR_CODE,
                        ErrorResponseConstant.RULE_ELIMINATE_PARSE_ERROR_MSG);
            }
        }else{
            throw new CjjClientException(ErrorResponseConstant.RULE_ELIMINATE_IS_NULL_CODE,
                    ErrorResponseConstant.RULE_ELIMINATE_IS_NULL_MSG);
        }
        Date nowDate = ZwDateUtil.getNowDateTime();
        if(Objects.isNull(ruleEliminateStrategy.getId())){
            Optional<RuleEliminateStrategy> one = ruleEliminateStrategyRepository.findOne(QRuleEliminateStrategy.ruleEliminateStrategy.strategyNo.eq(ruleEliminateStrategy.getStrategyNo()));
            if(one.isPresent()){
                throw new CjjClientException(ErrorResponseConstant.RULE_ELIMINATE_STRATEGY_NO_REPEAT_CODE,
                        ErrorResponseConstant.RULE_ELIMINATE_STRATEGY_NO_REPEAT_MSG);
            }
            Optional<RuleEliminateStrategy> one1 = ruleEliminateStrategyRepository.findOne(QRuleEliminateStrategy.ruleEliminateStrategy.strategyName.eq(ruleEliminateStrategy.getStrategyName()));
            if(one1.isPresent()){
                throw new CjjClientException(ErrorResponseConstant.RULE_ELIMINATE_STRATEGY_NAME_REPEAT_CODE,
                        ErrorResponseConstant.RULE_ELIMINATE_STRATEGY_NAME_REPEAT_MSG);
            }
            //新增
            ruleEliminateStrategyLog.setChangeType(OperateType.CREATE);
            ruleEliminateStrategyLog.setApplyStatus(ApplyStatus.PASS);
            ruleEliminateStrategy.setFormula(formula.toString());
            ruleEliminateStrategy.setApplyStatus(ApplyStatus.PASS);
            ruleEliminateStrategy.setCreateTime(nowDate);
            ruleEliminateStrategy.setOperatorCode(userModel.getUserCode());
            ruleEliminateStrategy.setOperatorId(userModel.getUserId());
            ruleEliminateStrategy.setOperatorRealName(userModel.getRealName());
        }else{
            RuleEliminateStrategy one = ruleEliminateStrategyRepository.getOne(ruleEliminateStrategy.getId());
            if(!one.getStrategyNo().equals(ruleEliminateStrategy.getStrategyNo())){
                Optional<RuleEliminateStrategy> one1 = ruleEliminateStrategyRepository.findOne(QRuleEliminateStrategy.ruleEliminateStrategy.strategyNo.eq(ruleEliminateStrategy.getStrategyNo()));
                if(one1.isPresent()){
                    throw new CjjClientException(ErrorResponseConstant.RULE_ELIMINATE_STRATEGY_NO_REPEAT_CODE,
                            ErrorResponseConstant.RULE_ELIMINATE_STRATEGY_NO_REPEAT_MSG);
                }
            }
            if(!one.getStrategyName().equals(ruleEliminateStrategy.getStrategyName())){
                Optional<RuleEliminateStrategy> one1 = ruleEliminateStrategyRepository.findOne(QRuleEliminateStrategy.ruleEliminateStrategy.strategyName.eq(ruleEliminateStrategy.getStrategyName()));
                if(one1.isPresent()){
                    throw new CjjClientException(ErrorResponseConstant.RULE_ELIMINATE_STRATEGY_NAME_REPEAT_CODE,
                            ErrorResponseConstant.RULE_ELIMINATE_STRATEGY_NAME_REPEAT_MSG);
                }
            }
            //修改
            ruleEliminateStrategyLog.setId(null);
            ruleEliminateStrategyLog.setChangeType(OperateType.UPDATE);
            ruleEliminateStrategyLog.setApplyStatus(ApplyStatus.PENDING);
            Optional<RuleEliminateStrategy> byId = ruleEliminateStrategyRepository.findById(ruleEliminateStrategy.getId());
            ruleEliminateStrategy = byId.get();
            ruleEliminateStrategy.setApplyStatus(ApplyStatus.PENDING);
        }
        //生成剔除审批记录
        ruleEliminateStrategyLog.setFormula(formula.toString());
        ruleEliminateStrategyLog.setCreateTime(nowDate);
        ruleEliminateStrategyLog.setTimeCreated(nowDate);
        ruleEliminateStrategyLog.setOperatorCode(userModel.getUserCode());
        ruleEliminateStrategyLog.setOperatorId(userModel.getUserId());
        ruleEliminateStrategyLog.setOperatorRealName(userModel.getRealName());
        ruleEliminateStrategyRepository.saveAndFlush(ruleEliminateStrategy);
        ruleEliminateStrategyLog.setParentId(ruleEliminateStrategy.getId());
        ruleEliminateStrategyLog = ruleEliminateStrategyLogRepository.save(ruleEliminateStrategyLog);

        //初次创建，不纪录审批表
        if(ruleEliminateStrategyLog.getChangeType().name().equals(OperateType.CREATE.name())){
            return ruleEliminateStrategy;
        }
        //生成新建标签申请审批流
        CaseApplyRecordCommonRequest caseApplyRecordCommonRequest = new CaseApplyRecordCommonRequest();
//        caseApplyRecordCommonRequest.setApplyCategory(ApplyCategory.RULE_ELIMINATE);
        caseApplyRecordCommonRequest.setApplyCategoryType("4");
        caseApplyRecordCommonRequest.setCaseIds(Collections.singletonList(ruleEliminateStrategyLog.getId()));
        caseApplyRecordCommonRequest.setApplyDescription(ruleEliminateStrategyLog.getRemark());
        caseApplyRecordCommonRequest.setRelationId(ruleEliminateStrategy.getStrategyNo());
        caseApplyRecordService.createApproval(caseApplyRecordCommonRequest, userModel);
        return ruleEliminateStrategy;
    }

    /**
     * 停/启用规则剔除策略
     * @param id
     * @param userModel
     */
    public void stopOrStartRuleEliminateStrategy(Long id, UserModel userModel){
        Optional<RuleEliminateStrategy> ruleEliminateStrategyOptional = ruleEliminateStrategyRepository.findById(id);
        if(!ruleEliminateStrategyOptional.isPresent()){
            log.error("规则剔除策略停用异常，id:["+id+"]不存在");
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该策略不存在");
        }
        RuleEliminateStrategy ruleEliminateStrategy = ruleEliminateStrategyOptional.get();
        ruleEliminateStrategy.setState(ruleEliminateStrategy.getState().equals(CommonState.DISABLED)?CommonState.ENABLED:CommonState.DISABLED);
        ruleEliminateStrategy.setUpdateId(userModel.getUserId());
        ruleEliminateStrategy.setUpdateName(userModel.getRealName());
        ruleEliminateStrategy.setUpdateTime(new Date());
        ruleEliminateStrategyRepository.save(ruleEliminateStrategy);
    }

    /**
     * 解析公式
     *
     * @param jsonObject
     * @param stringBuilder
     * @return
     */
    public void analysisFormula(String jsonObject, StringBuilder stringBuilder) {
        JsonArray jsonArray = new Gson().fromJson(jsonObject, JsonArray.class);

        int iSize = jsonArray.size();
        for (int i = 0; i < iSize; i++) {
            JsonObject jsonObj = jsonArray.get(i).getAsJsonObject();
            stringBuilder.append(jsonObj.get("relation").getAsString());
            stringBuilder.append(jsonObj.get("leftBracket").getAsString());
            String variable = jsonObj.get("variable").getAsString();
            String symbol = jsonObj.get("symbol").getAsString();
            if("==".equals(symbol)){
                symbol = symbol.replace("==", "=");
            }
            if("in".equals(symbol)){
                symbol = " in";
            }
            if("notin".equals(symbol)){
                symbol = " not in";
            }
            String value = jsonObj.get("value").getAsString();
            if("at_tag".equals(variable) || "ct_tag".equals(variable)){
                stringBuilder.append(" find_in_set('").append(value).append("', ").append(variable).append(")");
                if(" not in".equals(symbol)){
                    stringBuilder.append(" = 0 ");
                }else{
                    stringBuilder.append(" > 0 ");
                }
                stringBuilder.append(jsonObj.get("rightBracket").getAsString());
                return;
            }
            stringBuilder.append(variable);
            stringBuilder.append(symbol);
            if(" in".equals(symbol) || " not in".equals(symbol)){
                stringBuilder.append("(");
                String[] split = value.split(",");
                for (int j = 0; j<split.length; j++){
                    if(j != split.length -1){
                        stringBuilder.append("'").append(split[j]).append("'").append(",");
                    }else {
                        stringBuilder.append("'").append(split[j]).append("'");
                    }
                }
                stringBuilder.append(")");
            }else {
                stringBuilder.append("'").append(value).append("'");
            }
            stringBuilder.append(jsonObj.get("rightBracket").getAsString());
        }
    }

    /**
     * 获取规则策略配置字段
     *
     * @return
     */
    public List<EntityStrategyFieldModel> getEntityFields(UserModel userModel) {
        List<EntityStrategyFieldModel> modelList = new ArrayList<>();
        Field[] fields = RuleEliminateStrategyData.class.getDeclaredFields();
        for (Field field : fields) {
            modelListAdd(field, modelList,userModel);
        }
        modelList.sort(Comparator.comparingInt(EntityStrategyFieldModel::getOrder));
        return modelList;
    }


    /**
     * 转换实体里的属性为前端识别的规则数据
     *
     * @param field
     * @param modelList
     */
    public void modelListAdd(Field field, List<EntityStrategyFieldModel> modelList,UserModel userModel) {
        boolean annotationPresent = field.isAnnotationPresent(StrategyField.class);
        if (annotationPresent) {
            StrategyField annotation = field.getAnnotation(StrategyField.class);
            EntityStrategyFieldModel model = new EntityStrategyFieldModel();
            model.setField(annotation.fieldName());
            model.setName(annotation.name());
            model.setSymbol(annotation.symbol());
            model.setSource(annotation.dataSource());
            model.setKey(annotation.key());
            model.setOrder(annotation.order());
            switch (annotation.dataSource()) {
                case DATA: {
                    getDataList(model,userModel);
                    break;
                }
                case DICT: {
                    break;
                }
                default:
                    break;
            }
            modelList.add(model);
        }
    }

    /**
     * 获取实体ID数据列
     *
     * @param model
     */
    private void getDataList(EntityStrategyFieldModel model,UserModel userModel) {
        List<EntityStrategyDataModel> dataList = new ArrayList<>();
        switch (model.getKey()) {
            case StrategyDataKey.ID_TYPE:
                EntityStrategyDataModel instance = EntityStrategyDataModel.getInstance(PersonalIdType.ID_CARD.getValue(), PersonalIdType.ID_CARD.name());
                EntityStrategyDataModel instance1 = EntityStrategyDataModel.getInstance(PersonalIdType.CERTIFICATE_OF_OFFICERS.getValue(),PersonalIdType.CERTIFICATE_OF_OFFICERS.name());
                EntityStrategyDataModel instance2 = EntityStrategyDataModel.getInstance(PersonalIdType.PASS_PORT.getValue(),PersonalIdType.PASS_PORT.name());
                dataList.add(instance);
                dataList.add(instance1);
                dataList.add(instance2);
                model.setDataList(dataList);
                break;
            case StrategyDataKey.SYSTEM_YN:
                EntityStrategyDataModel y = EntityStrategyDataModel.getInstance(State.YES.getValue(),State.YES.name());
                EntityStrategyDataModel n = EntityStrategyDataModel.getInstance(State.NO.getValue(),State.NO.name());
                dataList.add(y);
                dataList.add(n);
                model.setDataList(dataList);
                break;
            case StrategyDataKey.REASON_CODE: {
                EntityStrategyDataModel over = EntityStrategyDataModel.getInstance(EnumUtil.getNameByEnum(ReasonCode.RELATION), ReasonCode.RELATION.name());
                EntityStrategyDataModel delay = EntityStrategyDataModel.getInstance(EnumUtil.getNameByEnum(ReasonCode.DELAY), ReasonCode.DELAY.name());
                EntityStrategyDataModel custom = EntityStrategyDataModel.getInstance(EnumUtil.getNameByEnum(ReasonCode.CUSTOM), ReasonCode.CUSTOM.name());
                dataList.add(over);
                dataList.add(delay);
                dataList.add(custom);
                model.setDataList(dataList);
                break;
            }
            case StrategyDataKey.CT: {
                List<TagResponse> userTagsByType = userTagService.getEffectTags(TagLevel.CT,userModel);
                userTagsByType.forEach(e -> {
                    dataList.add(EntityStrategyDataModel.getInstance(e.getCode() + "(" + e.getDescription() + ")", e.getCode()));
                });
                model.setDataList(dataList);
                break;
            }
            case StrategyDataKey.AT: {
                List<TagResponse> userTagsByType = userTagService.getEffectTags(TagLevel.AT,userModel);
                userTagsByType.forEach(e -> {
                    dataList.add(EntityStrategyDataModel.getInstance(e.getCode() + "(" + e.getDescription() + ")", e.getCode()));
                });
                model.setDataList(dataList);
                break;
            }
            default:
                break;
        }
    }

}
