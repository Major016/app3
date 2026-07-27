package cn.caijiajia.collection.service.pipeline.c2o.outsource;

import cn.caijiajia.collection.amque.domain.*;
import cn.caijiajia.collection.amque.mapper.*;
import cn.caijiajia.collection.bo.CustomerExceedInfo;
import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
import cn.caijiajia.collection.bo.outsource.ContractInfoBo;
import cn.caijiajia.collection.collectionengine.domain.CollectionCaseInfo;
import cn.caijiajia.collection.collectionengine.mapper.CollectionCaseInfoMapper;
import cn.caijiajia.collection.common.constant.Col2OutsourceTaskStatusEnum;
import cn.caijiajia.collection.common.constant.CollectionTaskBatchStatusEnum;
import cn.caijiajia.collection.common.constant.DistributedLockConstant;
import cn.caijiajia.collection.common.req.woyang.RepayRecordReq;
import cn.caijiajia.collection.common.resp.woyang.RepayRecordResp;
import cn.caijiajia.collection.configuration.C2OParamConf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.OutSourceParamConf;
import cn.caijiajia.collection.datahub.domain.AdsAppCollectPushOrderInfoDfExample;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectPushOrderInfoDfMapper;
import cn.caijiajia.collection.delegator.CardengineFeignDelegator;
import cn.caijiajia.collection.delegator.FeignClientDelegator;
import cn.caijiajia.collection.delegator.LoanDelegator;
import cn.caijiajia.collection.delegator.WoYangDelegator;
import cn.caijiajia.collection.domain.ColOutsourceTask;
import cn.caijiajia.collection.domain.ColOutsourceTaskExample;
import cn.caijiajia.collection.domain.ColOutsourceTaskMock;
import cn.caijiajia.collection.mapper.ColOutsourceTaskMapper;
import cn.caijiajia.collection.service.ColMockService;
import cn.caijiajia.collection.service.OrderInfoService;
import cn.caijiajia.collection.service.PersonService;
import cn.caijiajia.collection.service.batch.TCollectionTaskService;
import cn.caijiajia.collection.util.AESUtils;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.DesensitizedUtils;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.util.DateUtil.now;

/**
 *
 * @author changyong
 * @date 2019/7/1 | 7:33 PM
 *
 * @Description
 */
@Component
@Slf4j
public class WoYangTaskHandleM6 extends AbstractOutSourceHandle {

    @Autowired
    private Configs configs;

    @Autowired
    TCollectionTaskService tCollectionTaskService;

    @Autowired
    private ColOutsourceTaskMapper colOutsourceTaskMapper;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private TCustomerMapper tCustomerMapper;

    @Autowired
    private TCustomerInfoExtMapper tCustomerInfoExtMapper;

    @Autowired
    private TCustomerPhoneInfoMapper tCustomerPhoneInfoMapper;

    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private LoanDelegator loanFeignDelegator;

    @Autowired
    private TCollectionCaseMapper tCollectionCaseMapper;

    @Autowired
    private WoYangDelegator woYangDelegator;

    @Autowired
    private CardengineFeignDelegator cardengineFeignDelegator;

    @Autowired
    private ColMockService colMockService;

    @Autowired
    private TCustContactLinkInfoMapper tCustContactLinkInfoMapper;
    @Autowired
    private AdsAppCollectPushOrderInfoDfMapper adsAppCollectPushOrderInfoDfMapper;
    @Autowired
    private CollectionCaseInfoMapper collectionCaseInfoMapper;

    @Autowired
    private PersonService personService;

    @Override
    public int countC2OTask(C2OTaskBatchBo taskBo, C2OParamConf.OutSourceConf outSourceConf) {
        int count = 0;
        if(taskBo.getCaseSource().equals("ares")){
            //先查到当天要推的所有客户号
            List<String> list = collectionCaseInfoMapper.queryC2OTaskCusByDate(DateUtils.getTimeAtStartOfDay(now()),
                    DateUtils.getTimeAtEndOfDay(now()), taskBo.getRuleCodes());
            AdsAppCollectPushOrderInfoDfExample example = new AdsAppCollectPushOrderInfoDfExample();
            example.createCriteria().andRcdTimBetween(DateUtils.getTimeAtStartOfDay(now()), DateUtils.getTimeAtEndOfDay(now())).andCustomerNoIn(list);
            count = adsAppCollectPushOrderInfoDfMapper.countByExample(example);
        }
        if(taskBo.getCaseSource().equals("amque")){
            count =tCollectionTaskService.countC2OTaskOnOrder(outSourceConf.getQueueId());
        }

        return count;
    }

    @Override
    public String getBatchNo(C2OTaskBatchBo taskBatchBo) {
        return taskBatchBo.getOutSourceId() + "_" + new DateTime(new Date()).toString(DateUtils.YMD);
    }

