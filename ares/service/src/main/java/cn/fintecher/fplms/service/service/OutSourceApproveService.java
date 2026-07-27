package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.SplitIndexUtil;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.service.job.asyncjob.AsyncProcessQueue;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

/** 委外审核
 * @Author: chenyuhu
 * @Date: 2021/8/17 18:48
 * @Description:
 */
@Service
public class OutSourceApproveService {

    private static final Logger logger = LoggerFactory.getLogger(OutSourceApproveService.class);

    @Autowired
    private OutSourceBatchRecordTempRepository batchRecordTempRepository;

    @Autowired
    private OutSourceBatchRecordRepository batchRecordRepository;

    @Autowired
    private OutSourceCustomerService outSourceCustomerService;

    @Autowired
    private OutSourceTurnRecordService outSourceTurnRecordService;

    @Autowired
    private OutSourceCaseInfoService sourceCaseInfoService;

    @Autowired
    private OutSourceCasInfoRecordService sourceCasInfoRecordService;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private JPAQueryFactory jpaQueryFactory;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private OutsourceSyncService outsourceSyncService;

    /**
     * 审核通过
     * @param applyNo
     * @param userModel
     */
    @Async
    public void outSourceAllotApprove(String applyNo, List<OutSourceBatchRecordTemp> recordTemps, UserModel userModel){
        logger.info("委外-审批成功,申请号:{},时间:{}",applyNo, LocalDateUtils.getDateStr());
        List<OutSourceBatchRecord> batchRecords = new ArrayList<>();
        List<CaseInfo> caseInfos = new ArrayList<>();
        recordTemps.stream().forEach(recordTemp -> {
                //委外批次信息
                OutSourceBatchRecord batchRecord = initBatchRecord(recordTemp, userModel);
                batchRecords.add(batchRecord);
                //委外客户
                List<OutSourceCustomerTemp> customerTemps = customerTemps(recordTemp.getBatchNo());
            if (!customerTemps.isEmpty()) {
                logger.info("开始处理委外审批成功,并将案件分配给委外公司,customers={}",customerTemps.stream().map(OutSourceCustomerTemp::getCaseNumber).collect(Collectors.toList()));
                List<List<OutSourceCustomerTemp>> lists = SplitIndexUtil.groupListByQuantity(customerTemps, 3000);
                CountDownLatch countDownLatch = new CountDownLatch(lists.size());
                lists.forEach(list->{
                    AsyncProcessQueue.execute(()->{
                        List<OutSourceCustomer> sourceCustomers = new ArrayList<>();
                        List<CaseTurnRecord> caseTurnRecords = new ArrayList<>();
                        List<CaseInfoRecord> caseInfoRecords = new ArrayList<>();
                        try {
                            logger.info("开始将caseNumber={}分配委外案件给委外公司", list.stream().map(OutSourceCustomerTemp::getCaseNumber).collect(Collectors.toList()));
                            sourceCustomers.addAll(initCustomersForPass(list, batchRecord, userModel));
                            //记录流水
                            // 特殊处理,如果为系统委外外包,turnType为auto_outer
                            if (userModel.getIsSystem()) {
                                caseTurnRecords.addAll(initCaseTurnRecords(list, recordTemp, userModel, TurnType.AUTO_OUTER, TurnGoal.SHIFT_TO));
                            } else {
                                caseTurnRecords.addAll(initCaseTurnRecords(list, recordTemp, userModel, TurnType.OUTER_PASS, TurnGoal.SHIFT_TO));
                            }
                            //更新客户信息
                            caseInfos.addAll(initCaseInfoForPass(list, recordTemp));
                            //分案信息
                            caseInfoRecords.addAll(initCaseInfoRecordForPass(list, recordTemp, userModel));

                            //委外客户入库
                            outSourceCustomerService.insertOutSourceCustomer(sourceCustomers);
                            logger.info("委外客户入库,customers={},时间:{}", sourceCustomers.stream().map(OutSourceCustomer::getCaseNumber).collect(Collectors.toList()), LocalDateUtils.getDateStr());
                            //流转流水入库
                            outSourceTurnRecordService.saveOutCaseTurnRecord(caseTurnRecords);
                            logger.info("委外案件流转流水入库,时间:{}", LocalDateUtils.getDateStr());
                            //分案结果
                            sourceCasInfoRecordService.saveOutCaseInfoRecord(caseInfoRecords);
                            logger.info("分案结果入库,时间:{}", LocalDateUtils.getDateStr());
                            //更新客户信息
                            sourceCaseInfoService.updatedCaseInfo(caseInfos);
                            batchRecordTempRepository.updatedTemApplyStatus(ApplyStatus.PASS.toString(),applyNo);
                            logger.info("更新客户信息,时间:{}", LocalDateUtils.getDateStr());
                        } catch (Exception e) {
                            logger.error("委外审批异常:{},数据信息：{}",e.getMessage(),list);
                        } finally {
                            countDownLatch.countDown();
                        }
                    });
                });
                try {
                    countDownLatch.await();
                } catch (InterruptedException e) {
                    logger.info("委外审批异常:{}",e.getMessage());
                }
            } else {
                logger.error("无法通过batchNo={}获得审批前的客户委外数据!!!",recordTemp.getBatchNo());
            }
        });
        //委外批次入库
        batchRecordRepository.saveAll(batchRecords);
        //委外客户
        recordTemps.stream().forEach(recordTemp -> {
            //委外客户
            List<OutSourceCustomerTemp> customerTemps = customerTemps(recordTemp.getBatchNo());
            // outSourceTaskExecutor.execute(() -> outsourceSyncService.handleOutsourceDataAfterApprove(customerTemps, userModel));
            outsourceSyncService.handleOutsourceDataAfterApprove(customerTemps, userModel);
        });
        logger.info("委外批次入库,时间:{}", LocalDateUtils.getDateStr());
        logger.info("完成委外审批成功的数据操作,申请号:{},时间:{}",applyNo, LocalDateUtils.getDateStr());
    }


