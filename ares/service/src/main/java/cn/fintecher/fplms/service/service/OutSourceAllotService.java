package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.UuidUtil;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.OutSourceCompany;
import cn.fintecher.fplms.service.model.OutSourceAllotModel;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordCommonRequest;
import cn.fintecher.fplms.service.model.request.OutSourceAllotRequest;
import cn.fintecher.fplms.service.model.response.ApplyResponse;
import cn.fintecher.fplms.service.model.response.OutSourceAllotCaseInfoResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.repository.jdbc.CaseInfoJdbcRepository;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.OutSourceAllotOutputDTO;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import cn.hutool.core.date.DateUtil;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


/**
 * @Author: chenyuhu
 * @Date: 2021/8/16 15:34
 */
@Service
public class OutSourceAllotService {

    private static final Logger logger = LoggerFactory.getLogger(OutSourceAllotService.class);

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private JPAQueryFactory jpaQueryFactory;

    @Autowired
    private LoanInfoRepository loanInfoRepository;

    @Autowired
    private OutSourceBatchRecordTempRepository outSourceBatchRecordTempRepository;

    @Autowired
    private OutSourceBatchRecordRepository outSourceBatchRecordRepository;

    @Autowired
    private OutSourceCustomerTempService outSourceCustomerTempService;

    @Autowired
    private CaseApplyRecordService caseApplyRecordService;
    @Autowired
    private OutsourceSyncService outsourceSyncService;

    @Resource(name = "outSourceTaskExecutor")
    private ThreadPoolTaskExecutor outSourceTaskExecutor;

    /**
     * BUG-21336：委外分案专用线程池，与 outSourceTaskExecutor 隔离。
     * 配 CallerRunsPolicy，池满时由调用方主线程兜底执行，不丢任务。
     */
    @Resource(name = "caseAllotTaskExecutor")
    private ThreadPoolTaskExecutor caseAllotTaskExecutor;

    /**
     * BUG-21336：异步同步任务按批提交大小，可通过配置中心动态调整（默认 50）。
     * 凌晨 Job 一次几千-上万案件，按批提交后任务数下降 1-2 个数量级。
     */
    @Value("${caseAllot.asyncBatchSize:50}")
    private int asyncBatchSize;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private OutSourceTurnRecordService outSourceTurnRecordService;

    @Autowired
    private OutSourceCaseInfoService sourceCaseInfoService;

    @Autowired
    private OutSourceCasInfoRecordService outSourceCasInfoRecordService ;

    @Autowired
    private OutSourceCustomerService outSourceCustomerService;

    @Autowired
    private OutSourceCompanyService outSourceCompanyService;

    @Autowired
    private CaseInfoJdbcRepository caseInfoJdbcRepository;

    @Autowired
    private AllotCaseService allotCaseService;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private  ConstantConfigRepository constantConfigRepository;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;
    /**
     * 委外分配试算
     *
     * @param outSourceAllotRequest
     * @return 页面回写
     */
    public void allotToCompanyTrail(OutSourceAllotRequest outSourceAllotRequest,
                                    UserModel userModel) {
        logger.info("进行委外分配试算,开始时间：{}", LocalDateUtils.getDateStr());
        // 需要分配的案件
        outSourceAllotRequest.setTenantCode(userModel.getSelectTenantCode());
        List<OutSourceAllotCaseInfoResponse> caseInfoList = this.toBeAllocatedCaseInfo(outSourceAllotRequest);
        switch (outSourceAllotRequest.getDistributionMode()) {
            //按比例分配
            case PROPORTION:
                outSourceAllotForProportion(outSourceAllotRequest, caseInfoList);
                break;
            //优先数量分配
            case QUANTITY:
                outSourceAllotForQuantity(outSourceAllotRequest, caseInfoList);
                break;
            default:
        }
        logger.info("已完成委外分配试算,结束时间：{}", LocalDateUtils.getDateStr());
    }

    public List<OutSourceAllotCaseInfoResponse> toBeAllocatedCaseInfo(OutSourceAllotRequest outSourceAllotRequest) {
        List<OutSourceAllotCaseInfoResponse> caseInfoList = new ArrayList<>();
        BooleanBuilder builder = outSourceAllotRequest.generateQueryBuilder();
        if (outSourceAllotRequest.getIsFullData()) {
            caseInfoList = caseInfos(builder);
        } else if (Objects.nonNull(outSourceAllotRequest.getOutSourceBaseSearchRequest())) {
            caseInfoList = caseInfos(builder);
        } else {
            BooleanBuilder booleanBuilder = new BooleanBuilder();
            booleanBuilder.and(QCaseInfo.caseInfo.caseNumber.in(outSourceAllotRequest.getCaseNumbers()));
            caseInfoList = caseInfos(booleanBuilder);
        }
        return caseInfoList;
    }

