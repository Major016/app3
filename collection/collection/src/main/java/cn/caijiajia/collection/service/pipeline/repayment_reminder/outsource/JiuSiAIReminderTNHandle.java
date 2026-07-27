package cn.caijiajia.collection.service.pipeline.repayment_reminder.outsource;

import cn.caijiajia.collection.amque.domain.*;
import cn.caijiajia.collection.amque.mapper.TCustContactLinkInfoMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerInfoExtMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerPhoneInfoMapper;
import cn.caijiajia.collection.bo.CustomerExceedInfo;
import cn.caijiajia.collection.bo.outsource.ContractInfoBo;
import cn.caijiajia.collection.bo.reminder.ReminderTaskBatchBo;
import cn.caijiajia.collection.collectionengine.domain.CollectionCaseInfo;
import cn.caijiajia.collection.collectionengine.domain.CollectionCaseInfoExample;
import cn.caijiajia.collection.collectionengine.mapper.CollectionCaseInfoMapper;
import cn.caijiajia.collection.common.constant.Col2OutsourceTaskStatusEnum;
import cn.caijiajia.collection.common.constant.CollectionTaskBatchStatusEnum;
import cn.caijiajia.collection.common.constant.DistributedLockConstant;
import cn.caijiajia.collection.common.req.jiusi.JiuSiRepayRecordReq;
import cn.caijiajia.collection.common.resp.woyang.RepayRecordResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.OutSourceParamConf;
import cn.caijiajia.collection.configuration.ReminderTaskConf;
import cn.caijiajia.collection.delegator.CardengineFeignDelegator;
import cn.caijiajia.collection.delegator.FeignClientDelegator;
import cn.caijiajia.collection.delegator.JiuSiAIDelegator;
import cn.caijiajia.collection.delegator.LoanDelegator;
import cn.caijiajia.collection.domain.ReminderTaskBatch;
import cn.caijiajia.collection.domain.ReminderTaskBatchExample;
import cn.caijiajia.collection.mapper.ColOutsourceTaskMapper;
import cn.caijiajia.collection.mapper.ReminderTaskBatchMapper;
import cn.caijiajia.collection.service.ColMockService;
import cn.caijiajia.collection.service.OrderInfoService;
import cn.caijiajia.collection.service.PersonService;
import cn.caijiajia.collection.service.batch.TCollectionTaskService;
import cn.caijiajia.collection.util.AESUtils;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.DesensitizedUtils;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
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
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.assertj.core.util.DateUtil.now;

/**
 *
 * @author gufeng
 * @date 2021/5/26 | 10:33 AM
 *
 * @Description
 */
@Component
@Slf4j
public class JiuSiAIReminderTNHandle extends AbstractReminderHandle {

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
    private ReminderTaskBatchMapper reminderTaskBatchMapper;

    @Autowired
    private JiuSiAIDelegator jiuSiAIDelegator;

    @Autowired
    private CardengineFeignDelegator cardengineFeignDelegator;

    @Autowired
    private ColMockService colMockService;

    @Autowired
    private TCustContactLinkInfoMapper tCustContactLinkInfoMapper;

    @Autowired
    private CollectionCaseInfoMapper collectionCaseInfoMapper;

    @Autowired
    private PersonService personService;

    @Override
    public int countReminderTask(ReminderTaskBatchBo taskBo, ReminderTaskConf.OutSourceConf outSourceConf) {
        int count =0;
        if(StringUtils.equalsIgnoreCase(outSourceConf.getCaseSource(),"amque")){
            count =tCollectionTaskService.countC2OTask(outSourceConf.getQueueId());
        }
        if(StringUtils.equalsIgnoreCase(outSourceConf.getCaseSource(),"ares")){
            count = collectionCaseInfoMapper.countC2OTaskByDate(DateUtils.getTimeAtStartOfDay(now()),
                    DateUtils.getTimeAtEndOfDay(now()),taskBo.getRuleCodes());
        }
        return count;
    }

    @Override
    public String getBatchNo(ReminderTaskBatchBo taskBo) {
        return taskBo.getOutSourceId() + "_" + new DateTime(new Date()).toString(DateUtils.YMD);
    }

