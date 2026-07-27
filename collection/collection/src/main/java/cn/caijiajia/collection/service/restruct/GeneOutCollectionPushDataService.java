package cn.caijiajia.collection.service.restruct;

import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.collection.amque.domain.*;
import cn.caijiajia.collection.amque.mapper.TCollectionCaseMapper;
import cn.caijiajia.collection.amque.mapper.TCustContactLinkInfoMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerMapper;
import cn.caijiajia.collection.bo.CustomerExceedInfo;
import cn.caijiajia.collection.bo.outsource.ContractInfoBo;
import cn.caijiajia.collection.common.constant.restruct.*;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.delegator.LoanDelegator;
import cn.caijiajia.collection.domain.AmqueOutCollectionDetail;
import cn.caijiajia.collection.domain.TCollectionPushData;
import cn.caijiajia.collection.domain.TCollectionUserPushData;
import cn.caijiajia.collection.dto.OutSupplierRouteDto;
import cn.caijiajia.collection.producer.WoYangUpdatePushProducer;
import cn.caijiajia.collection.service.OrderInfoService;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.DesensitizedUtils;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;

@Slf4j
@Component
public class GeneOutCollectionPushDataService {

    @Autowired
    private AmqueOutCollectionDetailService amqueOutCollectionDetailService;

    @Autowired
    private TCollectionPushDataService tCollectionPushDataService;

    @Autowired
    private TCollectionUserPushDataService tCollectionUserPushDataService;

    @Autowired
    private TCustomerMapper tCustomerMapper;

    @Autowired
    private TCollectionCaseMapper tCollectionCaseMapper;

    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private TCustomerPhoneInfoService tCustomerPhoneInfoService;

    @Autowired
    private LoanDelegator loanFeignDelegator;

    @Autowired
    private ColOutsourceService colOutsourceService;

    @Autowired
    private CardService cardService;

    @Autowired
    private TCustomerInfoExtService tCustomerInfoExtService;

    @Autowired
    private TCollectionTaskCarryService tCollectionTaskCarryService;

    @Autowired
    @Qualifier("batchEnterThreadPoolExecutor")
    private TaskExecutor batchEnterThreadPoolExecutor;

    @Autowired
    private Configs configs;

    @Autowired
    private TCustContactLinkInfoMapper tCustContactLinkInfoMapper;