    /**
     * 按比例分配
     *
     * @param outSourceAllotRequest
     * @param caseInfos
     * @return 回显页面的信息
     */
    public void outSourceAllotForProportion(OutSourceAllotRequest outSourceAllotRequest,
                                            List<OutSourceAllotCaseInfoResponse> caseInfos) {
        logger.info("执行按比例分配试算,案件数量：{},开始时间:{}", caseInfos.size(), LocalDateUtils.getDateStr());
        // 案件数量
        int caseSize = caseInfos.size();
        // 将规则代码内本次需要分案的案件按照金额由大到小的顺序排序。 getTotalOverdueAmount or getTotalUnpaidAmount
/*        LinkedList<OutSourceAllotCaseInfoResponse> caseInfoLinkedList =
                caseInfos.stream().sorted(Comparator.comparing(OutSourceAllotCaseInfoResponse::getTotalUnpaidAmount).reversed()).collect(Collectors.toCollection(LinkedList::new));*/

        LinkedList<OutSourceAllotCaseInfoResponse> caseInfoLinkedList = caseInfos.stream().collect(Collectors.toCollection(LinkedList::new));

        /*
         * 所选的委外公司信息
         **/
        List<OutSourceAllotModel> companyInfo = outSourceAllotRequest.getOutSourceAllotModels();
        for (OutSourceAllotModel company : companyInfo) {
            //委外公司此次应分配的案件数量
            BigDecimal multiply = new BigDecimal(caseSize).multiply((company.getPlanProportion().divide(new BigDecimal(100), 2, BigDecimal.ROUND_HALF_UP))).setScale(0, BigDecimal.ROUND_HALF_UP);
            company.setNeedToAllot(multiply.intValue());
            //初始化公司分配的相关数据，解决第二次试算数据问题
            BigDecimal bigDecimal = new BigDecimal(0);
            company.setAllocatedAmount(bigDecimal);
            company.setAllocatedCount(0);
            company.setAllocatedProportion(bigDecimal);
            company.setAllocatedUnpaidAmount(bigDecimal);
            List<OutSourceAllotCaseInfoResponse> caseInfoResponses = company.getCaseInfoResponses();
            caseInfoResponses.clear();
        }
        //委外公司进行随机排序
        // Collections.shuffle(companyInfo);
        // Collections.shuffle(companyInfo);
        Collections.shuffle(caseInfoLinkedList);
        allocationProcess(companyInfo, caseInfoLinkedList,outSourceAllotRequest.getIsPrior());
        // 页面回写实际分配比列、分配金额
        calculateRealityProportion(companyInfo,caseSize);
        logger.info("已完成按比例分配试算,结束时间:{}", LocalDateUtils.getDateStr());
    }

    /**
     * 案件分配过程
     *
     * @param companyInfo
     * @param caseInfoLinkedList
     * @param isPrior            是否规避前手  默认false 不规避
     * @return 此次分配的公司信息
     */
    public void allocationProcess(List<OutSourceAllotModel> companyInfo,
                                  LinkedList<OutSourceAllotCaseInfoResponse> caseInfoLinkedList,
                                  Boolean isPrior) {
        //计算可以分配多少轮
        int round = caseInfoLinkedList.size() > companyInfo.size() ?
                (caseInfoLinkedList.size() / companyInfo.size()) :
                (caseInfoLinkedList.size() / companyInfo.size() + 1);
        logger.info("委外分配,案件数量：{},开始时间:{}", caseInfoLinkedList.size(), LocalDateUtils.getDateStr());
        out:
        for (int k = 1; k <= round; k++) {
            // 每一轮先随机排序公司
            Collections.shuffle(companyInfo);
            for (OutSourceAllotModel company : companyInfo) {
                // 当前委外公司已分配数量 == 本次应分配数量，则不分配
                if (company.getAllocatedCount() >= (company.getNeedToAllot())) {
                    continue;
                }
                if (isPrior) {
                    OutSourceAllotCaseInfoResponse info = (k % 2 == 0) ? caseInfoLinkedList.peekLast() : caseInfoLinkedList.peekFirst();
                    //判断客户是否有前手公司
                    if (Objects.nonNull(info.getPreOutSourceId())
                            && Objects.equals(info.getPreOutSourceId(), company.getCompanyId())) {
                        logger.info("规避：委外公司ID：{},前手公司ID：{},客户号：{}", company.getCompanyId(), info.getPreOutSourceId(), info.getCaseNumber());
                        continue;
                    }
                }
                OutSourceAllotCaseInfoResponse caseInfo = (k % 2 == 0) ? caseInfoLinkedList.pollLast() : caseInfoLinkedList.pollFirst();
                //此次已分配的案件数量、案件逾期金额、案件欠款总金额
                company.setAllocatedCount(company.getAllocatedCount() + 1);
                company.setAllocatedAmount(company.getAllocatedAmount().add(caseInfo.getTotalOverdueAmount()));
                company.setAllocatedUnpaidAmount(company.getAllocatedUnpaidAmount().add(caseInfo.getTotalUnpaidAmount()));
                List<OutSourceAllotCaseInfoResponse> allotCaseInfo = company.getCaseInfoResponses();
                //allotCaseInfo.add(initCaseInfoResponse(caseInfo));
                allotCaseInfo.add(caseInfo);
                company.setCaseInfoResponses(allotCaseInfo);
                // 当前委外公司已分配数量 == 本次应分配数量，将分配标识置为true
//                if (company.getAllocatedCount()>=(company.getNeedToAllot())) {
//                    company.setFlag(true);
//                }
                if (caseInfoLinkedList.isEmpty()) {
                    break out;
                }
            }
//            // 第一轮之后随机排序公司
//            Collections.shuffle(companyInfo);
        }
        //处理剩余案件,默认不规避前手
        if (!caseInfoLinkedList.isEmpty()) {
            dealWithSurplus(companyInfo, caseInfoLinkedList);
        }
        logger.info("已完委外分配,结束时间:{}", LocalDateUtils.getDateStr());
    }