    @Override
    public void saveTaskForCollection(TCollectionTask data, ReminderTaskBatchBo param) {

        Long custId = data.getCustId();

        //redis锁
        String key = DistributedLockConstant.REM_SAVE_TASK_LOCK + custId;

        try {
            //开启锁，防止重复入库
            distributedLock.lock(key);
            //1、查询客户信息
            ReminderTaskBatch batch = buildColOutsourceTaskInfo(data);

            //查询数据库是否存已经存储了该数据
            //collection.collection_task_batch中的t_collection_task_id为amque.t_collection_task中的id
            // 需要按客户催收，把订单按照cus_no合并了，这里需要去重
            ReminderTaskBatchExample example = new ReminderTaskBatchExample();
            example.createCriteria()
                    .andCusNoEqualTo(batch.getCusNo())
                    .andBatchNoEqualTo(param.getBatchNo());
            List<ReminderTaskBatch> reminderTaskBatchList = reminderTaskBatchMapper.selectByExample(example);

            //不存在则入库
            if (CollectionUtils.isEmpty(reminderTaskBatchList)) {
                batch.setBatchNo(param.getBatchNo());
                batch.setOutsourceId(param.getOutSourceId());
                batch.setStrategyCode(param.getStrategyCode());
                reminderTaskBatchMapper.insertSelective(batch);
            }
        } catch (Exception e) {
            log.warn("外包[94智能]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
        } finally {
            //释放锁
            distributedLock.unlock(key);
        }
    }

    @Override
    public void saveAresTaskForCollection(CollectionCaseInfo data, ReminderTaskBatchBo param) {
        String customerNo = data.getCustomerNo();

        //redis锁
        String key = DistributedLockConstant.REM_SAVE_TASK_LOCK + customerNo;

        try {
            //开启锁，防止重复入库
            distributedLock.lock(key);
            //1、查询客户信息
            ReminderTaskBatch batch = buildAresColOutsourceTaskInfo(data);

            //查询数据库是否存已经存储了该数据
            //collection.collection_task_batch中的t_collection_task_id为amque.t_collection_task中的id
            // 需要按客户催收，把订单按照cus_no合并了，这里需要去重
            ReminderTaskBatchExample example = new ReminderTaskBatchExample();
            example.createCriteria()
                    .andCusNoEqualTo(batch.getCusNo())
                    .andBatchNoEqualTo(param.getBatchNo());
            List<ReminderTaskBatch> reminderTaskBatchList = reminderTaskBatchMapper.selectByExample(example);

            //不存在则入库
            if (CollectionUtils.isEmpty(reminderTaskBatchList)) {
                batch.setBatchNo(param.getBatchNo());
                batch.setOutsourceId(param.getOutSourceId());
                reminderTaskBatchMapper.insertSelective(batch);
            }
        } catch (Exception e) {
            log.warn("外包[94智能]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
        } finally {
            //释放锁
            distributedLock.unlock(key);
        }

    }

    private ReminderTaskBatch buildAresColOutsourceTaskInfo(CollectionCaseInfo data) {
        ReminderTaskBatch batch = new ReminderTaskBatch();
        batch.settCollectionTaskId(data.getId());
        batch.setCaseId(data.getId());
        batch.setCustId(data.getId());
        batch.setCusNo(data.getCustomerNo());
        batch.setRuleCode(data.getRuleCode());

        //身份证保证同一个custId是一个，所以查询原来是否分派，分派即使用以前的，没有就新生成
        ReminderTaskBatchExample example = new ReminderTaskBatchExample();
        example.createCriteria().andCusNoEqualTo(data.getCustomerNo()).andCertCodeIsNotNull();
        List<ReminderTaskBatch> collectionTaskBatches = reminderTaskBatchMapper.selectByExample(example);
        if (collectionTaskBatches != null && collectionTaskBatches.size() > 0) {
            batch.setCertCode(collectionTaskBatches.get(0).getCertCode());
        } else {
            List<UserApplyInfoResp> userInfoList = FeignClientDelegator.doDelegate(
                    () -> personService.getUserApplyInfo(UserApplyInfoReq.builder().uid(data.getUid()).build()),
                    "根据uid查询用户申请信息",
                    "collection:getUserApplyInfo:connectTimeout",
                    "collection:getUserApplyInfo:readTimeout");
            if (CollectionUtils.isNotEmpty(userInfoList)) {
                UserApplyInfoResp userApplyInfoResp = userInfoList.get(0);
                batch.setCertCode(DesensitizedUtils.desensitization(userApplyInfoResp.getIdentificationNo()));
            }
        }

        try {
            CustomerExceedInfo customerExceedInfo = orderInfoService.getCustT7Info(data.getUid());
            if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                batch.setEndDate(new Date());
            } else {
                batch.setStatus(Col2OutsourceTaskStatusEnum.INIT.name());
            }
            batch.setRepAmt(new BigDecimal("0.0"));

            // 需要提醒还款金额
            batch.setOverdueAmount(customerExceedInfo.getLeftAmount());
        } catch (Exception e) {
            log.warn("外包[94智能]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
            batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_EXCEPTION.name());
            batch.setEndDate(new Date());
        }
        return batch;
    }

    private ReminderTaskBatch buildColOutsourceTaskInfo(TCollectionTask data) {
        ReminderTaskBatch batch = new ReminderTaskBatch();

        TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(data.getCustId());

        TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
        tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());
        List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(tCustomerInfoExts)
                , "tCustomerInfoExts信息为空：" + JSONObject.toJSONString(data));

