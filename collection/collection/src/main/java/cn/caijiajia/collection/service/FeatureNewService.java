package cn.caijiajia.collection.service;

import cn.caijiajia.collection.ares.PlcDepartment;
import cn.caijiajia.collection.ares.domain.*;
import cn.caijiajia.collection.ares.mapper.*;
import cn.caijiajia.collection.bo.MultiCallResponse;
import cn.caijiajia.collection.bo.OrderTagTypeFilterConfigBO;
import cn.caijiajia.collection.collectionengine.MedCaseResultExample;
import cn.caijiajia.collection.collectionengine.mapper.MedCaseResultMapper;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.req.MedDealingCaseReq;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.constants.LoanStatusEnum;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.csp.sentinel.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * The type Feature new service.
 */
@Service
@Slf4j
public class FeatureNewService {

    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;

    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Autowired
    private PlcUserAgentRecordMapper plcUserAgentRecordMapper;
    @Autowired
    private PlcCallRecordMapper plcCallRecordMapper;
    @Resource
    private PlcLoanInfoMapper plcLoanInfoMapper;
    @Resource
    private MedCaseResultMapper medCaseResultMapper;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private TnqBillClientV2 tnqBillClientV2;
    @Resource
    private Configs configs;

    @Autowired
    private PlcDepartmentMapper plcDepartmentMapper;

    @Autowired
    private PlcHeccAccountLogMapper plcHeccAccountLogMapper;