    /**
     * 处理剩余案件
     *
     * @param companyInfo
     * @param caseInfoLinkedList
     */
    public void dealWithSurplus(List<OutSourceAllotModel> companyInfo,
                                LinkedList<OutSourceAllotCaseInfoResponse> caseInfoLinkedList) {
        logger.info("处理剩余案件,案件数量：{}", caseInfoLinkedList.size());
//        List<OutSourceAllotModel> outSourceAllotModels = companyInfo.stream().filter(company -> company.getFlag() == false).collect(Collectors.toList());
//        //1.先处理未达到分配案件数量的公司
//        int r1 = 1;
        loop1:
        for (OutSourceAllotModel company : companyInfo) {
            while (company.getAllocatedCount() < company.getNeedToAllot()) {
                if (caseInfoLinkedList.isEmpty()) {
                    break loop1;
                }
                OutSourceAllotCaseInfoResponse caseInfo = caseInfoLinkedList.pollFirst();
                //此次已分配的案件数量、案件逾期金额、案件欠款总金额
                company.setAllocatedCount(company.getAllocatedCount() + 1);
                company.setAllocatedAmount(company.getAllocatedAmount().add(caseInfo.getTotalOverdueAmount()));
                company.setAllocatedUnpaidAmount(company.getAllocatedUnpaidAmount().add(caseInfo.getTotalUnpaidAmount()));
                List<OutSourceAllotCaseInfoResponse> allotCaseInfo = company.getCaseInfoResponses();
                //allotCaseInfo.add(initCaseInfoResponse(caseInfo));
                allotCaseInfo.add(caseInfo);
                company.setCaseInfoResponses(allotCaseInfo);
            }

        }
        //2.再处理剩余案件,
//        int r2 = 1;
        loop2:
        while (caseInfoLinkedList.size() > 0) {
            //按委外公司已分配金额进行升序
            companyInfo.sort(Comparator.comparing(OutSourceAllotModel::getAllocatedAmount));
            for (OutSourceAllotModel company : companyInfo) {
                if (caseInfoLinkedList.isEmpty()) {
                    break loop2;
                }
                OutSourceAllotCaseInfoResponse caseInfo = caseInfoLinkedList.pollFirst();
                //此次已分配的案件数量、案件逾期金额、案件欠款总金额
                company.setAllocatedCount(company.getAllocatedCount() + 1);
                company.setAllocatedAmount(company.getAllocatedAmount().add(caseInfo.getTotalOverdueAmount()));
                company.setAllocatedUnpaidAmount(company.getAllocatedUnpaidAmount().add(caseInfo.getTotalUnpaidAmount()));
                List<OutSourceAllotCaseInfoResponse> allotCaseInfo = company.getCaseInfoResponses();
                //allotCaseInfo.add(initCaseInfoResponse(caseInfo));
                allotCaseInfo.add(caseInfo);
                company.setCaseInfoResponses(allotCaseInfo);
            }
        }
        logger.info("剩余案件分配结束,时间:{}", LocalDateUtils.getDateStr());
    }


    /**
     * 计算委外公司的实际分配的比列
     *
     * @param companyInfo
     * @return
     */
    public List<OutSourceAllotModel> calculateRealityProportion(List<OutSourceAllotModel> companyInfo,
                                                                Integer caseSize) {
        companyInfo.stream().forEach(i -> {
            i.setAllocatedProportion(new BigDecimal(i.getAllocatedCount())
                    .divide(new BigDecimal(caseSize), 2, BigDecimal.ROUND_HALF_UP)
                    .setScale(2, BigDecimal.ROUND_HALF_UP)
                    .multiply(new BigDecimal(100)));
        });
        return companyInfo;
    }

    /**
     * 优先数量分配
     *
     * @param outSourceAllotRequest
     * @param caseInfos
     * @return 回显页面的信息
     */
    public void outSourceAllotForQuantity(OutSourceAllotRequest outSourceAllotRequest,
                                          List<OutSourceAllotCaseInfoResponse> caseInfos) {
        logger.info("执行优先数量分配试算,案件数量：{},开始时间:{}", caseInfos.size(), LocalDateUtils.getDateStr());
        // 案件数量
        int caseSize = caseInfos.size();
        // 将规则代码内本次需要分案的案件按照金额由大到小的顺序排序。 getTotalOverdueAmount or getTotalUnpaidAmount
/*
        LinkedList<OutSourceAllotCaseInfoResponse> caseInfoLinkedList = caseInfos.stream().sorted(Comparator.comparing(OutSourceAllotCaseInfoResponse::getTotalUnpaidAmount).reversed()).collect(Collectors.toCollection(LinkedList::new));
*/
        LinkedList<OutSourceAllotCaseInfoResponse> caseInfoLinkedList = caseInfos.stream().collect(Collectors.toCollection(LinkedList::new));

        /*
         * 所选的委外公司信息
         **/
        List<OutSourceAllotModel> companyInfo = outSourceAllotRequest.getOutSourceAllotModels();
        for (OutSourceAllotModel company : companyInfo) {
            //初始化公司分配的相关数据，解决第二次试算数据问题
            BigDecimal bigDecimal = new BigDecimal(0);
            company.setAllocatedAmount(bigDecimal);
            company.setAllocatedCount(0);
            company.setAllocatedProportion(bigDecimal);
            company.setAllocatedUnpaidAmount(bigDecimal);
            List<OutSourceAllotCaseInfoResponse> caseInfoResponses = company.getCaseInfoResponses();
            caseInfoResponses.clear();
        }
        //委外公司进行随机排序
        // Collections.shuffle(companyInfo);
        Collections.shuffle(caseInfoLinkedList);
        allocationProcess(companyInfo, caseInfoLinkedList, outSourceAllotRequest.getIsPrior());
        // 页面回写实际分配比列、分配金额
        calculateRealityProportion(companyInfo, caseSize);
        logger.info("已完成优先数量分配试算,结束时间:{}", LocalDateUtils.getDateStr());
    }