        batch.settCollectionTaskId(data.getId());
        batch.setCaseId(data.getCaseId());
        batch.setCustId(data.getCustId());
        batch.setCusNo(tCustomer.getCustomerCode());

        //身份证保证同一个custId是一个，所以查询原来是否分派，分派即使用以前的，没有就新生成
        ReminderTaskBatchExample example = new ReminderTaskBatchExample();
        example.createCriteria().andCustIdEqualTo(data.getCustId()).andCertCodeIsNotNull();
        List<ReminderTaskBatch> collectionTaskBatches = reminderTaskBatchMapper.selectByExample(example);
        if (collectionTaskBatches != null && collectionTaskBatches.size() > 0) {
            batch.setCertCode(collectionTaskBatches.get(0).getCertCode());
        } else {
            batch.setCertCode(DesensitizedUtils.desensitization(tCustomer.getCertCode()));
        }

        try {
            CustomerExceedInfo customerExceedInfo = orderInfoService.getCustT7Info(tCustomerInfoExts.get(0).getUid());
            if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                batch.setEndDate(new Date());
            } else {
                batch.setStatus(Col2OutsourceTaskStatusEnum.INIT.name());
            }
            batch.setRepAmt(new BigDecimal("0.0"));

            // 需要提醒还款金额
            batch.setOverdueAmount(customerExceedInfo.getLeftAmount());
        } catch (Exception e) {
            log.warn("外包[94智能]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
            batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_EXCEPTION.name());
            batch.setEndDate(new Date());
        }
        return batch;
    }

    @Override
    public void uploadData(List<ReminderTaskBatch> data, ReminderTaskBatchBo taskBatchBo) {
        ReminderTaskConf.OutSourceConf outSourceConf = configs.getReminderTaskConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
        if (CollectionUtils.isNotEmpty(data)) {//有在init的数据，就上传
            // 1、生成cust文件
            StringBuffer custSb = new StringBuffer();

            // 埋点日志，做重构迁移推送数据对比
            Map<String, String> oldMock = Maps.newHashMap();

            // 异常订单
            List<Long> errorIds = Lists.newArrayList();
            // 推送期间还款了，就停止推送
            List<Long> paymentIds = Lists.newArrayList();
            List<Long> successIds = Lists.newArrayList();

            Map<String, String> outSource94aiQueueMap = configs.getOutSourceJiuSiaiQueueMap().get(taskBatchBo.getOutSourceId());
            String strategyCode = outSource94aiQueueMap.get("strategyCode");
            for (ReminderTaskBatch a : data) {
                try {
                    //生成cust文件
                    StringBuffer custSbTmp = new StringBuffer();
                    TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(a.getCustId());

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
                    //客户扩展信息
                    TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
                    tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());
                    List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);
                    Preconditions.checkArgument(CollectionUtils.isNotEmpty(tCustomerInfoExts), "客户扩展信息为空");

                    //联系人信息
                    List<ContractInfoBo> linkInfoList = tCustContactLinkInfoMapper.selectOutsourceContractInfo(a.getCustId());
                    ContractInfoBo contractInfoBo = linkInfoList.stream()
                            .filter(each -> Objects.nonNull(each.getRelationship()) && StringUtils.isNoneBlank(each.getName(), each.getPhoneNumber()))
                            .findFirst()
                            .orElse(null);

                    String contactName = contractInfoBo != null ? contractInfoBo.getName() : tCustomer.getName(); // 联系人姓名 默认取本人的
                    String contactMobile = contractInfoBo != null ? contractInfoBo.getPhoneNumber() : mobile; // 联系人手机号 默认取本人的
                    // 联系人和本人关系 关系为第一联系人时传 ‘2’；第二联系人时传’3' ； 本人传‘1’
                    String contactRelation = contractInfoBo != null ? (contractInfoBo.getRelationship() == 530 ? "2" : "3") : "1";

                    //查询客户逾期信息
                    CustomerExceedInfo customerExceedInfo = orderInfoService.getCustT7Info(tCustomerInfoExts.get(0).getUid());
                    if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {  // 已还款
                        paymentIds.add(a.getId());
                        continue;
                    }

                    custSbTmp.append("huanbei|");
                    custSbTmp.append(a.getCusNo());
                    custSbTmp.append("|");
                    custSbTmp.append(mobile);
                    custSbTmp.append("|");
                    custSbTmp.append(tCustomer.getName() == null ? "" : tCustomer.getName());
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

                    custSbTmp.append(DateUtils.daysBt(new Date(), customerExceedInfo.getMinRepaymentDate()));
                    custSbTmp.append("|");
                    //应还金额
                    custSbTmp.append(String.valueOf(customerExceedInfo.getLeftAmount().doubleValue()));
                    custSbTmp.append("|");
                    //批次号
                    custSbTmp.append(a.getBatchNo());
                    custSbTmp.append("|");
                    if (outSourceConf.isUploadConcatName()) {
                        //联系人号码
                        custSbTmp.append(contactMobile);
                        custSbTmp.append("|");
                        //联系人关系
                        custSbTmp.append(contactRelation);

                        custSbTmp.append("|");
                    }else{
                        custSbTmp.append("|");
                        custSbTmp.append("|");
                    }
                    //uid
                    custSbTmp.append(tCustomerInfoExts.get(0).getUid());
                    custSbTmp.append("|");
                    //策略code
                    custSbTmp.append(strategyCode);
                    custSbTmp.append("|");
                    //还款卡信息
//                    if(!customerExceedInfo.getOrdersInfoList().isEmpty()){
//
//                        OrdersInfo ordersInfo = customerExceedInfo.getOrdersInfoList().get(0);
//                        Map<String,String> defaultDebitCardReq = Maps.newHashMap();
//                        defaultDebitCardReq.put("systemNo", "HB");
//                        if (EnumUtils.isValidEnum(BizTypeCode.class, ordersInfo.getBusinessType())) {
//                            defaultDebitCardReq.put("bizType", ordersInfo.getBusinessType());
//                        } else {
//                            defaultDebitCardReq.put("bizType", BizTypeCode.BALANCE_TRANSFER.name());
//                        }
//                        defaultDebitCardReq.put("uid", tCustomerInfoExts.get(0).getUid());
//                        defaultDebitCardReq.put("requestSource", "collection");
//                        defaultDebitCardReq.put("assetBank", ordersInfo.getBank());
//                        DefaultDebitCardResp defaultDebitCardResp = cardengineFeignDelegator.fetchDefaultDebitCard(defaultDebitCardReq);
//                        // 存款卡尾号
//                        try {
//                            custSbTmp.append(defaultDebitCardResp != null ? defaultDebitCardResp.getCardNo().substring(defaultDebitCardResp.getCardNo().length() - 4) : "")
//                                    .append("|").append(defaultDebitCardResp != null ? defaultDebitCardResp.getCardBankName() : "");
//                        } catch (Exception e) {
//                            log.warn("获取银行卡号异常：{}", JSONObject.toJSONString(defaultDebitCardResp));
//                        }
//                    }else{
                        custSbTmp.append("").append("|").append("");
//                    }
                    custSbTmp.append("|");
                    //服务类型
                    custSbTmp.append(outSource94aiQueueMap.get("serviceType"));

                    custSbTmp.append("\r\n");

                    custSb.append(custSbTmp);
                    successIds.add(a.getId());
                    try {
                        oldMock.put(a.getCusNo(), custSbTmp.toString());
                    }catch (Exception e) {
                        log.warn("旧94智能埋点日志记录异常：{}", JSON.toJSONString(a), e);
                    }
                } catch (Exception e) {
                    errorIds.add(a.getId());
                    log.warn("上传数据到94智能，组装文件异常：{}", JSONObject.toJSONString(a) ,e);
                }
            }

            if (StringUtils.isNotEmpty(custSb.toString())) {
                String content = custSb.toString();
                //aes加密
                OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("jiusi_ai");
                if(outSourceParamConf.isJiusiEncodeOpening()){
                    String jiusiEncodeRules = outSourceParamConf.getJiusiEncodeRules();
                    if(StringUtils.isBlank(jiusiEncodeRules)){
                        log.error("加密94文件异常，jiusiEncodeRules为空");
                    }
                    content = AESUtils.AESEncode(custSb.toString(),jiusiEncodeRules);
                    log.info("JiuSiReminderTNHandle加密完成");
                }
                String fileNameDate = DateUtils.convert2Str(new Date(), "yyyyMMddHHmmss");
                String fileFolderDate = DateUtils.convert2Str(new Date(), "yyyyMMdd");

                String custFileName = "huanbei-" + fileNameDate +"-"+strategyCode+ "-cust.txt";
                String custFileEndName = "huanbei-" + fileNameDate +"-"+strategyCode+ "-cust.end";
                try {
                    jiuSiAIDelegator.uploadFile(new ByteArrayInputStream(content.getBytes("UTF-8")), fileFolderDate, custFileName);
                    jiuSiAIDelegator.uploadFile(new ByteArrayInputStream("end".getBytes("UTF-8")), fileFolderDate, custFileEndName);

                    for (ReminderTaskBatch a : data) {
                        //更新批次状态
                        ReminderTaskBatch temp = new ReminderTaskBatch();
                        temp.setId(a.getId());
                        if (errorIds.contains(a.getId())) {
                            temp.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                            temp.setEndDate(new Date());
                        } else if (paymentIds.contains(a.getId())) {
                            temp.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                            temp.setEndDate(new Date());
                        } else if (successIds.contains(a.getId())){
                            temp.setStatus(CollectionTaskBatchStatusEnum.UPLOADED.name());
                            temp.setUploadAt(new Date());
                        }

                        reminderTaskBatchMapper.updateByPrimaryKeySelective(temp);
                    }
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }

            }
        }
    }

    @Override
    public void uploadAresData(List<ReminderTaskBatch> data, ReminderTaskBatchBo taskBatchBo) {
        ReminderTaskConf.OutSourceConf outSourceConf = configs.getReminderTaskConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
        if (CollectionUtils.isNotEmpty(data)) {//有在init的数据，就上传
            // 1、生成cust文件
            StringBuffer custSb = new StringBuffer();

            // 埋点日志，做重构迁移推送数据对比
            Map<String, String> oldMock = Maps.newHashMap();

            // 异常订单
            List<Long> errorIds = Lists.newArrayList();
            // 推送期间还款了，就停止推送
            List<Long> paymentIds = Lists.newArrayList();
            List<Long> successIds = Lists.newArrayList();

            Map<String, String> outSource94aiQueueMap = configs.getOutSourceJiuSiaiQueueMap().get(taskBatchBo.getOutSourceId());
            String strategyCode = outSource94aiQueueMap.get("strategyCode");
            for (ReminderTaskBatch reminderTaskBatch : data) {
                try {
                    //生成cust文件
                    StringBuffer custSbTmp = new StringBuffer();
                    CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(reminderTaskBatch.getCusNo());
                    String mobile  = customerResp.getMobile();

                    CollectionCaseInfoExample example = new CollectionCaseInfoExample();
                    example.createCriteria().andCustomerNoEqualTo(reminderTaskBatch.getCusNo());
                    List<CollectionCaseInfo> collectionCaseInfos = collectionCaseInfoMapper.selectByExample(example);
                    //查询客户逾期信息
                    CustomerExceedInfo customerExceedInfo = orderInfoService.getCustT7Info(collectionCaseInfos.get(0).getUid());
                    if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {  // 已还款
                        paymentIds.add(reminderTaskBatch.getId());
                        continue;
                    }
                    // 查询用户基本信息
                    List<UserApplyInfoResp> userInfoList = FeignClientDelegator.doDelegate(
                            () -> personService.getUserApplyInfo(UserApplyInfoReq.builder().uid(collectionCaseInfos.get(0).getUid()).build()),
                            "根据uid查询用户申请信息",
                            "collection:getUserApplyInfo:connectTimeout",
                            "collection:getUserApplyInfo:readTimeout");

                    UserApplyInfoResp userApplyInfoResp = userInfoList.get(0);

                    custSbTmp.append("huanbei|");
                    custSbTmp.append(reminderTaskBatch.getCusNo());
                    custSbTmp.append("|");
                    custSbTmp.append(mobile);
                    custSbTmp.append("|");
                    custSbTmp.append(userApplyInfoResp.getName() == null ? "" : userApplyInfoResp.getName());
                    custSbTmp.append("|");
                    if (userApplyInfoResp.getSex() != null) {
                        if (StringUtils.equalsIgnoreCase(userApplyInfoResp.getSex(),"男")) {
                            custSbTmp.append("1");
                        } else if (StringUtils.equalsIgnoreCase(userApplyInfoResp.getSex(),"女")) {
                            custSbTmp.append("2");
                        } else {
                            custSbTmp.append("");
                        }
                    }
                    custSbTmp.append("|");
                    custSbTmp.append(DateUtils.daysBt(new Date(), customerExceedInfo.getMinRepaymentDate()));
                    custSbTmp.append("|");
                    //应还金额
                    custSbTmp.append(customerExceedInfo.getLeftAmount().doubleValue() + "");
                    custSbTmp.append("|");
                    //批次号
                    custSbTmp.append(reminderTaskBatch.getBatchNo());
                    custSbTmp.append("|");

                    custSbTmp.append("|");
                    custSbTmp.append("|");

                    //uid
                    custSbTmp.append(collectionCaseInfos.get(0).getUid());
                    custSbTmp.append("|");
                    //策略code
                    custSbTmp.append(strategyCode);
                    custSbTmp.append("|");
                    //还款卡信息
//                    if(!customerExceedInfo.getOrdersInfoList().isEmpty()){
//
//                        OrdersInfo ordersInfo = customerExceedInfo.getOrdersInfoList().get(0);
//                        Map<String,String> defaultDebitCardReq = Maps.newHashMap();
//                        defaultDebitCardReq.put("systemNo", "HB");
//                        if (EnumUtils.isValidEnum(BizTypeCode.class, ordersInfo.getBusinessType())) {
//                            defaultDebitCardReq.put("bizType", ordersInfo.getBusinessType());
//                        } else {
//                            defaultDebitCardReq.put("bizType", BizTypeCode.BALANCE_TRANSFER.name());
//                        }
//                        defaultDebitCardReq.put("uid", collectionCaseInfos.get(0).getUid());
//                        defaultDebitCardReq.put("requestSource", "collection");
//                        defaultDebitCardReq.put("assetBank", ordersInfo.getBank());
//                        DefaultDebitCardResp defaultDebitCardResp = cardengineFeignDelegator.fetchDefaultDebitCard(defaultDebitCardReq);
//                        // 存款卡尾号
//                        try {
//                            custSbTmp.append(defaultDebitCardResp != null ? defaultDebitCardResp.getCardNo().substring(defaultDebitCardResp.getCardNo().length() - 4) : "")
//                                    .append("|").append(defaultDebitCardResp != null ? defaultDebitCardResp.getCardBankName() : "");
//                        } catch (Exception e) {
//                            log.warn("获取银行卡号异常：{}", JSONObject.toJSONString(defaultDebitCardResp));
//                        }
//                    }else{
                        custSbTmp.append("").append("|").append("");
//                    }
                    custSbTmp.append("|");
                    //服务类型
                    custSbTmp.append(outSource94aiQueueMap.get("serviceType"));

                    custSbTmp.append("\r\n");

                    custSb.append(custSbTmp);
                    successIds.add(reminderTaskBatch.getId());
                    try {
                        oldMock.put(reminderTaskBatch.getCusNo(), custSbTmp.toString());
                    }catch (Exception e) {
                        log.warn("旧94智能埋点日志记录异常：{}", JSON.toJSONString(reminderTaskBatch), e);
                    }
                } catch (Exception e) {
                    errorIds.add(reminderTaskBatch.getId());
                    log.warn("上传数据到94智能，组装文件异常：{}", JSONObject.toJSONString(reminderTaskBatch) ,e);
                }
            }

            if (StringUtils.isNotEmpty(custSb.toString())) {
                String content = custSb.toString();
                //aes加密
                OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("jiusi_ai");
                if(outSourceParamConf.isJiusiEncodeOpening()){
                    String jiusiEncodeRules = outSourceParamConf.getJiusiEncodeRules();
                    if(StringUtils.isBlank(jiusiEncodeRules)){
                        log.error("加密94文件异常，jiusiEncodeRules为空");
                    }
                    content = AESUtils.AESEncode(custSb.toString(),jiusiEncodeRules);
                    log.info("JiuSiReminderT0Handle加密完成");
                }

                String fileNameDate = DateUtils.convert2Str(new Date(), "yyyyMMddHHmmss");
                String fileFolderDate = DateUtils.convert2Str(new Date(), "yyyyMMdd");

                String custFileName = "huanbei-" + fileNameDate +"-"+strategyCode+ "-cust.txt";
                String custFileEndName = "huanbei-" + fileNameDate +"-"+strategyCode+ "-cust.end";
                try {
                    jiuSiAIDelegator.uploadFile(new ByteArrayInputStream(content.getBytes("UTF-8")), fileFolderDate, custFileName);
                    jiuSiAIDelegator.uploadFile(new ByteArrayInputStream("end".getBytes("UTF-8")), fileFolderDate, custFileEndName);

                    for (ReminderTaskBatch a : data) {
                        //更新批次状态
                        ReminderTaskBatch temp = new ReminderTaskBatch();
                        temp.setId(a.getId());
                        if (errorIds.contains(a.getId())) {
                            temp.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                            temp.setEndDate(new Date());
                        } else if (paymentIds.contains(a.getId())) {
                            temp.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                            temp.setEndDate(new Date());
                        } else if (successIds.contains(a.getId())){
                            temp.setStatus(CollectionTaskBatchStatusEnum.UPLOADED.name());
                            temp.setUploadAt(new Date());
                        }

                        reminderTaskBatchMapper.updateByPrimaryKeySelective(temp);
                    }
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }

            }
        }
    }

    @Override
    public void updateOutsourceData(List<ReminderTaskBatch> colOutsourceTaskList, ReminderTaskBatchBo taskBatchBo) {
        if (CollectionUtils.isNotEmpty(colOutsourceTaskList)) {

            ReminderTaskConf.OutSourceConf outSourceConf = configs.getReminderTaskConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
            Integer overdueHour = outSourceConf.getOverdueHour();
            Map<String, String> outSource94aiQueueMap = configs.getOutSourceJiuSiaiQueueMap().get(taskBatchBo.getOutSourceId());
            String strategyCode = outSource94aiQueueMap.get("strategyCode");
            OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("jiusi_ai");
            for (ReminderTaskBatch reminderTaskBatch : colOutsourceTaskList) {

                try {
                    RepayRecordResp res = null;
                    JiuSiRepayRecordReq repayRecordReq;
                    String uid  ="";
                    if (taskBatchBo.getCaseSource().equals("amque")){
                        TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(reminderTaskBatch.getCustId());
                        TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
                        tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());
                        List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);
                        Preconditions.checkArgument(CollectionUtils.isNotEmpty(tCustomerInfoExts), "客户扩展信息为空");
                        uid = tCustomerInfoExts.get(0).getUid();
                    }
                    if (taskBatchBo.getCaseSource().equals("ares")){
                        CollectionCaseInfoExample example = new CollectionCaseInfoExample();
                        example.createCriteria().andCustomerNoEqualTo(reminderTaskBatch.getCusNo());
                        List<CollectionCaseInfo> collectionCaseInfos = collectionCaseInfoMapper.selectByExample(example);
                        uid = collectionCaseInfos.get(0).getUid();

                    }
                    CustomerExceedInfo customerExceedInfo = orderInfoService.getCustT7Info(uid);

                    //客户电话信息 is_cell_phone="Y"and is_default="Y" and is_available="Y"and is_deleted='N'
                    String mobile = null;
                    if(StringUtils.equalsIgnoreCase(taskBatchBo.getCaseSource(),"amque")){

                        TCustomerPhoneInfoExample example = new TCustomerPhoneInfoExample();
                        example.createCriteria()
                                .andCustIdEqualTo(reminderTaskBatch.getCustId())
                                .andIsCellPhoneEqualTo("Y")
                                .andIsDefaultEqualTo("Y")
                                .andIsAvailableEqualTo("Y")
                                .andIsDeletedEqualTo("N");
                        List<TCustomerPhoneInfo> tCustomerPhoneInfoList = tCustomerPhoneInfoMapper.selectByExample(example);
                        if (CollectionUtils.isNotEmpty(tCustomerPhoneInfoList)) {
                            mobile = tCustomerPhoneInfoList.get(0).getPhoneNumber();
                        } else {
                            CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(reminderTaskBatch.getCusNo());
                            mobile = customerResp.getMobile();
                        }
                    }else{
                        CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(reminderTaskBatch.getCusNo());
                        mobile = customerResp.getMobile();
                    }
                    // 应还金额为0，就停止催收
                    if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                        reminderTaskBatch.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE.toString());
                        reminderTaskBatch.setEndDate(new Date());
                        reminderTaskBatch.setRepAmt(new BigDecimal("0"));

                        repayRecordReq = JiuSiRepayRecordReq
                                .builder()
                                .requestCode(outSourceParamConf.getJiusiRequestCode())
                                .custNo(reminderTaskBatch.getCusNo())
                                .overdueDays("0")
                                .repayAmt("0")
                                .tel(mobile)
                                .srCode(strategyCode)
                                .flag("1")
                                .build();
                        res = jiuSiAIDelegator.repayRecord(repayRecordReq);
                    } else {
                        if (reminderTaskBatch.getRepAmt() == null
                                || reminderTaskBatch.getRepAmt().compareTo(customerExceedInfo.getLeftAmount()) != 0) {
                            repayRecordReq = JiuSiRepayRecordReq
                                    .builder()
                                    .requestCode(outSourceParamConf.getJiusiRequestCode())
                                    .custNo(reminderTaskBatch.getCusNo())
                                    .overdueDays(String.valueOf(DateUtils.daysBt(new Date(), customerExceedInfo.getMinRepaymentDate())))
                                    .repayAmt(customerExceedInfo.getLeftAmount().toString())
                                    .tel(mobile)
                                    .srCode(strategyCode)
                                    .flag("0")
                                    .build();

                            res = jiuSiAIDelegator.repayRecord(repayRecordReq);
                        } else {
                            continue;
                        }

                        reminderTaskBatch.setRepAmt(customerExceedInfo.getLeftAmount());
                        reminderTaskBatch.setStatus(CollectionTaskBatchStatusEnum.UPDATE_CASE.toString());
                    }


//                    log.info("更新结果：{}", JSONObject.toJSONString(colOutsourceTask));
                    // 更新成功了，这里做本地数据更新
                    if (res != null && "1".equals(res.getRetCode())) {
                        reminderTaskBatch.setCreatedAt(null);
                        reminderTaskBatch.setUpdatedAt(null);
                        reminderTaskBatchMapper.updateByPrimaryKeySelective(reminderTaskBatch);
                    } else if (res == null || "-1".equals(res.getRetCode())) {
                        log.error("调取94智能更新接口异常：{}，{}，{}", JSONObject.toJSONString(repayRecordReq), JSONObject.toJSONString(res), JSONObject.toJSONString(reminderTaskBatch));
                    } else {
                        log.info("调取94智能更新接口：{}，{}", JSONObject.toJSONString(res), JSONObject.toJSONString(reminderTaskBatch));
                    }
                } catch (Exception e) {
                    log.warn("调取94智能停催接口异常：{}，{}", JSONObject.toJSONString(reminderTaskBatch), JSONObject.toJSONString(reminderTaskBatch), e);
                }

            }

        }
    }

}
