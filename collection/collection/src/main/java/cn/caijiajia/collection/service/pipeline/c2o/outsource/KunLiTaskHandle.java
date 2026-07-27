package cn.caijiajia.collection.service.pipeline.c2o.outsource;

import cn.caijiajia.collection.amque.domain.TCollectionTask;
import cn.caijiajia.collection.amque.domain.TCustomer;
import cn.caijiajia.collection.amque.domain.TCustomerInfoExt;
import cn.caijiajia.collection.amque.domain.TCustomerInfoExtExample;
import cn.caijiajia.collection.amque.mapper.*;
import cn.caijiajia.collection.bo.CustomerExceedInfo;
import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
import cn.caijiajia.collection.collectionengine.domain.CollectionCaseInfo;
import cn.caijiajia.collection.collectionengine.mapper.CollectionCaseInfoMapper;
import cn.caijiajia.collection.common.constant.Col2OutsourceTaskStatusEnum;
import cn.caijiajia.collection.common.constant.CollectionTaskBatchStatusEnum;
import cn.caijiajia.collection.common.constant.DistributedLockConstant;
import cn.caijiajia.collection.common.req.yundianmao.ImportCaseBaseInfoReq;
import cn.caijiajia.collection.common.req.yundianmao.UpdateCaseReq;
import cn.caijiajia.collection.common.resp.yundianmao.GetBatchTokenResp;
import cn.caijiajia.collection.common.resp.yundianmao.GetTokenResp;
import cn.caijiajia.collection.common.resp.yundianmao.ImportCaseBaseInfoResp;
import cn.caijiajia.collection.common.resp.yundianmao.UpdateCaseResp;
import cn.caijiajia.collection.configuration.C2OParamConf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.constant.outsourcing.SourceCodeEnum;
import cn.caijiajia.collection.datahub.domain.AdsAppCollectAiAssistCustomerDetailRestworkersDf;
import cn.caijiajia.collection.datahub.domain.AdsAppCollectAiAssistCustomerDetailRestworkersDfExample;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectAiAssistCustomerDetailRestworkersDfMapper;
import cn.caijiajia.collection.delegator.CardengineFeignDelegator;
import cn.caijiajia.collection.delegator.FeignClientDelegator;
import cn.caijiajia.collection.delegator.LoanDelegator;
import cn.caijiajia.collection.delegator.YdmDelegator;
import cn.caijiajia.collection.domain.ColOutsourceTask;
import cn.caijiajia.collection.domain.ColOutsourceTaskExample;
import cn.caijiajia.collection.mapper.ColOutsourceTaskMapper;
import cn.caijiajia.collection.service.ColMockService;
import cn.caijiajia.collection.service.OrderInfoService;
import cn.caijiajia.collection.service.PersonService;
import cn.caijiajia.collection.service.ares.CaseInfoService;
import cn.caijiajia.collection.service.batch.TCollectionTaskService;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.DesensitizedUtils;
import cn.caijiajia.personas.common.req.QueryLatestForm;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.ConstactResponse;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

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
public class KunLiTaskHandle extends AbstractOutSourceHandle {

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
    private YdmDelegator ydmDelegator;

    @Autowired
    private TCollectionCaseMapper tCollectionCaseMapper;

    @Autowired
    private CardengineFeignDelegator cardengineFeignDelegator;

    @Autowired
    private ColMockService colMockService;

    @Autowired
    private TCustContactLinkInfoMapper tCustContactLinkInfoMapper;

//    @Autowired
//    private CollectionTaskBatchMapper collectionTaskBatchMapper;

//    @Autowired
//    private CollectionFCollectionAiTaskMapper datahubTaskMapper;

    @Autowired
    private PersonService personService;
    @Autowired
    private CollectionCaseInfoMapper collectionCaseInfoMapper;
    @Autowired
    private CaseInfoService caseInfoService;
    @Autowired
    private AdsAppCollectAiAssistCustomerDetailRestworkersDfMapper adsAppCollectAiAssistCustomerDetailRestworkersDfMapper;

    @Override
    public int countC2OTask(C2OTaskBatchBo taskBo, C2OParamConf.OutSourceConf outSourceConf) {
        int count = 0;
        if(taskBo.getCaseSource().equals("ares")){
            count = collectionCaseInfoMapper.countC2OTaskByDate(DateUtils.getTimeAtStartOfDay(now()),
                    DateUtils.getTimeAtEndOfDay(now()),taskBo.getRuleCodes());
        }
        if(taskBo.getCaseSource().equals("amque")){
            Map<String, String> manualQueue = configs.getManualQueue();
            if(manualQueue.containsKey(String.valueOf(outSourceConf.getQueueId()))){
                count = tCollectionTaskService.countNewC2OManualTaskByDate(SourceCodeEnum.KL.name());
            }else{
                count = tCollectionTaskService.countC2OTaskByDate(outSourceConf.getQueueId());

            }
        }
        return count;
    }