    @Override
    public void saveTaskForCollection(TCollectionTask data, C2OTaskBatchBo param) {

        //redis锁
        String key = DistributedLockConstant.C2O_SAVE_TASK_LOCK + data.getCaseId();

        try {
            //开启锁，防止重复入库
            distributedLock.lock(key);
            //1、查询客户信息
            ColOutsourceTask batch = buildColOutsourceTaskInfo(data);

            //查询数据库是否存已经存储了该数据
            //collection.collection_task_batch中的t_collection_task_id为amque.t_collection_task中的id
            // 需要按客户催收，把订单按照cus_no合并了，这里需要去重
            ColOutsourceTaskExample example = new ColOutsourceTaskExample();
            example.createCriteria()
                    .andCaseIdEqualTo(batch.getCaseId())
                    .andBatchNoEqualTo(param.getBatchNo());
            List<ColOutsourceTask> colOutsourceTaskList = colOutsourceTaskMapper.selectByExample(example);

            //不存在则入库
            if (CollectionUtils.isEmpty(colOutsourceTaskList)) {
                batch.setBatchNo(param.getBatchNo());
                batch.setOutsourceId(param.getOutSourceId());
                colOutsourceTaskMapper.insertSelective(batch);
            }
        } catch (Exception e) {
            log.warn("外包[沃央]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
        } finally {
            //释放锁
            distributedLock.unlock(key);
        }
    }

    @Override
    public void saveDataToCollection(CollectionCaseInfo collectionCaseInfo, C2OTaskBatchBo param) {
        //redis锁
        String key = DistributedLockConstant.C2O_SAVE_TASK_LOCK + collectionCaseInfo.getCaseId();

        try {
            //开启锁，防止重复入库
            distributedLock.lock(key);
            //1、查询客户信息
            ColOutsourceTask batch = buildAresColOutsourceTaskInfo(collectionCaseInfo);

            //查询数据库是否存已经存储了该数据
            //collection.collection_task_batch中的t_collection_task_id为amque.t_collection_task中的id
            // 需要按客户催收，把订单按照cus_no合并了，这里需要去重
            ColOutsourceTaskExample example = new ColOutsourceTaskExample();
            example.createCriteria()
                    .andCaseIdEqualTo(batch.getCaseId())
                    .andBatchNoEqualTo(param.getBatchNo());
            List<ColOutsourceTask> colOutsourceTaskList = colOutsourceTaskMapper.selectByExample(example);

            //不存在则入库
            if (CollectionUtils.isEmpty(colOutsourceTaskList)) {
                batch.setBatchNo(param.getBatchNo());
                batch.setOutsourceId(param.getOutSourceId());
                colOutsourceTaskMapper.insertSelective(batch);
            }
        } catch (Exception e) {
            log.warn("外包[沃央]推送-amq2col数据异常：{}", JSONObject.toJSONString(collectionCaseInfo), e);
        } finally {
            //释放锁
            distributedLock.unlock(key);
        }
    }

    private ColOutsourceTask buildAresColOutsourceTaskInfo(CollectionCaseInfo data) {
        ColOutsourceTask batch = new ColOutsourceTask();

        batch.setOrderNo(data.getCaseId());

        batch.setCaseId(data.getId());
        batch.setCustId(data.getId());
        batch.setCusNo(data.getCustomerNo());

        //身份证保证同一个custId是一个，所以查询原来是否分派，分派即使用以前的，没有就新生成
        ColOutsourceTaskExample example = new ColOutsourceTaskExample();
        example.createCriteria().andCusNoEqualTo(data.getCustomerNo()).andCertCodeIsNotNull();
        List<ColOutsourceTask> collectionTaskBatches = colOutsourceTaskMapper.selectByExample(example);
        if (collectionTaskBatches != null && collectionTaskBatches.size() > 0) {
            batch.setCertCode(collectionTaskBatches.get(0).getCertCode());
        } else {
            CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(data.getCustomerNo());
            if(customerResp != null ){
                // 查询用户基本信息
                List<UserApplyInfoResp> userInfoList = FeignClientDelegator.doDelegate(
                        () -> personService.getUserApplyInfo(UserApplyInfoReq.builder().uid(customerResp.getUid()).build()),
                        "根据uid查询用户申请信息",
                        "collection:getUserApplyInfo:connectTimeout",
                        "collection:getUserApplyInfo:readTimeout");
                if (CollectionUtils.isNotEmpty(userInfoList)) {
                    UserApplyInfoResp userApplyInfoResp = userInfoList.get(0);
                    batch.setCertCode(DesensitizedUtils.desensitization(userApplyInfoResp.getIdentificationNo()));
                }
            }
        }


        try {
            CustomerExceedInfo customerExceedInfo = orderInfoService.getColOrderRepInfo(data.getCaseId());
            if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                batch.setEndDate(new Date());
            } else {
                batch.setStatus(Col2OutsourceTaskStatusEnum.INIT.name());
            }
//            batch.setTemplateId(data.getTemplateId());
            batch.setExceedDate(customerExceedInfo.getLongestExceedDate());
            batch.setRepAmt(customerExceedInfo.getLeftAmount());

            //取 欠款金额 为预期总额
            batch.setOverdueAmount(customerExceedInfo.getLeftAmount());
            try {
                batch.setOverdueDates(DateUtils.daysOfTwo(new Date(), customerExceedInfo.getLongestExceedDate()));
            } catch (Exception e) {
                batch.setOverdueDates(1);
            }
        } catch (Exception e) {
            log.warn("外包[沃泱]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
            batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_EXCEPTION.name());
            batch.setEndDate(new Date());
        }
        return batch;
    }