    /**
     * 委外确认分配操作
     * 注!!! 修改该方法要关注AutoOutCaseJob，这个job也调用该方法
     * @param outSourceAllotRequest
     * @param userModel
     * @param isNeedApply 是否需要走审批流程 目前有2种分配方式，一种是前端页面业务提交，一种是job自动分配。业务人员需要通过审批。
     */
    @Transactional(rollbackFor = Exception.class)
    public String outSourceAllotConfirm(OutSourceAllotRequest outSourceAllotRequest,
                                      UserModel userModel,boolean isNeedApply) {
        logger.info("委外分配确认,开始时间：{}", LocalDateUtils.getDateStr());
        String applyNo;
        ApplyCategory applyCategory = ApplyCategory.ADJUSTMENT_OUT;
        if (isNeedApply) {
            CaseApplyRecordCommonRequest request = new CaseApplyRecordCommonRequest();
            request.setApplyCategory(applyCategory);
            ApplyResponse response = caseApplyRecordService.createApproval(request, userModel);
            applyNo = response.getApplyNo();
        } else {
            applyNo = UuidUtil.get32UUID() + "-systemjob";
        }
        //委外公司信息
        List<OutSourceAllotModel> outSourceAllotModels = outSourceAllotRequest.getOutSourceAllotModels();
        //将产生分配结果的数据过滤出来
        List<OutSourceAllotModel> sourceAllotModels = outSourceAllotModels.stream().filter(runMode -> !runMode.getCaseInfoResponses().isEmpty()).collect(Collectors.toList());
        //已分配案件数据处理，插入对应委外批次和委外客户临时表
        long start = System.currentTimeMillis();
        List<OutSourceBatchRecordTemp> batchRecordTemps = new ArrayList<>();
        List<OutSourceCustomerTemp> customerTemps = new ArrayList<>();
        List<OutSourceAllotCaseInfoResponse> caseInfoResponses = new ArrayList<>();
        sourceAllotModels.stream().forEach(i -> {
            //委外批次号
            String batchNo = i.getCompanyCode() + "_" + outSourceAllotRequest.getHandLevel() + "_" + DateUtil.format(new Date(), "yyyyMMddHHmmss");
            // 委外批次临时信息
            OutSourceBatchRecordTemp recordTemp = initBatchReCordTemp(outSourceAllotRequest, i, batchNo, applyNo, userModel);
            batchRecordTemps.add(recordTemp);
            //当前委外公司分配的案件
            List<OutSourceAllotCaseInfoResponse> caseInfo = i.getCaseInfoResponses();
            caseInfoResponses.addAll(caseInfo);
            // 委外客户临时信息
            List<OutSourceCustomerTemp> customerTemp = initCustomerTemp(outSourceAllotRequest, i, caseInfo, batchNo, userModel);
            customerTemps.addAll(customerTemp);
        });
        //数据入库
        outSourceBatchRecordTempRepository.saveAll(batchRecordTemps);
        logger.info("委外批次信息入库成功,batchNo={}", batchRecordTemps.stream().map(OutSourceBatchRecordTemp::getBatchNo).collect(Collectors.toList()));
        outSourceCustomerTempService.insertCustomerTemp(customerTemps);
        List<String> caseNumbers = caseInfoResponses.stream().map(OutSourceAllotCaseInfoResponse::getCaseNumber).collect(Collectors.toList());
        logger.info("委外客户信息入库,customer={}", caseNumbers);
        //更新plc_case_info的委外标识
        caseInfoRepository.updatedOuterSign(1, caseNumbers);
        logger.info("已完成更新委外标识,caseNumbers={}", caseNumbers);
        if (isNeedApply) {
            caseApplyRecordService.tryAutoApprove(applyNo, applyCategory, userModel);
        }
        long end = System.currentTimeMillis();
        logger.info("委外分配耗时{}", end - start);
        logger.info("applyNo={},委外分配已完成,结束时间：{}", applyNo, LocalDateUtils.getDateStr());
        return applyNo;
    }

