package cn.caijiajia.collection.service.batch;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.collection.amque.domain.*;
import cn.caijiajia.collection.amque.mapper.TCustomerInfoExtMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerPhoneInfoMapper;
import cn.caijiajia.collection.bo.CustomerExceedInfo;
import cn.caijiajia.collection.bo.YdmTaskBatchBo;
import cn.caijiajia.collection.common.constant.Col2OutsourceTaskStatusEnum;
import cn.caijiajia.collection.common.constant.CollectionTaskBatchStatusEnum;
import cn.caijiajia.collection.common.constant.DistributedLockConstant;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.common.req.yundianmao.ImportCaseBaseInfoReq;
import cn.caijiajia.collection.common.req.yundianmao.UpdateCaseReq;
import cn.caijiajia.collection.common.resp.yundianmao.GetTokenResp;
import cn.caijiajia.collection.common.resp.yundianmao.ImportCaseBaseInfoResp;
import cn.caijiajia.collection.common.resp.yundianmao.UpdateCaseResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.datahub.domain.CollectionFCollectionAiTask;
import cn.caijiajia.collection.datahub.mapper.CollectionFCollectionAiTaskMapper;
import cn.caijiajia.collection.delegator.LoanDelegator;
import cn.caijiajia.collection.delegator.YdmDelegator;
import cn.caijiajia.collection.domain.CollectionTaskBatch;
import cn.caijiajia.collection.domain.CollectionTaskBatchExample;
import cn.caijiajia.collection.mapper.ColOutsourceTaskMapper;
import cn.caijiajia.collection.mapper.CollectionTaskBatchMapper;
import cn.caijiajia.collection.service.OrderInfoService;
import cn.caijiajia.collection.service.PersonService;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.DesensitizedUtils;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.repayengine.common.msg.RepayApplyResultMsg;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 16:57
 * @Description:云电猫任务批次定时器启动服务
 */
@Service
@Slf4j
public class CollectionTaskBatchService {

    @Autowired
    private Configs configs;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private CollectionTaskBatchMapper collectionTaskBatchMapper;

    @Autowired
    private TCustomerMapper tCustomerMapper;

    @Autowired
    private TCustomerPhoneInfoMapper tCustomerPhoneInfoMapper;

    @Autowired
    private YdmDelegator ydmDelegator;

    @Autowired
    private LoanDelegator loanFeignDelegator;

    @Autowired
    private PersonService personService;

    @Autowired
    private TCustomerInfoExtMapper tCustomerInfoExtMapper;

    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private CollectionFCollectionAiTaskMapper datahubTaskMapper;
    @Autowired
    private ColOutsourceTaskMapper colOutsourceTaskMapper;

    /**
     * @auther: changyong
     * @date: 2018/5/12 下午8:31
     * @Description: 把amque.t_collection_task的数据存储到collection.collection_task_batch
     */
    public void saveTaskForCollection(TCollectionTask data, String batchToken) {
        Map<String, String> manualQueue = configs.getManualQueue();
        if(manualQueue.containsKey(String.valueOf(data.getQueueId()))){
            saveTaskForManualCollection(data, batchToken);
        }else{
            saveTaskForNormalCollection(data, batchToken);
        }
    }

    private CollectionTaskBatch buildCollectionBatchInfo(TCollectionTask data) {
        TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(data.getCustId());

        TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
        tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());
        List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(tCustomerInfoExts)
                , "tCustomerInfoExts信息为空：" + JSONObject.toJSONString(data));
        CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(tCustomerInfoExts.get(0).getUid());

        CollectionTaskBatch batch = new CollectionTaskBatch();
        batch.settCollectionTaskId(data.getId());
        batch.setCaseId(data.getCaseId());
        batch.setCustId(data.getCustId());
