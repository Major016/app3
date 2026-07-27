package cn.caijiajia.collectionmeasure.application.service.perform;

import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.converter.BehaviorInfoConverter;
import cn.caijiajia.collectionmeasure.application.listener.model.BehaviorUploadModel;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.CountType;
import cn.caijiajia.collectionmeasure.domain.enums.PerformFieldKey;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.collectionmeasure.infrastructure.dao.PerformBehaviorInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.ConstantConfigMapper;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.PerformBaseIndicatorMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.*;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class BehaviorCommonService {

    @Autowired
    private PerformBaseIndicatorMapper performBaseIndicatorMapper;

    @Autowired
    private ConstantConfigMapper constantConfigMapper;

    @Autowired
    private BehaviorInfoConverter behaviorInfoConverter;

    @Autowired
    private PerformBehaviorInfoDAO performBehaviorInfoDAO;

    @Autowired
    private Configs configs;


    public PerformBehaviorInfo checkBehavior(BehaviorUploadModel behaviorUploadModel, Map<String, String> tenantCodeMap) {
        notNull(behaviorUploadModel);
        PerformBehaviorInfo performBehaviorInfo = behaviorInfoConverter.toPerformBehaviorInfo(behaviorUploadModel);
        //检查业务线是否该操作人有权限
        String tenantCode = tenantCodeMap.get(behaviorUploadModel.getTenantCode());
        if (StringUtils.isEmpty(tenantCode)) {
            throw new CjjClientException(ResponseCode.TENANT_CODE_NOT_EXISTS.getCode(), ResponseCode.TENANT_CODE_NOT_EXISTS.getMsg());
        }
        performBehaviorInfo.setTenantCode(tenantCode);
        //校验常量
        //通过业务类型查询不同的类型配置
        Map<String, String> collectionmeasureTenantJlkfcllxMap = configs.getCollectionmeasureTenantJlkfcllxMap();
        String parentParamCode = collectionmeasureTenantJlkfcllxMap.get(performBehaviorInfo.getTenantCode());
        //如果为空直接报错
        if (StringUtils.isBlank(parentParamCode)) {
            throw new CjjClientException(ResponseCode.TENANT_CODE_CONFIG_IS_NOT_EXISTS.getCode(), ResponseCode.TENANT_CODE_CONFIG_IS_NOT_EXISTS.getMsg());
        }

        ConstantConfigExample configExample = new ConstantConfigExample();
        configExample.createCriteria().andParentParamCodeEqualTo(parentParamCode)
                .andParamNameEqualTo(performBehaviorInfo.getDealType()).andParamStatusEqualTo(0);
        List<ConstantConfig> constantConfigs = constantConfigMapper.selectByExample(configExample);
        //常量不存在
        if (CollectionUtils.isEmpty(constantConfigs)) {
            throw new CjjClientException(ResponseCode.CONSTANT_CONFIG_IS_NOT_EXISTS.getCode(), ResponseCode.CONSTANT_CONFIG_IS_NOT_EXISTS.getMsg());
        }
        performBehaviorInfo.setDealType(constantConfigs.get(0).getParamCode());
        checkBehavior(performBehaviorInfo);
        return performBehaviorInfo;
    }

    /**
     * 校验行为
     * @param performBehaviorInfo 行为
     */
    public void checkBehavior(PerformBehaviorInfo performBehaviorInfo){
        //员工是否存在
        PerformBaseIndicatorExample baseIndicatorExample = new PerformBaseIndicatorExample();
        baseIndicatorExample.createCriteria().andEmployeeNumberEqualTo(performBehaviorInfo.getEmployeeNo()).
                andAttendanceDateEqualTo(performBehaviorInfo.getDealDate());
        List<PerformBaseIndicator> performBaseIndicators = performBaseIndicatorMapper.selectByExample(baseIndicatorExample);
        if (CollectionUtils.isEmpty(performBaseIndicators)) {
            //员工不存在
            throw new CjjClientException(ResponseCode.USER_IS_NOT_EXISTS.getCode(), ResponseCode.USER_IS_NOT_EXISTS.getMsg());
        }
        //通过业务类型查询不同的类型配置
        Map<String, String> collectionmeasureTenantJlkfcllxMap = configs.getCollectionmeasureTenantJlkfcllxMap();
        String parentParamCode = collectionmeasureTenantJlkfcllxMap.get(performBehaviorInfo.getTenantCode());
        //如果为空直接报错
        if (StringUtils.isBlank(parentParamCode)) {
            throw new CjjClientException(ResponseCode.TENANT_CODE_CONFIG_IS_NOT_EXISTS.getCode(), ResponseCode.TENANT_CODE_CONFIG_IS_NOT_EXISTS.getMsg());
        }
        //校验常量
        ConstantConfigExample configExample = new ConstantConfigExample();
        configExample.createCriteria().andParentParamCodeEqualTo(parentParamCode)
                .andParamCodeEqualTo(performBehaviorInfo.getDealType()).andParamStatusEqualTo(0);
        List<ConstantConfig> constantConfigs = constantConfigMapper.selectByExample(configExample);
        //常量不存在
        if (CollectionUtils.isEmpty(constantConfigs)) {
            throw new CjjClientException(ResponseCode.CONSTANT_CONFIG_IS_NOT_EXISTS.getCode(), ResponseCode.CONSTANT_CONFIG_IS_NOT_EXISTS.getMsg());
        }
        //计算类型
        if (StringUtils.isBlank(CountType.getCountType(performBehaviorInfo.getCountType()))) {
            //计算类型不存在
            throw new CjjClientException(ResponseCode.COUNT_TYPE_IS_NOT_EXISTS.getCode(), ResponseCode.COUNT_TYPE_IS_NOT_EXISTS.getMsg());
        }
        //数值校验 大于0
        if (!(Objects.nonNull(performBehaviorInfo.getAmount()) && performBehaviorInfo.getAmount().compareTo(BigDecimal.ZERO) > 0)) {
            throw new CjjClientException(ResponseCode.AMOUNT_IS_NOT_EXISTS.getCode(), ResponseCode.AMOUNT_IS_NOT_EXISTS.getMsg());
        }
        //数值校验 小数点后两位
        String amountStr = performBehaviorInfo.getAmount().toString();
        if (amountStr.contains(Constants.POINT)) {
            String amountSub = amountStr.substring(amountStr.indexOf(Constants.POINT) + 1);
            if(amountSub.length() > 2){
                throw new CjjClientException(ResponseCode.AMOUNT_IS_NOT_EXISTS.getCode(), ResponseCode.AMOUNT_IS_NOT_EXISTS.getMsg());
            }
        }
        //备注校验
        int remarkLength = configs.getBehaviorRemarkLength();
        if (performBehaviorInfo.getRemark().length() > remarkLength) {
            throw new CjjClientException(ResponseCode.BEHAVIOR_REMARK_TO_LONG_ERROR.getCode(), String.format(ResponseCode.BEHAVIOR_REMARK_TO_LONG_ERROR.getMsg(), remarkLength));
        }
        //检验业务线
        PerformBaseIndicator performBaseIndicator = performBaseIndicators.get(0);
        if (!performBehaviorInfo.getTenantCode().equals(performBaseIndicator.getTenantCode())) {
            throw new CjjClientException(ResponseCode.EMPLOYEE_TENANT_CODE_MISMATCH.getCode(), ResponseCode.EMPLOYEE_TENANT_CODE_MISMATCH.getMsg());
        }
        Map<String, String> map = performBaseIndicators.stream().collect(Collectors.toMap(PerformBaseIndicator::getFieldKey, PerformBaseIndicator::getFieldValue, (v1, v2) -> v1));
        performBehaviorInfo.setCountType(CountType.getCountType(performBehaviorInfo.getCountType()));
        performBehaviorInfo.setRealName(map.get(PerformFieldKey.REAL_NAME.getCode()));
        performBehaviorInfo.setOperator(ParameterThreadLocal.getName());
        performBehaviorInfo.setDeleteStatus(0);
        performBehaviorInfo.setOperatorTime(new Date());
    }

    /**
     * 参数校验
     * @param behaviorUploadModel 行为上传模型
     */
    private void notNull(BehaviorUploadModel behaviorUploadModel) {
        if (Objects.isNull(behaviorUploadModel.getDealDate())) {
            //处理日期
            throw new CjjClientException(ResponseCode.BEHAVIOR_UPLOAD_MODEL_DEAL_DATE_IS_NULL.getCode(),
                    ResponseCode.BEHAVIOR_UPLOAD_MODEL_DEAL_DATE_IS_NULL.getMsg());
        }
        if (StringUtils.isBlank(behaviorUploadModel.getEmployeeNo())) {
            //员工号
            throw new CjjClientException(ResponseCode.BEHAVIOR_UPLOAD_MODEL_EMPLOYEE_NO_IS_NULL.getCode(),
                    ResponseCode.BEHAVIOR_UPLOAD_MODEL_EMPLOYEE_NO_IS_NULL.getMsg());
        }
        if (StringUtils.isBlank(behaviorUploadModel.getDealType())) {
            //处理类型
            throw new CjjClientException(ResponseCode.BEHAVIOR_UPLOAD_MODEL_DEAL_TYPE_IS_NULL.getCode(),
                    ResponseCode.BEHAVIOR_UPLOAD_MODEL_DEAL_TYPE_IS_NULL.getMsg());
        }
        if (StringUtils.isBlank(behaviorUploadModel.getCountType())) {
            //计算类型
            throw new CjjClientException(ResponseCode.BEHAVIOR_UPLOAD_MODEL_COUNT_TYPE_IS_NULL.getCode(),
                    ResponseCode.BEHAVIOR_UPLOAD_MODEL_COUNT_TYPE_IS_NULL.getMsg());
        }
        if (Objects.isNull(behaviorUploadModel.getAmount())) {
            //数值
            throw new CjjClientException(ResponseCode.BEHAVIOR_UPLOAD_MODEL_AMOUNT_IS_NULL.getCode(),
                    ResponseCode.BEHAVIOR_UPLOAD_MODEL_AMOUNT_IS_NULL.getMsg());
        }
        if (StringUtils.isBlank(behaviorUploadModel.getRemark())) {
            //备注
            throw new CjjClientException(ResponseCode.BEHAVIOR_UPLOAD_MODEL_REMARK_IS_NULL.getCode(),
                    ResponseCode.BEHAVIOR_UPLOAD_MODEL_REMARK_IS_NULL.getMsg());
        }
        if (StringUtils.isBlank(behaviorUploadModel.getTenantCode())) {
            //业务线
            throw new CjjClientException(ResponseCode.BEHAVIOR_UPLOAD_MODEL_TENANT_CODE_IS_NULL.getCode(),
                    ResponseCode.BEHAVIOR_UPLOAD_MODEL_TENANT_CODE_IS_NULL.getMsg());
        }
    }

    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public int batchInsert(List<PerformBehaviorInfo> performBehaviorInfos){
        List<List<PerformBehaviorInfo>> list = Lists.partition(performBehaviorInfos, configs.getBatchCount());
        list.forEach(performBehaviorInfoDAO::batchInsert);
        return performBehaviorInfos.size();
    }
}