    /**
     * Get user agent record by uid plc user agent record.
     *
     * @param uid the uid
     * @return the plc user agent record
     */
    public PlcUserAgentRecord getUserAgentRecordByUid(String uid){

        String caseNumber = plcCaseInfoMapper.getCaseNumber(uid);
        if(StringUtils.isEmpty(caseNumber)){
            return null;
        }
        PlcCaseInfoRecordExample example = new PlcCaseInfoRecordExample();
        example.createCriteria().andCaseNumberEqualTo(caseNumber);
        example.setOrderByClause(" id desc limit 1 ");
        List<PlcCaseInfoRecord> list = plcCaseInfoRecordMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(list)||list.get(0).getCurrentCollectorId()==null){
            return null;
        }
        PlcUserAgentRecordExample plcUserAgentRecordExample = new PlcUserAgentRecordExample();
        plcUserAgentRecordExample.createCriteria().andUserIdEqualTo(list.get(0).getCurrentCollectorId());
        plcUserAgentRecordExample.setOrderByClause(" id desc limit 1 ");
        List<PlcUserAgentRecord> userAgentRecordList = plcUserAgentRecordMapper.selectByExample(plcUserAgentRecordExample);
        if(CollectionUtils.isEmpty(userAgentRecordList)){
            return null;
        }
        return userAgentRecordList.get(0);


    }


    /**
     * 根据用户ID和电话号码获取多呼响应。
     *
     * @param uid   用户的唯一标识符。
     * @param phone 用户的电话号码。
     * @return 返回一个MultiCallResponse对象 ，包含与多呼相关的响应信息。
     */
    public MultiCallResponse getMultiCallByUidAndPhone(String uid,String phone){

        String caseNumber = plcCaseInfoMapper.getCaseNumber(uid);
        if(StringUtils.isEmpty(caseNumber)){
            return null;
        }
        return plcCallRecordMapper.getMultiCallByCaseNumberAndPhone(caseNumber,phone);


    }

    /**
     * 获取调解输入项
     *
     * @param uid the uid
     * @return map
     */
    public Map<String,Object> getMedFeature(String uid){
        Map<String,Object> result = new HashMap<>();
        Map<String,Object> map = plcCaseInfoRecordMapper.getMedCaseInfo(uid);
        if(CollectionUtils.isEmpty(map)){
            return result;
        }
        result.putAll(map);
        Long operId = map.get("operator_id")==null?null:Long.valueOf(map.get("operator_id").toString());
        if(operId==null){
            return result;
        }
        PlcUser plcUser = plcUserMapper.selectByPrimaryKey(operId);
        if(plcUser==null){
            return result;
        }
        result.put("workplace",plcUser.getJobMarket());
        // 用户名
        result.put("user_name", plcUser.getUserName());

        PlcDepartment owenerDept = plcDepartmentMapper.selectByPrimaryKey(plcUser.getDeptId());
        if(owenerDept==null){
            return result;
        }
        result.put("department_owner_name",owenerDept.getDeptOwnerRealName());
        PlcDepartment chairmanDept = plcDepartmentMapper.selectByPrimaryKey(owenerDept.getParentId());
        if(chairmanDept==null){
            return result;
        }
        result.put("chairman_department_owner_name",chairmanDept.getDeptOwnerRealName());
        return result;
    }

    /**
     * 根据uid查调解结案透传信息
     *
     * @param uid uid
     * @return Map<String, Object> mediate resolve input by uid
     */
    public Map<String, Object> getMediateResolveInputByUid(String uid) {
        // 查询案件
        PlcCaseInfo plcCaseInfo = plcCaseInfoMapper.getCaseInfoByUid(uid);
        if (plcCaseInfo == null) {
            log.error("plcCaseInfo is null，uid:{}", uid);
            return null;
        }
        Map<String, Object> inputMap = new HashMap<>(6);
        // 客户号
        String caseNumber = plcCaseInfo.getCaseNumber();
        if (org.apache.commons.lang3.StringUtils.isBlank(caseNumber)) {
            log.info("caseNumber is null,uid:{}", uid);
            return null;
        }
        inputMap.put("customer_no", caseNumber);
        // 逾期天数
        Long overdueDays = plcCaseInfo.getOverdueDays();
        if (overdueDays == null) {
            log.info("overdueDays is null,uid:{}", uid);
            return null;
        }
        inputMap.put("overdueDays", overdueDays);
        // 催收链路输出的新老案标签
        String newFlag = plcCaseInfo.getNewFlag();
        if (org.apache.commons.lang3.StringUtils.isNotBlank(newFlag)) {
            inputMap.put("new_flag", newFlag);
        }
        // 催收链路输出的分案规则码
        String ruleCode = plcCaseInfo.getRuleCode();
        if (org.apache.commons.lang3.StringUtils.isNotBlank(ruleCode)) {
            inputMap.put("currRuleCode", ruleCode);
        }
        // 主催Id
        Long currentCollectorId = plcCaseInfoRecordMapper.selectCollectorByCaseNumber(caseNumber);
        if (currentCollectorId == null) {
            log.info("currentCollectorId is null,uid:{},caseNumber:{}", uid, caseNumber);
            return inputMap;
        }
        PlcUser plcUser = plcUserMapper.selectByPrimaryKey(currentCollectorId);
        if (plcUser == null) {
            log.info("plcUser is null,uid:{},currentCollectorId:{}", uid, currentCollectorId);
            return null;
        }
        // 用户名
        inputMap.put("user_name", plcUser.getUserName());
        // 主催姓名
        String realName = plcUser.getRealName();
        if (org.apache.commons.lang3.StringUtils.isBlank(realName)) {
            log.info("realName is null,uid:{},currentCollectorId:{}", uid, currentCollectorId);
            return null;
        }
        inputMap.put("current_collector_code", realName);
        // 催收主任名称
        PlcDepartment plcDepartment = plcDepartmentMapper.selectByPrimaryKey(plcUser.getDeptId());
        if (plcDepartment == null) {
            log.info("plcDepartment is null,uid:{},deptId():{}", uid, plcUser.getDeptId());
            return inputMap;
        }
        String deptOwnerRealName = plcDepartment.getDeptOwnerRealName();
        if (org.apache.commons.lang3.StringUtils.isBlank(deptOwnerRealName)) {
            log.info("deptOwnerRealName is null,uid:{},deptId:{}", uid, plcUser.getDeptId());
            return inputMap;
        }
        inputMap.put("department_owner_name", deptOwnerRealName);
        return inputMap;
    }

    /**
     * 查询调解中的案件标识
     *
     * @param req req
     * @return String med dealing case flag
     */
    public String getMedDealingCaseFlag(MedDealingCaseReq req) {
        // 用户uid
        String uid = req.getUid();
        if (uid == null) {
            // 未查询到案件信息
            return CommonFlag.NO.getCode();
        }
        // 是否当月案件
        Date createdAt = DateUtils.getFirstDayOfMonth();
        log.debug("query,uid:{},createdAt:{}", uid, createdAt);
        MedCaseResultExample medCaseResultExample = new MedCaseResultExample();
        medCaseResultExample.createCriteria().andUidEqualTo(uid)
                .andUpdatedAtGreaterThanOrEqualTo(createdAt);
        int count = medCaseResultMapper.countByExample(medCaseResultExample);
        if (count == 0) {
            // 未查询到当月案件信息
            return CommonFlag.NO.getCode();
        }
        // 客户号
        // 通过uid查询客户号
        PlcCaseInfo plcCaseInfo = plcCaseInfoMapper.selectSimpleByUid(uid);
        if (plcCaseInfo == null) {
            // 未查询到案件信息
            return CommonFlag.NO.getCode();
        }
        // 限定逾期天数
        Long overdueDaysLimit = req.getOverdueDays();
        // 逾期天数
        Long overdueDays = plcCaseInfo.getOverdueDays();
        if (overdueDaysLimit != null && overdueDays != null && overdueDays > overdueDaysLimit) {
            // 逾期天数超限制
            return CommonFlag.NO.getCode();
        }
        // 通过caseNumber查询案件信息
        String caseNumber = plcCaseInfo.getCaseNumber();
        // 主催
        Long currentCollectorId = plcCaseInfoRecordMapper.selectCollectorByCaseNumber(caseNumber);
        if (currentCollectorId == null) {
            // 未查询到案件分案信息
            return CommonFlag.NO.getCode();
        }
        // 限定主催部门负责人
        String currentCollectorDeptRealNameLimit = req.getCurrentCollectorDeptRealName();
        // 查询主催部门负责人
        String deptOwnerRealName = plcUserMapper.getDeptOwnerRealName(currentCollectorId);
        // 判断是否为对应主催部门负责人
        if (!deptOwnerRealName.equals(currentCollectorDeptRealNameLimit)) {
            // 不是对应主催部门负责人
            return CommonFlag.NO.getCode();
        }
        // 是否逾期金额和未还款金额都大于0
        boolean isOverdueAmountAndUnpaidAmountOverZero = this.isOverdueAmountAndUnpaidAmountOverZero(caseNumber);
        // 校验金额
        return isOverdueAmountAndUnpaidAmountOverZero ? CommonFlag.YES.getCode() : CommonFlag.NO.getCode();
    }


    /**
     * 是否逾期金额和未还款金额都大于0
     *
     * @param caseNumber 客户号
     * @return boolean true false
     */
    public boolean isOverdueAmountAndUnpaidAmountOverZero(String caseNumber) {
        // 查shuhe在催订单
        List<String> loanNoList = plcLoanInfoMapper.selectLoanByCaseNumber(caseNumber, Tenant.SHUHE.getCode());
        if (CollectionUtils.isEmpty(loanNoList)) {
            log.info("loanNoList is empty,caseNumber:{}", caseNumber);
            return false;
        }
        // 查询信贷接口
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setBillNos(loanNoList);
        tnqBillReqFeign.setRange("T");
        tnqBillReqFeign.setStatuses(Arrays.asList(LoanStatusEnum.N.getLoanStatus(), LoanStatusEnum.O.getLoanStatus(),
                LoanStatusEnum.T.getLoanStatus()));
        TnqBillRespFeignV2 tnqBillRespFeignV2 = null;
        try {
            tnqBillRespFeignV2 = tnqBillClientV2.tnqBillV2(tnqBillReqFeign);
        } catch (Exception e) {
            log.error("error,caseNumber:{},loanNoList:{}", caseNumber, loanNoList, e);
        }
        // 接口数据校验
        if (tnqBillRespFeignV2 == null) {
            log.info("tnqBillRespFeignV2 is null,caseNumber:{}", caseNumber);
            return false;
        }
        List<LoanInfoNewItemFeignV2> loanInfoNewItemFeignV2List = tnqBillRespFeignV2.getLoanList();
        if (CollectionUtils.isEmpty(loanInfoNewItemFeignV2List)) {
            log.info("loanInfoNewItemFeignV2List is empty,caseNumber:{}", caseNumber);
            return false;
        }
        // 过滤掉资处类订单
        OrderTagTypeFilterConfigBO tagTypeConfig = configs.getTagTypeConfig();
        List<String> processTagType = tagTypeConfig.getProcessTagTypeBlackList();
        List<String> handleTagType = tagTypeConfig.getHandleTagTypeBlackList();
        loanInfoNewItemFeignV2List = loanInfoNewItemFeignV2List.stream()
                .filter(v -> !processTagType.contains(v.getProcessTagType()))
                .filter(v -> !handleTagType.contains(v.getHandleTagType()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(loanInfoNewItemFeignV2List)) {
            log.info("loanInfoNewItemFeignV2List is empty,caseNumber:{}", caseNumber);
            return false;
        }
        // 需要的成分
        final List<String> bnpTypes = Arrays.asList(BnpTypeEnum.PENALTY.getBnpType(),
                BnpTypeEnum.PRINCIPAL.getBnpType(),
                BnpTypeEnum.GUARANTEE_FEE.getBnpType(),
                BnpTypeEnum.INTEREST.getBnpType(),
                BnpTypeEnum.LATE_FEE.getBnpType(),
                BnpTypeEnum.ADV_SETTLE_FEE.getBnpType(),
                BnpTypeEnum.COMPOUND.getBnpType());
        // 欠款总金额
        AtomicInteger totalUnpaidAmount = new AtomicInteger(0);
        // 逾期总金额
        AtomicInteger totalOverdueAmount = new AtomicInteger(0);
        loanInfoNewItemFeignV2List.forEach(loanInfoNewItemFeignV2 -> {
            Optional.ofNullable(loanInfoNewItemFeignV2.getTermList())
                    .ifPresent(termList -> {
                        termList.forEach(term -> {
                            Optional.ofNullable(term.getBnpList()).ifPresent(bnpList -> {
                                bnpList.stream()
                                        // 过滤
                                        .filter(bnp -> bnpTypes.contains(bnp.getBnpType()))
                                        .forEach(bnp -> {
                                            // MO
                                            if (!CollectionConstants.M0.equals(term.getExceedStatus())) {
                                                totalOverdueAmount.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());
                                            }
                                            totalUnpaidAmount.updateAndGet(v1 -> v1 + bnp.getUnpaidAmt());
                                        });
                            });
                        });
                    });
        });
        return totalUnpaidAmount.get() > 0 && totalOverdueAmount.get() > 0;
    }


    /**
     * Gets hecc info by agent ext.
     *
     * @param agentExt the agent ext
     * @return the hecc info by agent ext
     */
    public Map<String, Object> getHeccInfoByAgentExt(String agentExt) {
        Map<String, Object> resultMap = new HashMap<>();
        PlcHeccAccountLog plcHeccAccountLog = plcHeccAccountLogMapper.selectByAgentExt(agentExt);
        if(plcHeccAccountLog==null){
            return resultMap;
        }
        PlcUser plcUser = plcUserMapper.selectByPrimaryKey(plcHeccAccountLog.getUserId());
        if(plcUser==null){
            return resultMap;
        }
        resultMap.put("agentRealName",plcUser.getRealName());
        resultMap.put("agentId",plcUser.getId()+"");
        String userUid =plcUserMapper.selectUserUidById(plcUser.getId());
        if(StringUtil.isNotBlank(userUid)){
            resultMap.put("agentId",userUid);
        }
        return resultMap;
    }

}