    @Autowired
    private WoYangUpdatePushProducer woYangUpdatePushProducer;

//    /**
//     * 搬运amque中待出催的数据
//     *
//     * @param enterDateNum
//     */
//    public void carryAmqueOutCollectionData(String enterDateNum) {
//        Long start = System.currentTimeMillis();
//        if (StringUtils.isBlank(enterDateNum)) {
//            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
//            enterDateNum = sdf.format(new Date());
//        }
//        //1、查询所有的队列ID
//        List<Long> queueIds = tCollectionTaskCarryService.queryAllQueueId(Long.parseLong(enterDateNum));
//        List<Long> carryQueueIds = new ArrayList<>();
//        //2、for循环 队列ID 读取configs
//        if (CollectionUtil.isNotEmpty(queueIds)) {
//            for (Long queueId : queueIds) {
//                OutSupplierRouteDto outSupplierRouteDto = configs.getOutSupplierRouteDtoMap().get(queueId);
//                if (outSupplierRouteDto != null && !outSupplierRouteDto.getSupplierCode().equalsIgnoreCase("NO_NEED")) {
//                    carryQueueIds.add(queueId);
//                }
//            }
//        }
//        log.info("carryQueueIds={}", carryQueueIds);
//        if (CollectionUtil.isEmpty(carryQueueIds)) {
//            log.info("没有需要搬运的队列数据");
//            return;
//        }
//        Long minId = null;
//        Integer limit = 5000;
//        Boolean flag = true;
//        do {
//            Long curr = System.currentTimeMillis();
//            //分页批量读取t_collection_task表
//            List<TCollectionTask> tCollectionDetailList = tCollectionTaskCarryService
//                    .queryPage(minId, limit, Long.parseLong(enterDateNum), carryQueueIds);
//            Long tamque = System.currentTimeMillis();
//            log.info("查询amque={}", (tamque - curr));
//            if (CollectionUtil.isNotEmpty(tCollectionDetailList)) {
//                List<AmqueOutCollectionDetail> amqueOutCollectionDetailList = new ArrayList<AmqueOutCollectionDetail>();
//                for (TCollectionTask tCollectionTask : tCollectionDetailList) {
//                    AmqueOutCollectionDetail amqueOutCollectionDetail = new AmqueOutCollectionDetail();
//                    BeanUtils.copyProperties(tCollectionTask, amqueOutCollectionDetail);
//                    amqueOutCollectionDetail.setGenerateStatus(GenerateStatusEnum.INIT.getCode());
//                    amqueOutCollectionDetailList.add(amqueOutCollectionDetail);
//                }
//                minId = amqueOutCollectionDetailList.get(amqueOutCollectionDetailList.size() - 1).getId();
//                //批量入库
//                amqueOutCollectionDetailService.batchInsert(amqueOutCollectionDetailList);
//                Long tbatchInsert = System.currentTimeMillis();
//                log.info("batchInsert={}", (tbatchInsert - tamque));
//            } else {
//                flag = false;
//            }
//        } while (flag);
//        Long end = System.currentTimeMillis();
//        log.info("搬运任务结束耗时={}", (end - start));
//    }

//    /**
//     * 批量生产入催数据(订单维度+用户维度)
//     *
//     * @param enterDateNum
//     */
//    public void generatePushData(String enterDateNum) {
//        if (StringUtils.isBlank(enterDateNum)) {
//            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
//            enterDateNum = sdf.format(new Date());
//        }
//        //1、查询所有的队列ID
//        List<Long> queueIds = amqueOutCollectionDetailService.queryAllQueueId(Long.parseLong(enterDateNum));
//        //2、for循环 队列ID 调用 蚁盾，获取configs的配置
//        Map<Long, OutSupplierRouteDto> outSupplierRouteDtoMap = new HashMap<>();
//        for (Long queueId : queueIds) {
//            OutSupplierRouteDto outSupplierRouteDto = configs.getOutSupplierRouteDtoMap().get(queueId);
//            if (outSupplierRouteDto != null) {
//                outSupplierRouteDtoMap.put(queueId, outSupplierRouteDto);
//            }
//        }
////        log.info("outSupplierRouteDtoMap={}", outSupplierRouteDtoMap);
//        Long minId = null;
//        Integer limit = 500;
//        Boolean flag = true;
//        do {
//            //3、分页批量读取amque_out_collection_detail表
//            List<String> genStatus = new ArrayList<>();
//            genStatus.add(GenerateStatusEnum.INIT.getCode());
//            List<AmqueOutCollectionDetail> amqueOutCollectionDetailList = amqueOutCollectionDetailService
//                    .queryPage(minId, limit, Long.parseLong(enterDateNum), genStatus);
//            log.info("read amqueOutCollectionDetailList size={}", amqueOutCollectionDetailList.size());
//            if (CollectionUtil.isNotEmpty(amqueOutCollectionDetailList)) {
//                List<Long> ids = Collections.synchronizedList(new ArrayList<>());
//                List<TCollectionPushData> tCollectionPushDataList = Collections.synchronizedList(new ArrayList<>());
//                List<TCollectionUserPushData> tCollectionUserPushDataList = Collections.synchronizedList(new ArrayList<>());
//                ConcurrentHashMap<String, String> custNoMap = new ConcurrentHashMap<>();
//                CountDownLatch countDownLatch = new CountDownLatch(amqueOutCollectionDetailList.size());
//                for (AmqueOutCollectionDetail amqueOutCollectionDetail : amqueOutCollectionDetailList) {
//                    try {
//                        batchEnterThreadPoolExecutor.execute(() -> this.buildOrder(outSupplierRouteDtoMap, amqueOutCollectionDetail, tCollectionPushDataList,
//                                tCollectionUserPushDataList, ids, custNoMap, countDownLatch));
//                    } catch (Exception e) {
//                        log.error("amqueOutCollectionDetail={},批量生成待入催数据报错={}", amqueOutCollectionDetail, e);
//                    }
//                }
//                minId = amqueOutCollectionDetailList.get(amqueOutCollectionDetailList.size() - 1).getId();
//                try {
//                    countDownLatch.await();
//                    log.info("tCollectionPushDataList size={}", tCollectionPushDataList.size());
//                    log.info("tCollectionUserPushDataList size={}", tCollectionUserPushDataList.size());
//                    log.info("ids size={}", ids.size());
//                    //2.2、批量入库
//                    tCollectionPushDataService.batchInsert(tCollectionPushDataList);
//                    tCollectionUserPushDataService.batchInsert(tCollectionUserPushDataList);
//                    // 批量更新状态为已完成
//                    amqueOutCollectionDetailService.batchUpdateStatus(ids, GenerateStatusEnum.FINISH.getCode());
//                } catch (Exception e) {
//                    log.error("DB执行失败={}", e);
//                }
//
//            } else {
//                flag = false;
//            }
//        } while (flag);
//
//    }