    private void dealAllotOutsourceCase(UserModel userModel,List<OutSourceAllotModel> sourceAllotModels,OutSourceAllotRequest outSourceAllotRequest,String applyNo){
        CountDownLatch latch = new CountDownLatch(sourceAllotModels.size());
        sourceAllotModels.forEach(e -> outSourceTaskExecutor.execute(() -> initAndSaveData(userModel,e, latch,outSourceAllotRequest,applyNo)));
        try {
            latch.await();
        } catch (InterruptedException e) {
            logger.error("委外批次分配异常", e);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    void initAndSaveData(UserModel userModel, OutSourceAllotModel i, CountDownLatch latch, OutSourceAllotRequest outSourceAllotRequest, String applyNo) {
        try {
            long start = System.currentTimeMillis();
            List<OutSourceBatchRecordTemp> batchRecordTemps = new ArrayList<>();
            List<OutSourceAllotCaseInfoResponse> caseInfoResponses = new ArrayList<>();
            String batchNo = i.getCompanyCode() + "_" + outSourceAllotRequest.getHandLevel() + "_" + DateUtil.format(new Date(), "yyyyMMddHHmmss");
            //当前委外公司分配的案件
            List<OutSourceAllotCaseInfoResponse> caseInfo = i.getCaseInfoResponses();
            //用于补偿batchtemp的tenantCode
            if(CollectionUtils.isNotEmpty(caseInfo)){
                OutSourceAllotCaseInfoResponse outSourceAllotCaseInfoResponse = caseInfo.get(0);
                CaseInfo byCaseNumber = caseInfoRepository.findByCaseNumber(outSourceAllotCaseInfoResponse.getCaseNumber());
                outSourceAllotRequest.setTenantCode(byCaseNumber.getTenantCode());
            }
            // 委外批次临时信息
            OutSourceBatchRecordTemp recordTemp = initBatchReCordTemp(outSourceAllotRequest, i, batchNo, applyNo, userModel);
            batchRecordTemps.add(recordTemp);

            caseInfoResponses.addAll(caseInfo);
            long end = System.currentTimeMillis();
            logger.info("委外分配优化数据准备结束,batchno={}，耗时{}",batchNo,end - start);
            outSourceBatchRecordTempRepository.saveAll(batchRecordTemps);
            logger.info("委外分配优化批次信息入库成功,batchNo={}",batchRecordTemps.stream().map(OutSourceBatchRecordTemp::getBatchNo).collect(Collectors.toList()));
            // 委外客户临时信息，合并以下两个方法
//            List<OutSourceCustomerTemp> customerTemp = initCustomerTemp(outSourceAllotRequest, i, caseInfo, batchNo, userModel);
//            customerTemps.addAll(customerTemp);
            start = System.currentTimeMillis();
            outSourceCustomerTempService.insertCustomerTempBatch(outSourceAllotRequest, i, caseInfo, batchNo, userModel);
//            outSourceCustomerTempService.insertCustomerTempNew(customerTemps);
            end = System.currentTimeMillis();
            logger.info("委外分配优化插入客户临时表,batchno={}，耗时{}",batchNo,end-start);
            List<String> caseNumbers = caseInfoResponses.stream().map(OutSourceAllotCaseInfoResponse::getCaseNumber).collect(Collectors.toList());
            List<Long> ids = caseInfoRepository.findIdByCaseNumbers(caseNumbers);
            //更新plc_case_info的委外标识
            try {
                caseInfoRepository.updatedOuterSigByIds(1, ids);
                logger.info("委外分配优化已完成更新委外标识,ids={}",ids);
            } catch (Exception e) {
                logger.error("委外分配优化更新委外标识失败,{}", e);
                ids.forEach(id -> {
                    logger.info("案件分配状态批量更新失败,转为单条更新,id={}",id);
                    caseInfoRepository.updatedOuterSigByIds(1,Collections.singletonList(id));
                });
            }
        } finally {
            latch.countDown();
        }

    }


    public OutSourceBatchRecord saveOutSourceBatchForJob(OutSourceCompany outSourceCompany, RuleCode ruleCode, UserModel userModel, String jobBatchNo) {
        OutSourceBatchRecord record = new OutSourceBatchRecord();
        //委外批次号
        String batchNo = outSourceCompany.getCompanyCode() + "_" + ruleCode.getHandLevel() + "_" + DateUtil.format(new Date(), "yyyyMMdd") + "_" + ruleCode.getRuleCode();
        Long num = stringRedisTemplate.boundValueOps("ARES:OUT_BATCH_NO:" + batchNo).increment(1L);
        record.setBatchNo(batchNo);
        record.setCompanyId(outSourceCompany.getId());
        record.setCompanyName(outSourceCompany.getCompanyName());
        record.setCompanyCode(outSourceCompany.getCompanyCode());
        record.setDeptId(ruleCode.getDeptId());
        record.setHandLevel(ruleCode.getHandLevel());
//        record.setManualFlag(DateUtils.convert2Str(new Date(), DateUtils.YMD)+"_system");
        String handLevelName= constantConfigRepository.findParamNameByCode(ruleCode.getHandLevel());//映射转换
        record.setManualFlag(DateUtils.convert2Str(new Date(), DateUtils.YMD)+"_"+handLevelName);//针对自动化委外，生成的人工标识字段逻辑如下：八位日期数字+下划线+所选批次手别

        record.setEntrustStartDate(new Date());
        record.setEntrustEndDate(allotCaseService.calculateExpireDate(ruleCode,0));
        // 等于1则代表需要插入操作,用increment函数确保分布式并发安全
        if (Objects.equals(1L, num)) {
            // 设置过期时间
            stringRedisTemplate.expire("ARES:OUT_BATCH_NO:" + batchNo, 4, TimeUnit.HOURS);
            record.setApplyNo(UuidUtil.get32UUID()+"_system");
            // 通过规则码查询 计算案件数量
            record.setCaseAmount(caseInfoJdbcRepository.queryTotalCaseByRuleCode(ruleCode.getRuleCode(),jobBatchNo).intValue());
            // 计算所有案件总逾期金额
            record.setTotalOverdueAmount(caseInfoJdbcRepository.queryTotalOverdueAmountByRuleCode(ruleCode.getRuleCode(),jobBatchNo));
            // 计算所有案件总欠款金额
            record.setTotalUnpaidAmount(caseInfoJdbcRepository.queryTotalUnpaidAmountByRuleCode(ruleCode.getRuleCode(),jobBatchNo));
            record.setCreatedAt(new Date());
            record.setCreatedId(userModel.getUserId());
            record.setCreatedRealName(userModel.getRealName());
            record.setUpdatedAt(new Date());
            record.setStatus(ApplyStatus.PASS);
            record.setFileStatus(OutSourceFileStatus.INIT.getValue());
            record.setTenantCode(ruleCode.getTenantCode());
            outSourceBatchRecordRepository.save(record);
        }
        return record;
    }

    public OutSourceBatchRecord saveOutSourceBatchForJobV2(OutSourceCompany outSourceCompany, RuleCode ruleCode, String handLevel, OutSourceAllotOutputDTO outSourceAllotOutputDTO, UserModel userModel) {
        OutSourceBatchRecord record = new OutSourceBatchRecord();
        //委外批次号
        String batchNo = outSourceCompany.getCompanyCode() + "_" + handLevel + "_" + DateUtil.format(new Date(), "yyyyMMdd") + "_" + ruleCode.getRuleCode() + "_v2";
        Long num = stringRedisTemplate.boundValueOps("ARES:OUT_BATCH_NO:" + batchNo).increment(1L);
        record.setBatchNo(batchNo);
        record.setCompanyId(outSourceCompany.getId());
        record.setCompanyName(outSourceCompany.getCompanyName());
        record.setCompanyCode(outSourceCompany.getCompanyCode());
        record.setDeptId(outSourceAllotOutputDTO.getDeptId());
        record.setHandLevel(handLevel);
//        record.setManualFlag(DateUtils.convert2Str(new Date(), DateUtils.YMD)+"_system");
        String handLevelName = constantConfigRepository.findParamNameByCode(handLevel);//映射转换
        record.setManualFlag(DateUtils.convert2Str(new Date(), DateUtils.YMD) + "_" + handLevelName);//针对自动化委外，生成的人工标识字段逻辑如下：八位日期数字+下划线+所选批次手别

        record.setEntrustStartDate(new Date());
        record.setEntrustEndDate(allotCaseService.calculateExpireDate(ruleCode, 0));
        // 等于1则代表需要插入操作,用increment函数确保分布式并发安全
        if (Objects.equals(1L, num)) {
            // 设置过期时间
            stringRedisTemplate.expire("ARES:OUT_BATCH_NO:" + batchNo, 4, TimeUnit.HOURS);
            record.setApplyNo(UuidUtil.get32UUID() + "_system");
            // 计算案件数量
            record.setCaseAmount(outSourceAllotOutputDTO.getAllotResult().size());
            // 计算所有案件总逾期金额
            BigDecimal totalOverdueAmount = outSourceAllotOutputDTO.getAllotResult().stream().map(CaseInfo::getTotalOverdueAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            record.setTotalOverdueAmount(totalOverdueAmount);
            // 计算所有案件总欠款金额
            BigDecimal totalUnpaidAmount = outSourceAllotOutputDTO.getAllotResult().stream().map(CaseInfo::getTotalUnpaidAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            record.setTotalUnpaidAmount(totalUnpaidAmount);
            record.setCreatedAt(new Date());
            record.setCreatedId(userModel.getUserId());
            record.setCreatedRealName(userModel.getRealName());
            record.setUpdatedAt(new Date());
            record.setStatus(ApplyStatus.PASS);
            record.setFileStatus(OutSourceFileStatus.INIT.getValue());
            record.setTenantCode(ruleCode.getTenantCode());
            outSourceBatchRecordRepository.save(record);
        }
        return record;
    }

    /**
     * 操作案件以委外
     * <p>
     * BUG-21336：返回值改为 OutSourceCustomerTemp，调用方在事务外提交异步任务。
     * 避免线程池满抛 TaskRejectedException 时回滚已落库的分案数据。
     *
     * @param outSourceBatchRecord 批次信息
     * @param caseInfo 案件信息
     * @param userModel 操作人
     * @return 异步同步用的 customerTemp，由调用方收集后批量提交到 caseAllotTaskExecutor
     */
    @Transactional(rollbackFor = Exception.class)
    public OutSourceCustomerTemp outSourceAllot(OutSourceBatchRecord outSourceBatchRecord,CaseInfo caseInfo,UserModel userModel){
        logger.info("案件号={}开始进行委外操作",caseInfo.getCaseNumber());
        // 记录案件流转表case_turn
        CaseTurnRecord caseTurnRecord = this.initCaseTurnRecords(outSourceBatchRecord, caseInfo, userModel);
        outSourceTurnRecordService.saveOutCaseTurnRecord(Collections.singletonList(caseTurnRecord));
        // 更新outer_sign
        caseInfoRepository.updatedOuterSign(1, Collections.singletonList(caseInfo.getCaseNumber()));
        // 更新客户委外信息outsource这一类字段 case_info
        CaseInfo toUpdateCaseInfo = this.initUpdateCaseInfoRecord(outSourceBatchRecord, caseInfo);
        sourceCaseInfoService.updatedCaseInfo(Collections.singletonList(toUpdateCaseInfo));
        // 落库分案结果表 case_info_record
        CaseInfoRecord caseInfoRecord = this.initCaseInfoRecord(outSourceBatchRecord, caseInfo, userModel);
        outSourceCasInfoRecordService.saveOutCaseInfoRecord(Collections.singletonList(caseInfoRecord));
        // 保存委外客户表 out_source_customer
        OutSourceCustomer outSourceCustomer = this.initOutSourceCustomer(outSourceBatchRecord, caseInfo, userModel);
        outSourceCustomerService.insertOutSourceCustomer(Collections.singletonList(outSourceCustomer));
        // 构造异步同步所需的 customerTemp，由调用方在事务外提交
        OutSourceCustomerTemp customerTemp = new OutSourceCustomerTemp();
        customerTemp.setBatchNo(outSourceBatchRecord.getBatchNo());
        customerTemp.setUid(caseInfo.getUid());
        customerTemp.setCaseNumber(caseInfo.getCaseNumber());
        customerTemp.setTenantCode(caseInfo.getTenantCode());
        return customerTemp;
    }

    /**
     * BUG-21336：批量提交委外同步任务到专用线程池 caseAllotTaskExecutor。
     * <p>
     * 调用方应在事务外调用本方法。按 asyncBatchSize（默认 50）一批提交：
     * <ul>
     *   <li>任务数大幅下降，避免老逻辑下「每案件 1 任务」打爆队列</li>
     *   <li>池满时新池配置的 CallerRunsPolicy 由调用方主线程兜底执行，不丢任务</li>
     * </ul>
     *
     * @param temps     由 outSourceAllot 返回累积的 customerTemp 列表
     * @param userModel 操作人
     */
    public void submitAsyncBatch(List<OutSourceCustomerTemp> temps, UserModel userModel) {
        if (CollectionUtils.isEmpty(temps)) {
            return;
        }
        Lists.partition(temps, asyncBatchSize).forEach(batch ->
                caseAllotTaskExecutor.execute(() ->
                        outsourceSyncService.handleOutsourceData(batch, userModel)));
    }

    private CaseTurnRecord initCaseTurnRecords(OutSourceBatchRecord outSourceBatchRecord,CaseInfo caseInfo,UserModel userModel){
        Date now = new Date();
        CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber(caseInfo.getCaseNumber());
        caseTurnRecord.setRuleCode(caseInfo.getRuleCode());
        caseTurnRecord.setCaseTurnTime(new Date());
        caseTurnRecord.setTurnType(TurnType.AUTO_OUTER);
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_TO);
        caseTurnRecord.setLeaveDueDate(outSourceBatchRecord.getEntrustEndDate());
        caseTurnRecord.setOperatorId(userModel.getUserId());
        caseTurnRecord.setOperatorRealName(userModel.getRealName());
        caseTurnRecord.setDeptId(outSourceBatchRecord.getDeptId());
        Optional<Department> department = Optional.of(departmentRepository.findById(outSourceBatchRecord.getDeptId()))
                .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "机构信息不存在"));
        caseTurnRecord.setDeptName(department.get().getDeptName());
        caseTurnRecord.setTurnProperty(TurnProperty.MAJOR);
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecord.setCaseTurnTime(now);
        return caseTurnRecord;
    }

    private CaseInfo initUpdateCaseInfoRecord(OutSourceBatchRecord outSourceBatchRecord, CaseInfo caseInfo) {
        CaseInfo record = new CaseInfo();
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

    private CaseInfoRecord initCaseInfoRecord(OutSourceBatchRecord outSourceBatchRecord, CaseInfo caseInfo,UserModel userModel){
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCaseInfo(caseInfo);
        Integer orderCount = loanInfoRepository.loanCount(caseInfo.getCaseNumber());
        caseInfoRecord.setOrderCount(orderCount);
        caseInfoRecord.setRuleCode(caseInfo.getRuleCode());
        caseInfoRecord.setRuleCategory(caseInfo.getRuleCategory());
        caseInfoRecord.setDeptId(outSourceBatchRecord.getDeptId());
        Optional<Department> department = Optional.of(departmentRepository.findById(outSourceBatchRecord.getDeptId()))
                .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "机构信息不存在"));
        caseInfoRecord.setDeptName(department.get().getDeptName());
        caseInfoRecord.setDeptCode(department.get().getDeptCode());
        caseInfoRecord.setBatchNo(outSourceBatchRecord.getBatchNo());
        caseInfoRecord.setOperatorId(userModel.getUserId());
        caseInfoRecord.setOperatorRealName(userModel.getUserName());
        caseInfoRecord.setHandLevel(outSourceBatchRecord.getHandLevel());
        caseInfoRecord.setHandworkCode(outSourceBatchRecord.getManualFlag());
        caseInfoRecord.setCaseExpireDate(null);
        caseInfoRecord.setTenantCode(caseInfo.getTenantCode());
        return caseInfoRecord;
    }