//        batch.setOrderNo(tcc.getCaseCode());
        batch.setCusNo(tCustomer.getCustomerCode());

        //身份证保证同一个custId是一个，所以查询原来是否分派，分派即使用以前的，没有就新生成
        CollectionTaskBatchExample example = new CollectionTaskBatchExample();
        example.createCriteria().andCustIdEqualTo(data.getCustId()).andCertCodeIsNotNull();
        List<CollectionTaskBatch> collectionTaskBatches = collectionTaskBatchMapper.selectByExample(example);
        if (collectionTaskBatches != null && collectionTaskBatches.size() > 0) {
            batch.setCertCode(collectionTaskBatches.get(0).getCertCode());
        } else {
            batch.setCertCode(DesensitizedUtils.desensitization(tCustomer.getCertCode()));
        }

        if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
            batch.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
            batch.setEndDate(new Date());
        } else {
            batch.setStatus(CollectionTaskBatchStatusEnum.INIT.name());
        }
        batch.setTemplateId(data.getTemplateId());
        batch.setExceedDate(customerExceedInfo.getLongestExceedDate());
        batch.setRepAmt(new BigDecimal("0.0"));

        //取 欠款金额 为预期总额
        batch.setOverdueAmount(customerExceedInfo.getLeftAmount());
        try {
            batch.setOverdueDates(DateUtils.daysOfTwo(new Date(), customerExceedInfo.getLongestExceedDate()));
        } catch (Exception e) {
            batch.setOverdueDates(1);
        }
        return batch;
    }

    private ImportCaseBaseInfoReq getImportCaseBaseInfoReq(List<CollectionTaskBatch> collectionTaskBatchList, YdmTaskBatchBo param) {
        // 需要清理的无效用户
        List<CollectionTaskBatch> tempCollectionTaskBatch = Lists.newArrayList();

        //4、记录案件详细的信息
        List<ImportCaseBaseInfoReq.CaseBaseInfoVo> caseBaseInfoList = new ArrayList<>();
        Map<String, String> manualQueue = configs.getManualQueue();
        if(manualQueue.containsKey(String.valueOf(param.getYdmQueueConf().getQueueId()))){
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
                .planDays(param.getYdmQueueConf().getPlanDays())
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
                .templateId(param.getYdmQueueConf().getTemplateId())
                // 鲲鲤的分组策略id
                .groupId(param.getYdmQueueConf().getGroupId())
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

    /**
     * @auther: changyong
     * @date: 2018/5/9 下午4:04
     * @Description: 查询上传同步的task
     */
    public List<CollectionTaskBatch> getUploadedBatchData(BatchData<CollectionTaskBatch, YdmTaskBatchBo> batchData) {
        Integer batchLimit = configs.getYdmParam().getSyncOverdueBatchLimit();

        YdmTaskBatchBo ydmTaskBatchBo = batchData.getParam();

        //查询部分还款的和刚上传的
        List<String> status = new ArrayList<>();
        status.add(CollectionTaskBatchStatusEnum.UPDATE_CASE.name());
        status.add(CollectionTaskBatchStatusEnum.UPLOADED.name());
        status.add(CollectionTaskBatchStatusEnum.UPDATE_CASE_PART_TRADE.name());

        List<CollectionTaskBatch> data = batchData.getData();

        // 先获取分页处理的临界id
        // 上次处理的数据不为空，这次查询的临界值则为上次的最大id
        // 上次处理的数据为空，这次查询的临界值则为当前批次号的最小id
        Long criticalId = CollectionUtils.isNotEmpty(data)
                ? data.get(data.size() - 1).getId()
                : collectionTaskBatchMapper.getMinIdByBatchNo(ydmTaskBatchBo.getBatchToken()) - 1;

        CollectionTaskBatchExample example = new CollectionTaskBatchExample();
        example.setOrderByClause("id ASC LIMIT " + batchLimit);
        CollectionTaskBatchExample.Criteria criteria = example.createCriteria();

        criteria.andBatchNoEqualTo(ydmTaskBatchBo.getBatchToken())
                .andStatusIn(status)
                .andIdGreaterThan(criticalId);

        return collectionTaskBatchMapper.selectByExample(example);
    }

    /**
     * @auther: changyong
     * @date: 2018/5/10 下午8:09
     * @Description: 因为过期停催
     */
    public void stopCase(CollectionTaskBatch collectionTaskBatch) {

        UpdateCaseReq req = new UpdateCaseReq();

        //1、1  停催
        List<UpdateCaseReq.Case> list = new ArrayList<UpdateCaseReq.Case>();

        UpdateCaseReq.Case caseReq = UpdateCaseReq.Case
                .builder()
                .batchNo(collectionTaskBatch.getBatchNo())
                .caseId(collectionTaskBatch.getCusNo())
                .build();

        if (CollectionTaskBatchStatusEnum.STOP_CASE_BY_OVERDUE.toString()
                .equals(collectionTaskBatch.getStatus())) {//过期停催
            caseReq.setCaseStatus("停催");
        } else if (CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE.toString()
                .equals(collectionTaskBatch.getStatus())) {
            caseReq.setCaseStatus("核实还款");
        }

        list.add(caseReq);

        req.setCases(list);

        //1、2 更新
        UpdateCaseResp res = ydmDelegator.updateCase(req);

        if (res.isSuccess()) {
            CollectionTaskBatch update = new CollectionTaskBatch();
            update.setId(collectionTaskBatch.getId());
            update.setStatus(collectionTaskBatch.getStatus());
            update.setEndDate(new Date());
            update.setRepAmt(new BigDecimal("0"));

            collectionTaskBatchMapper.updateByPrimaryKeySelective(update);
        } else {
            log.warn("调取云电猫更新接口异常：" + JSONObject.toJSONString(res));
        }

    }

    public void updateOrStopCase(RepayApplyResultMsg repayApplyResultMsg) {

        if ("SUCCESS".equals(repayApplyResultMsg.getStatus().name())) {
            String uid = repayApplyResultMsg.getUid();

//            Condition<TCustomerInfoExt> tCustomerInfoExtCondition = new Condition<>(TCustomerInfoExt.class);
//            tCustomerInfoExtCondition.and().andEqual(TCustomerInfoExt::getUid, uid);
//            Hints tCustomerInfoExtHints = new Hints();
//            tCustomerInfoExtHints.ignoreNullValue(true).setSelectPropertyName("custId");
//            PageHelper.startPage(1, 10, false);
//            List<TCustomerInfoExt> columnByCondition = tCustomerInfoExtMapper.findColumnByCondition(tCustomerInfoExtCondition, tCustomerInfoExtHints);

            TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
            tCustomerInfoExtExample.createCriteria().andUidEqualTo(uid);
            PageHelper.startPage(1, 10, false);
            List<TCustomerInfoExt> columnByCondition = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);
            if (CollectionUtils.isEmpty(columnByCondition)) {
                return ;
            }

            List<String> statusList = new ArrayList<>();
            statusList.add(CollectionTaskBatchStatusEnum.UPDATE_CASE.name());
            statusList.add(CollectionTaskBatchStatusEnum.UPLOADED.name());
            statusList.add(CollectionTaskBatchStatusEnum.UPDATE_CASE_PART_TRADE.name());
            CollectionTaskBatchExample example = new CollectionTaskBatchExample();
            example.createCriteria().andCustIdEqualTo(columnByCondition.get(0).getCustId()).andStatusIn(statusList);
            List<CollectionTaskBatch> collectionTaskBatchList = collectionTaskBatchMapper.selectByExample(example);
            if (CollectionUtils.isEmpty(collectionTaskBatchList)) {
                return;
            }

            for (CollectionTaskBatch collectionTaskBatch : collectionTaskBatchList) {
                CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(uid);

                // 应还金额为0，就停止催收
                if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                    collectionTaskBatch.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE.toString());
                    stopCase(collectionTaskBatch);
                } else {
                    collectionTaskBatch.setRepAmt(customerExceedInfo.getLeftAmount());
                    updateCaseByPlanInfo(collectionTaskBatch);
                }

            }
        }

    }

    private void updateCaseByPlanInfo(CollectionTaskBatch collectionTaskBatch) {
        UpdateCaseReq.Case caseReq = UpdateCaseReq.Case
                .builder()
                .batchNo(collectionTaskBatch.getBatchNo())
                .caseId(String.valueOf(collectionTaskBatch.getCustId()))
//                                .caseStatus("推送返回的更新参数值")
                .overdueAmount(collectionTaskBatch.getRepAmt().toPlainString())
                .build();

        //  通知云电猫停催的list
        List<UpdateCaseReq.Case> list = new ArrayList<UpdateCaseReq.Case>();
        list.add(caseReq);
        UpdateCaseReq req = new UpdateCaseReq();
        req.setCases(list);
        UpdateCaseResp res = ydmDelegator.updateCase(req);

        if (res.isSuccess()) {
            CollectionTaskBatch updateRecord = new CollectionTaskBatch();
            updateRecord.setRepAmt(collectionTaskBatch.getRepAmt());
            updateRecord.setId(collectionTaskBatch.getId());
            updateRecord.setStatus(CollectionTaskBatchStatusEnum.UPDATE_CASE.toString());
            collectionTaskBatchMapper.updateByPrimaryKeySelective(updateRecord);
        } else  {
            log.warn("调取云电猫更新接口异常：" + JSONObject.toJSONString(res));
        }

    }

    /**
     * @auther: changyong
     * @date: 2018/5/8 下午7:45
     * @Description:上传案件数据到云电猫服务 v2版本
     */
    public void uploadTaskToYdmV2(List<CollectionTaskBatch> collectionTaskBatchList, YdmTaskBatchBo param) {

        if (collectionTaskBatchList != null && collectionTaskBatchList.size() > 0) {//有在init的数据，就上传
            //3、调取云电猫上传接口，上传数据
            //3.1 封装请求参数
            ImportCaseBaseInfoReq importCaseReq = getImportCaseBaseInfoReq(collectionTaskBatchList, param);

            if (CollectionUtils.isNotEmpty(importCaseReq.getCaseBaseInfoList())) {
                //3.2 获取令牌 token
                GetTokenResp getTokenResp = ydmDelegator.getToken();

                importCaseReq.setToken(getTokenResp.getData());
                importCaseReq.setBatchToken(param.getBatchToken());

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
                    for (CollectionTaskBatch batch : collectionTaskBatchList) {
                        //更新批次状态
                        batch.setStatus(CollectionTaskBatchStatusEnum.UPLOADED.name());
                        batch.setUploadAt(new Date());

                        collectionTaskBatchMapper.updateByPrimaryKeySelective(batch);
                    }
                } else {
                    log.error("云电猫上传数据异常：{}", JSONObject.toJSONString(importCaseBaseInfoResp));
                }

                // 有重复推送的案件处理掉
                if (CollectionUtils.isNotEmpty(reCustId)) {
                    for (CollectionTaskBatch batch : collectionTaskBatchList) {
                        if (reCustId.contains(batch.getCustId())) {
                            //更新批次状态
                            batch.setStatus(CollectionTaskBatchStatusEnum.UPLOADED.name());
                            batch.setUploadAt(new Date());
                            collectionTaskBatchMapper.updateByPrimaryKeySelective(batch);
                        }
                    }
                }

            } else {
                log.error("云电猫上传数据为空");
            }

        }

    }

    /**
     * @author changyong
     * @date 2019/4/10 | 3:42 PM
     * @Description: 分批处理案件
     * @param:
     * @return:
     */
    public void updateCaseV2(List<CollectionTaskBatch> collectionTaskBatchList, YdmTaskBatchBo ydmTaskBatchBo) {

        List<CollectionTaskBatch> result = Lists.newArrayList();

        UpdateCaseReq req = new UpdateCaseReq();

        // 为了兼容老数据，这里存在对象处理异常情况，异常抓取掉
        // 对象根据collection.pipeline_task.request_param来反序列化生产的对象ydmTaskBatchBo
        // 但是这次改造，把对象做了变更，造成历史数据无法反序列化，这里给一个历史最大过期天数作为默认值，可以处理历史数据
        // 现有数据不用担心，有接缴款消息loan.exchange.repaySuccessForAmqu作为处理还款数据
        // 就是线上会有异常，待修复
        Integer overdueHour = 96;
        try {
            overdueHour = ydmTaskBatchBo.getYdmQueueConf().getOverdueHour();
        } catch (Exception e) {
        }

        //1、1  停催
        List<UpdateCaseReq.Case> list = new ArrayList<UpdateCaseReq.Case>();

        for (CollectionTaskBatch collectionTaskBatch : collectionTaskBatchList) {
            UpdateCaseReq.Case caseReq = UpdateCaseReq.Case
                    .builder()
                    .batchNo(collectionTaskBatch.getBatchNo())
                    .caseId(String.valueOf(collectionTaskBatch.getCustId()))
                    .build();

            if (((System.currentTimeMillis() - collectionTaskBatch.getCreatedAt().getTime())
                    / (1000 * 3600))
                    >= overdueHour) {//过期了停催
                caseReq.setCaseStatus("停催");
                collectionTaskBatch.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_OVERDUE.toString());
                collectionTaskBatch.setEndDate(new Date());
            } else {

                try {
                    CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(collectionTaskBatch.getCusNo());
                    if (customerResp != null) {
                        CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(customerResp.getUid());
                        // 应还金额为0，就停止催收
                        if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                            caseReq.setCaseStatus("核实还款");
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
                    } else {
                        collectionTaskBatch.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.toString());
                        log.warn("案件异常，无客户信息：{}", JSONObject.toJSONString(collectionTaskBatch));
                    }
                } catch (Exception e) {
                    collectionTaskBatch.setStatus(CollectionTaskBatchStatusEnum.UPDATE_CASE.toString());
                    log.error("案件异常：{}", JSONObject.toJSONString(collectionTaskBatch), e);
                }

            }

            list.add(caseReq);

            result.add(collectionTaskBatch);
        }

        req.setCases(list);

        //1、2 更新
        UpdateCaseResp res = ydmDelegator.updateCase(req);

        if (res.isSuccess()) {

            // 更新成功处理他们的状态
            for (CollectionTaskBatch collectionTaskBatch : result) {
                collectionTaskBatch.setCreatedAt(null);
                collectionTaskBatch.setUpdatedAt(null);
                collectionTaskBatchMapper.updateByPrimaryKeySelective(collectionTaskBatch);
            }

        }else {
            log.error("调取云电猫停催接口异常：" + JSONObject.toJSONString(res));
        }

    }

    /**
     * @auther: changyong
     * @date: 2018/5/9 下午4:04
     * @Description: 查询上传同步的task
     */
    public List<CollectionTaskBatch> getFinishedBatchData(BatchData<CollectionTaskBatch, Object> batchData, Integer batchLimit) {

        long lastId = 0L;
        //查询部分还款的和刚上传的
        List<String> status = new ArrayList<>();
        status.add(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE.name());
        status.add(CollectionTaskBatchStatusEnum.STOP_CASE_BY_OVERDUE.name());

        if (CollectionUtils.isNotEmpty(batchData.getData())) {
            lastId = batchData.getData().get(batchData.getData().size() - 1).getId();
        }

        CollectionTaskBatchExample example = new CollectionTaskBatchExample();
        example.setOrderByClause("id ASC LIMIT " + batchLimit);
        example.createCriteria()
                .andIdGreaterThan(lastId)
                .andStatusIn(status)
                .andRsyncCuijiIsNull();
        return collectionTaskBatchMapper.selectByExample(example);
    }

    public void saveTaskForNormalCollection(TCollectionTask data, String batchToken) {
        Long tcustId = data.getCustId();

        //redis锁
        String key = DistributedLockConstant.YDM_SAVE_TASK_LOCK + tcustId;

        try {
            //开启锁，防止重复入库
            distributedLock.lock(key);

            //1、查询客户信息
            CollectionTaskBatch batch = buildCollectionBatchInfo(data);

            //查询数据库是否存已经存储了该数据
            //collection.collection_task_batch中的t_collection_task_id为amque.t_collection_task中的id
            CollectionTaskBatchExample example = new CollectionTaskBatchExample();
            example.createCriteria()
                    .andCusNoEqualTo(batch.getCusNo())
                    .andBatchNoEqualTo(batchToken);
            List<CollectionTaskBatch> collectionTaskBatches = collectionTaskBatchMapper.selectByExample(example);

            //不存在则入库
            if (CollectionUtils.isEmpty(collectionTaskBatches)) {
                batch.setBatchNo(batchToken);
                collectionTaskBatchMapper.insertSelective(batch);
            }
        } catch (Exception e) {
            log.error("云电猫V2-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
        } finally {
            //释放锁
            distributedLock.unlock(key);
        }
    }

    public void saveTaskForManualCollection(TCollectionTask data, String batchNo) {
        //redis锁
        String key = DistributedLockConstant.C2O_SAVE_TASK_LOCK + data.getIsLongTerm();

        try {
            //开启锁，防止重复入库
            distributedLock.lock(key);
            //1、查询客户信息
            CollectionTaskBatch batch = buildManualColOutsourceTaskInfo(data);

            //查询数据库是否存已经存储了该数据
            //collection.collection_task_batch中的t_collection_task_id为amque.t_collection_task中的id
            CollectionTaskBatchExample example = new CollectionTaskBatchExample();
            example.createCriteria()
                    .andCusNoEqualTo(batch.getCusNo())
                    .andBatchNoEqualTo(batchNo);
            List<CollectionTaskBatch> collectionTaskBatches = collectionTaskBatchMapper.selectByExample(example);

            //不存在则入库
            if (CollectionUtils.isEmpty(collectionTaskBatches)) {
                batch.setBatchNo(batchNo);
                collectionTaskBatchMapper.insertSelective(batch);
            }
        } catch (Exception e) {
            log.warn("排休外包[鲲鲤]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
        } finally {
            //释放锁
            distributedLock.unlock(key);
        }
    }

    private CollectionTaskBatch buildManualColOutsourceTaskInfo(TCollectionTask data) {
        CollectionFCollectionAiTask dataHubTask = datahubTaskMapper.queryById(data.getId().intValue());

        Preconditions.checkArgument(dataHubTask != null, "案件信息为空：" + JSONObject.toJSONString(data));
        TCustomerExample tCustomerExample = new TCustomerExample();
        tCustomerExample.createCriteria().andCustomerCodeEqualTo(dataHubTask.getCusNo());
        List<TCustomer> tCustomers = tCustomerMapper.selectByExample(tCustomerExample);
        if (CollectionUtils.isEmpty(tCustomers)) {
            throw new CjjClientException(ErrorResponseConstants.OUT_SOURCE_SEARCH_CUS_INFO_CODE, "请输入正确的客户号信息");
        }
        CollectionTaskBatch batch = new CollectionTaskBatch();

        batch.settCollectionTaskId(data.getId());
        batch.setCaseId(0l);
        batch.setCustId(tCustomers.get(0).getId());
        batch.setCusNo(dataHubTask.getCusNo());

        //身份证保证同一个custId是一个，所以查询原来是否分派，分派即使用以前的，没有就新生成
        CollectionTaskBatchExample example = new CollectionTaskBatchExample();
        example.createCriteria().andCusNoEqualTo(dataHubTask.getCusNo()).andCertCodeIsNotNull();
        List<CollectionTaskBatch> collectionTaskBatches = collectionTaskBatchMapper.selectByExample(example);
        if (collectionTaskBatches != null && collectionTaskBatches.size() > 0) {
            batch.setCertCode(collectionTaskBatches.get(0).getCertCode());
        } else {
            batch.setCertCode(DesensitizedUtils.desensitization(dataHubTask.getCusCer()));
        }

        try {
            CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(dataHubTask.getUid());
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
            log.warn("外包[鲲鲤]推送-查询案件逾期信息异常：{}", JSONObject.toJSONString(data), e);
            batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_EXCEPTION.name());
            batch.setEndDate(new Date());
        }
        return batch;
    }

    private void uploadNormal(List<CollectionTaskBatch> collectionTaskBatchList,List<ImportCaseBaseInfoReq.CaseBaseInfoVo> caseBaseInfoList,List<CollectionTaskBatch> tempCollectionTaskBatch){
        for (CollectionTaskBatch ctb : collectionTaskBatchList) {
            /**
             * 所需数据源
             */
            //客户信息
            TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(ctb.getCustId());
            if (tCustomer == null) {
                tempCollectionTaskBatch.add(ctb);
                log.warn("云电猫推送的客户信息为空：{}", JSONObject.toJSONString(ctb));
                ctb.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                collectionTaskBatchMapper.updateByPrimaryKeySelective(ctb);
                continue;
            }
            //客户电话信息 is_cell_phone="Y"and is_default="Y" and is_available="Y"and is_deleted='N'
            TCustomerPhoneInfoExample example = new TCustomerPhoneInfoExample();
            example.createCriteria()
                    .andCustIdEqualTo(ctb.getCustId())
                    .andIsCellPhoneEqualTo("Y")
                    .andIsDefaultEqualTo("Y")
                    .andIsAvailableEqualTo("Y")
                    .andIsDeletedEqualTo("N");
            List<TCustomerPhoneInfo> tCustomerPhoneInfoList = tCustomerPhoneInfoMapper.selectByExample(example);
            String mobile = null;
            if (CollectionUtils.isNotEmpty(tCustomerPhoneInfoList)) {
                mobile = tCustomerPhoneInfoList.get(0).getPhoneNumber();
            } else {// 没有跟风控获取
                log.warn("在TCustomerPhoneInfo推送的客户手机信息为空：{}", JSONObject.toJSONString(ctb));

                TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
                tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());

                List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);


                UserApplyInfoReq userApplyInfoReq = UserApplyInfoReq.builder().uid(tCustomerInfoExts.get(0).getUid()).build();

                List<UserApplyInfoResp> userApplyInfoResps = personService.getUserApplyInfo(userApplyInfoReq);

                if (CollectionUtils.isEmpty(userApplyInfoResps)) {
                    log.error("在personas推送的客户手机信息为空：{}", JSONObject.toJSONString(ctb));
                } else {
                    mobile = userApplyInfoResps.get(0).getAuditMobile();
                }
            }

            //4.1 本人基础信息
            ImportCaseBaseInfoReq.CaseBaseInfoVo.RobotCaseVo robotCaseVo =
                    ImportCaseBaseInfoReq.CaseBaseInfoVo.RobotCaseVo
                            .builder()
                            .name(tCustomer.getName())
                            .age(tCustomer.getAge())
                            .gender((tCustomer.getGender() == null || tCustomer.getGender() == 527) ? "男" : "女")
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
                            .aCaseId("" + ctb.getCustId())
                            .caseVo(robotCaseVo)
                            .contactVoList(propertyContactVoList)
                            .build();

            //数据封装到list
            caseBaseInfoList.add(caseBaseInfoVo);
        }
    }

    private void uploadManual(List<CollectionTaskBatch> collectionTaskBatchList,List<ImportCaseBaseInfoReq.CaseBaseInfoVo> caseBaseInfoList,List<CollectionTaskBatch> tempCollectionTaskBatch){
        for (CollectionTaskBatch ctb : collectionTaskBatchList) {
            CollectionFCollectionAiTask dataHubTask = datahubTaskMapper.queryById(ctb.gettCollectionTaskId().intValue());

            Preconditions.checkArgument(dataHubTask != null
                    && StringUtils.isNoneBlank(dataHubTask.getCusNo(), dataHubTask.getUid()), "案件信息缺失");

            String customerName = dataHubTask.getCusNam();
            String customerMobile = dataHubTask.getCusPhnNum();
            if (StringUtils.isAnyBlank(customerName, customerMobile)) {
                CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(ctb.getCusNo());
                customerName = customerResp.getName();
                customerMobile = customerResp.getMobile();
            }
            Preconditions.checkArgument(StringUtils.isNoneBlank(customerName, customerMobile), "客户联系信息缺失");
            TCustomerExample tCustomerExample = new TCustomerExample();
            tCustomerExample.createCriteria().andCustomerCodeEqualTo(dataHubTask.getCusNo());
            List<TCustomer> tCustomers = tCustomerMapper.selectByExample(tCustomerExample);
            if (CollectionUtils.isEmpty(tCustomers)) {
                throw new CjjClientException(ErrorResponseConstants.OUT_SOURCE_SEARCH_CUS_INFO_CODE, "请输入正确的客户号信息");
            }
            CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(dataHubTask.getUid());
            //4.1 本人基础信息
            ImportCaseBaseInfoReq.CaseBaseInfoVo.RobotCaseVo robotCaseVo =
                    ImportCaseBaseInfoReq.CaseBaseInfoVo.RobotCaseVo
                            .builder()
                            .name(customerName)
//                            .age(dataHubTask.get)//年龄非必须
                            .gender(dataHubTask.getCusGen() == null ? "" : "男".equals(dataHubTask.getCusGen()) ? "男" : "女")
//                        .idNo(tCustomer.getCertCode())
                            .mobile(customerMobile)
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
                            .aCaseId("" + tCustomers.get(0).getId())
                            .caseVo(robotCaseVo)
                            .contactVoList(propertyContactVoList)
                            .build();

            //数据封装到list
            caseBaseInfoList.add(caseBaseInfoVo);
        }
    }

}