    private void buildOrder(Map<Long, OutSupplierRouteDto> outSupplierRouteDtoMap, AmqueOutCollectionDetail amqueOutCollectionDetail, List<TCollectionPushData> tCollectionPushDataList
            , List<TCollectionUserPushData> tCollectionUserPushDataList, List<Long> ids, ConcurrentHashMap<String, String> custNoMap, CountDownLatch countDownLatch) {
        try {
            OutSupplierRouteDto outSupplierRouteDto = outSupplierRouteDtoMap.get(amqueOutCollectionDetail.getQueueId());
            if (outSupplierRouteDto == null) {
                log.warn("queueId = {} 的供应商路由规则不存在", amqueOutCollectionDetail.getQueueId());
                return;
            }
            TCollectionPushData tCollectionPushData = new TCollectionPushData();
            //委外供应商编码
            tCollectionPushData.setSupplierCode(outSupplierRouteDto.getSupplierCode());
            //委托天数
            tCollectionPushData.setEntrustDay(outSupplierRouteDto.getEntrustDay());
            tCollectionPushData.setBatNo(String.valueOf(amqueOutCollectionDetail.getEnterDateNum()));
            tCollectionPushData.setBussAction(BussActionEnum.ENTER.getCode());
            tCollectionPushData.setCaseId(amqueOutCollectionDetail.getCaseId());
            tCollectionPushData.setQueueId(amqueOutCollectionDetail.getQueueId());
            //查询客户信息
            TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(amqueOutCollectionDetail.getCustId());
            if (tCustomer == null) {
                log.info("客户信息不存在");
                amqueOutCollectionDetailService.updateStatus(amqueOutCollectionDetail.getId(), GenerateStatusEnum.STOP_CUSTOMER_NON_EXISTENT.getCode());
            }
            //客户编号
            tCollectionPushData.setCustNo(tCustomer.getCustomerCode());
//            log.info("tCustomer.getCustomerCode={}", tCustomer.getCustomerCode());
            //客户姓名
            tCollectionPushData.setCustName(tCustomer.getName());
            //客户性别
            if (tCustomer.getGender() != null) {
                tCollectionPushData.setGender(String.valueOf(tCustomer.getGender()));
            }
            //查询案件信息
            TCollectionCase tCollectionCase = tCollectionCaseMapper.selectByPrimaryKey(amqueOutCollectionDetail.getCaseId());
            if (tCollectionCase == null) {
                amqueOutCollectionDetailService.updateStatus(amqueOutCollectionDetail.getId(), GenerateStatusEnum.STOP_CASE_NON_EXISTENT.getCode());
                log.warn("案件信息不存在,caseId={}", amqueOutCollectionDetail.getCaseId());
                return;
            }
            tCollectionPushData.setOrderNo(tCollectionCase.getCaseCode());
            //填充订单信息
            if (StringUtils.isBlank(outSupplierRouteDto.getActionType()) || StringUtils.isBlank(outSupplierRouteDto.getTimeType())) {
                amqueOutCollectionDetailService.updateStatus(amqueOutCollectionDetail.getId(), GenerateStatusEnum.STOP_SUPPLIER_CONF_ERROR.getCode());
                log.error("供应商配置错误,caseId={}", amqueOutCollectionDetail.getCaseId());
                return;
            }
            //填充用户信息
            CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(tCollectionPushData.getCustNo());
//            log.info("customerResp={}", customerResp);
            if (customerResp != null) {
                tCollectionPushData.setUid(customerResp.getUid());
            }
            CustomerExceedInfo customerExceedInfo = null;
            if (outSupplierRouteDto.getActionType().equalsIgnoreCase(ActionTypeEnum.REMINDER.getCode())) {
                if (outSupplierRouteDto.getTimeType().equalsIgnoreCase(TimeTypeEnum.TN.getCode())) {
                    customerExceedInfo = orderInfoService.getCusTnRepInfoNoPayoff(tCollectionPushData.getOrderNo());
                } else if (outSupplierRouteDto.getTimeType().equalsIgnoreCase(TimeTypeEnum.T0.getCode())) {
                    customerExceedInfo = orderInfoService.getCusCurDayRepInfo(tCollectionPushData.getOrderNo());
                }
            } else if (outSupplierRouteDto.getActionType().equalsIgnoreCase(ActionTypeEnum.CUISHOU.getCode())) {
                customerExceedInfo = orderInfoService.getColOrderRepInfo(tCollectionPushData.getOrderNo());
            }
//            log.info("customerExceedInfo={}", customerExceedInfo);
            if (customerExceedInfo != null && customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                if (customerExceedInfo.getMinCreatedDate() == null) {
//                    log.info("账单不存在,caseId={}", amqueOutCollectionDetail.getCaseId());
                    amqueOutCollectionDetailService.updateStatus(amqueOutCollectionDetail.getId(), GenerateStatusEnum.STOP_BILL_NO_FOUND.getCode());
                } else {
//                    log.info("入催前已还清,caseId={}", amqueOutCollectionDetail.getCaseId());
                    amqueOutCollectionDetailService.updateStatus(amqueOutCollectionDetail.getId(), GenerateStatusEnum.STOP_PAY_OFF.getCode());
                }
                return;
            }
            TCustomerPhoneInfo tCustomerPhoneInfo = tCustomerPhoneInfoService.getByCustId(amqueOutCollectionDetail.getCustId());
            if (tCustomerPhoneInfo != null && StringUtils.isNotBlank(tCustomerPhoneInfo.getPhoneNumber())) {
                tCollectionPushData.setCustPhn(tCustomerPhoneInfo.getPhoneNumber());
            } else {
                if (customerResp != null) {
                    tCollectionPushData.setCustPhn(customerResp.getMobile());
                }
            }
            //联系人信息
            List<ContractInfoBo> linkInfoList = tCustContactLinkInfoMapper.selectOutsourceContractInfo(amqueOutCollectionDetail.getCustId());
            ContractInfoBo contractInfoBo = linkInfoList.stream()
                    .filter(each -> Objects.nonNull(each.getRelationship()) && StringUtils.isNoneBlank(each.getName(), each.getPhoneNumber()))
                    .findFirst()
                    .orElse(null);
            tCollectionPushData.setCttName(contractInfoBo != null ? contractInfoBo.getName() : tCustomer.getName());
            tCollectionPushData.setCttPhn(contractInfoBo != null ? contractInfoBo.getPhoneNumber() : tCollectionPushData.getCustPhn());
            tCollectionPushData.setRltCus(contractInfoBo != null ? String.valueOf(contractInfoBo.getRelationship()) : "");
            if (customerExceedInfo != null) {
                //罚滞总额
                tCollectionPushData.setTotalPenalty(customerExceedInfo.getLeftAmount());
                //逾期总额
                tCollectionPushData.setOverdueAmount(customerExceedInfo.getLeftAmount());
                //逾期天数
                if (customerExceedInfo.getLongestExceedDate() == null) {
                    tCollectionPushData.setOverdueDays(0);
                } else {
                    tCollectionPushData.setOverdueDays(DateUtils.daysOfTwo(new Date(), customerExceedInfo.getLongestExceedDate()));
                }
                tCollectionPushData.setMaxMNum(customerExceedInfo.getMaxMDate());
                tCollectionPushData.setTotalStage(customerExceedInfo.getTotalStage());
                tCollectionPushData.setOverdueStage(customerExceedInfo.getOverdueStage());
                if (outSupplierRouteDto.getActionType().equalsIgnoreCase(ActionTypeEnum.CUISHOU.getCode())) {
                    tCollectionPushData.setLongestExceedDate(customerExceedInfo.getLongestExceedDate());
                } else {
                    tCollectionPushData.setLongestExceedDate(customerExceedInfo.getMinRepaymentDate());
                }
                tCollectionPushData.setMinCreatedDate(customerExceedInfo.getMinCreatedDate());
                //客户身份证号码
                tCollectionPushData.setCustCertNo(DesensitizedUtils.desensitization(tCustomer.getCertCode()));
                if (customerExceedInfo != null && CollectionUtil.isNotEmpty(customerExceedInfo.getOrdersInfoList())) {
                    //填充银行卡信息
                    DefaultDebitCardResp defaultDebitCardResp = cardService.fetchDefaultDebitCard(customerExceedInfo.getOrdersInfoList().get(0));
                    if (defaultDebitCardResp != null) {
                        tCollectionPushData.setCustBankcardNo(defaultDebitCardResp.getCardNo());
                        tCollectionPushData.setCustBankcardName(defaultDebitCardResp.getCardBankName());
                    }
                }
                //信用分
                TCustomerInfoExt tCustomerInfoExt = tCustomerInfoExtService.getByCustId(amqueOutCollectionDetail.getCustId());
                if (tCustomerInfoExt != null) {
                    tCollectionPushData.setM3Sorce(new BigDecimal(tCustomerInfoExt.getM3Score()));
                }
                tCollectionPushData.setPushStatus(PushStatusEnum.INIT.getCode());
                tCollectionPushDataList.add(tCollectionPushData);
            }
//            log.info("tCollectionPushData={}", tCollectionPushData);
//            log.info("custNoMap.get(tCollectionPushData.getCustNo()={}", custNoMap.get(tCollectionPushData.getCustNo()));
            //用户维度
            if (custNoMap.get(tCollectionPushData.getCustNo() + tCollectionPushData.getQueueId()) == null) {
                if (customerResp != null && StringUtils.isNotBlank(customerResp.getUid())) {
                    TCollectionUserPushData tCollectionUserPushData = new TCollectionUserPushData();
                    BeanUtils.copyProperties(tCollectionPushData, tCollectionUserPushData);
                    if (outSupplierRouteDto.getActionType().equalsIgnoreCase(ActionTypeEnum.REMINDER.getCode())) {
                        if (outSupplierRouteDto.getTimeType().equalsIgnoreCase(TimeTypeEnum.TN.getCode())) {
                            customerExceedInfo = orderInfoService.getCustT7Info(customerResp.getUid());
                        } else if (outSupplierRouteDto.getTimeType().equalsIgnoreCase(TimeTypeEnum.T0.getCode())) {
                            customerExceedInfo = orderInfoService.getCustT0Info(customerResp.getUid());
                        }
                    } else if (outSupplierRouteDto.getActionType().equalsIgnoreCase(ActionTypeEnum.CUISHOU.getCode())) {
                        customerExceedInfo = orderInfoService.getCustomerExceedInfo(customerResp.getUid());
                    }
//                    log.info("customerExceedInfo={}", customerExceedInfo);
                    //填充订单信息
                    if (customerExceedInfo != null && customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                        if (customerExceedInfo.getMinCreatedDate() == null) {
//                            log.info("账单不存在,caseId={}", amqueOutCollectionDetail.getCaseId());
                            amqueOutCollectionDetailService.updateStatus(amqueOutCollectionDetail.getId(), GenerateStatusEnum.STOP_BILL_NO_FOUND.getCode());
                        } else {
//                            log.info("入催前已还清,caseId={}", amqueOutCollectionDetail.getCaseId());
                            amqueOutCollectionDetailService.updateStatus(amqueOutCollectionDetail.getId(), GenerateStatusEnum.STOP_PAY_OFF.getCode());
                        }
                        return;
                    }
                    if (customerExceedInfo != null) {
                        //罚滞总额
                        tCollectionUserPushData.setTotalPenalty(customerExceedInfo.getLeftAmount());
                        //逾期总额
                        tCollectionUserPushData.setOverdueAmount(customerExceedInfo.getLeftAmount());
                        //逾期天数
                        if (tCollectionUserPushData.getLongestExceedDate() == null) {
                            tCollectionUserPushData.setOverdueDays(0);
                        } else {
                            tCollectionUserPushData.setOverdueDays(DateUtils.daysOfTwo(new Date(), customerExceedInfo.getLongestExceedDate()));
                        }
                        tCollectionUserPushData.setMaxMNum(customerExceedInfo.getMaxMDate());
                        tCollectionUserPushData.setTotalStage(customerExceedInfo.getTotalStage());
                        tCollectionUserPushData.setOverdueStage(customerExceedInfo.getOverdueStage());
                        if (outSupplierRouteDto.getActionType().equalsIgnoreCase(ActionTypeEnum.CUISHOU.getCode())) {
                            tCollectionUserPushData.setLongestExceedDate(customerExceedInfo.getLongestExceedDate());
                        } else {
                            tCollectionUserPushData.setLongestExceedDate(customerExceedInfo.getMinRepaymentDate());
                        }
                        tCollectionUserPushData.setMinCreatedDate(customerExceedInfo.getMinCreatedDate());
                        tCollectionUserPushDataList.add(tCollectionUserPushData);
                        custNoMap.put(tCollectionPushData.getCustNo() + tCollectionPushData.getQueueId(), tCollectionPushData.getCustNo() + tCollectionPushData.getQueueId());
                    }
                }
            }
            ids.add(amqueOutCollectionDetail.getId());
        } catch (Exception e) {
            try {
                amqueOutCollectionDetailService.updateStatus(amqueOutCollectionDetail.getId(), GenerateStatusEnum.EXCEPTION.getCode());
            } catch (Exception ex) {
                log.error("委外催收重构数据生成error:{}", ex);
            }

            log.error("委外催收重构数据生成error:{}", e);
        } finally {
            countDownLatch.countDown();
        }

    }

