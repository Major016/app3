package cn.caijiajia.collection.service.pipeline.c2o.outsource;

import cn.caijiajia.collection.amque.domain.*;
import cn.caijiajia.collection.amque.mapper.*;
import cn.caijiajia.collection.bo.CustomerExceedInfo;
import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
import cn.caijiajia.collection.bo.outsource.ContractInfoBo;
import cn.caijiajia.collection.collectionengine.domain.CollectionCaseInfo;
import cn.caijiajia.collection.collectionengine.domain.CollectionCaseInfoExample;
import cn.caijiajia.collection.collectionengine.mapper.CollectionCaseInfoMapper;
import cn.caijiajia.collection.common.constant.Col2OutsourceTaskStatusEnum;
import cn.caijiajia.collection.common.constant.CollectionTaskBatchStatusEnum;
import cn.caijiajia.collection.common.constant.DistributedLockConstant;
import cn.caijiajia.collection.common.req.jiusi.JiuSiRepayRecordReq;
import cn.caijiajia.collection.common.resp.woyang.RepayRecordResp;
import cn.caijiajia.collection.configuration.C2OParamConf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.OutSourceParamConf;
import cn.caijiajia.collection.delegator.CardengineFeignDelegator;
import cn.caijiajia.collection.delegator.FeignClientDelegator;
import cn.caijiajia.collection.delegator.JiuSiAIDelegator;
import cn.caijiajia.collection.delegator.LoanDelegator;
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
 * @author gufeng
 * @date 2021/5/26 | 10:33 AM
 *
 * @Description
 */
