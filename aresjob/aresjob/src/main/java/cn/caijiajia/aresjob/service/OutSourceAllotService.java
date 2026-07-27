package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.model.OutSourceAllotOutputDTO;
import cn.caijiajia.aresjob.model.UserModel;
import cn.caijiajia.aresjob.util.UuidUtil;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.redis.client.RedisClient;
import cn.hutool.core.date.DateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;


/**
 * @Author: chenyuhu
 * @Date: 2021/8/16 15:34
 */
@Service
public class OutSourceAllotService {

    private static final Logger logger = LoggerFactory.getLogger(OutSourceAllotService.class);

    @Autowired
    private PlcOutSourceBatchRecordMapper plcOutSourceBatchRecordMapper;


    @Autowired
    private OutsourceSyncService outsourceSyncService;

    @Resource(name = "outSourceTaskExecutor")
    private ThreadPoolTaskExecutor outSourceTaskExecutor;

    @Resource(name = "aresjob")
    private RedisClient redisClient;

    @Autowired
    private OutSourceTurnRecordService outSourceTurnRecordService;

    @Autowired
    private OutSourceCasInfoRecordService outSourceCasInfoRecordService;

    @Autowired
    private OutSourceCustomerService outSourceCustomerService;

    @Autowired
    private OutSourceCompanyService outSourceCompanyService;

    @Autowired
    private AllotCaseService allotCaseService;

    @Autowired
    private PlcConstantConfigMapper plcConstantConfigMapper;

    @Autowired
    private PlcCaseInfoExtMapper plcCaseInfoExtMapper;

    @Autowired
    private PlcDepartmentMapper plcDepartmentMapper;

    @Autowired
    private PlcLoanInfoExtMapper plcLoanInfoExtMapper;


    public PlcOutSourceBatchRecord saveOutSourceBatchForJob(PlcOutSourceCompany outSourceCompany, PlcRuleCode ruleCode, UserModel userModel, String jobBatchNo) {
        PlcOutSourceBatchRecord record = new PlcOutSourceBatchRecord();
        //委外批次号
        String batchNo = outSourceCompany.getCompanyCode() + "_" + ruleCode.getHandLevel() + "_" + DateUtil.format(new Date(), "yyyyMMdd") + "_" + ruleCode.getRuleCode();
        Long num = redisClient.getRedisOps().boundValueOps("ARESJOB:OUT_BATCH_NO:" + batchNo).increment(1L);
        record.setBatchNo(batchNo);
        record.setCompanyId(outSourceCompany.getId());
        record.setCompanyName(outSourceCompany.getCompanyName());
        record.setCompanyCode(outSourceCompany.getCompanyCode());
        record.setDeptId(ruleCode.getDeptId());
        record.setHandLevel(ruleCode.getHandLevel());
//        record.setManualFlag(DateUtils.convert2Str(new Date(), DateUtils.YMD)+"_system");
        PlcConstantConfigExample configExample = new PlcConstantConfigExample();
        configExample.createCriteria().andParamStatusEqualTo(1).andParamCodeEqualTo(ruleCode.getHandLevel());
        PlcConstantConfig plcConstantConfig = plcConstantConfigMapper.selectByExample(configExample).get(0);
        String handLevelName = plcConstantConfig.getParamName();//映射转换
        record.setManualFlag(cn.caijiajia.aresjob.util.DateUtil.convert2Str(new Date(), cn.caijiajia.aresjob.util.DateUtil.YMD) + "_" + handLevelName);//针对自动化委外，生成的人工标识字段逻辑如下：八位日期数字+下划线+所选批次手别

        record.setEntrustStartDate(new Date());
        record.setEntrustEndDate(allotCaseService.calculateExpireDate(ruleCode, 0));
        record.setTenantCode(ruleCode.getTenantCode());
        // 等于1则代表需要插入操作,用increment函数确保分布式并发安全
        if (Objects.equals(1L, num)) {
            // 设置过期时间
            redisClient.getRedisOps().expire("ARESJOB:OUT_BATCH_NO:" + batchNo, 4L, TimeUnit.HOURS);
            record.setApplyNo(UuidUtil.get32UUID() + "_system");
            // 通过规则码查询 计算案件数量
            record.setCaseAmount(plcCaseInfoExtMapper.queryTotalCaseByRuleCode(ruleCode.getRuleCode(), jobBatchNo).intValue());
            // 计算所有案件总逾期金额
            record.setTotalOverdueAmount(plcCaseInfoExtMapper.queryTotalOverdueAmountByRuleCode(ruleCode.getRuleCode(), jobBatchNo));
            // 计算所有案件总欠款金额
            record.setTotalUnpaidAmount(plcCaseInfoExtMapper.queryTotalUnpaidAmountByRuleCode(ruleCode.getRuleCode(), jobBatchNo));
            record.setCreatedAt(new Date());
            record.setCreatedId(userModel.getUserId());
            record.setCreatedRealName(userModel.getRealName());
            record.setUpdatedAt(new Date());
            record.setStatus(ApplyStatus.PASS.name());
            record.setFileStatus(OutSourceFileStatus.INIT.getValue());
            plcOutSourceBatchRecordMapper.insert(record);
        } else {
            PlcOutSourceBatchRecordExample example = new PlcOutSourceBatchRecordExample();
            example.createCriteria().andBatchNoEqualTo(batchNo);
            List<PlcOutSourceBatchRecord> result = plcOutSourceBatchRecordMapper.selectByExample(example);
            record = result.get(0);
        }
        return record;
    }