    /**
     * 更催/停催
     *
     * @param uid
     */
    public void updateOrStop(String uid) {
        try {
            if (StringUtils.isBlank(uid)) {
                log.info("无效的参数");
                return;
            }
            this.updateOrStopPushData(uid);
            this.updateOrStopUserPushData(uid);
        } catch (Exception e) {
            log.error("异常:{}", e);
        }
    }

    private void updateOrStopPushData(String uid) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String enterDateNum = sdf.format(new Date());
        //根据uid查询入催数据
        List<TCollectionPushData> tCollectionPushDataList = tCollectionPushDataService.queryByUidBussAction(uid, BussActionEnum.ENTER.getCode(), enterDateNum);
        if (CollectionUtil.isEmpty(tCollectionPushDataList)) {
//            log.info("uid={},的入催数据不存在", uid);
            return;
        }
        for (TCollectionPushData tCollectionPushData : tCollectionPushDataList) {
            log.info("入催原始数据={}", tCollectionPushData);
            //查询订单的还款数据
            String[] supplierConf = tCollectionPushData.getSupplierCode().split("_");
//            log.info("supplierConf={},{}，{}，{}", tCollectionPushData.getSupplierCode(), supplierConf[0], supplierConf[1], supplierConf[2]);
            CustomerExceedInfo customerExceedInfo = null;
            if (supplierConf[1].equalsIgnoreCase(ActionTypeEnum.REMINDER.getCode())) {
                if (supplierConf[2].equalsIgnoreCase(TimeTypeEnum.TN.getCode())) {
                    customerExceedInfo = orderInfoService.getCusTnRepInfoNoPayoff(tCollectionPushData.getOrderNo());
                } else if (supplierConf[2].equalsIgnoreCase(TimeTypeEnum.T0.getCode())) {
                    customerExceedInfo = orderInfoService.getCusCurDayRepInfo(tCollectionPushData.getOrderNo());
                }
            } else if (supplierConf[1].equalsIgnoreCase(ActionTypeEnum.CUISHOU.getCode())) {
                customerExceedInfo = orderInfoService.getColOrderRepInfo(tCollectionPushData.getOrderNo());
            }
            if (customerExceedInfo == null) {
//                log.info("催收数据不存在={}", uid);
                continue;
            }
            if (customerExceedInfo != null && customerExceedInfo.getMinCreatedDate() == null) {
//                log.info("账单不存在={}", tCollectionPushData.getOrderNo());
            }
            TCollectionPushData outTCollectionPushData = new TCollectionPushData();
            BeanUtils.copyProperties(tCollectionPushData, outTCollectionPushData);
            if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                outTCollectionPushData.setBussAction(BussActionEnum.GETOUT.getCode());
//                log.info("订单={}，已还清,出催.", tCollectionPushData.getOrderNo());
            } else {
                outTCollectionPushData.setBussAction(BussActionEnum.UPDATE.getCode());
//                log.info("订单={}，未还清,更催.", tCollectionPushData.getOrderNo());
            }
            outTCollectionPushData.setTotalPenalty(customerExceedInfo.getLeftAmount());
            outTCollectionPushData.setOverdueAmount(customerExceedInfo.getLeftAmount());
            outTCollectionPushData.setPushStatus(PushStatusEnum.INIT.getCode());
            outTCollectionPushData.setCreatedAt(new Date());
            outTCollectionPushData.setUpdatedAt(new Date());
            TCollectionPushData temp = tCollectionPushDataService.insertOrUpdate(outTCollectionPushData);
            try {
//                log.info("outTCollectionPushData={}", temp);
                if (temp != null && outTCollectionPushData.getSupplierCode().contains("woyang")) {
                    woYangUpdatePushProducer.sendMsg(temp);
                }
            } catch (Exception e) {
                log.warn("发送消息失败,{}", e);
            }
        }
    }

    private void updateOrStopUserPushData(String uid) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String enterDateNum = sdf.format(new Date());
        //根据uid查询入催数据
        List<TCollectionUserPushData> tCollectionUserPushDataList = tCollectionUserPushDataService.queryByUidBussAction(uid, BussActionEnum.ENTER.getCode(), enterDateNum);
        if (CollectionUtil.isEmpty(tCollectionUserPushDataList)) {
//            log.info("updateOrStopUserPushData uid={},的入催数据不存在", uid);
            return;
        }
        for(TCollectionUserPushData tCollectionUserPushData: tCollectionUserPushDataList) {
            if (StringUtils.isNotBlank(tCollectionUserPushData.getUid())) {
                CustomerExceedInfo customerExceedInfo = null;
                String[] supplierConf = tCollectionUserPushData.getSupplierCode().split("_");
                log.info("userpush ={},{},{}", supplierConf[0], supplierConf[1], supplierConf[2]);
                //查询订单的还款数据
                if (supplierConf[1].equalsIgnoreCase(ActionTypeEnum.REMINDER.getCode())) {
                    if (supplierConf[2].equalsIgnoreCase(TimeTypeEnum.TN.getCode())) {
                        customerExceedInfo = orderInfoService.getCustT7Info(uid);
                    } else if (supplierConf[2].equalsIgnoreCase(TimeTypeEnum.T0.getCode())) {
                        customerExceedInfo = orderInfoService.getCustT0Info(uid);
                    }
                } else if (supplierConf[1].equalsIgnoreCase(ActionTypeEnum.CUISHOU.getCode())) {
                    customerExceedInfo = orderInfoService.getCustomerExceedInfo(uid);
                }
                if (customerExceedInfo == null) {
//                    log.info(" updateOrStopUserPushData 用户催收数据不存在!uid={}", uid);
                    return;
                }
                if (customerExceedInfo != null && customerExceedInfo.getMinCreatedDate() == null) {
//                    log.info(" updateOrStopUserPushData 用户订单不存在 !uid={}", uid);
                    return;
                }
                TCollectionUserPushData outTCollectionUserPushData = new TCollectionUserPushData();
                BeanUtils.copyProperties(tCollectionUserPushData, outTCollectionUserPushData);
                if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                    outTCollectionUserPushData.setBussAction(BussActionEnum.GETOUT.getCode());
//                    log.info("updateOrStopUserPushData 用户={}，已还清,出催.", uid);
                } else {
                    outTCollectionUserPushData.setBussAction(BussActionEnum.UPDATE.getCode());
//                    log.info("updateOrStopUserPushData 用户={}，未还清,更催.", uid);
                }
                outTCollectionUserPushData.setTotalPenalty(customerExceedInfo.getLeftAmount());
                outTCollectionUserPushData.setOverdueAmount(customerExceedInfo.getLeftAmount());
                outTCollectionUserPushData.setPushStatus(PushStatusEnum.INIT.getCode());
                outTCollectionUserPushData.setCreatedAt(new Date());
                outTCollectionUserPushData.setUpdatedAt(new Date());
                tCollectionUserPushDataService.insertOrUpdate(outTCollectionUserPushData);
            }
        }
    }

    /**
     * 停催/恢复
     */
    public void stopOrContinueByUid(String uid, Boolean isStop) {
        //根据uid查询入催的供应商
        TCollectionPushData tCollectionPushData = tCollectionPushDataService.getLastestData(uid);
        if (tCollectionPushData != null) {
            tCollectionPushData.getSupplierCode();
            //TODO 直接调用供应商接口
        }
    }

    /**
     * 停催/恢复
     */
    public void stopOrContinueByBatNo(String batNo, Boolean isStop) {
        //根据批次号查询所有的入催供应商
        List<String> supplierCodeList = tCollectionPushDataService.queryAllSupplier(batNo);
        if (CollectionUtil.isNotEmpty(supplierCodeList)) {
            for (String supplierCode : supplierCodeList) {
                //TODO 直接调用供应商接口
            }
        }
    }

}