    /**
     * //初始化委外批次数据
     * @param batchRecordTemp
     * @param userModel
     * @return
     */
    public OutSourceBatchRecord initBatchRecord(OutSourceBatchRecordTemp batchRecordTemp, UserModel userModel){
        OutSourceBatchRecord batchRecord = new OutSourceBatchRecord();
        BeanUtils.copyProperties(batchRecordTemp, batchRecord,"id");
        batchRecord.setEntrustStartDate(new Date());
        batchRecord.setApprovalAt(new Date());
        batchRecord.setUpdatedAt(new Date());
        batchRecord.setUpdatedId(userModel.getUserId());
        batchRecord.setUpdatedRealName(userModel.getRealName());
        batchRecord.setStatus(ApplyStatus.PASS);
        batchRecord.setFileStatus(OutSourceFileStatus.PREPARING.getValue());
        batchRecord.setTenantCode(batchRecordTemp.getTenantCode());
        return batchRecord;
    }

    /**
     * 初始化委外客户
     * @param customerTemps
     * @param userModel
     * @return
     */
    public List<OutSourceCustomer> initCustomersForPass(List<OutSourceCustomerTemp> customerTemps,
                                                        OutSourceBatchRecord batchRecord,
                                                        UserModel userModel){
        List<OutSourceCustomer> customerLits = new ArrayList<>();
        customerTemps.stream().forEach(temp ->{
            OutSourceCustomer outSourceCustomer = new OutSourceCustomer();
            outSourceCustomer.setCaseNumber(temp.getCaseNumber());
            outSourceCustomer.setCustomerName(temp.getCustomerName());
            outSourceCustomer.setRuleCode(temp.getRuleCode());
            outSourceCustomer.setRuleName(temp.getRuleName());
            outSourceCustomer.setRuleCategory(temp.getRuleCategory());
            outSourceCustomer.setEntrustEndDate(temp.getEntrustEndDate());
            outSourceCustomer.setHandLevel(temp.getHandLevel());
            outSourceCustomer.setTotalUnpaidAmount(temp.getTotalUnpaidAmount());
            outSourceCustomer.setTotalOverdueAmount(temp.getTotalOverdueAmount());
            outSourceCustomer.setOrderCount(temp.getOrderCount());
            outSourceCustomer.setOverdueDays(temp.getOverdueDays());
            outSourceCustomer.setOverdueStatus(temp.getOverdueStatus());
            outSourceCustomer.setEntrustStartDate(temp.getCreatedAt());
            outSourceCustomer.setBatchNo(temp.getBatchNo());
            outSourceCustomer.setUid(temp.getUid());
            outSourceCustomer.setCompanyCode(temp.getCompanyCode());
            outSourceCustomer.setCompanyName(temp.getCompanyName());
            outSourceCustomer.setManualFlag(temp.getManualFlag());
            outSourceCustomer.setCreatedId(temp.getCreatedId());
            outSourceCustomer.setCreatedAt(temp.getCreatedAt());
            outSourceCustomer.setCreatedRealName(temp.getCreatedRealName());
            outSourceCustomer.setApprovalAt(new Date());
            outSourceCustomer.setCustomerStatus(OutCustomerStatus.IN_THE_OUTSOURCING);
            outSourceCustomer.setUpdatedId(userModel.getUserId());
            outSourceCustomer.setUpdatedRealName(userModel.getRealName());
            outSourceCustomer.setUpdatedAt(new Date());
            outSourceCustomer.setDeptId(temp.getDeptId());
            outSourceCustomer.setTenantCode(temp.getTenantCode());
            customerLits.add(outSourceCustomer);
        });
        return customerLits;
    }