    private OutSourceCustomer initOutSourceCustomer(OutSourceBatchRecord outSourceBatchRecord,CaseInfo caseInfo,UserModel userModel){
        OutSourceCustomer outSourceCustomer = new OutSourceCustomer();
        outSourceCustomer.setCaseNumber(caseInfo.getCaseNumber());
        outSourceCustomer.setCustomerName(caseInfo.getCustomerName());
        outSourceCustomer.setRuleCode(caseInfo.getRuleCode());
        outSourceCustomer.setRuleName(caseInfo.getRuleName());
        outSourceCustomer.setRuleCategory(caseInfo.getRuleCategory());
        outSourceCustomer.setEntrustEndDate(outSourceBatchRecord.getEntrustEndDate());
        outSourceCustomer.setHandLevel(outSourceBatchRecord.getHandLevel());
        outSourceCustomer.setTotalUnpaidAmount(caseInfo.getTotalUnpaidAmount());
        outSourceCustomer.setTotalOverdueAmount(caseInfo.getTotalOverdueAmount());
        outSourceCustomer.setOrderCount(loanInfoRepository.loanCount(caseInfo.getCaseNumber()));
        outSourceCustomer.setOverdueDays(caseInfo.getOverdueDays());
        outSourceCustomer.setOverdueStatus(caseInfo.getOverdueStatus());
        outSourceCustomer.setEntrustStartDate(outSourceBatchRecord.getCreatedAt());
        outSourceCustomer.setBatchNo(outSourceBatchRecord.getBatchNo());
        outSourceCustomer.setUid(caseInfo.getUid());
        OutSourceCompany sourceCompany = outSourceCompanyService.viewCompanyDetail(outSourceBatchRecord.getCompanyId());
        outSourceCustomer.setCompanyCode(sourceCompany.getCompanyCode());
        outSourceCustomer.setCompanyName(sourceCompany.getCompanyName());
        outSourceCustomer.setManualFlag(outSourceBatchRecord.getManualFlag());
        outSourceCustomer.setCreatedId(userModel.getUserId());
        Date now = new Date();
        outSourceCustomer.setCreatedAt(now);
        outSourceCustomer.setCreatedRealName(userModel.getRealName());
        outSourceCustomer.setApprovalAt(now);
        outSourceCustomer.setCustomerStatus(OutCustomerStatus.IN_THE_OUTSOURCING);
        outSourceCustomer.setUpdatedId(userModel.getUserId());
        outSourceCustomer.setUpdatedRealName(userModel.getRealName());
        outSourceCustomer.setUpdatedAt(now);
        outSourceCustomer.setDeptId(outSourceBatchRecord.getDeptId());
        outSourceCustomer.setTenantCode(caseInfo.getTenantCode());
        return outSourceCustomer;
    }