    @Override
    public String getBatchNo(C2OTaskBatchBo taskBatchBo) {
        GetBatchTokenResp batchToken = ydmDelegator.getBatchToken();
        return batchToken.getData();
//        return taskBatchBo.getOutSourceId() + "_" + new DateTime(new Date()).toString(DateUtils.YMD);
    }

    @Override
    public void saveTaskForCollection(TCollectionTask data, C2OTaskBatchBo param) {
        //redis锁
        String key = DistributedLockConstant.C2O_SAVE_TASK_LOCK + data.getCustId();
        Map<String, String> manualQueue = configs.getManualQueue();
        if(manualQueue.containsKey(String.valueOf(data.getQueueId()))){
            key = DistributedLockConstant.C2O_SAVE_TASK_LOCK + data.getIsLongTerm();
        }

        try {
            //开启锁，防止重复入库
            distributedLock.lock(key);
            //1、查询客户信息
            ColOutsourceTask batch ;
            if(manualQueue.containsKey(String.valueOf(data.getQueueId()))){
                batch = buildColOutsourceManualTaskInfo(data);
            }else{
                batch = buildColOutsourceTaskInfo(data);
            }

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
            log.warn("外包[鲲鲤]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
        } finally {
            //释放锁
            distributedLock.unlock(key);
        }
    }

    @Override
    public void saveDataToCollection(CollectionCaseInfo collectionCaseInfo, C2OTaskBatchBo param) {
        //redis锁
        String key = DistributedLockConstant.C2O_SAVE_TASK_LOCK + collectionCaseInfo.getCustomerNo();

        try {
            //开启锁，防止重复入库
            distributedLock.lock(key);
            //1、查询客户信息
            ColOutsourceTask batch = buildAresColOutsourceTaskInfo(param,collectionCaseInfo);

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
            log.warn("外包[94智能]推送-amq2col数据异常：{}", JSONObject.toJSONString(collectionCaseInfo), e);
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
            log.warn("外包[鲲鲤]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
            batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_EXCEPTION.name());
            batch.setEndDate(new Date());
        }
        return batch;
    }

    private ColOutsourceTask buildColOutsourceManualTaskInfo(TCollectionTask data) {
        AdsAppCollectAiAssistCustomerDetailRestworkersDfExample adsExample= new AdsAppCollectAiAssistCustomerDetailRestworkersDfExample();
        adsExample.createCriteria().andIdEqualTo(data.getId().intValue());

        List<AdsAppCollectAiAssistCustomerDetailRestworkersDf> adsAppCollectAiAssistCustomerDetailRestworkersDfs = adsAppCollectAiAssistCustomerDetailRestworkersDfMapper.selectByExample(adsExample);
//        CollectionFCollectionAiTask dataHubTask = datahubTaskMapper.queryById(data.getId().intValue());
//        TCustomerExample tCustomerExample = new TCustomerExample();
//        tCustomerExample.createCriteria().andCustomerCodeEqualTo(dataHubTask.getCusNo());
//        List<TCustomer> tCustomerInfoExts = tCustomerMapper.selectByExample(tCustomerExample);
//        Preconditions.checkArgument(CollectionUtils.isNotEmpty(tCustomerInfoExts)
//                , "tCustomerInfoExts信息为空：" + JSONObject.toJSONString(data));
        AdsAppCollectAiAssistCustomerDetailRestworkersDf adsAppCollectAiAssistCustomerDetailRestworkersDf = adsAppCollectAiAssistCustomerDetailRestworkersDfs.get(0);
        ColOutsourceTask batch = new ColOutsourceTask();

        batch.settCollectionTaskId(data.getId());
        batch.setCaseId(data.getId());
        batch.setCustId(data.getId());
        batch.setCusNo(adsAppCollectAiAssistCustomerDetailRestworkersDf.getCusNo());

        //身份证保证同一个custId是一个，所以查询原来是否分派，分派即使用以前的，没有就新生成
        ColOutsourceTaskExample example = new ColOutsourceTaskExample();
        example.createCriteria().andCusNoEqualTo(adsAppCollectAiAssistCustomerDetailRestworkersDf.getCusNo()).andCertCodeIsNotNull();
        List<ColOutsourceTask> collectionTaskBatches = colOutsourceTaskMapper.selectByExample(example);
        if (collectionTaskBatches != null && collectionTaskBatches.size() > 0) {
            batch.setCertCode(collectionTaskBatches.get(0).getCertCode());
        }else{
            // 查询用户基本信息
            List<UserApplyInfoResp> userInfoList = FeignClientDelegator.doDelegate(
                    () -> personService.getUserApplyInfo(UserApplyInfoReq.builder().uid(adsAppCollectAiAssistCustomerDetailRestworkersDf.getUid()).build()),
                    "根据uid查询用户申请信息",
                    "collection:getUserApplyInfo:connectTimeout",
                    "collection:getUserApplyInfo:readTimeout");
            if (CollectionUtils.isNotEmpty(userInfoList)) {
                UserApplyInfoResp userApplyInfoResp = userInfoList.get(0);
                batch.setCertCode(DesensitizedUtils.desensitization(userApplyInfoResp.getIdentificationNo()));
            }
        }
        try {
            CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(adsAppCollectAiAssistCustomerDetailRestworkersDf.getUid());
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
            log.warn("外包[鲲鲤]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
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
            log.warn("外包[鲲鲤]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
            batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_EXCEPTION.name());
            batch.setEndDate(new Date());
        }
        return batch;
    }

    @Override
    public void uploadData(List<ColOutsourceTask> collectionTaskBatchList, C2OTaskBatchBo param) {
        C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(param.getOutSourceId());
        if (CollectionUtils.isNotEmpty(collectionTaskBatchList)) {//有在init的数据，就上传
            //3、调取云电猫上传接口，上传数据
            //3.1 封装请求参数
            ImportCaseBaseInfoReq importCaseReq = getImportCaseBaseInfoReq(collectionTaskBatchList, param);

            if (CollectionUtils.isNotEmpty(importCaseReq.getCaseBaseInfoList())) {
                //3.2 获取令牌 token
                GetTokenResp getTokenResp = ydmDelegator.getToken();

                importCaseReq.setToken(getTokenResp.getData());
                importCaseReq.setBatchToken(param.getBatchNo());

                //3.4 调取上传接口
                ImportCaseBaseInfoResp importCaseBaseInfoResp = ydmDelegator.importCase(importCaseReq);
                //4、处理结果
                // 重复推送的案件处理
                List<String> reCustId = Lists.newArrayList();
                try {
                    ImportCaseBaseInfoResp.DataResp dataResp = importCaseBaseInfoResp.getData();
                    if (dataResp != null) {
                        Map<String, String> errorMsg = dataResp.getErrorMsg();
                        if (errorMsg != null && errorMsg.size() > 0) {
                            Iterator<String> iterator = errorMsg.keySet().iterator();
                            while (iterator.hasNext()) {
                                try {
                                    String next = iterator.next();
                                    log.warn("云电猫更新案件失败：{}，{}", next, errorMsg.get(next));
                                    if ("同一个批次录入的案件进件号重复".equals(errorMsg.get(next))) {
                                        reCustId.add(next);
                                    }

                                } catch (Exception e) {
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                }
                //循环处理所有任务
                if (importCaseBaseInfoResp.isSuccess()) {
                    for (ColOutsourceTask batch : collectionTaskBatchList) {
                        //更新批次状态
                        batch.setStatus(CollectionTaskBatchStatusEnum.UPLOADED.name());
                        batch.setUploadAt(new Date());

                        colOutsourceTaskMapper.updateByPrimaryKeySelective(batch);
                    }
                } else {
                    log.error("云电猫上传数据异常：{}", JSONObject.toJSONString(importCaseBaseInfoResp));
                }

                // 有重复推送的案件处理掉
                if (CollectionUtils.isNotEmpty(reCustId)) {
                    for (ColOutsourceTask batch : collectionTaskBatchList) {
                        if (reCustId.contains(batch.getCusNo())) {
                            //更新批次状态
                            batch.setStatus(CollectionTaskBatchStatusEnum.UPLOADED.name());
                            batch.setUploadAt(new Date());
                            colOutsourceTaskMapper.updateByPrimaryKeySelective(batch);
                        }
                    }
                }

            } else {
                log.error("云电猫上传数据为空");
            }
        }
    }

    @Override
    public void uploadAresData(List<ColOutsourceTask> collectionTaskBatchList, C2OTaskBatchBo taskBatchBo) {

        C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
        if (CollectionUtils.isNotEmpty(collectionTaskBatchList)) {//有在init的数据，就上传
            //3、调取云电猫上传接口，上传数据
            //3.1 封装请求参数
            ImportCaseBaseInfoReq importCaseReq = getAresImportCaseBaseInfoReq(collectionTaskBatchList, taskBatchBo);

            if (CollectionUtils.isNotEmpty(importCaseReq.getCaseBaseInfoList())) {
                //3.2 获取令牌 token
                GetTokenResp getTokenResp = ydmDelegator.getToken();

                importCaseReq.setToken(getTokenResp.getData());
                importCaseReq.setBatchToken(taskBatchBo.getBatchNo());

                //3.4 调取上传接口
                ImportCaseBaseInfoResp importCaseBaseInfoResp = ydmDelegator.importCase(importCaseReq);
                //4、处理结果
                // 重复推送的案件处理
                List<Long> reCustId = Lists.newArrayList();
                try {
                    ImportCaseBaseInfoResp.DataResp dataResp = importCaseBaseInfoResp.getData();
                    if (dataResp != null) {
                        Map<String, String> errorMsg = dataResp.getErrorMsg();
                        if (errorMsg != null && errorMsg.size() > 0) {
                            Iterator<String> iterator = errorMsg.keySet().iterator();
                            while (iterator.hasNext()) {
                                try {
                                    String next = iterator.next();
                                    log.warn("云电猫更新案件失败：{}，{}", next, errorMsg.get(next));
                                    if ("同一个批次录入的案件进件号重复".equals(errorMsg.get(next))) {
                                        reCustId.add(Long.parseLong(next));
                                    }

                                } catch (Exception e) {
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                }
                //循环处理所有任务
                if (importCaseBaseInfoResp.isSuccess()) {
                    for (ColOutsourceTask batch : collectionTaskBatchList) {
                        //更新批次状态
                        batch.setStatus(CollectionTaskBatchStatusEnum.UPLOADED.name());
                        batch.setUploadAt(new Date());

                        colOutsourceTaskMapper.updateByPrimaryKeySelective(batch);
                    }
                } else {
                    log.error("云电猫上传数据异常：{}", JSONObject.toJSONString(importCaseBaseInfoResp));
                }

                // 有重复推送的案件处理掉
                if (CollectionUtils.isNotEmpty(reCustId)) {
                    for (ColOutsourceTask batch : collectionTaskBatchList) {
                        if (reCustId.contains(batch.getCustId())) {
                            //更新批次状态
                            batch.setStatus(CollectionTaskBatchStatusEnum.UPLOADED.name());
                            batch.setUploadAt(new Date());
                            colOutsourceTaskMapper.updateByPrimaryKeySelective(batch);
                        }
                    }
                }

            } else {
                log.error("云电猫上传数据为空");
            }
        }

    }

    private ImportCaseBaseInfoReq getAresImportCaseBaseInfoReq(List<ColOutsourceTask> collectionTaskBatchList, C2OTaskBatchBo param) {
        // 需要清理的无效用户
        List<ColOutsourceTask> tempCollectionTaskBatch = Lists.newArrayList();
        Map<String, C2OParamConf.OutSourceConf> outSourceConfMap = configs.getC2OParamConf().getOutSourceConfMap();
        C2OParamConf.OutSourceConf outSourceConf = outSourceConfMap.get(param.getOutSourceId());
        //4、记录案件详细的信息
        List<ImportCaseBaseInfoReq.CaseBaseInfoVo> caseBaseInfoList = new ArrayList<>();
//        Map<String, String> manualQueue = configs.getManualQueue();

        for (ColOutsourceTask ctb : collectionTaskBatchList) {
            Double overdueAmount = ctb.getOverdueAmount().doubleValue();
            Double delegateAmount = ctb.getOverdueAmount().doubleValue();
            /**
             * 所需数据源
             */
            String caseUid = caseInfoService.getCaseUid(ctb.getCusNo());
            if (StringUtils.isEmpty(caseUid)) {
                log.warn("AI推送查询uid异常，客户号：{}", ctb.getCusNo());
                ctb.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                colOutsourceTaskMapper.updateByPrimaryKeySelective(ctb);
                continue;
            }

            String mobile =null;
            try {
                QueryLatestForm queryLatestForm =new QueryLatestForm();
                queryLatestForm.setUids(Lists.newArrayList(caseUid));
                queryLatestForm.setQuerySystem("collection");
                queryLatestForm.setUseScene("AI_CALL");
                Map<String, List<ConstactResponse>> listMap=new HashMap<>(8);
                listMap = personService.queryLatest(queryLatestForm);
                List<ConstactResponse> phoneList=Lists.newArrayList();
                for (Map.Entry<String, List<ConstactResponse>> uids : listMap.entrySet()) {
                    if(CollectionUtils.isNotEmpty(uids.getValue())){
                        phoneList.addAll(uids.getValue());
                    }
                }
                List<ConstactResponse> registerList = phoneList.stream().filter(constactResponse -> "PHONE_TYPE_REGISTER_PHONE".equals(constactResponse.getPhoneType())).collect(Collectors.toList());
                if(CollectionUtils.isNotEmpty(registerList)){
                    mobile=registerList.get(0).getPhone();
                }
            }catch (Exception e){
                log.warn("查询最新联系方式异常，caseUid：{}", caseUid);
            }

            if (StringUtils.isEmpty(mobile)) {
                continue;
            }

            UserApplyInfoReq userApplyInfoReq = UserApplyInfoReq.builder().uid(caseUid).build();

            List<UserApplyInfoResp> userApplyInfoResps = personService.getUserApplyInfo(userApplyInfoReq);
            if(CollectionUtils.isEmpty(userApplyInfoResps)){
                log.warn("AI推送查询uid异常，客户号：{}", ctb.getCusNo());
                continue;
            }
            UserApplyInfoResp userApplyInfoResp = userApplyInfoResps.get(0);


            CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(caseUid);
            if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                tempCollectionTaskBatch.add(ctb);
                ctb.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                colOutsourceTaskMapper.updateByPrimaryKeySelective(ctb);
                continue;
            } else {
                delegateAmount = customerExceedInfo.getLeftAmount().doubleValue();
                overdueAmount = customerExceedInfo.getLeftAmount().doubleValue();
            }

            //4.1 本人基础信息
            ImportCaseBaseInfoReq.CaseBaseInfoVo.RobotCaseVo robotCaseVo =
                    ImportCaseBaseInfoReq.CaseBaseInfoVo.RobotCaseVo
                            .builder()
                            .name(userApplyInfoResp.getName())
//                            .age(customerResp.getAge())
                            .gender((StringUtils.equalsIgnoreCase(userApplyInfoResps.get(0).getSex(),"男")) ? "男" : "女")
                            .mobile(mobile)
                            .loanInstitutions("还呗") //贷款机构
                            .overdueAmount(overdueAmount) //逾期总额
                            .delegateAmount(delegateAmount) //委托金额
                            .loanProductName("还呗") //借款产品名称
                            .totalPenalty(0.0) //罚滞总额
                            .overdueDates(ctb.getOverdueDates()) //逾期天数（1 代表1天）
                            .idNo(ctb.getCertCode())
                            .build();

            //4.2 案件本人的通讯录等联系人信息
            List<ImportCaseBaseInfoReq.CaseBaseInfoVo.PropertyContactVo> propertyContactVoList = new ArrayList<ImportCaseBaseInfoReq.CaseBaseInfoVo.PropertyContactVo>();
            propertyContactVoList.add(ImportCaseBaseInfoReq.CaseBaseInfoVo.PropertyContactVo
                    .builder()
                    .name(robotCaseVo.getName())
                    .detail(robotCaseVo.getMobile())
                    .type("本人电话")
                    .remark("本人")
                    .build());

            //4.3 案件信息
            ImportCaseBaseInfoReq.CaseBaseInfoVo caseBaseInfoVo =
                    ImportCaseBaseInfoReq.CaseBaseInfoVo
                            .builder()
                            .aCaseId("" + ctb.getCusNo())
                            .caseVo(robotCaseVo)
                            .contactVoList(propertyContactVoList)
                            .build();

            //数据封装到list
            caseBaseInfoList.add(caseBaseInfoVo);
        }


        //3、案件设置信息
        ImportCaseBaseInfoReq.RobotCaseSettingVo robotCaseSettingVo
                = ImportCaseBaseInfoReq.RobotCaseSettingVo
                .builder()
                //可发送模板的类型：‘0’，短信；‘1’语音和短信
                .sendType(1)
                //计划催收天数
                .planDays(outSourceConf.getPlanDays())
                //最高减免 传1，为1%
                .planDiscount(0)
                //可催收对象-对本人催收：0，否；1是
                .isSendObjectSelf(1)
                //可催收对象-对直系催收：0，否；1是
                .isSendObjectDirect(0)
                //可催收对象-对非直系催收：0，否；1是
                .isSendObjectNoDirect(0)
                //可催收对象-对直系催收：0，否；1是
                .isSendObjectLoseRepair(0)
                //是否立即发送：0，否("1)1,是
                .isSendNow(1)
                //发送的模板id
                .templateId(outSourceConf.getTemplateId())
                // 鲲鲤的分组策略id
                .groupId(Long.valueOf(outSourceConf.getGroupId()))
                //是否将【templateId】对应的模板立即发送给所有本人：0，否，1是
                .isSendAllSelf(1)
                .build();

        if (CollectionUtils.isNotEmpty(tempCollectionTaskBatch)) {
            collectionTaskBatchList.removeAll(tempCollectionTaskBatch);
        }

        return ImportCaseBaseInfoReq
                .builder()
                .caseBaseInfoList(caseBaseInfoList)//记录案件详细的信息
                .caseSettingVo(robotCaseSettingVo)//案件设置信息
                .build();
    }

    private ImportCaseBaseInfoReq getImportCaseBaseInfoReq(List<ColOutsourceTask> collectionTaskBatchList, C2OTaskBatchBo param) {
        // 需要清理的无效用户
        List<ColOutsourceTask> tempCollectionTaskBatch = Lists.newArrayList();
        Map<String, C2OParamConf.OutSourceConf> outSourceConfMap = configs.getC2OParamConf().getOutSourceConfMap();
        C2OParamConf.OutSourceConf outSourceConf = outSourceConfMap.get(param.getOutSourceId());
        //4、记录案件详细的信息
        List<ImportCaseBaseInfoReq.CaseBaseInfoVo> caseBaseInfoList = new ArrayList<>();
        Map<String, String> manualQueue = configs.getManualQueue();
        if(manualQueue.containsKey(String.valueOf(outSourceConf.getQueueId()))){
            uploadManual(collectionTaskBatchList,caseBaseInfoList,tempCollectionTaskBatch);
        }else{
            uploadNormal(collectionTaskBatchList,caseBaseInfoList,tempCollectionTaskBatch);
        }

        //3、案件设置信息
        ImportCaseBaseInfoReq.RobotCaseSettingVo robotCaseSettingVo
                = ImportCaseBaseInfoReq.RobotCaseSettingVo
                .builder()
                //可发送模板的类型：‘0’，短信；‘1’语音和短信
                .sendType(1)
                //计划催收天数
                .planDays(outSourceConf.getPlanDays())
                //最高减免 传1，为1%
                .planDiscount(0)
                //可催收对象-对本人催收：0，否；1是
                .isSendObjectSelf(1)
                //可催收对象-对直系催收：0，否；1是
                .isSendObjectDirect(0)
                //可催收对象-对非直系催收：0，否；1是
                .isSendObjectNoDirect(0)
                //可催收对象-对直系催收：0，否；1是
                .isSendObjectLoseRepair(0)
                //是否立即发送：0，否("1)1,是
                .isSendNow(1)
                //发送的模板id
                .templateId(outSourceConf.getTemplateId())
                // 鲲鲤的分组策略id
                .groupId(Long.valueOf(outSourceConf.getGroupId()))
                //是否将【templateId】对应的模板立即发送给所有本人：0，否，1是
                .isSendAllSelf(1)
                .build();

        if (CollectionUtils.isNotEmpty(tempCollectionTaskBatch)) {
            collectionTaskBatchList.removeAll(tempCollectionTaskBatch);
        }

        return ImportCaseBaseInfoReq
                .builder()
                .caseBaseInfoList(caseBaseInfoList)//记录案件详细的信息
                .caseSettingVo(robotCaseSettingVo)//案件设置信息
                .build();
    }

    @Override
    public void updateOutsourceData(List<ColOutsourceTask> data, C2OTaskBatchBo taskBatchBo) {
        if (CollectionUtils.isNotEmpty(data)) {
            List<ColOutsourceTask> result = Lists.newArrayList();

            UpdateCaseReq req = new UpdateCaseReq();

            // 为了兼容老数据，这里存在对象处理异常情况，异常抓取掉
            // 对象根据collection.pipeline_task.request_param来反序列化生产的对象ydmTaskBatchBo
            // 但是这次改造，把对象做了变更，造成历史数据无法反序列化，这里给一个历史最大过期天数作为默认值，可以处理历史数据
            // 现有数据不用担心，有接缴款消息loan.exchange.repaySuccessForAmqu作为处理还款数据
            // 就是线上会有异常，待修复

            //1、1  停催
            List<UpdateCaseReq.Case> list = new ArrayList<UpdateCaseReq.Case>();

            for (ColOutsourceTask collectionTaskBatch : data) {
                UpdateCaseReq.Case caseReq = UpdateCaseReq.Case
                        .builder()
                        .batchNo(collectionTaskBatch.getBatchNo())
                        .caseId(collectionTaskBatch.getCusNo())
                        .build();
                try {
                    String caseUid = caseInfoService.getCaseUid(collectionTaskBatch.getCusNo());
                    if (StringUtils.isEmpty(caseUid)) {
                        collectionTaskBatch.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.toString());
                        colOutsourceTaskMapper.updateByPrimaryKeySelective(collectionTaskBatch);
                        log.warn("案件异常，无客户信息：{}", JSONObject.toJSONString(collectionTaskBatch));
                        continue;
                    }
                    CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(caseUid);
                    // 应还金额为0，就停止催收
                    if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                        caseReq.setCaseStatus("核实还款");
                        log.info("提交更新鲲鲤案件信息{}",caseReq);
                        collectionTaskBatch.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE.toString());
                        collectionTaskBatch.setEndDate(new Date());
                        collectionTaskBatch.setRepAmt(new BigDecimal("0"));
                    } else {
                        caseReq.setOverdueAmount(customerExceedInfo.getLeftAmount().toString());
                        try {
//                                collectionTaskBatch.setExceedDate(customerExceedInfo.getLongestExceedDate());
                            caseReq.setOverdueDates(DateUtils.daysOfTwo(new Date(), customerExceedInfo.getLongestExceedDate()));
                            collectionTaskBatch.setOverdueDates(DateUtils.daysOfTwo(new Date(), customerExceedInfo.getLongestExceedDate()));
                        } catch (Exception e) {
                        }
                        collectionTaskBatch.setRepAmt(customerExceedInfo.getLeftAmount());
                        collectionTaskBatch.setStatus(CollectionTaskBatchStatusEnum.UPDATE_CASE.toString());
                    }

                } catch (Exception e) {
                    collectionTaskBatch.setStatus(CollectionTaskBatchStatusEnum.UPDATE_CASE.toString());
                    log.error("案件异常：{}", JSONObject.toJSONString(collectionTaskBatch), e);
                }
                list.add(caseReq);

                result.add(collectionTaskBatch);
            }

            req.setCases(list);
            log.info("提交更新鲲鲤案件状态内容为{}",req);
            //1、2 更新
            UpdateCaseResp res = ydmDelegator.updateCase(req);

            if (res.isSuccess()) {

                // 更新成功处理他们的状态
                for (ColOutsourceTask collectionTaskBatch : result) {
                    collectionTaskBatch.setCreatedAt(null);
                    collectionTaskBatch.setUpdatedAt(null);
                    colOutsourceTaskMapper.updateByPrimaryKeySelective(collectionTaskBatch);
                }

            } else {
                log.error("调取云电猫停催接口异常：" + JSONObject.toJSONString(res));
            }
        }
    }

    private void uploadManual(List<ColOutsourceTask> collectionTaskBatchList,List<ImportCaseBaseInfoReq.CaseBaseInfoVo> caseBaseInfoList,List<ColOutsourceTask> tempCollectionTaskBatch){
        for (ColOutsourceTask ctb : collectionTaskBatchList) {
            String caseUid = caseInfoService.getCaseUid(ctb.getCusNo());
            if (StringUtils.isEmpty(caseUid)) {
                log.warn("AI推送查询uid异常，客户号：{}", ctb.getCusNo());
                ctb.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                colOutsourceTaskMapper.updateByPrimaryKeySelective(ctb);
                continue;
            }
            UserApplyInfoReq userApplyInfoReq = UserApplyInfoReq.builder().uid(caseUid).build();
            List<UserApplyInfoResp> userApplyInfoResps = personService.getUserApplyInfo(userApplyInfoReq);
            if(CollectionUtils.isEmpty(userApplyInfoResps)){
                log.warn("AI推送查询uid异常，客户号：{}", ctb.getCusNo());
                ctb.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                colOutsourceTaskMapper.updateByPrimaryKeySelective(ctb);
                continue;
            }
            UserApplyInfoResp userApplyInfoResp = userApplyInfoResps.get(0);
            String mobile = userApplyInfoResp.getMobile();
            CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(caseUid);
            //4.1 本人基础信息
            ImportCaseBaseInfoReq.CaseBaseInfoVo.RobotCaseVo robotCaseVo =
                    ImportCaseBaseInfoReq.CaseBaseInfoVo.RobotCaseVo
                            .builder()
                            .name(userApplyInfoResp.getName())
//                            .age(dataHubTask.get)//年龄非必须
                            .gender((StringUtils.equalsIgnoreCase(userApplyInfoResps.get(0).getSex(),"男")) ? "男" : "女")
//                        .idNo(tCustomer.getCertCode())
                            .mobile(mobile)
                            .loanInstitutions("还呗") //贷款机构
                            .overdueAmount(customerExceedInfo.getLeftAmount().doubleValue()) //逾期总额
                            .delegateAmount(customerExceedInfo.getLeftAmount().doubleValue()) //委托金额
                            .loanProductName("还呗") //借款产品名称
                            .totalPenalty(0.0) //罚滞总额
                            .overdueDates(ctb.getOverdueDates()) //逾期天数（1 代表1天）
                            .idNo(ctb.getCertCode())
                            .build();

            //4.2 案件本人的通讯录等联系人信息
            List<ImportCaseBaseInfoReq.CaseBaseInfoVo.PropertyContactVo> propertyContactVoList = new ArrayList<ImportCaseBaseInfoReq.CaseBaseInfoVo.PropertyContactVo>();
            propertyContactVoList.add(ImportCaseBaseInfoReq.CaseBaseInfoVo.PropertyContactVo
                    .builder()
                    .name(robotCaseVo.getName())
                    .detail(robotCaseVo.getMobile())
                    .type("本人电话")
                    .remark("本人")
                    .build());

            //4.3 案件信息
            ImportCaseBaseInfoReq.CaseBaseInfoVo caseBaseInfoVo =
                    ImportCaseBaseInfoReq.CaseBaseInfoVo
                            .builder()
                            .aCaseId("" + ctb.getCusNo())
                            .caseVo(robotCaseVo)
                            .contactVoList(propertyContactVoList)
                            .build();

            //数据封装到list
            caseBaseInfoList.add(caseBaseInfoVo);
        }
    }

    private void uploadNormal(List<ColOutsourceTask> collectionTaskBatchList,List<ImportCaseBaseInfoReq.CaseBaseInfoVo> caseBaseInfoList,List<ColOutsourceTask> tempCollectionTaskBatch){
        for (ColOutsourceTask ctb : collectionTaskBatchList) {
            /**
             * 所需数据源
             */
            //客户信息
//            TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(ctb.getCustId());
//            if (tCustomer == null) {
//                tempCollectionTaskBatch.add(ctb);
//                log.warn("云电猫推送的客户信息为空：{}", JSONObject.toJSONString(ctb));
//                ctb.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
//                colOutsourceTaskMapper.updateByPrimaryKeySelective(ctb);
//                continue;
//            }
            //客户电话信息 is_cell_phone="Y"and is_default="Y" and is_available="Y"and is_deleted='N'
//            TCustomerPhoneInfoExample example = new TCustomerPhoneInfoExample();
//            example.createCriteria()
//                    .andCustIdEqualTo(ctb.getCustId())
//                    .andIsCellPhoneEqualTo("Y")
//                    .andIsDefaultEqualTo("Y")
//                    .andIsAvailableEqualTo("Y")
//                    .andIsDeletedEqualTo("N");
//            List<TCustomerPhoneInfo> tCustomerPhoneInfoList = tCustomerPhoneInfoMapper.selectByExample(example);
//            CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(ctb.getCusNo());
            String caseUid = caseInfoService.getCaseUid(ctb.getCusNo());
            if (StringUtils.isEmpty(caseUid)) {
                log.warn("AI推送查询uid异常，客户号：{}", ctb.getCusNo());
                ctb.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                colOutsourceTaskMapper.updateByPrimaryKeySelective(ctb);
                continue;
            }
            UserApplyInfoReq userApplyInfoReq = UserApplyInfoReq.builder().uid(caseUid).build();
//            UserApplyInfoReq userApplyInfoReq = UserApplyInfoReq.builder().uid(customerResp.getUid()).build();

            List<UserApplyInfoResp> userApplyInfoResps = personService.getUserApplyInfo(userApplyInfoReq);
            if(CollectionUtils.isEmpty(userApplyInfoResps)){
                log.warn("AI推送查询uid异常，客户号：{}", ctb.getCusNo());
                continue;
            }
            UserApplyInfoResp userApplyInfoResp = userApplyInfoResps.get(0);
            String mobile = userApplyInfoResp.getMobile();


            CustomerExceedInfo customerExceedInfo = orderInfoService.getPushCustT0Info(caseUid);

            //4.1 本人基础信息
            ImportCaseBaseInfoReq.CaseBaseInfoVo.RobotCaseVo robotCaseVo =
                    ImportCaseBaseInfoReq.CaseBaseInfoVo.RobotCaseVo
                            .builder()
                            .name(userApplyInfoResp.getName())
//                            .age(customerResp.getAge())
                            .gender((com.alibaba.druid.util.StringUtils.equalsIgnoreCase(userApplyInfoResps.get(0).getSex(),"男")) ? "男" : "女")
//                        .idNo(tCustomer.getCertCode())
                            .mobile(mobile)
                            .loanInstitutions("还呗") //贷款机构
                            .overdueAmount(ctb.getOverdueAmount().doubleValue()) //逾期总额
                            .delegateAmount(ctb.getOverdueAmount().doubleValue()) //委托金额
                            .loanProductName("还呗") //借款产品名称
                            .totalPenalty(0.0) //罚滞总额
                            .overdueDates(ctb.getOverdueDates()) //逾期天数（1 代表1天）
                            .idNo(ctb.getCertCode())
                            .build();

            //4.2 案件本人的通讯录等联系人信息
            List<ImportCaseBaseInfoReq.CaseBaseInfoVo.PropertyContactVo> propertyContactVoList = new ArrayList<ImportCaseBaseInfoReq.CaseBaseInfoVo.PropertyContactVo>();
            propertyContactVoList.add(ImportCaseBaseInfoReq.CaseBaseInfoVo.PropertyContactVo
                    .builder()
                    .name(robotCaseVo.getName())
                    .detail(robotCaseVo.getMobile())
                    .type("本人电话")
                    .remark("本人")
                    .build());

            //4.3 案件信息
            ImportCaseBaseInfoReq.CaseBaseInfoVo caseBaseInfoVo =
                    ImportCaseBaseInfoReq.CaseBaseInfoVo
                            .builder()
                            .aCaseId("" + ctb.getCusNo())
                            .caseVo(robotCaseVo)
                            .contactVoList(propertyContactVoList)
                            .build();

            //数据封装到list
            caseBaseInfoList.add(caseBaseInfoVo);
        }
    }

}