    /**
     * 审批成功 更新plc_case_info
     *
     * @param customerTemps
     * @param batchRecordTemp
     * @return
     */
    public List<CaseInfo> initCaseInfoForPass(List<OutSourceCustomerTemp> customerTemps,
                                              OutSourceBatchRecordTemp batchRecordTemp) {
        List<CaseInfo> caseInfos = new ArrayList<>();
        customerTemps.stream().forEach(customer -> {
            CaseInfo caseInfo = new CaseInfo();
            caseInfo.setCaseNumber(customer.getCaseNumber());
            caseInfo.setEntrustDate(new Date());
            caseInfo.setEntrustEndDate(batchRecordTemp.getEntrustEndDate());
            //查看当前客户是否存在委外公司信息
            CaseInfo info = this.findOne(customer.getCaseNumber());
            caseInfo.setPreOutSourceId(info.getOutsourceId());
            caseInfo.setPreOutSourceName(info.getOutsourceName());
            caseInfo.setOutsourceId(batchRecordTemp.getCompanyId());
            caseInfo.setOutsourceName(batchRecordTemp.getCompanyName());
            caseInfo.setOutSourceCode(batchRecordTemp.getCompanyCode());
            caseInfos.add(caseInfo);
        });
        return caseInfos;
    }

    /**
     * 审批成功 记录案件流转流水
     * @param customerTemps
     * @param batchRecordTemp
     * @param userModel
     * @return
     */
    public List<CaseTurnRecord> initCaseTurnRecords(List<OutSourceCustomerTemp> customerTemps,
                                                    OutSourceBatchRecordTemp batchRecordTemp,
                                                    UserModel userModel,
                                                    TurnType turnType,
                                                    TurnGoal turnGoal){
        List<CaseTurnRecord> caseTurnRecords = new ArrayList<>();
        Date now = new Date();
        customerTemps.stream().forEach(customer ->{
            CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
            caseTurnRecord.setCaseNumber(customer.getCaseNumber());
            caseTurnRecord.setRuleCode(customer.getRuleCode());
            caseTurnRecord.setCaseTurnTime(new Date());
            caseTurnRecord.setTurnType(turnType);
            caseTurnRecord.setTurnGoal(turnGoal);
            caseTurnRecord.setLeaveDueDate(customer.getEntrustEndDate());
            caseTurnRecord.setOperatorId(userModel.getUserId());
            caseTurnRecord.setOperatorRealName(userModel.getRealName());
            caseTurnRecord.setDeptId(batchRecordTemp.getDeptId());
            Optional<Department> department = Optional.of(departmentRepository.findById(batchRecordTemp.getDeptId()))
                    .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "机构信息不存在"));
            caseTurnRecord.setDeptName(department.get().getDeptName());
            caseTurnRecord.setTurnProperty(TurnProperty.MAJOR);
            caseTurnRecord.setCreatedAt(now);
            caseTurnRecord.setUpdatedAt(now);
            caseTurnRecord.setCaseTurnTime(now);
            caseTurnRecords.add(caseTurnRecord);
        });
        return caseTurnRecords;
    }

    /**
     * 初始化分案结果
     * @param customerTemps
     * @param batchRecordTemp
     * @param userModel
     * @return
     */
    public List<CaseInfoRecord> initCaseInfoRecordForPass(List<OutSourceCustomerTemp> customerTemps,
                                                          OutSourceBatchRecordTemp batchRecordTemp,
                                                          UserModel userModel){
        List<CaseInfoRecord> caseInfoRecords = new ArrayList<>();
        customerTemps.stream().forEach(customer ->{
            CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
            QCaseInfo qcaseInfo = QCaseInfo.caseInfo;
            Optional<CaseInfo> optional = caseInfoRepository.findOne(qcaseInfo.caseNumber.eq(customer.getCaseNumber()));
            CaseInfo caseInfo = optional.get();
            caseInfoRecord.setCaseInfo(caseInfo);
            caseInfoRecord.setOrderCount(customer.getOrderCount());
            caseInfoRecord.setRuleCode(customer.getRuleCode());
            caseInfoRecord.setRuleCategory(customer.getRuleCategory());
            caseInfoRecord.setDeptId(batchRecordTemp.getDeptId());
            Optional<Department> department = Optional.of(departmentRepository.findById(batchRecordTemp.getDeptId()))
                    .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "机构信息不存在"));
            caseInfoRecord.setDeptName(department.get().getDeptName());
            caseInfoRecord.setDeptCode(department.get().getDeptCode());
            caseInfoRecord.setBatchNo(batchRecordTemp.getBatchNo());
            caseInfoRecord.setOperatorId(userModel.getUserId());
            caseInfoRecord.setOperatorRealName(userModel.getUserName());
            caseInfoRecord.setHandLevel(batchRecordTemp.getHandLevel());
            caseInfoRecord.setHandworkCode(batchRecordTemp.getManualFlag());
            caseInfoRecord.setCaseExpireDate(null);
            caseInfoRecord.setTenantCode(caseInfo.getTenantCode());
            caseInfoRecords.add(caseInfoRecord);
        });
        return caseInfoRecords;

    }


    /**
     * 审批拒接
     * @param applyNo
     * @param userModel
     */
    @Async
    public void outSourceAllotReject(String applyNo, List<OutSourceBatchRecordTemp> recordTemps, UserModel userModel){
        logger.info("委外-审批拒接，申请号:{},时间:{}",applyNo, LocalDateUtils.getDateStr());
        List<String> caseNumbers = new ArrayList<>();
        recordTemps.stream().forEach(recordTemp ->{
            //委外客户
            List<OutSourceCustomerTemp> customerTemps = customerTemps(recordTemp.getBatchNo());
            if (!customerTemps.isEmpty()){
            caseNumbers.addAll(customerTemps.stream().map(OutSourceCustomerTemp::getCaseNumber).collect(Collectors.toList()));
            }
        });
        caseInfoRepository.updatedOuterSign(0,caseNumbers);
        batchRecordTempRepository.updatedTemApplyStatus(ApplyStatus.REJECT.toString(),applyNo);
        logger.info("完成委外审批拒绝的数据操作,申请号:{},时间:{}",applyNo, LocalDateUtils.getDateStr());
    }


    /**
     *
     * @param batchNo
     * @return
     */
    public List<OutSourceCustomerTemp> customerTemps(String batchNo){
        QOutSourceCustomerTemp customerTemp = QOutSourceCustomerTemp.outSourceCustomerTemp;
        return jpaQueryFactory.selectFrom(customerTemp).where(customerTemp.batchNo.eq(batchNo)).fetchResults().getResults();
    }

    /**
     *
     * @param caseNumber
     * @return
     */
    public CaseInfo findOne(String caseNumber){
        QCaseInfo caseInfo = QCaseInfo.caseInfo;
      return jpaQueryFactory.select(Projections.bean(CaseInfo.class,
                caseInfo.caseNumber,
                caseInfo.outsourceId,
                caseInfo.outsourceName)).from(caseInfo).where(caseInfo.caseNumber.eq(caseNumber)).fetchFirst();
    }

}