    /**
     * 初始化委外批次信息
     *
     * @return
     */
    public OutSourceBatchRecordTemp initBatchReCordTemp(OutSourceAllotRequest outSourceAllotRequest,
                                                        OutSourceAllotModel outSourceAllotModel,
                                                        String batchNo,
                                                        String applyNo,
                                                        UserModel userModel) {
        OutSourceBatchRecordTemp recordTemp = new OutSourceBatchRecordTemp();
        recordTemp.setApplyNo(applyNo);
        recordTemp.setBatchNo(batchNo);
        recordTemp.setCompanyId(outSourceAllotModel.getCompanyId());
        recordTemp.setCompanyName(outSourceAllotModel.getCompanyName());
        recordTemp.setCompanyCode(outSourceAllotModel.getCompanyCode());
        recordTemp.setCaseAmount(outSourceAllotModel.getAllocatedCount());
        recordTemp.setTotalOverdueAmount(outSourceAllotModel.getAllocatedAmount());
        recordTemp.setTotalUnpaidAmount(outSourceAllotModel.getAllocatedUnpaidAmount());
        recordTemp.setHandLevel(outSourceAllotRequest.getHandLevel());
        recordTemp.setManualFlag(outSourceAllotRequest.getManualFlag());
        recordTemp.setEntrustEndDate(outSourceAllotRequest.getEntrustEndDate());
        recordTemp.setCreatedAt(new Date());
        recordTemp.setCreatedId(userModel.getUserId());
        recordTemp.setCreatedRealName(userModel.getRealName());
        recordTemp.setUpdatedAt(new Date());
        recordTemp.setStatus(ApplyStatus.PENDING);
        recordTemp.setDeptId(outSourceAllotModel.getDeptId());
        recordTemp.setTenantCode(outSourceAllotRequest.getTenantCode());
        return recordTemp;
    }

