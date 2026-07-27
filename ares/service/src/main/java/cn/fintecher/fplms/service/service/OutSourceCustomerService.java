package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.SplitIndexUtil;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.job.asyncjob.AsyncProcessQueue;
import cn.fintecher.fplms.service.model.request.CustomerOptRequest;
import cn.fintecher.fplms.service.model.request.OutSourceCustomerRequest;
import cn.fintecher.fplms.service.model.response.OutSourceOperationPreResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.OutSourceCustomerRepository;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.TimeInterval;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.IterableUtils;
import org.assertj.core.util.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/16 19:40
 * @Description:
 */
@Service
public class OutSourceCustomerService {
    private final  Logger logger = LoggerFactory.getLogger(OutSourceCustomerService.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private OutSourceCustomerRepository outSourceCustomerRepository;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private OutSourceTurnRecordService outSourceTurnRecordService;

    @Autowired
    private OutSourceCaseService outSourceCaseService;

    @Autowired
    private MsgNoticeService msgNoticeService;

    @Autowired
    private OutSourceRecoveredCaseService outSourceRecoveredCaseService;

    @Autowired
    private JPAQueryFactory jpaQueryFactory;

    @Autowired
    @Lazy
    private OutSourceCustomerService interiorOutSourceCustomerService;

    @Autowired
    private Configs configs;

    private static Executor threadPool = new ThreadPoolExecutor(20, 30, 5, TimeUnit.MINUTES
            , new ArrayBlockingQueue<>(1000), new ThreadFactoryBuilder().setNameFormat("out_source_customer-%d").build());



    private static final String INSERT_CUSTOMER_SQL = "insert into plc_out_source_customer" +
            "(batch_no,case_number,order_count,customer_name,overdue_days,overdue_status,total_unpaid_amount,total_overdue_amount," +
            "rule_code,rule_name,rule_category,entrust_end_date,created_id,created_at,created_real_name,company_code,company_name," +
            "updated_id,updated_real_name,customer_status,hand_level,uid,manual_flag,entrust_start_date,updated_at,approval_at,dept_id,tenant_code) " +
            "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ? , ?, now(),now(),now(),?,?)";

    /**
     * 委外案件到期，自动回收是更新委外客户的实际回收时间
     */
    private static final String INSERT_REALITY_RECYCLE_DATE = "update plc_out_source_customer set reality_recycle_date=?,customer_status = 'RECOVERED',updated_at =now()" +
            "where batch_no=? and case_number =?";

    /**
     * 委外客户信息入库
     *
     * @param outSourceCustomers
     */
    @Transactional(rollbackFor = Exception.class)
    public void insertOutSourceCustomer(List<OutSourceCustomer> outSourceCustomers) {
        if (outSourceCustomers.isEmpty()) {
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        int start = 0;
        int size = batchSize;
        do {
            if (outSourceCustomers.size() - start < size) {
                //不足500数量，重新计算size
                size = outSourceCustomers.size() - start;
            }
            try {
                batchInsertOutSourceCustomer(outSourceCustomers, start, size, INSERT_CUSTOMER_SQL);
            } catch (Exception e) {
                logger.error("批量保存失败，开始单个保存");
                insertOneForCustomer(size, start, INSERT_CUSTOMER_SQL, outSourceCustomers);
            }
            start += size;
        } while (start < outSourceCustomers.size());
    }


    private void batchInsertOutSourceCustomer(final List<OutSourceCustomer> datas, final int start, final int size, String sql) {
         jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                OutSourceCustomer data = datas.get(start + i);
                //设置具体的参数
                ps.setObject(1, data.getBatchNo());
                ps.setObject(2, data.getCaseNumber());
                ps.setObject(3, data.getOrderCount());
                ps.setObject(4, data.getCustomerName());
                ps.setObject(5, data.getOverdueDays());
                ps.setObject(6, data.getOverdueStatus());
                ps.setObject(7, data.getTotalUnpaidAmount());
                ps.setObject(8, data.getTotalOverdueAmount());
                ps.setObject(9, data.getRuleCode());
                ps.setObject(10, data.getRuleName());
                ps.setObject(11, data.getRuleCategory().toString());
                ps.setObject(12, data.getEntrustEndDate());
                ps.setObject(13, data.getCreatedId());
                ps.setObject(14, data.getCreatedAt());
                ps.setObject(15, data.getCreatedRealName());
                ps.setObject(16, data.getCompanyCode());
                ps.setObject(17, data.getCompanyName());
                ps.setObject(18, data.getUpdatedId());
                ps.setObject(19, data.getUpdatedRealName());
                ps.setObject(20, data.getCustomerStatus().toString());
                ps.setObject(21, data.getHandLevel());
                ps.setObject(22, data.getUid());
                ps.setObject(23,data.getManualFlag());
                ps.setObject(24,data.getDeptId());
                ps.setObject(25,data.getTenantCode());
            }

            @Override
            public int getBatchSize() {
                return size;
            }
        });
    }

    /**
     * 单个保存
     *
     * @param size
     * @param start
     * @param outSourceCustomers
     */
    private void insertOneForCustomer(int size, int start, String sql, List<OutSourceCustomer> outSourceCustomers) {
        for (int i = 0; i < size; i++) {
            try {
                batchInsertOutSourceCustomer(outSourceCustomers, start + i, 1, sql);
            } catch (Exception e) {
                logger.error("batchInsertOutSourceCustomer,case_number:{},error信息{}:",
                        outSourceCustomers.get(start + i).getCaseNumber(), e.getMessage());
            }
        }
    }

    /**
     * @param outSourceCustomerRequest
     * @param userModel
     */
    @Async
    public void outCustomerOperation(OutSourceCustomerRequest outSourceCustomerRequest,
                                     UserModel userModel) {
        OutCustomerStatus customerStatus = outSourceCustomerRequest.getCustomerStatus();
        List<CustomerOptRequest> customerOptRequests = outSourceCustomerRequest.getCustomerOptRequests();
        switch (customerStatus) {
            //案件收回
            case RECOVERED:
                customerRecycle(customerOptRequests,userModel);
                break;
            //留案
            case LEAVE_A_CASE:
                customerLeaveCase(customerOptRequests, outSourceCustomerRequest, userModel);
                break;
            default:
        }
    }

    /*
     *全量回收、全量留案预操作，主要查询操作案件数，以及最小的留案时间
     */
    public OutSourceOperationPreResponse outSourceAllOperationPre(OutSourceCustomerRequest customerRequest, UserModel userModel){
        logger.info("委外全量预操作请求参数:{}",customerRequest);
        OutSourceOperationPreResponse response=new OutSourceOperationPreResponse();
        customerRequest.setTenantCode(userModel.getSelectTenantCode());
        BooleanBuilder queryBuilder = customerRequest.generateQueryBuilder();
        Iterable<OutSourceCustomer> all = outSourceCustomerRepository.findAll(queryBuilder);
        logger.info("委外全量操作预检索到的数据集合:{}",all);
        if(!all.iterator().hasNext()){
            response.setCount(0);
            response.setMsg("委外全量操作未查询到符合条件的委外列表客户！");
            return response;
        }
        List<OutSourceCustomer> outSourceCustomerList=Lists.newArrayList(all);
        Date leaveDueDate=outSourceCustomerList.stream().max(Comparator.comparing(OutSourceCustomer::getEntrustEndDate)).orElse(new OutSourceCustomer()).getEntrustEndDate();
        if(Objects.nonNull(leaveDueDate)){
            response.setLeaveDueDate(DateUtils.convert2Str(leaveDueDate,DateUtils.YMD2));
        }
        response.setCount(outSourceCustomerList.size());
        return response;
    }

    /*
     *全量回收、全量留案
     */
    public void outSourceAllOperation(OutSourceCustomerRequest customerRequest,UserModel userModel){
        customerRequest.setTenantCode(userModel.getSelectTenantCode());
        logger.info("委外全量操作请求参数:{}",customerRequest);
        try{
            BooleanBuilder queryBuilder = customerRequest.generateQueryBuilder();
            Iterable<OutSourceCustomer> all = outSourceCustomerRepository.findAll(queryBuilder);
            logger.info("委外全量操作检索到的数据集合:{}",all);
            if(!all.iterator().hasNext()){
                logger.info("委外全量操作未查询到符合条件的委外客户列表！");
                return ;
            }
            List<OutSourceCustomer> outSourceCustomerList=Lists.newArrayList(all);
            Map<Long, List<OutSourceCustomer>> map=outSourceCustomerList.stream().collect(Collectors.groupingBy(item->{return item.getId()%configs.getOutSourceCustomerThreadCount();}));
            logger.info("委外全量操作分批后的集合:{}",map);
            CountDownLatch countDownLatch = new CountDownLatch(map.size());
            for (Map.Entry<Long, List<OutSourceCustomer>> entry : map.entrySet()) {
                threadPool.execute(new OperitionTask(entry.getValue(), countDownLatch,customerRequest,userModel));
            }
            /*主线程等待更新最终日志结果*/
            countDownLatch.await();
        }catch (Exception e){
            logger.info("委外客户列表全量操作:{}异常",customerRequest,e);
        }

    }

    private class OperitionTask implements Runnable {

        private List<OutSourceCustomer> outSourceCustomerList;

        private CountDownLatch countDownLatch;

        private OutSourceCustomerRequest outSourceCustomerRequest;

        private UserModel userModel;

        public OperitionTask(List<OutSourceCustomer> outSourceCustomerList, CountDownLatch countDownLatch,OutSourceCustomerRequest outSourceCustomerRequest ,UserModel userModel) {
            this.outSourceCustomerList = outSourceCustomerList;
            this.countDownLatch = countDownLatch;
            this.outSourceCustomerRequest = outSourceCustomerRequest;
            this.userModel=userModel;
        }

        @Override
        public void run() {
            logger.info("开始委外全量操作，当前线程名称:{}",Thread.currentThread().getName());
            try {
                if(outSourceCustomerRequest.getBatchType().equals("totalKeep")){
                    logger.info("进入全量留案操作:{}",outSourceCustomerList);
                    //全量留案
                    List<String> caseNumbers = new ArrayList<>();
                    outSourceCustomerList.stream().forEach( customer ->{
                        caseNumbers.add(customer.getCaseNumber());
                        //更新所选客户的委外状态
                        outSourceCustomerRepository.updatedCustomerForLeave(OutCustomerStatus.LEAVE_A_CASE.toString(), userModel.getUserId(),
                                userModel.getRealName(),outSourceCustomerRequest.getLeaveDueDate(), customer.getCaseNumber(),customer.getBatchNo());
                        logger.info("全量操作,批次号：{},下的客户；{}，已留案",customer.getBatchNo(),customer.getCaseNumber());

                    });
                    //更新plc_case_info的委外到期时间
                    caseInfoRepository.updatedEntrustEndDate(outSourceCustomerRequest.getLeaveDueDate(), caseNumbers);
                }else{
                    logger.info("进入全量回收操作:{}",outSourceCustomerList);
                    //全量回收
                    List<String> caseNumbers = new ArrayList<>();
                    List<CaseInfo> caseInfos = new ArrayList<>();
                    outSourceCustomerList.stream().forEach( customer ->{
                        caseNumbers.add(customer.getCaseNumber());
                        //更新委外客户信息
                        outSourceCustomerRepository.updatedCustomerForWithDrawCase(OutCustomerStatus.RECOVERED.toString(), userModel.getUserId(), userModel.getRealName(), customer.getCaseNumber(),customer.getBatchNo());
                        logger.info("全量操作,批次号：{},下的客户；{}，已收回",customer.getBatchNo(),customer.getCaseNumber());
                        CaseInfo caseInfo = initCaseInfoForRecovered(customer.getCaseNumber());
                        if (Objects.nonNull(caseInfo)){
                            caseInfos.add(caseInfo);
                        }
                    });
                    //记录流水 并发送案件流转消息
                    outSourceTurnRecordService.saveOutCaseTurnRecord(caseTurnRecords(caseNumbers,userModel));
                    //客户回到待分配案件池，清除委外公司信息、委外时间
                    outSourceRecoveredCaseService.recoveredCase(caseInfos);
                    logger.info("全量操作客户收回-记录案件流转流水");
                    //清除plc_case_info_record
                    caseInfoRecordRepository.clearRecordByCase(caseNumbers);
                    logger.info("全量客户收回-清空催收资源");
                }

            } catch (Exception e) {
                logger.error("委外客户案件池全量操作异常", e);
            } finally {
                if (countDownLatch != null) {
                    countDownLatch.countDown();
                }
            }
        }

    }


    /**
     * 客户留案
     *
     * @param customerOptRequests
     * @param userModel
     */
    public void customerLeaveCase(List<CustomerOptRequest> customerOptRequests,
                          OutSourceCustomerRequest request,
                          UserModel userModel) {
        logger.info("客户留案操作,案件数量:{},时间:{}", customerOptRequests.size(), LocalDateUtils.getDateStr());
        List<String> caseNumbers = new ArrayList<>();
        customerOptRequests.stream().forEach( customer ->{
            caseNumbers.add(customer.getCaseNumber());
            //更新所选客户的委外状态
            outSourceCustomerRepository.updatedCustomerForLeave(OutCustomerStatus.LEAVE_A_CASE.toString(), userModel.getUserId(),
                    userModel.getRealName(),request.getLeaveDueDate(), customer.getCaseNumber(),customer.getBatchNo());
            logger.info("批次号：{},下的客户；{}，已留案",customer.getBatchNo(),customer.getCaseNumber());

        });
        //更新plc_case_info的委外到期时间
        caseInfoRepository.updatedEntrustEndDate(request.getLeaveDueDate(), caseNumbers);
    }

    /**
     * 案件收回
     * @param customerOptRequests
     */
    public void customerRecycle(List<CustomerOptRequest> customerOptRequests,
                                UserModel userModel) {
        List<String> caseNumbers = new ArrayList<>();
        List<CaseInfo> caseInfos = new ArrayList<>();
        logger.info("客户收回操作,案件数量:{},时间:{}", customerOptRequests.size(), LocalDateUtils.getDateStr());
        customerOptRequests.stream().forEach( customer ->{
            caseNumbers.add(customer.getCaseNumber());
            //更新委外客户信息
            outSourceCustomerRepository.updatedCustomerForWithDrawCase(OutCustomerStatus.RECOVERED.toString(), userModel.getUserId(), userModel.getRealName(), customer.getCaseNumber(),customer.getBatchNo());
            logger.info("批次号：{},下的客户；{}，已收回",customer.getBatchNo(),customer.getCaseNumber());
            CaseInfo caseInfo = initCaseInfoForRecovered(customer.getCaseNumber());
            if (Objects.nonNull(caseInfo)){
                caseInfos.add(caseInfo);
            }
        });

        //记录流水 并发送案件流转消息
        outSourceTurnRecordService.saveOutCaseTurnRecord(caseTurnRecords(caseNumbers,userModel));
        //客户回到待分配案件池，清除委外公司信息、委外时间
        outSourceRecoveredCaseService.recoveredCase(caseInfos);
        logger.info("客户收回-记录案件流转流水");
        //清除plc_case_info_record
        caseInfoRecordRepository.clearRecordByCase(caseNumbers);
        logger.info("客户收回-清空催收资源");
    }


    /**
     * 委外客户收回流水
     * @param caseNumbers
     * @param userModel
     * @return
     */
    public List<CaseTurnRecord> caseTurnRecords(List<String> caseNumbers,UserModel userModel){
        List<CaseTurnRecord> caseTurnRecords = new ArrayList<>();
        QCaseInfoRecord caseInfoRecord = QCaseInfoRecord.caseInfoRecord;
        List<CaseInfoRecord> caseInfoRecords = IterableUtils.toList(caseInfoRecordRepository.findAll(new BooleanBuilder(caseInfoRecord.caseInfo.caseNumber.in(caseNumbers))));
        if (!caseInfoRecords.isEmpty()){
            caseInfoRecords.stream().forEach(record ->{
                //主催转出流水
                if(record.getCurrentCollectorId()!=null){
                    CaseTurnRecord turnRecord = outSourceCaseService.initCaseTurnRecords(record, userModel, TurnType.CASE_RECOVERED, TurnGoal.SHIFT_OUT, TurnProperty.MAJOR);
                    //消息发送
                    msgNoticeService.sendMessageForCaseTurn(record,true);
                    caseTurnRecords.add(turnRecord);
                }
                //协催转出流水
                if(record.getAssistCollectorId()!=null){
                    CaseTurnRecord turnRecord = outSourceCaseService.initCaseTurnRecords(record, userModel, TurnType.CASE_RECOVERED, TurnGoal.SHIFT_OUT, TurnProperty.ASSIST);
                    //消息发送
                    msgNoticeService.sendMessageForCaseTurn(record,false);
                    caseTurnRecords.add(turnRecord);
                }
                if (record.getDeptId() != null && record.getRuleCategory() == RuleCategory.OUTER){
                    record.setCurrentCollectorId(null);
                    record.setCurrentCollectorRealName(null);
                    CaseTurnRecord turnRecord = outSourceCaseService.initCaseTurnRecords(record, userModel, TurnType.CASE_RECOVERED, TurnGoal.SHIFT_OUT, TurnProperty.MAJOR);
                    //消息发送
                    caseTurnRecords.add(turnRecord);
                }
            });
        }
        return caseTurnRecords;
    }

    /**
     * 委外团队案件池-取消分配-初始化caseInfo
     * @param caseNumber
     * @return
     */
    public CaseInfo initCaseInfoForRecovered(String caseNumber) {
        //查看当前客户是否存在委外公司信息
        CaseInfo caseInfo = new CaseInfo();
        QCaseInfo qcaseInfo = QCaseInfo.caseInfo;
        Optional<CaseInfo> optional = caseInfoRepository.findOne(qcaseInfo.caseNumber.eq(caseNumber));
        if (optional.isPresent()) {
            CaseInfo info = optional.get();
            caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
            caseInfo.setCaseNumber(caseNumber);
            caseInfo.setOuterSign(0);
            caseInfo.setEntrustDate(null);
            caseInfo.setEntrustEndDate(null);
            caseInfo.setPreOutSourceId(info.getOutsourceId());
            caseInfo.setPreOutSourceName(info.getOutsourceName());
            caseInfo.setOutsourceId(null);
            caseInfo.setOutsourceName(null);
            caseInfo.setOutSourceCode(null);
        }
        return caseInfo;
    }

    /**
     * 查找委外到期的委外客户信息 (委外中+委外到期时间大于当前时间)
     * @return
     */
    public List<OutSourceCustomer> entrustEndDateData(){
        QOutSourceCustomer sourceCustomer = QOutSourceCustomer.outSourceCustomer;
        return jpaQueryFactory.select(
                Projections.bean(OutSourceCustomer.class,
                        sourceCustomer.batchNo,
                        sourceCustomer.caseNumber,
                        sourceCustomer.entrustEndDate)
        ).from(sourceCustomer)
                .where(sourceCustomer.entrustEndDate.before(new Date())
                        .and(sourceCustomer.customerStatus.eq(OutCustomerStatus.IN_THE_OUTSOURCING)))
                .fetchResults().getResults();
    }

    /**
     * 委外案件到期自动回收，更新委外客户的实际回收时间
     * @Transactional(rollbackFor = Exception.class)
     */
    public void outsourcingIsDue(){
        logger.info("委外案件到期,自动回收,更新委外客户的实际回收时间",LocalDateUtils.getDateStr());
        List<OutSourceCustomer> outSourceCustomers = this.entrustEndDateData();
        this.interiorOutSourceCustomerService.insertRealityRecycleDate(outSourceCustomers);
        logger.info("已完成更新委外客户的实际回收时间",LocalDateUtils.getDateStr());
    }



    /**
     * 插入实际回收时间
     *
     * @param outSourceCustomers
     */
    @Transactional(rollbackFor = Exception.class)
    public void insertRealityRecycleDate(List<OutSourceCustomer> outSourceCustomers) {
        if (outSourceCustomers.isEmpty()) {
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        int start = 0;
        int size = batchSize;
        do {
            if (outSourceCustomers.size() - start < size) {
                //不足500数量，重新计算size
                size = outSourceCustomers.size() - start;
            }
            try {
                batchInsertRealityRecycleDate(outSourceCustomers, start, size, INSERT_REALITY_RECYCLE_DATE);
            } catch (Exception e) {
                logger.error("批量插入实际回收时间，开始单个插入");
                insertOneRealityRecycleDate(size, start, INSERT_REALITY_RECYCLE_DATE, outSourceCustomers);
            }
            start += size;
        } while (start < outSourceCustomers.size());
    }


    private void batchInsertRealityRecycleDate(final List<OutSourceCustomer> datas, final int start, final int size, String sql) {
        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                OutSourceCustomer data = datas.get(start + i);
                //设置具体的参数
                ps.setObject(1, data.getEntrustEndDate());
                ps.setObject(2, data.getBatchNo());
                ps.setObject(3, data.getCaseNumber());
            }
            @Override
            public int getBatchSize() {
                return size;
            }
        });
    }

    /**
     * 单个插入实际回收时间
     *
     * @param size
     * @param start
     * @param outSourceCustomers
     */
    private void insertOneRealityRecycleDate(int size, int start, String sql, List<OutSourceCustomer> outSourceCustomers) {
        for (int i = 0; i < size; i++) {
            try {
                batchInsertRealityRecycleDate(outSourceCustomers, start + i, 1, sql);
            } catch (Exception e) {
                logger.error("batchInsertRealityRecycleDate,batchNo:{},case_number:{},error信息{}:",
                        outSourceCustomers.get(start + i).getBatchNo(), outSourceCustomers.get(start + i).getCaseNumber(), e.getMessage());
            }
        }
    }


    /**
     *  委外到电催时，需要更新委外客户列表的委外状态置为已收回，并记录流水
     * @param caseNumbers
     */
    public void customerRecycleForRuleCodeChange(List<String> caseNumbers) {
        logger.info("委外案件到电催案件时，进行委外客户的相关操作,数量:{}",caseNumbers.size());
        List<List<String>> lists = SplitIndexUtil.groupListByQuantity(caseNumbers, 3000);
        if(CollectionUtils.isEmpty(lists)){
            logger.error("拆分caseNumber后为空");
            return;
        }

        TimeInterval timer = DateUtil.timer();
        CountDownLatch countDownLatch = new CountDownLatch(lists.size());
        lists.forEach(listId ->{
            AsyncProcessQueue.execute(()->{
                try {
                    logger.info("当前线程:{}",Thread.currentThread().getName());
                    List<CaseInfo> caseInfoList = caseInfosForOuter(listId);
                    if (caseInfoList.isEmpty()){
                        return;
                    }
                    //客户回到待分配案件池，清除委外公司信息、委外时间
                    outSourceRecoveredCaseService.recoveredCase(caseInfoList.stream().map(this::initCaseInfo).collect(Collectors.toList()));
                    //更新委外客户信息
                    outSourceCustomerRepository.updatedCustomerStatus(OutCustomerStatus.RECOVERED.toString(),listId);
                }catch (Exception e){
                    logger.error("委外到电催相关操作异常{}，具体caseNumbers：{}",e,listId);
                }finally {
                    countDownLatch.countDown();
                }
            });
        });
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            logger.error("线程计数异常,{}",e);
        }
        logger.info("已完成委外案件到电催案件相关操作，耗时：{}",timer.intervalSecond());


    }

    /**
     * 委外团队案件池-取消分配-初始化caseInfo
     * @param caseInfo
     * @return
     */
    public CaseInfo initCaseInfo(CaseInfo caseInfo) {
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOuterSign(0);
        caseInfo.setEntrustDate(null);
        caseInfo.setEntrustEndDate(null);
        caseInfo.setPreOutSourceId(caseInfo.getOutsourceId());
        caseInfo.setPreOutSourceName(caseInfo.getOutsourceName());
        caseInfo.setOutsourceId(null);
        caseInfo.setOutsourceName(null);
        caseInfo.setOutSourceCode(null);
        return caseInfo;
    }

    /**
     * 委外到电催  查询plc_case_info为委外的数据
     * @param caseNumbers
     * @return
     */
    public  List<CaseInfo> caseInfosForOuter(List<String> caseNumbers){
        QCaseInfo caseInfo = QCaseInfo.caseInfo;
        return jpaQueryFactory.selectFrom(caseInfo)
                .where(caseInfo.caseNumber.in(caseNumbers)
                        .and(caseInfo.ruleCategory.eq(RuleCategory.OUTER))
                .and(caseInfo.outsourceId.isNotNull())).fetchResults().getResults();
    }

}