    public PlcOutSourceBatchRecord saveOutSourceBatchForJobV2(PlcOutSourceCompany outSourceCompany, PlcRuleCode ruleCode, String handLevel, OutSourceAllotOutputDTO outSourceAllotOutputDTO, UserModel userModel) {
        PlcOutSourceBatchRecord record = new PlcOutSourceBatchRecord();
        //委外批次号
        String batchNo = outSourceCompany.getCompanyCode() + "_" + handLevel + "_" + DateUtil.format(new Date(), "yyyyMMdd") + "_" + ruleCode.getRuleCode() + "_v2";
        Long num = redisClient.getRedisOps().boundValueOps("ARESJOB:OUT_BATCH_NO:" + batchNo).increment(1L);
        record.setBatchNo(batchNo);
        record.setCompanyId(outSourceCompany.getId());
        record.setCompanyName(outSourceCompany.getCompanyName());
        record.setCompanyCode(outSourceCompany.getCompanyCode());
        record.setDeptId(outSourceAllotOutputDTO.getDeptId());
        record.setHandLevel(handLevel);
        record.setTenantCode(ruleCode.getTenantCode());
//        record.setManualFlag(DateUtils.convert2Str(new Date(), DateUtils.YMD)+"_system");
        PlcConstantConfigExample configExample = new PlcConstantConfigExample();
        configExample.createCriteria().andParamStatusEqualTo(1).andParamCodeEqualTo(ruleCode.getHandLevel());
        PlcConstantConfig plcConstantConfig = plcConstantConfigMapper.selectByExample(configExample).get(0);
        String handLevelName = plcConstantConfig.getParamName();//映射转换
        record.setManualFlag(cn.caijiajia.aresjob.util.DateUtil.convert2Str(new Date(), cn.caijiajia.aresjob.util.DateUtil.YMD) + "_" + handLevelName);//针对自动化委外，生成的人工标识字段逻辑如下：八位日期数字+下划线+所选批次手别

        record.setEntrustStartDate(new Date());
        record.setEntrustEndDate(allotCaseService.calculateExpireDate(ruleCode, 0));
        // 等于1则代表需要插入操作,用increment函数确保分布式并发安全
        if (Objects.equals(1L, num)) {
            // 设置过期时间
            redisClient.getRedisOps().expire("ARESJOB:OUT_BATCH_NO:" + batchNo, 4, TimeUnit.HOURS);
            record.setApplyNo(UuidUtil.get32UUID() + "_system");
            // 计算案件数量
            record.setCaseAmount(outSourceAllotOutputDTO.getAllotResult().size());
            // 计算所有案件总逾期金额
            BigDecimal totalOverdueAmount = outSourceAllotOutputDTO.getAllotResult().stream().map(PlcCaseInfo::getTotalOverdueAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            record.setTotalOverdueAmount(totalOverdueAmount);
            // 计算所有案件总欠款金额
            BigDecimal totalUnpaidAmount = outSourceAllotOutputDTO.getAllotResult().stream().map(PlcCaseInfo::getTotalUnpaidAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            record.setTotalUnpaidAmount(totalUnpaidAmount);
            record.setCreatedAt(new Date());
            record.setCreatedId(userModel.getUserId());
            record.setCreatedRealName(userModel.getRealName());
            record.setUpdatedAt(new Date());
            record.setStatus(ApplyStatus.PASS.name());
            record.setFileStatus(OutSourceFileStatus.INIT.getValue());
            plcOutSourceBatchRecordMapper.insertSelective(record);
        }
        return record;
    }

    /**
     * 操作案件以委外
     *
     * @param outSourceBatchRecord 批次信息
     * @param caseInfo             案件信息
     * @param userModel            操作人
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void outSourceAllot(PlcOutSourceBatchRecord outSourceBatchRecord, PlcCaseInfo caseInfo, UserModel userModel) {
        logger.info("案件号={}开始进行委外操作", caseInfo.getCaseNumber());
        // 记录案件流转表case_turn
        PlcCaseTurnRecord caseTurnRecord = this.initCaseTurnRecords(outSourceBatchRecord, caseInfo, userModel);
        outSourceTurnRecordService.saveOutCaseTurnRecord(caseTurnRecord);
        // 更新outer_sign
        plcCaseInfoExtMapper.updatedOuterSign(1, caseInfo.getCaseNumber());
        // 更新客户委外信息outsource这一类字段 case_info
        PlcCaseInfo toUpdateCaseInfo = this.initUpdateCaseInfoRecord(outSourceBatchRecord, caseInfo);
        plcCaseInfoExtMapper.updateCaseForOutSource(toUpdateCaseInfo);
        // 落库分案结果表 case_info_record
        PlcCaseInfoRecord caseInfoRecord = this.initCaseInfoRecord(outSourceBatchRecord, caseInfo, userModel);
        outSourceCasInfoRecordService.saveOutCaseInfoRecord(Collections.singletonList(caseInfoRecord));
        // 保存委外客户表 out_source_customer
        PlcOutSourceCustomer outSourceCustomer = this.initOutSourceCustomer(outSourceBatchRecord, caseInfo, userModel);
        outSourceCustomerService.insertOutSourceCustomer(Collections.singletonList(outSourceCustomer));
        //异步处理客户信息和订单信息
        PlcOutSourceCustomerTemp customerTemp = new PlcOutSourceCustomerTemp();
        customerTemp.setBatchNo(outSourceBatchRecord.getBatchNo());
        customerTemp.setUid(caseInfo.getUid());
        customerTemp.setCaseNumber(caseInfo.getCaseNumber());
        customerTemp.setTenantCode(caseInfo.getTenantCode());
        outSourceTaskExecutor.execute(() -> outsourceSyncService.handleOutsourceData(Collections.singletonList(customerTemp), userModel));
    }

    private PlcCaseTurnRecord initCaseTurnRecords(PlcOutSourceBatchRecord outSourceBatchRecord, PlcCaseInfo caseInfo, UserModel userModel) {
        PlcCaseTurnRecord caseTurnRecord = new PlcCaseTurnRecord();
        caseTurnRecord.setCaseNumber(caseInfo.getCaseNumber());
        caseTurnRecord.setRuleCode(caseInfo.getRuleCode());
        caseTurnRecord.setCaseTurnTime(new Date());
        caseTurnRecord.setTurnType(TurnType.AUTO_OUTER.name());
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_TO.name());
        caseTurnRecord.setLeaveDueDate(outSourceBatchRecord.getEntrustEndDate());
        caseTurnRecord.setOperatorId(userModel.getUserId());
        caseTurnRecord.setOperatorRealName(userModel.getRealName());
        caseTurnRecord.setDeptId(outSourceBatchRecord.getDeptId());
        PlcDepartment plcDepartment = plcDepartmentMapper.selectByPrimaryKey(outSourceBatchRecord.getDeptId());
        PlcDepartment department = Optional.of(plcDepartment)
                .orElseThrow(() -> new CjjException(500, 500, "outSource.id.is.notexist"));
        caseTurnRecord.setDeptName(department.getDeptName());
        caseTurnRecord.setTurnProperty(TurnProperty.MAJOR.name());
        return caseTurnRecord;
    }

    private PlcCaseInfo initUpdateCaseInfoRecord(PlcOutSourceBatchRecord outSourceBatchRecord, PlcCaseInfo caseInfo) {
        PlcCaseInfo record = new PlcCaseInfo();
        record.setCaseNumber(caseInfo.getCaseNumber());
        record.setEntrustDate(new Date());
        record.setEntrustEndDate(outSourceBatchRecord.getEntrustEndDate());
        // 设置上一次的客户委外公司信息
        record.setPreOutSourceId(caseInfo.getOutsourceId());
        record.setPreOutSourceName(caseInfo.getOutsourceName());
        record.setOutsourceId(outSourceBatchRecord.getCompanyId());
        record.setOutsourceName(outSourceBatchRecord.getCompanyName());
        record.setOutSourceCode(outSourceBatchRecord.getCompanyCode());
        return record;
    }

    private PlcCaseInfoRecord initCaseInfoRecord(PlcOutSourceBatchRecord outSourceBatchRecord, PlcCaseInfo caseInfo, UserModel userModel) {
        PlcCaseInfoRecord caseInfoRecord = new PlcCaseInfoRecord();
        caseInfoRecord.setCaseNumber(caseInfo.getCaseNumber());
        Integer orderCount = plcLoanInfoExtMapper.loanCount(caseInfo.getCaseNumber());
        caseInfoRecord.setOrderCount(orderCount);
        caseInfoRecord.setRuleCode(caseInfo.getRuleCode());
        caseInfoRecord.setRuleCategory(caseInfo.getRuleCategory());
        caseInfoRecord.setCurrentDeptId(outSourceBatchRecord.getDeptId());
        PlcDepartment department = Optional.of(plcDepartmentMapper.selectByPrimaryKey(outSourceBatchRecord.getDeptId()))
                .orElseThrow(() -> new CjjException(500, 500, "outSource.id.is.notexist"));
        caseInfoRecord.setDeptName(department.getDeptName());
        caseInfoRecord.setDeptCode(department.getDeptCode());
        caseInfoRecord.setBatchNo(outSourceBatchRecord.getBatchNo());
        caseInfoRecord.setOperatorId(userModel.getUserId());
        caseInfoRecord.setOperatorRealName(userModel.getUserName());
        caseInfoRecord.setHandLevel(outSourceBatchRecord.getHandLevel());
        caseInfoRecord.setHandworkCode(outSourceBatchRecord.getManualFlag());
        caseInfoRecord.setCaseExpireDate(null);
        caseInfoRecord.setTenantCode(caseInfo.getTenantCode());
        caseInfoRecord.setCreatedAt(new Date());
        return caseInfoRecord;
    }

    private PlcOutSourceCustomer initOutSourceCustomer(PlcOutSourceBatchRecord outSourceBatchRecord, PlcCaseInfo caseInfo, UserModel userModel) {
        PlcOutSourceCustomer outSourceCustomer = new PlcOutSourceCustomer();
        outSourceCustomer.setCaseNumber(caseInfo.getCaseNumber());
        outSourceCustomer.setCustomerName(caseInfo.getCustomerName());
        outSourceCustomer.setRuleCode(caseInfo.getRuleCode());
        outSourceCustomer.setRuleName(caseInfo.getRuleName());
        outSourceCustomer.setRuleCategory(caseInfo.getRuleCategory());
        outSourceCustomer.setEntrustEndDate(outSourceBatchRecord.getEntrustEndDate());
        outSourceCustomer.setHandLevel(outSourceBatchRecord.getHandLevel());
        outSourceCustomer.setTotalUnpaidAmount(caseInfo.getTotalUnpaidAmount());
        outSourceCustomer.setTotalOverdueAmount(caseInfo.getTotalOverdueAmount());
        outSourceCustomer.setOrderCount(plcLoanInfoExtMapper.loanCount(caseInfo.getCaseNumber()));
        outSourceCustomer.setOverdueDays(caseInfo.getOverdueDays());
        outSourceCustomer.setOverdueStatus(caseInfo.getOverdueStatus());
        outSourceCustomer.setEntrustStartDate(outSourceBatchRecord.getCreatedAt());
        outSourceCustomer.setBatchNo(outSourceBatchRecord.getBatchNo());
        outSourceCustomer.setUid(caseInfo.getUid());
        PlcOutSourceCompany sourceCompany = outSourceCompanyService.viewCompanyDetail(outSourceBatchRecord.getCompanyId());
        outSourceCustomer.setCompanyCode(sourceCompany.getCompanyCode());
        outSourceCustomer.setCompanyName(sourceCompany.getCompanyName());
        outSourceCustomer.setManualFlag(outSourceBatchRecord.getManualFlag());
        outSourceCustomer.setCreatedId(userModel.getUserId());
        Date now = new Date();
        outSourceCustomer.setCreatedAt(now);
        outSourceCustomer.setCreatedRealName(userModel.getRealName());
        outSourceCustomer.setApprovalAt(now);
        outSourceCustomer.setCustomerStatus(OutCustomerStatus.IN_THE_OUTSOURCING.name());
        outSourceCustomer.setUpdatedId(userModel.getUserId());
        outSourceCustomer.setUpdatedRealName(userModel.getRealName());
        outSourceCustomer.setUpdatedAt(now);
        outSourceCustomer.setDeptId(outSourceBatchRecord.getDeptId());
        outSourceCustomer.setTenantCode(caseInfo.getTenantCode());
        return outSourceCustomer;
    }
}