    /**
     * 初始化委外批次信息
     *
     * @return
     */
    public List<OutSourceCustomerTemp> initCustomerTemp(OutSourceAllotRequest outSourceAllotRequest,
                                                        OutSourceAllotModel outSourceAllotModel,
                                                        List<OutSourceAllotCaseInfoResponse> caseInfoResponses,
                                                        String batchNo,
                                                        UserModel userModel) {
        List<OutSourceCustomerTemp> customerTemps = new ArrayList<>();
        // 当前委外公司分配的案件信息
        caseInfoResponses.forEach(caseInfo -> {
            OutSourceCustomerTemp customerTemp = new OutSourceCustomerTemp();
            customerTemp.setUid(caseInfo.getUid());
            customerTemp.setCaseNumber(caseInfo.getCaseNumber());
            customerTemp.setCustomerName(caseInfo.getCustomerName());
            customerTemp.setOverdueDays(caseInfo.getOverdueDays());
            customerTemp.setOverdueStatus(caseInfo.getOverdueStatus());
            customerTemp.setTotalOverdueAmount(caseInfo.getTotalOverdueAmount());
            customerTemp.setTotalUnpaidAmount(caseInfo.getTotalUnpaidAmount());
            customerTemp.setEntrustEndDate(outSourceAllotRequest.getEntrustEndDate());
            customerTemp.setBatchNo(batchNo);
            customerTemp.setOrderCount(loanInfoRepository.loanCount(caseInfo.getCaseNumber()));
            customerTemp.setRuleCode(caseInfo.getRuleCode());
            customerTemp.setRuleName(caseInfo.getRuleName());
            customerTemp.setRuleCategory(caseInfo.getRuleCategory());
            customerTemp.setCompanyCode(outSourceAllotModel.getCompanyCode());
            customerTemp.setCompanyName(outSourceAllotModel.getCompanyName());
            customerTemp.setCreatedId(userModel.getUserId());
            customerTemp.setCreatedRealName(userModel.getRealName());
            customerTemp.setHandLevel(outSourceAllotRequest.getHandLevel());
            customerTemp.setManualFlag(outSourceAllotRequest.getManualFlag());
            customerTemp.setDeptId(outSourceAllotModel.getDeptId());
            customerTemps.add(customerTemp);
        });
        return customerTemps;
    }

    public List<OutSourceAllotCaseInfoResponse> caseInfos(BooleanBuilder builder) {
        QCaseInfo caseInfo = QCaseInfo.caseInfo;
        List<OutSourceAllotCaseInfoResponse> caseInfoList = jpaQueryFactory.select(
                Projections.bean(OutSourceAllotCaseInfoResponse.class,
                        caseInfo.caseNumber,
                        caseInfo.totalOverdueAmount,
                        caseInfo.totalUnpaidAmount,
                        caseInfo.ruleCode,
                        caseInfo.ruleName,
                        caseInfo.ruleCategory,
                        caseInfo.overdueDays,
                        caseInfo.overdueStatus,
                        caseInfo.customerName,
                        caseInfo.uid,
                        caseInfo.preOutSourceId,
                        caseInfo.tenantCode

                )
        ).from(caseInfo).where(builder).fetchResults().getResults();
        return caseInfoList;
    }

    public String outSourceAllotConfirmNew(OutSourceAllotRequest outSourceAllotRequest, UserModel userModel, boolean isNeedApply) {
        logger.info("委外分配优化确认,开始时间：{}", LocalDateUtils.getDateStr());
        ApplyCategory applyCategory = ApplyCategory.ADJUSTMENT_OUT;
        String applyNo;
        if (isNeedApply) {
            CaseApplyRecordCommonRequest request = new CaseApplyRecordCommonRequest();
            request.setApplyCategory(applyCategory);
            ApplyResponse response = caseApplyRecordService.createApproval(request, userModel);
            applyNo = response.getApplyNo();
        } else {
            applyNo = UuidUtil.get32UUID() + "-systemjob";
        }
        //委外公司信息
        List<OutSourceAllotModel> outSourceAllotModels = outSourceAllotRequest.getOutSourceAllotModels();
        //将产生分配结果的数据过滤出来
        List<OutSourceAllotModel> sourceAllotModels = outSourceAllotModels.stream().filter(runMode -> !runMode.getCaseInfoResponses().isEmpty()).collect(Collectors.toList());
        //已分配案件数据处理，插入对应委外批次和委外客户临时表
        long start = System.currentTimeMillis();
        dealAllotOutsourceCase(userModel, sourceAllotModels, outSourceAllotRequest, applyNo);
        if (isNeedApply) {
            caseApplyRecordService.tryAutoApprove(applyNo, applyCategory, userModel);
        }
        long end = System.currentTimeMillis();
        logger.info("委外分配优化耗时{}", end - start);
        logger.info("applyNo={},委外分配优化已完成,结束时间：{}", applyNo, LocalDateUtils.getDateStr());
        return applyNo;
    }

    public Map<String,Object> outSourceAllotJudge(OutSourceAllotRequest outSourceAllotRequest,
                                    UserModel userModel){
        Map<String,Object> map = new HashMap<>();
        map.put("turnProperty", false);
        try{
            List<Long> deptIds =caseInfoRecordRepository.findAllByCaseNumber(outSourceAllotRequest.getCaseNumbers()).stream().map(CaseInfoRecord::getDeptId).collect(Collectors.toList());
            List<Long> authDeptId=userModel.getDataAuthDeptIds();
            boolean bool = authDeptId.containsAll(deptIds);
            map.put("turnProperty", bool);
        }catch (Exception e){
            logger.warn("outSourceAllotJudge",e);
        }


        return map;
    }
}