@Component
@Slf4j
public class JiuSiAITaskHandle extends AbstractOutSourceHandle {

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
    public int countC2OTask(C2OTaskBatchBo taskBo, C2OParamConf.OutSourceConf outSourceConf) {
        int count = 0;
        if(taskBo.getCaseSource().equals("ares")){
//            CollectionCaseInfoExample example = new CollectionCaseInfoExample();
//            example.createCriteria().andRuleCodeIn(taskBo.getRuleCodes()).andCreatedAtBetween(DateUtils.getTimeAtStartOfDay(now()),
//                    DateUtils.getTimeAtEndOfDay(now()));
//            example.
            count = collectionCaseInfoMapper.countC2OTaskByDate(DateUtils.getTimeAtStartOfDay(now()),
                    DateUtils.getTimeAtEndOfDay(now()),taskBo.getRuleCodes());
        }
        if(taskBo.getCaseSource().equals("amque")){
           count = tCollectionTaskService.countC2OTaskByDate(outSourceConf.getQueueId());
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
        String key = DistributedLockConstant.C2O_SAVE_TASK_LOCK + data.getCustId();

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
                    .andCusNoEqualTo(batch.getCusNo())
                    .andBatchNoEqualTo(param.getBatchNo());
            List<ColOutsourceTask> colOutsourceTaskList = colOutsourceTaskMapper.selectByExample(example);

            //不存在则入库
            if (CollectionUtils.isEmpty(colOutsourceTaskList)) {
                batch.setBatchNo(param.getBatchNo());
                batch.setOutsourceId(param.getOutSourceId());
                batch.setStrategyCode(param.getStrategyCode());
                colOutsourceTaskMapper.insertSelective(batch);
            }
        } catch (Exception e) {
            log.warn("外包[94智能]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
        } finally {
            //释放锁
            distributedLock.unlock(key);
        }
    }

    @Override
    public void saveDataToCollection(CollectionCaseInfo data, C2OTaskBatchBo param) {

        //redis锁
        String key = DistributedLockConstant.C2O_SAVE_TASK_LOCK + data.getCustomerNo();

        try {
            //开启锁，防止重复入库
            distributedLock.lock(key);
            //1、查询客户信息
            ColOutsourceTask batch = buildAresColOutsourceTaskInfo(param,data);

            //查询数据库是否存已经存储了该数据
            //collection.collection_task_batch中的t_collection_task_id为amque.t_collection_task中的id
            // 需要按客户催收，把订单按照cus_no合并了，这里需要去重
            ColOutsourceTaskExample example = new ColOutsourceTaskExample();
            example.createCriteria()
                    .andCusNoEqualTo(batch.getCusNo())
                    .andBatchNoEqualTo(param.getBatchNo());
            List<ColOutsourceTask> colOutsourceTaskList = colOutsourceTaskMapper.selectByExample(example);

            //不存在则入库
            if (CollectionUtils.isEmpty(colOutsourceTaskList)) {
                batch.setBatchNo(param.getBatchNo());
                batch.setOutsourceId(param.getOutSourceId());
//                batch.setRuleCode(param.getRuleCode());
                colOutsourceTaskMapper.insertSelective(batch);
            }
        } catch (Exception e) {
            log.warn("外包[94智能]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
        } finally {
            //释放锁
            distributedLock.unlock(key);
        }

    }

    private ColOutsourceTask buildAresColOutsourceTaskInfo(C2OTaskBatchBo param, CollectionCaseInfo data) {

        ColOutsourceTask batch = new ColOutsourceTask();

        batch.setCaseId(data.getId());
        batch.setCustId(data.getId());
        batch.setCusNo(data.getCustomerNo());
        batch.setRuleCode(data.getRuleCode());

        //身份证保证同一个custId是一个，所以查询原来是否分派，分派即使用以前的，没有就新生成
        ColOutsourceTaskExample example = new ColOutsourceTaskExample();
        example.createCriteria().andCusNoEqualTo(data.getCustomerNo()).andCertCodeIsNotNull();
        List<ColOutsourceTask> collectionTaskBatches = colOutsourceTaskMapper.selectByExample(example);
        if (collectionTaskBatches != null && collectionTaskBatches.size() > 0) {
            batch.setCertCode(collectionTaskBatches.get(0).getCertCode());
        } else {
            // 查询用户基本信息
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
            CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(data.getUid());
            if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                batch.setEndDate(new Date());
            } else {
                batch.setStatus(Col2OutsourceTaskStatusEnum.INIT.name());
            }
//            batch.setTemplateId(param.getTemplateId());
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
            log.warn("外包[94智能]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
            batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_EXCEPTION.name());
            batch.setEndDate(new Date());
        }
        return batch;
    }

    private ColOutsourceTask buildColOutsourceTaskInfo(TCollectionTask data) {
        TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(data.getCustId());

        TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
        tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());

        List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(tCustomerInfoExts)
                , "tCustomerInfoExts信息为空：" + JSONObject.toJSONString(data));
        ColOutsourceTask batch = new ColOutsourceTask();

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
            CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(tCustomerInfoExts.get(0).getUid());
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
            log.warn("外包[94智能]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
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

            // 埋点日志，做重构迁移推送数据对比
            Map<String, String> oldMock = Maps.newHashMap();

            // 异常订单
            List<Long> errorIds = Lists.newArrayList();
            // 推送期间还款了，就停止推送
            List<Long> paymentIds = Lists.newArrayList();
            List<Long> successIds = Lists.newArrayList();

            Map<String, String> outSource94aiQueueMap = configs.getOutSourceJiuSiaiQueueMap().get(taskBatchBo.getOutSourceId());
            String strategyCode = outSource94aiQueueMap.get("strategyCode");
            for (ColOutsourceTask a : data) {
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
                    CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(tCustomerInfoExts.get(0).getUid());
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
                    //逾期天数，需check
                    Date longestExceedDate = customerExceedInfo.getLongestExceedDate();
                    Date now =new Date();
                    Long l = (now.getTime() - longestExceedDate.getTime()) / (1000 * 60 * 60 * 24);
                    custSbTmp.append(l.intValue());
                    custSbTmp.append("|");
                    //应还金额
                    custSbTmp.append(customerExceedInfo.getLeftAmount().doubleValue() + "");
                    custSbTmp.append("|");
                    //批次号
                    custSbTmp.append(a.getBatchNo());
                    custSbTmp.append("|");
                    //联系人号码
                    if (outSourceConf.isUploadConcatName()) {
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
                    OrdersInfo ordersInfo = customerExceedInfo.getOrdersInfoList().get(0);
//                    Map<String,String> defaultDebitCardReq = Maps.newHashMap();
//                    defaultDebitCardReq.put("systemNo", "HB");
//                    if (EnumUtils.isValidEnum(BizTypeCode.class, ordersInfo.getBusinessType())) {
//                        defaultDebitCardReq.put("bizType", ordersInfo.getBusinessType());
//                    } else {
//                        defaultDebitCardReq.put("bizType", BizTypeCode.BALANCE_TRANSFER.name());
//                    }
//                    defaultDebitCardReq.put("uid", tCustomerInfoExts.get(0).getUid());
//                    defaultDebitCardReq.put("requestSource", "collection");
//                    defaultDebitCardReq.put("assetBank", ordersInfo.getBank());
//                    DefaultDebitCardResp defaultDebitCardResp = cardengineFeignDelegator.fetchDefaultDebitCard(defaultDebitCardReq);
//                    // 存款卡尾号
//                    try {
                        custSbTmp.append("");
//                    } catch (Exception e) {
//                        log.warn("获取银行卡号异常：{}", JSONObject.toJSONString(defaultDebitCardResp));
//                    }
                    custSbTmp.append("|");
                    // 存款银行
                    custSbTmp.append("");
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
                    log.info("JiuSiTaskHandle加密完成");
                }

                String fileNameDate = DateUtils.convert2Str(new Date(), "yyyyMMddHHmmss");
                String fileFolderDate = DateUtils.convert2Str(new Date(), "yyyyMMdd");

                String custFileName = "huanbei-" + fileNameDate +"-"+strategyCode+ "-cust.txt";
                String custFileEndName = "huanbei-" + fileNameDate +"-"+strategyCode+ "-cust.end";
                try {
                    jiuSiAIDelegator.uploadFile(new ByteArrayInputStream(content.getBytes("UTF-8")), fileFolderDate, custFileName);
                    jiuSiAIDelegator.uploadFile(new ByteArrayInputStream("end".getBytes("UTF-8")), fileFolderDate, custFileEndName);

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
                    colOutsourceTaskMock.setSourceId("jiusi");
                    colOutsourceTaskMock.setType("old");
                    colOutsourceTaskMock.setUploadJson(oldMock.get(custId));
                    colOutsourceTaskMock.setEnterNumDate(Long.parseLong(DateUtils.convert2Str(new Date())));
                    colOutsourceTaskMockList.add(colOutsourceTaskMock);
                }
                colMockService.saveMockData(colOutsourceTaskMockList);
            } catch (Exception e) {
                log.warn("保存94智能埋点日志异常：", e);
            }
        }
    }

    @Override
    public void uploadAresData(List<ColOutsourceTask> data, C2OTaskBatchBo taskBatchBo) {

        C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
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
            for (ColOutsourceTask colOutsourceTask : data) {
                try {
                    //生成cust文件
                    StringBuffer custSbTmp = new StringBuffer();
                    CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(colOutsourceTask.getCusNo());
                    String  mobile = customerResp.getMobile();

                    CollectionCaseInfoExample example = new CollectionCaseInfoExample();
                    example.createCriteria().andCustomerNoEqualTo(colOutsourceTask.getCusNo());
                    List<CollectionCaseInfo> collectionCaseInfos = collectionCaseInfoMapper.selectByExample(example);
                    //查询客户逾期信息
                    CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(collectionCaseInfos.get(0).getUid());
                    if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {  // 已还款
                        paymentIds.add(colOutsourceTask.getId());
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
                    custSbTmp.append(colOutsourceTask.getCusNo());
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
                    //逾期天数，需check
                    Date longestExceedDate = customerExceedInfo.getLongestExceedDate();
                    Date now =new Date();
                    Long l = (now.getTime() - longestExceedDate.getTime()) / (1000 * 60 * 60 * 24);
                    custSbTmp.append(l.intValue());
                    custSbTmp.append("|");
                    //应还金额
                    custSbTmp.append(customerExceedInfo.getLeftAmount().doubleValue() + "");
                    custSbTmp.append("|");
                    //批次号
                    custSbTmp.append(colOutsourceTask.getBatchNo());
                    custSbTmp.append("|");
                    //联系人号码
                    custSbTmp.append("|");
                    custSbTmp.append("|");

                    //uid
                    custSbTmp.append(collectionCaseInfos.get(0).getUid());
                    custSbTmp.append("|");
                    //策略code
                    custSbTmp.append(strategyCode);
                    custSbTmp.append("|");
                    //还款卡信息
                    OrdersInfo ordersInfo = customerExceedInfo.getOrdersInfoList().get(0);
//                    Map<String,String> defaultDebitCardReq = Maps.newHashMap();
//                    defaultDebitCardReq.put("systemNo", "HB");
//                    if (EnumUtils.isValidEnum(BizTypeCode.class, ordersInfo.getBusinessType())) {
//                        defaultDebitCardReq.put("bizType", ordersInfo.getBusinessType());
//                    } else {
//                        defaultDebitCardReq.put("bizType", BizTypeCode.BALANCE_TRANSFER.name());
//                    }
//                    defaultDebitCardReq.put("uid", collectionCaseInfos.get(0).getUid());
//                    defaultDebitCardReq.put("requestSource", "collection");
//                    defaultDebitCardReq.put("assetBank", ordersInfo.getBank());
//                    DefaultDebitCardResp defaultDebitCardResp = cardengineFeignDelegator.fetchDefaultDebitCard(defaultDebitCardReq);
                    // 存款卡尾号
//                    try {
                        custSbTmp.append("");
//                    } catch (Exception e) {
//                        log.warn("获取银行卡号异常：{}", JSONObject.toJSONString(defaultDebitCardResp));
//                    }
                    custSbTmp.append("|");
                    // 存款银行
                    custSbTmp.append("");
                    custSbTmp.append("|");
                    //服务类型
                    custSbTmp.append(outSource94aiQueueMap.get("serviceType"));

                    custSbTmp.append("\r\n");

                    custSb.append(custSbTmp);
                    successIds.add(colOutsourceTask.getId());
                    try {
                        oldMock.put(colOutsourceTask.getCusNo(), custSbTmp.toString());
                    }catch (Exception e) {
                        log.warn("旧94智能埋点日志记录异常：{}", JSON.toJSONString(colOutsourceTask), e);
                    }
                } catch (Exception e) {
                    errorIds.add(colOutsourceTask.getId());
                    log.warn("上传数据到94智能，组装文件异常：{}", JSONObject.toJSONString(colOutsourceTask) ,e);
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
                    log.info("JiuSiTaskHandle加密完成");
                }

                String fileNameDate = DateUtils.convert2Str(new Date(), "yyyyMMddHHmmss");
                String fileFolderDate = DateUtils.convert2Str(new Date(), "yyyyMMdd");

                String custFileName = "huanbei-" + fileNameDate +"-"+strategyCode+ "-cust.txt";
                String custFileEndName = "huanbei-" + fileNameDate +"-"+strategyCode+ "-cust.end";
                try {
                    jiuSiAIDelegator.uploadFile(new ByteArrayInputStream(content.getBytes("UTF-8")), fileFolderDate, custFileName);
                    jiuSiAIDelegator.uploadFile(new ByteArrayInputStream("end".getBytes("UTF-8")), fileFolderDate, custFileEndName);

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

        }

    }

    @Override
    public void updateOutsourceData(List<ColOutsourceTask> data, C2OTaskBatchBo taskBatchBo) {
        if (CollectionUtils.isNotEmpty(data)) {

            C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
            Integer overdueHour = outSourceConf.getOverdueHour();
            Map<String, String> outSource94aiQueueMap = configs.getOutSourceJiuSiaiQueueMap().get(taskBatchBo.getOutSourceId());
            String strategyCode = outSource94aiQueueMap.get("strategyCode");
            OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("jiusi_ai");
//            log.info("调用94催收更新案件为{}",JSONObject.toJSONString(data));
            for (ColOutsourceTask colOutsourceTask : data) {

                try {
                    RepayRecordResp res = null;
                    JiuSiRepayRecordReq repayRecordReq;
                    String uid  ="";
                    if (taskBatchBo.getCaseSource().equals("amque")){
                        TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(colOutsourceTask.getCustId());
                        TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
                        tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());
                        List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);
                        Preconditions.checkArgument(CollectionUtils.isNotEmpty(tCustomerInfoExts), "客户扩展信息为空");
                        uid = tCustomerInfoExts.get(0).getUid();
                    }
                    if (taskBatchBo.getCaseSource().equals("ares")){
                        CollectionCaseInfoExample example = new CollectionCaseInfoExample();
                        example.createCriteria().andCustomerNoEqualTo(colOutsourceTask.getCusNo());
                        List<CollectionCaseInfo> collectionCaseInfos = collectionCaseInfoMapper.selectByExample(example);
                        uid = collectionCaseInfos.get(0).getUid();

                    }
                    CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(uid);

                    //客户电话信息 is_cell_phone="Y"and is_default="Y" and is_available="Y"and is_deleted='N'

                    String mobile = null;
                    if(StringUtils.equalsIgnoreCase(taskBatchBo.getCaseSource(),"amque")){

                        TCustomerPhoneInfoExample example = new TCustomerPhoneInfoExample();
                        example.createCriteria()
                                .andCustIdEqualTo(colOutsourceTask.getCustId())
                                .andIsCellPhoneEqualTo("Y")
                                .andIsDefaultEqualTo("Y")
                                .andIsAvailableEqualTo("Y")
                                .andIsDeletedEqualTo("N");
                        List<TCustomerPhoneInfo> tCustomerPhoneInfoList = tCustomerPhoneInfoMapper.selectByExample(example);
                        if (CollectionUtils.isNotEmpty(tCustomerPhoneInfoList)) {
                            mobile = tCustomerPhoneInfoList.get(0).getPhoneNumber();
                        } else {
                            CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(colOutsourceTask.getCusNo());
                            mobile = customerResp.getMobile();
                        }
                    }else{
                        CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(colOutsourceTask.getCusNo());
                        mobile = customerResp.getMobile();
                    }
                    // 应还金额为0，就停止催收
                    if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                        colOutsourceTask.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE.toString());
                        colOutsourceTask.setEndDate(new Date());
                        colOutsourceTask.setRepAmt(new BigDecimal("0"));

                        repayRecordReq = JiuSiRepayRecordReq
                                .builder()
                                .requestCode(outSourceParamConf.getJiusiRequestCode())
                                .custNo(colOutsourceTask.getCusNo())
                                .overdueDays("0")
                                .repayAmt("0")
                                .tel(mobile)
                                .srCode(strategyCode)
                                .flag("1")
                                .build();
                        res = jiuSiAIDelegator.repayRecord(repayRecordReq);
                    } else {
                        if (colOutsourceTask.getRepAmt() == null
                                || colOutsourceTask.getRepAmt().compareTo(customerExceedInfo.getLeftAmount()) != 0) {
                            Date longestExceedDate = customerExceedInfo.getLongestExceedDate();
                            Date now = new Date();
                            Long l = (now.getTime() - longestExceedDate.getTime()) / (1000 * 60 * 60 * 24);
                            repayRecordReq = JiuSiRepayRecordReq
                                    .builder()
                                    .requestCode(outSourceParamConf.getJiusiRequestCode())
                                    .custNo(colOutsourceTask.getCusNo())
                                    .overdueDays(String.valueOf(l.intValue()))
                                    .repayAmt(customerExceedInfo.getLeftAmount().toString())
                                    .tel(mobile)
                                    .srCode(strategyCode)
                                    .flag("0")
                                    .build();

                            res = jiuSiAIDelegator.repayRecord(repayRecordReq);
                        } else {
                            continue;
                        }

                        colOutsourceTask.setRepAmt(customerExceedInfo.getLeftAmount());
                        colOutsourceTask.setStatus(CollectionTaskBatchStatusEnum.UPDATE_CASE.toString());
                    }
//                    log.info("更新结果：{}", JSONObject.toJSONString(colOutsourceTask));
                    // 更新成功了，这里做本地数据更新
                    if (res != null && "1".equals(res.getRetCode())) {
                        colOutsourceTask.setCreatedAt(null);
                        colOutsourceTask.setUpdatedAt(null);
                        colOutsourceTaskMapper.updateByPrimaryKeySelective(colOutsourceTask);
                    } else if (res == null || "-1".equals(res.getRetCode())) {
                        log.error("调取94智能更新接口异常：{}，{}，{}", JSONObject.toJSONString(repayRecordReq), JSONObject.toJSONString(res), JSONObject.toJSONString(colOutsourceTask));
                    } else {
                        log.info("调取94智能更新接口：{}，{}", JSONObject.toJSONString(res), JSONObject.toJSONString(colOutsourceTask));
                    }
                } catch (Exception e) {
                    log.warn("调取94智能停催接口异常：{}，{}", JSONObject.toJSONString(colOutsourceTask), JSONObject.toJSONString(colOutsourceTask), e);
                }

            }

        }
    }

}