    private ColOutsourceTask buildColOutsourceTaskInfo(TCollectionTask data) {
        ColOutsourceTask batch = new ColOutsourceTask();

        TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(data.getCustId());

        TCollectionCase tCollectionCase = tCollectionCaseMapper.selectByPrimaryKey(data.getCaseId());
        Preconditions.checkArgument(tCollectionCase != null
                , "tCollectionCase信息为空：" + JSONObject.toJSONString(data));
        batch.setOrderNo(tCollectionCase.getCaseCode());

        batch.settCollectionTaskId(data.getId());
        batch.setCaseId(data.getCaseId());
        batch.setCustId(data.getCustId());
        batch.setCusNo(tCustomer.getCustomerCode());

        //身份证保证同一个custId是一个，所以查询原来是否分派，分派即使用以前的，没有就新生成
        ColOutsourceTaskExample example = new ColOutsourceTaskExample();
        example.createCriteria().andCustIdEqualTo(data.getCustId()).andCertCodeIsNotNull();
        List<ColOutsourceTask> collectionTaskBatches = colOutsourceTaskMapper.selectByExample(example);
        if (collectionTaskBatches != null && collectionTaskBatches.size() > 0) {
            batch.setCertCode(collectionTaskBatches.get(0).getCertCode());
        } else {
            batch.setCertCode(DesensitizedUtils.desensitization(tCustomer.getCertCode()));
        }

        try {
            CustomerExceedInfo customerExceedInfo = orderInfoService.getColOrderRepInfo(tCollectionCase.getCaseCode());
            if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                batch.setEndDate(new Date());
            } else {
                batch.setStatus(Col2OutsourceTaskStatusEnum.INIT.name());
            }
            batch.setTemplateId(data.getTemplateId());
            batch.setExceedDate(customerExceedInfo.getLongestExceedDate());
            batch.setRepAmt(customerExceedInfo.getLeftAmount());

            //取 欠款金额 为预期总额
            batch.setOverdueAmount(customerExceedInfo.getLeftAmount());
            try {
                batch.setOverdueDates(DateUtils.daysOfTwo(new Date(), customerExceedInfo.getLongestExceedDate()));
            } catch (Exception e) {
                batch.setOverdueDates(1);
            }
        } catch (Exception e) {
            log.warn("外包[沃泱]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
            batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_EXCEPTION.name());
            batch.setEndDate(new Date());
        }
        return batch;
    }

    @Override
    public void uploadData(List<ColOutsourceTask> data, C2OTaskBatchBo taskBatchBo) {
        C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
        if (CollectionUtils.isNotEmpty(data)) {//有在init的数据，就上传
            // 1、生成cust文件
            StringBuffer custSb = new StringBuffer();
            // 1、生成acct文件
            StringBuffer acctSb = new StringBuffer();

            // 埋点日志，做重构迁移推送数据对比
            Map<String, String> oldMock = Maps.newHashMap();

            // 异常订单
            List<Long> errorIds = Lists.newArrayList();
            // 推送期间还款了，就停止推送
            List<Long> paymentIds = Lists.newArrayList();
            List<Long> successIds = Lists.newArrayList();

            for (ColOutsourceTask a : data) {
                try {
                    // 1、生成cust文件
                    StringBuffer custSbTmp = new StringBuffer();
                    // 1、生成acct文件
                    StringBuffer acctSbTmp = new StringBuffer();
                    TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(a.getCustId());

//                    Condition<TCustomerInfoExt> tCustomerInfoExtCondition = new Condition<>(TCustomerInfoExt.class);
//                    tCustomerInfoExtCondition.and().andEqual(TCustomerInfoExt::getCustId, a.getCustId());
//                    Hints tCustomerInfoExtHints = new Hints();
//                    tCustomerInfoExtHints.ignoreNullValue(true).setSelectPropertyName("m3Score");
//                    PageHelper.startPage(1, 10, false);
//                    List<TCustomerInfoExt> columnByCondition = tCustomerInfoExtMapper.findColumnByCondition(tCustomerInfoExtCondition, tCustomerInfoExtHints);
                    TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
                    tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(a.getCustId());
                    PageHelper.startPage(1, 10, false);
                    List<TCustomerInfoExt> columnByCondition = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);

                    int cardScore = 0;
                    if (CollectionUtils.isNotEmpty(columnByCondition)) {
                        try {
                            cardScore = columnByCondition.get(0).getM3Score().intValue();
                        } catch (Exception e) {
                        }
                    }

                    //客户电话信息 is_cell_phone="Y"and is_default="Y" and is_available="Y"and is_deleted='N'
                    TCustomerPhoneInfoExample example = new TCustomerPhoneInfoExample();
                    example.createCriteria()
                            .andCustIdEqualTo(a.getCustId())
                            .andIsCellPhoneEqualTo("Y")
                            .andIsDefaultEqualTo("Y")
                            .andIsAvailableEqualTo("Y")
                            .andIsDeletedEqualTo("N");
                    List<TCustomerPhoneInfo> tCustomerPhoneInfoList = tCustomerPhoneInfoMapper.selectByExample(example);
                    String mobile = null;
                    if (CollectionUtils.isNotEmpty(tCustomerPhoneInfoList)) {
                        mobile = tCustomerPhoneInfoList.get(0).getPhoneNumber();
                    } else {
                        CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(a.getCusNo());
                        mobile = customerResp.getMobile();
                    }

                    CustomerExceedInfo customerExceedInfo = orderInfoService.getColOrderRepInfo(a.getOrderNo());

                    // 说明过程中已经还款
                    if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                        paymentIds.add(a.getId());
                        continue;
                    }
                    custSbTmp.append("huanbei|");
                    custSbTmp.append(a.getCusNo());
                    custSbTmp.append("|");
                    custSbTmp.append(mobile);
                    custSbTmp.append("|");
                    custSbTmp.append(tCustomer.getName());
                    custSbTmp.append("|");
                    if (tCustomer.getGender() != null) {
                        if (tCustomer.getGender() == 527) {
                            custSbTmp.append("1");
                        } else if (tCustomer.getGender() == 528) {
                            custSbTmp.append("2");
                        } else {
                            custSbTmp.append("");
                        }
                    }
                    custSbTmp.append("|");
                    // 信用分
                    custSbTmp.append(cardScore);
                    custSbTmp.append("|");
                    custSbTmp.append(customerExceedInfo.getMaxMDate() > 4 ? 4 : customerExceedInfo.getMaxMDate());
                    custSbTmp.append("|");
                    custSbTmp.append(outSourceConf.getGroupId());
                    // 是否推送联系人
                    if (outSourceConf.isUploadConcatName()) {
                        // 只查询第一联系人，530为第一联系人，传给沃泱第一联系人为2
                        List<ContractInfoBo> ContractInfoBos = tCustContactLinkInfoMapper.selectOutsourceContractInfo(a.getCustId());
                        Optional<ContractInfoBo> contractInfoBo = ContractInfoBos.stream()
                                .filter(element -> Objects.nonNull(element.getRelationship()) && StringUtils.isNoneBlank(element.getName(), element.getPhoneNumber()))
                                .filter(element -> element.getRelationship() == 530L)
                                .findFirst();
                        // 联系人为空，取用户手机号，联系人不为空，取第一联系人，
                        String contactPhone = contractInfoBo.isPresent() ? contractInfoBo.get().getPhoneNumber() : mobile;
                        String contactRelation = contractInfoBo.isPresent() ? "2" : "1";
                        custSbTmp.append("|");
                        custSbTmp.append(contactRelation);
                        custSbTmp.append("|");
                        custSbTmp.append(contactPhone);
                    }else{
                        custSbTmp.append("|");
                        custSbTmp.append("|");
                    }
                    custSbTmp.append("\r\n");

                    OrdersInfo ordersInfo = customerExceedInfo.getOrdersInfoList().get(0);
//                    Map<String,String> defaultDebitCardReq = Maps.newHashMap();
//                    defaultDebitCardReq.put("systemNo", "HB");
//                    if (EnumUtils.isValidEnum(BizTypeCode.class, ordersInfo.getBusinessType())) {
//                        defaultDebitCardReq.put("bizType", ordersInfo.getBusinessType());
//                    } else {
//                        defaultDebitCardReq.put("bizType", BizTypeCode.BALANCE_TRANSFER.name());
//                    }
//                    defaultDebitCardReq.put("uid", ordersInfo.getUid());
//                    defaultDebitCardReq.put("requestSource", "collection");
//                    defaultDebitCardReq.put("assetBank", ordersInfo.getBank());
//                    DefaultDebitCardResp defaultDebitCardResp = cardengineFeignDelegator.fetchDefaultDebitCard(defaultDebitCardReq);
                    acctSbTmp.append("huanbei|");
                    acctSbTmp.append(a.getCusNo());
                    acctSbTmp.append("|");
                    acctSbTmp.append(a.getOrderNo());
                    acctSbTmp.append("|");
                    acctSbTmp.append(customerExceedInfo.getLeftAmount().multiply(new BigDecimal(100)).longValue());
                    acctSbTmp.append("|");
                    acctSbTmp.append(a.getOverdueDates());
                    acctSbTmp.append("|");
                    // 存款卡尾号
//                    try {
//                        acctSbTmp.append(defaultDebitCardResp != null ? defaultDebitCardResp.getCardNo().substring(defaultDebitCardResp.getCardNo().length() - 4) : "");
//                    } catch (Exception e) {
//                        log.warn("获取银行卡号异常：{}", JSONObject.toJSONString(defaultDebitCardResp));
//                    }
                    acctSbTmp.append("|");
                    // 存款银行
//                    acctSbTmp.append(defaultDebitCardResp != null ? defaultDebitCardResp.getCardBankName() : "");
                    acctSbTmp.append("|");
                    // 待还期数
                    acctSbTmp.append(customerExceedInfo.getOverdueStage());
                    acctSbTmp.append("|");
                    // 总期数
                    acctSbTmp.append(customerExceedInfo.getTotalStage());
                    acctSbTmp.append("|");
                    // 是否委案结束
                    acctSbTmp.append("");
                    acctSbTmp.append("\r\n");

                    custSb.append(custSbTmp);
                    acctSb.append(acctSbTmp);
                    successIds.add(a.getId());

                    try {
                        oldMock.put(a.getCusNo(), custSbTmp.toString()+acctSbTmp.toString());
                    }catch (Exception e) {
                        log.warn("旧沃泱埋点日志记录异常：{}", JSON.toJSONString(a), e);
                    }
                } catch (Exception e) {
                    errorIds.add(a.getId());
                    log.warn("上传数据到沃央，组装文件异常：{}", JSONObject.toJSONString(a) ,e);
                }
            }

            if (StringUtils.isNotEmpty(custSb.toString())) {
                String contentCust = custSb.toString();
                String contentAcct = acctSb.toString();

                OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("woyang_ai");
                if(outSourceParamConf.isWoyangEncodeOpening()){
                    String woyangEncodeRules = outSourceParamConf.getWoyangEncodeRules();
                    if(StringUtils.isBlank(woyangEncodeRules)){
                        log.error("加密woyang文件异常，woyangEncodeRules为空");
                    }
                    contentCust = AESUtils.AESEncode(custSb.toString(),woyangEncodeRules);
                    contentAcct = AESUtils.AESEncode(acctSb.toString(),woyangEncodeRules);
                    log.info("WoYangTaskHandleM6加密文件完成");

                }
                String fileNameDate = DateUtils.convert2Str(new Date(), "yyyyMMddHHmmss");
                String fileFolderDate = DateUtils.convert2Str(new Date(), "yyyyMMdd");
                String custFileName = "huanbei-" + fileNameDate + "M6-cust.txt";
                String custFileEndName = "huanbei-" + fileNameDate + "M6-cust.end";
                String acctFileName = "huanbei-" + fileNameDate + "M6-acct.txt";
                String acctFileEndName = "huanbei-" + fileNameDate + "M6-acct.end";

                try {
                    woYangDelegator.uploadFile(new ByteArrayInputStream(contentCust.getBytes("UTF-8")), fileFolderDate, custFileName);
                    woYangDelegator.uploadFile(new ByteArrayInputStream(contentAcct.getBytes("UTF-8")), fileFolderDate, acctFileName);
                    woYangDelegator.uploadFile(new ByteArrayInputStream("end".getBytes("UTF-8")), fileFolderDate, custFileEndName);
                    woYangDelegator.uploadFile(new ByteArrayInputStream("end".getBytes("UTF-8")), fileFolderDate, acctFileEndName);

                    for (ColOutsourceTask a : data) {
                        //更新批次状态
                        ColOutsourceTask temp = new ColOutsourceTask();
                        temp.setId(a.getId());
                        if (errorIds.contains(a.getId())) {
                            temp.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                            temp.setEndDate(new Date());
                        } else if(paymentIds.contains(a.getId())) {
                            temp.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                            temp.setEndDate(new Date());
                        } else if (successIds.contains(a.getId())){
                            temp.setStatus(CollectionTaskBatchStatusEnum.UPLOADED.name());
                            temp.setUploadAt(new Date());
                        }

                        colOutsourceTaskMapper.updateByPrimaryKeySelective(temp);
                    }
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }

            }

            // 只有还款客户数据异常的+已经还款了的=处理批次，就做不推送更新，否则在上边ftp做推送完成做upload状态
            if ((errorIds.size() + paymentIds.size()) == data.size()) {
                for (ColOutsourceTask a : data) {
                    //更新批次状态
                    ColOutsourceTask temp = new ColOutsourceTask();
                    temp.setId(a.getId());
                    if (errorIds.contains(a.getId())) {
                        temp.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                        temp.setEndDate(new Date());
                    } else if(paymentIds.contains(a.getId())) {
                        temp.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                        temp.setEndDate(new Date());
                    }

                    temp.setUploadAt(new Date());
                    colOutsourceTaskMapper.updateByPrimaryKeySelective(temp);
                }
            }

            try {
                List<ColOutsourceTaskMock> colOutsourceTaskMockList = Lists.newArrayList();
                Iterator<String> custKey = oldMock.keySet().iterator();
                while (custKey.hasNext()) {
                    String custId = custKey.next();
                    ColOutsourceTaskMock colOutsourceTaskMock = new ColOutsourceTaskMock();
                    colOutsourceTaskMock.setAcctUid(custId);
                    colOutsourceTaskMock.setSourceId("WOYANG");
                    colOutsourceTaskMock.setType("old");
                    colOutsourceTaskMock.setUploadJson(oldMock.get(custId));
                    colOutsourceTaskMock.setEnterNumDate(Long.parseLong(DateUtils.convert2Str(new Date())));
                    colOutsourceTaskMockList.add(colOutsourceTaskMock);
                }
                colMockService.saveMockData(colOutsourceTaskMockList);
            } catch (Exception e) {
                log.warn("保存沃泱埋点日志异常：", e);
            }

        }
    }

    @Override
    public void uploadAresData(List<ColOutsourceTask> data, C2OTaskBatchBo taskBatchBo) {
        C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
        if (CollectionUtils.isNotEmpty(data)) {//有在init的数据，就上传
            // 1、生成cust文件
            StringBuffer custSb = new StringBuffer();
            // 1、生成acct文件
            StringBuffer acctSb = new StringBuffer();

            // 埋点日志，做重构迁移推送数据对比
            Map<String, String> oldMock = Maps.newHashMap();

            // 异常订单
            List<Long> errorIds = Lists.newArrayList();
            // 推送期间还款了，就停止推送
            List<Long> paymentIds = Lists.newArrayList();
            List<Long> successIds = Lists.newArrayList();

            for (ColOutsourceTask a : data) {
                try {
                    // 1、生成cust文件
                    StringBuffer custSbTmp = new StringBuffer();
                    // 1、生成acct文件
                    StringBuffer acctSbTmp = new StringBuffer();
                    int cardScore = 0;
                    CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(a.getCusNo());
                    String mobile = customerResp.getMobile();


                    CustomerExceedInfo customerExceedInfo = orderInfoService.getColOrderRepInfo(a.getOrderNo());

                    // 说明过程中已经还款
                    if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                        paymentIds.add(a.getId());
                        continue;
                    }
                    custSbTmp.append("huanbei|");
                    custSbTmp.append(a.getCusNo());
                    custSbTmp.append("|");
                    custSbTmp.append(mobile);
                    custSbTmp.append("|");
                    custSbTmp.append(customerResp.getName());
                    custSbTmp.append("|");
                    UserApplyInfoReq userApplyInfoReq = UserApplyInfoReq.builder().uid(customerResp.getUid()).build();
                    List<UserApplyInfoResp> userApplyInfoResps = personService.getUserApplyInfo(userApplyInfoReq);
                    custSbTmp.append((StringUtils.equalsIgnoreCase(userApplyInfoResps.get(0).getSex(),"男")) ? "1" : "2");
                    custSbTmp.append("|");
                    // 信用分
                    custSbTmp.append(cardScore);
                    custSbTmp.append("|");
                    custSbTmp.append(customerExceedInfo.getMaxMDate() > 4 ? 4 : customerExceedInfo.getMaxMDate());
                    custSbTmp.append("|");
                    custSbTmp.append(outSourceConf.getGroupId());
                    // 是否推送联系人
                    if (outSourceConf.isUploadConcatName()) {
                        // 只查询第一联系人，530为第一联系人，传给沃泱第一联系人为2
                        List<ContractInfoBo> ContractInfoBos = tCustContactLinkInfoMapper.selectOutsourceContractInfo(a.getCustId());
                        Optional<ContractInfoBo> contractInfoBo = ContractInfoBos.stream()
                                .filter(element -> Objects.nonNull(element.getRelationship()) && StringUtils.isNoneBlank(element.getName(), element.getPhoneNumber()))
                                .filter(element -> element.getRelationship() == 530L)
                                .findFirst();
                        // 联系人为空，取用户手机号，联系人不为空，取第一联系人，
                        String contactPhone = contractInfoBo.isPresent() ? contractInfoBo.get().getPhoneNumber() : mobile;
                        String contactRelation = contractInfoBo.isPresent() ? "2" : "1";
                        custSbTmp.append("|");
                        custSbTmp.append(contactRelation);
                        custSbTmp.append("|");
                        custSbTmp.append(contactPhone);
                    }else{
                        custSbTmp.append("|");
                        custSbTmp.append("|");
                    }
                    custSbTmp.append("\r\n");

                    OrdersInfo ordersInfo = customerExceedInfo.getOrdersInfoList().get(0);
//                    Map<String, String> defaultDebitCardReq = Maps.newHashMap();
//                    defaultDebitCardReq.put("systemNo", "HB");
//                    if (EnumUtils.isValidEnum(BizTypeCode.class, ordersInfo.getBusinessType())) {
//                        defaultDebitCardReq.put("bizType", ordersInfo.getBusinessType());
//                    } else {
//                        defaultDebitCardReq.put("bizType", BizTypeCode.BALANCE_TRANSFER.name());
//                    }
//                    defaultDebitCardReq.put("uid", ordersInfo.getUid());
//                    defaultDebitCardReq.put("requestSource", "collection");
//                    defaultDebitCardReq.put("assetBank", ordersInfo.getBank());
//                    DefaultDebitCardResp defaultDebitCardResp = cardengineFeignDelegator.fetchDefaultDebitCard(defaultDebitCardReq);
                    acctSbTmp.append("huanbei|");
                    acctSbTmp.append(a.getCusNo());
                    acctSbTmp.append("|");
                    acctSbTmp.append(a.getOrderNo());
                    acctSbTmp.append("|");
                    acctSbTmp.append(customerExceedInfo.getLeftAmount().multiply(new BigDecimal(100)).longValue());
                    acctSbTmp.append("|");
                    acctSbTmp.append(a.getOverdueDates());
                    acctSbTmp.append("|");
                    // 存款卡尾号
//                    try {
//                        acctSbTmp.append(defaultDebitCardResp != null ? defaultDebitCardResp.getCardNo().substring(defaultDebitCardResp.getCardNo().length() - 4) : "");
//                    } catch (Exception e) {
//                        log.warn("获取银行卡号异常：{}", JSONObject.toJSONString(defaultDebitCardResp));
//                    }
                    acctSbTmp.append("|");
                    // 存款银行
//                    acctSbTmp.append(defaultDebitCardResp != null ? defaultDebitCardResp.getCardBankName() : "");
                    acctSbTmp.append("|");
                    // 待还期数
                    acctSbTmp.append(customerExceedInfo.getOverdueStage());
                    acctSbTmp.append("|");
                    // 总期数
                    acctSbTmp.append(customerExceedInfo.getTotalStage());
                    acctSbTmp.append("|");
                    // 是否委案结束
                    acctSbTmp.append("");
                    acctSbTmp.append("\r\n");

                    custSb.append(custSbTmp);
                    acctSb.append(acctSbTmp);
                    successIds.add(a.getId());
                    try {
                        oldMock.put(a.getCusNo(), custSbTmp.toString() + acctSbTmp.toString());
                    } catch (Exception e) {
                        log.warn("旧沃泱埋点日志记录异常：{}", JSON.toJSONString(a), e);
                    }
                } catch (Exception e) {
                    errorIds.add(a.getId());
                    log.warn("上传数据到沃央，组装文件异常：{}", JSONObject.toJSONString(a), e);
                }
            }

            if (StringUtils.isNotEmpty(custSb.toString())) {
                String contentCust = custSb.toString();
                String contentAcct = acctSb.toString();

                OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("woyang_ai");
                if(outSourceParamConf.isWoyangEncodeOpening()){
                    String woyangEncodeRules = outSourceParamConf.getWoyangEncodeRules();
                    if(StringUtils.isBlank(woyangEncodeRules)){
                        log.error("加密woyang文件异常，woyangEncodeRules为空");
                    }
                    contentCust = AESUtils.AESEncode(custSb.toString(),woyangEncodeRules);
                    contentAcct = AESUtils.AESEncode(acctSb.toString(),woyangEncodeRules);
                    log.info("WoYangTaskHandle加密文件完成");

                }

                String fileNameDate = DateUtils.convert2Str(new Date(), "yyyyMMddHHmmss");
                String fileFolderDate = DateUtils.convert2Str(new Date(), "yyyyMMdd");
                String custFileName = "huanbei-" + fileNameDate + "-cust.txt";
                String custFileEndName = "huanbei-" + fileNameDate + "-cust.end";
                String acctFileName = "huanbei-" + fileNameDate + "-acct.txt";
                String acctFileEndName = "huanbei-" + fileNameDate + "-acct.end";

                try {
                    woYangDelegator.uploadFile(new ByteArrayInputStream(contentCust.getBytes("UTF-8")), fileFolderDate, custFileName);
                    woYangDelegator.uploadFile(new ByteArrayInputStream(contentAcct.getBytes("UTF-8")), fileFolderDate, acctFileName);
                    woYangDelegator.uploadFile(new ByteArrayInputStream("end".getBytes("UTF-8")), fileFolderDate, custFileEndName);
                    woYangDelegator.uploadFile(new ByteArrayInputStream("end".getBytes("UTF-8")), fileFolderDate, acctFileEndName);

                    for (ColOutsourceTask a : data) {
                        //更新批次状态
                        ColOutsourceTask temp = new ColOutsourceTask();
                        temp.setId(a.getId());
                        if (errorIds.contains(a.getId())) {
                            temp.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                            temp.setEndDate(new Date());
                        } else if (paymentIds.contains(a.getId())) {
                            temp.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                            temp.setEndDate(new Date());
                        } else if (successIds.contains(a.getId())) {
                            temp.setStatus(CollectionTaskBatchStatusEnum.UPLOADED.name());
                            temp.setUploadAt(new Date());
                        }

                        colOutsourceTaskMapper.updateByPrimaryKeySelective(temp);
                    }
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }

            }

            // 只有还款客户数据异常的+已经还款了的=处理批次，就做不推送更新，否则在上边ftp做推送完成做upload状态
            if ((errorIds.size() + paymentIds.size()) == data.size()) {
                for (ColOutsourceTask a : data) {
                    //更新批次状态
                    ColOutsourceTask temp = new ColOutsourceTask();
                    temp.setId(a.getId());
                    if (errorIds.contains(a.getId())) {
                        temp.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                        temp.setEndDate(new Date());
                    } else if (paymentIds.contains(a.getId())) {
                        temp.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                        temp.setEndDate(new Date());
                    }

                    temp.setUploadAt(new Date());
                    colOutsourceTaskMapper.updateByPrimaryKeySelective(temp);
                }
            }

            try {
                List<ColOutsourceTaskMock> colOutsourceTaskMockList = Lists.newArrayList();
                Iterator<String> custKey = oldMock.keySet().iterator();
                while (custKey.hasNext()) {
                    String custId = custKey.next();
                    ColOutsourceTaskMock colOutsourceTaskMock = new ColOutsourceTaskMock();
                    colOutsourceTaskMock.setAcctUid(custId);
                    colOutsourceTaskMock.setSourceId("woyang");
                    colOutsourceTaskMock.setType("old");
                    colOutsourceTaskMock.setUploadJson(oldMock.get(custId));
                    colOutsourceTaskMock.setEnterNumDate(Long.parseLong(DateUtils.convert2Str(new Date())));
                    colOutsourceTaskMockList.add(colOutsourceTaskMock);
                }
                colMockService.saveMockData(colOutsourceTaskMockList);
            } catch (Exception e) {
                log.warn("保存沃泱埋点日志异常：", e);
            }
        }
    }

    @Override
    public void updateOutsourceData(List<ColOutsourceTask> data, C2OTaskBatchBo taskBatchBo) {
        if (CollectionUtils.isNotEmpty(data)) {

            C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
            Integer overdueHour = outSourceConf.getOverdueHour();

            for (ColOutsourceTask colOutsourceTask : data) {

                try {
                    RepayRecordResp res = null;
                    RepayRecordReq repayRecordReq;
                    if (((System.currentTimeMillis() - colOutsourceTask.getCreatedAt().getTime())
                            / (1000 * 3600))
                            >= overdueHour) {//过期了停催
                        colOutsourceTask.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_OVERDUE.toString());
                        colOutsourceTask.setEndDate(new Date());

                        colOutsourceTask.setCreatedAt(null);
                        colOutsourceTask.setUpdatedAt(null);
                        colOutsourceTaskMapper.updateByPrimaryKeySelective(colOutsourceTask);

                        repayRecordReq = RepayRecordReq
                                .builder()
                                .custNo(colOutsourceTask.getCusNo())
                                .orderNo(colOutsourceTask.getOrderNo())
                                .repayAmt("0")
                                .flag("1")
                                .build();
                        res = woYangDelegator.repayRecord(repayRecordReq);
                    } else {
                        CustomerExceedInfo customerExceedInfo = orderInfoService.getColOrderRepInfo(colOutsourceTask.getOrderNo());
                        // 应还金额为0，就停止催收
                        if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                            colOutsourceTask.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE.toString());
                            colOutsourceTask.setEndDate(new Date());
                            colOutsourceTask.setRepAmt(new BigDecimal("0"));

                            repayRecordReq = RepayRecordReq
                                    .builder()
                                    .custNo(colOutsourceTask.getCusNo())
                                    .orderNo(colOutsourceTask.getOrderNo())
                                    .repayAmt("0")
                                    .flag("1")
                                    .build();
                            res = woYangDelegator.repayRecord(repayRecordReq);
                        } else {
                            if (colOutsourceTask.getRepAmt() == null
                                    || colOutsourceTask.getRepAmt().compareTo(customerExceedInfo.getLeftAmount()) != 0) {
                                repayRecordReq = RepayRecordReq
                                        .builder()
                                        .custNo(colOutsourceTask.getCusNo())
                                        .orderNo(colOutsourceTask.getOrderNo())
                                        .repayAmt(customerExceedInfo.getLeftAmount().multiply(new BigDecimal(100)).setScale(0).toString())
                                        .flag("0")
                                        .build();

                                res = woYangDelegator.repayRecord(repayRecordReq);
                            } else {
                                continue;
                            }

                            colOutsourceTask.setRepAmt(customerExceedInfo.getLeftAmount());
                            colOutsourceTask.setStatus(CollectionTaskBatchStatusEnum.UPDATE_CASE.toString());
                        }

                    }
//                    log.info("更新结果：{}", JSONObject.toJSONString(colOutsourceTask));
                    // 更新成功了，这里做本地数据更新
                    if (res != null && "1".equals(res.getRetCode())) {
                        colOutsourceTask.setCreatedAt(null);
                        colOutsourceTask.setUpdatedAt(null);
                        colOutsourceTaskMapper.updateByPrimaryKeySelective(colOutsourceTask);
                    } else if (res == null || "-1".equals(res.getRetCode())) {
                        log.error("调取沃泱更新接口异常：{}，{}，{}", JSONObject.toJSONString(repayRecordReq), JSONObject.toJSONString(res), JSONObject.toJSONString(colOutsourceTask));
                    } else {
                        log.info("调取沃泱更新接口：{}，{}", JSONObject.toJSONString(res), JSONObject.toJSONString(colOutsourceTask));
                    }
                } catch (Exception e) {
                    log.warn("调取沃央停催接口异常：{}，{}", JSONObject.toJSONString(colOutsourceTask), JSONObject.toJSONString(colOutsourceTask), e);
                }

            }

        }
    }

}
