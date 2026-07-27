package cn.caijiajia.collection.service.pipeline.c2o.outsource;

import cn.caijiajia.collection.amque.domain.TCollectionTask;
import cn.caijiajia.collection.amque.domain.TCustomer;
import cn.caijiajia.collection.amque.domain.TCustomerInfoExt;
import cn.caijiajia.collection.amque.domain.TCustomerInfoExtExample;
import cn.caijiajia.collection.amque.mapper.TCollectionCaseMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerInfoExtMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerPhoneInfoMapper;
import cn.caijiajia.collection.bo.CustomerExceedInfo;
import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
import cn.caijiajia.collection.collectionengine.domain.CollectionCaseInfo;
import cn.caijiajia.collection.common.constant.Col2OutsourceTaskStatusEnum;
import cn.caijiajia.collection.common.constant.CollectionTaskBatchStatusEnum;
import cn.caijiajia.collection.common.constant.DistributedLockConstant;
import cn.caijiajia.collection.common.req.mashang.OpenBatchCallListReq;
import cn.caijiajia.collection.common.resp.mashang.BatchUpdateCallListResp;
import cn.caijiajia.collection.common.resp.mashang.OpenBatchCallListResp;
import cn.caijiajia.collection.common.resp.mashang.OpenCallTaskResp;
import cn.caijiajia.collection.common.resp.mashang.StartTaskResp;
import cn.caijiajia.collection.configuration.C2OParamConf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.delegator.CardengineFeignDelegator;
import cn.caijiajia.collection.delegator.LoanDelegator;
import cn.caijiajia.collection.delegator.MSDelegator;
import cn.caijiajia.collection.delegator.WoYangDelegator;
import cn.caijiajia.collection.domain.ColOutsourceTask;
import cn.caijiajia.collection.domain.ColOutsourceTaskExample;
import cn.caijiajia.collection.mapper.ColOutsourceTaskMapper;
import cn.caijiajia.collection.service.OrderInfoService;
import cn.caijiajia.collection.service.batch.TCollectionTaskService;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.DesensitizedUtils;
import cn.caijiajia.collection.util.IdNoUtils;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.collection.delegator.MSDelegator.DEVELOPER_MSG;

@Component
@Slf4j
public class MSTaskHandle extends AbstractOutSourceHandle {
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
    private MSDelegator msDelegator;

    @Override
    public int countC2OTask(C2OTaskBatchBo taskBo, C2OParamConf.OutSourceConf outSourceConf) {
        return tCollectionTaskService.countC2OTask(outSourceConf.getQueueId());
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
            log.warn("外包[马上]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
        } finally {
            //释放锁
            distributedLock.unlock(key);
        }
    }

    @Override
    public void saveDataToCollection(CollectionCaseInfo collectionCaseInfo, C2OTaskBatchBo param) {

    }

    private ColOutsourceTask buildColOutsourceTaskInfo(TCollectionTask data) {
        TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(data.getCustId());

        TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
        tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());

        List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(tCustomerInfoExts)
                , "tCustomerInfoExts信息为空：" + JSONObject.toJSONString(data));
        CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(tCustomerInfoExts.get(0).getUid());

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
        return batch;
    }

    @Override
    public void uploadData(List<ColOutsourceTask> data, C2OTaskBatchBo taskBatchBo) {
        C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());

        //4、记录案件详细的信息
        List<OpenBatchCallListReq.TaskInfoBO> toUploadTaskList = Lists.newArrayList();
        // 推送期间还款了，就停止推送
        List<Long> paymentIds = Lists.newArrayList();
        List<Long> errorIds = Lists.newArrayList();
        List<Long> successIds = Lists.newArrayList();

        for (ColOutsourceTask task : data) {

            try {
                //客户信息
                CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(task.getCusNo());
                if (customerResp == null) {
                    log.error("该用户没有客户层信息：{}", JSON.toJSONString(task));
                    throw new CjjServerException(100010, "该用户没有客户层信息：" + JSON.toJSONString(task));
                }

                CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(customerResp.getUid());

                // 说明过程中已经还款
                if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                    paymentIds.add(task.getId());
                    continue;
                }

                Preconditions.checkState(CollectionUtils.isNotEmpty(customerExceedInfo.getOrdersInfoList()), "未查询到该客户逾期订单信息，客户号：" + task.getCusNo());

                OrdersInfo ordersInfo = customerExceedInfo.getOrdersInfoList().get(0);
//                String bankCardNo = null;
//                Map<String, String> defaultDebitCardReq = Maps.newHashMap();
//                defaultDebitCardReq.put("systemNo", "HB");
//                if (EnumUtils.isValidEnum(BizTypeCode.class, ordersInfo.getBusinessType())) {
//                    defaultDebitCardReq.put("bizType", ordersInfo.getBusinessType());
//                } else {
//                    defaultDebitCardReq.put("bizType", BizTypeCode.BALANCE_TRANSFER.name());
//                }
//                defaultDebitCardReq.put("uid", ordersInfo.getUid());
//                defaultDebitCardReq.put("requestSource", "collection");
//                defaultDebitCardReq.put("assetBank", ordersInfo.getBank());
//                DefaultDebitCardResp defaultDebitCardResp = cardengineFeignDelegator.fetchDefaultDebitCard(defaultDebitCardReq);
//                // 存款卡尾号
//                try {
//                    bankCardNo = defaultDebitCardResp != null ? defaultDebitCardResp.getCardNo().substring(defaultDebitCardResp.getCardNo().length() - 4) : "";
//                } catch (Exception e) {
//                    log.warn("获取银行卡号异常：{}", JSONObject.toJSONString(defaultDebitCardResp));
//                }

                // 性别
                String sex;
                if (StringUtils.isNotEmpty(customerResp.getIdentificationNo())) {
                    sex = IdNoUtils.idNOToSex(customerResp.getIdentificationNo()) == 0 ? "女士" : "先生";
                } else {
                    log.warn(DEVELOPER_MSG + "查询loan系统，身份证为空，异常：{}", JSONObject.toJSONString(task));
                    //客户信息
                    TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(task.getCustId());
                    if (tCustomer != null) {
                        sex = (tCustomer.getGender() == null || tCustomer.getGender() == 527) ? "先生" : "女士";
                    } else {
                        sex = "先生";
                    }
                }

                OpenBatchCallListReq.TaskInfoBO taskInfo = OpenBatchCallListReq.TaskInfoBO.builder()
                        .audioRecordCode(task.getCusNo())
                        .name(customerResp.getName())
                        .phoneNumber(customerResp.getMobile())
                        .gender(sex)
                        .loanDate(DateUtils.formatDate(ordersInfo.getCreatedAt()))
//                        .bankCode(bankCardNo)
                        .repDate(DateUtils.formatDate(customerExceedInfo.getLongestExceedDate()))
                        .amount(customerExceedInfo.getLeftAmount() + "")
                        .ovdDay(DateUtils.daysBt(new Date(), customerExceedInfo.getLongestExceedDate()) + "")
                        .build();
                toUploadTaskList.add(taskInfo);

                successIds.add(task.getId());
            } catch (Exception e) {
                errorIds.add(task.getId());
                log.error(DEVELOPER_MSG + "组装数据异常：{}", JSONObject.toJSONString(task), e);
            }
        }

        //更新批次状态
        try {
            // 未上传停催状态
            paymentIds.forEach(eachId -> {
                ColOutsourceTask tempTask = new ColOutsourceTask();
                tempTask.setId(eachId);
                tempTask.setEndDate(new Date());
                tempTask.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
                tempTask.setRepAmt(new BigDecimal("0.00"));
                colOutsourceTaskMapper.updateByPrimaryKeySelective(tempTask);
            });

            // 异常状态
            errorIds.forEach(eachId -> {
                ColOutsourceTask tempTask = new ColOutsourceTask();
                tempTask.setId(eachId);
                tempTask.setEndDate(new Date());
                tempTask.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                colOutsourceTaskMapper.updateByPrimaryKeySelective(tempTask);
            });

        } catch (Exception e) {
            log.error(DEVELOPER_MSG + "更新批次状态异常：{}", e);
            throw new CjjClientException(1, DEVELOPER_MSG + "更新案件数据异常");
        }

        // 请求马上接口
        if (CollectionUtils.isNotEmpty(toUploadTaskList)) {
            try {
                OpenCallTaskResp openCallTaskResp = msDelegator.createCallTask(outSourceConf);
                if (openCallTaskResp != null) {
                    if (!"10000".equals(openCallTaskResp.getCode())) {
                        throw new CjjClientException(1, DEVELOPER_MSG + "创建任务失败，" + openCallTaskResp.getMessage());
                    }
                } else {
                    throw new CjjClientException(1, DEVELOPER_MSG + "创建任务失败，请求无应答");
                }

                // 任务编码
                String taskCode = openCallTaskResp.getData().getTaskCode();
                taskBatchBo.setTaskCode(taskCode);
                OpenBatchCallListResp openBatchCallListResp = msDelegator.complementTask(toUploadTaskList, taskCode);
                if (openBatchCallListResp != null) {
                    if (!"10000".equals(openBatchCallListResp.getCode())) {
                        throw new CjjClientException(1, DEVELOPER_MSG + "任务码：" + taskCode + "添加名单失败，" + openBatchCallListResp.getMessage());
                    } else {
                        //更新批次状态
                        successIds.forEach(eachId -> {
                            ColOutsourceTask tempTask = new ColOutsourceTask();
                            tempTask.setId(eachId);
                            tempTask.setStatus(CollectionTaskBatchStatusEnum.UPLOADED.name());
                            tempTask.setUploadAt(new Date());
                            colOutsourceTaskMapper.updateByPrimaryKeySelective(tempTask);
                        });
                    }
                } else {
                    throw new CjjClientException(1, DEVELOPER_MSG + "任务码：" + taskCode + "添加名单失败，请求无应答");
                }

                StartTaskResp startTaskResp = msDelegator.startTask(taskCode);
                if (startTaskResp != null) {
                    if (!startTaskResp.isData()) {
                        throw new CjjClientException(1, DEVELOPER_MSG + "任务码：" + taskCode + "任务启动失败，" + startTaskResp.getMessage());
                    }
                } else {
                    throw new CjjClientException(1, DEVELOPER_MSG + "任务码：" + taskCode + "任务启动失败，请求无应答");
                }

            } catch (Exception e) {
                log.error(DEVELOPER_MSG + "上传数据异常：{}, {}", JSONObject.toJSONString(toUploadTaskList), e);
                throw new CjjClientException(1, DEVELOPER_MSG + "上传数据异常");
            }
        }

    }

    @Override
    public void uploadAresData(List<ColOutsourceTask> data, C2OTaskBatchBo taskBatchBo) {

    }

    @Override
    public void updateOutsourceData(List<ColOutsourceTask> colOutsourceTaskList, C2OTaskBatchBo taskBatchBo) {
        C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());

        // 待推送的客户数据
        List<OpenBatchCallListReq.TaskInfoBO> toUpdateTaskList = Lists.newArrayList();

        List<Long> paymentIds = Lists.newArrayList();
        List<Long> errorIds = Lists.newArrayList();
        List<Long> overdueIds = Lists.newArrayList();
        List<ColOutsourceTask> updateOriginalTasks = Lists.newArrayList();

        for (ColOutsourceTask task : colOutsourceTaskList) {
            try {
                //客户信息
                CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(task.getCusNo());
                CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(customerResp.getUid());

                OpenBatchCallListReq.TaskInfoBO taskInfo;
                // 说明过程中已经还款
                if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
                    paymentIds.add(task.getId());
                    // 已还款的只需传参：客户号及金额（0），调用马上更新接口，即可停催
                    taskInfo = OpenBatchCallListReq.TaskInfoBO.builder()
                            .audioRecordCode(task.getCusNo())
                            .amount(customerExceedInfo.getLeftAmount() + "")
                            .build();
                } else {
                    task.setRepAmt(customerExceedInfo.getLeftAmount());
                    Preconditions.checkState(CollectionUtils.isNotEmpty(customerExceedInfo.getOrdersInfoList()), "未查询到该客户逾期订单信息，客户号：" + task.getCusNo());

                    OrdersInfo ordersInfo = customerExceedInfo.getOrdersInfoList().get(0);
//                    String bankCardNo = null;
//                    Map<String, String> defaultDebitCardReq = Maps.newHashMap();
//                    defaultDebitCardReq.put("systemNo", "HB");
//                    if (EnumUtils.isValidEnum(BizTypeCode.class, ordersInfo.getBusinessType())) {
//                        defaultDebitCardReq.put("bizType", ordersInfo.getBusinessType());
//                    } else {
//                        defaultDebitCardReq.put("bizType", BizTypeCode.BALANCE_TRANSFER.name());
//                    }
//
//                    defaultDebitCardReq.put("uid", ordersInfo.getUid());
//                    defaultDebitCardReq.put("requestSource", "collection");
//                    defaultDebitCardReq.put("assetBank", ordersInfo.getBank());
//                    DefaultDebitCardResp defaultDebitCardResp = cardengineFeignDelegator.fetchDefaultDebitCard(defaultDebitCardReq);
//                    // 存款卡尾号
//                    try {
//                        bankCardNo = defaultDebitCardResp != null ? defaultDebitCardResp.getCardNo().substring(defaultDebitCardResp.getCardNo().length() - 4) : "";
//                    } catch (Exception e) {
//                        log.warn("获取银行卡号异常：{}", JSONObject.toJSONString(defaultDebitCardResp));
//                    }

                    // 性别
                    String sex;
                    if (StringUtils.isNotEmpty(customerResp.getIdentificationNo())) {
                        sex = IdNoUtils.idNOToSex(customerResp.getIdentificationNo()) == 0 ? "女士" : "先生";
                    } else {
                        log.warn(DEVELOPER_MSG + "查询loan系统，身份证为空，异常：{}", JSONObject.toJSONString(task));
                        //客户信息
                        TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(task.getCustId());
                        if (tCustomer != null) {
                            sex = (tCustomer.getGender() == null || tCustomer.getGender() == 527) ? "先生" : "女士";
                        } else {
                            sex = "先生";
                        }
                    }

                    taskInfo = OpenBatchCallListReq.TaskInfoBO.builder()
                            .audioRecordCode(task.getCusNo())
                            .name(customerResp.getName())
                            .phoneNumber(customerResp.getMobile())
                            .gender(sex)
                            .loanDate(DateUtils.formatDate(ordersInfo.getCreatedAt()))
//                            .bankCode(bankCardNo)
                            .repDate(DateUtils.formatDate(customerExceedInfo.getLongestExceedDate()))
                            .amount(customerExceedInfo.getLeftAmount() + "")
                            .ovdDay(DateUtils.daysBt(new Date(), customerExceedInfo.getLongestExceedDate()) + "")
                            .build();
                }

                toUpdateTaskList.add(taskInfo);
                updateOriginalTasks.add(task);
            } catch (Exception e) {
                task.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                task.setEndDate(new Date());
                errorIds.add(task.getId());
                log.error(DEVELOPER_MSG + "组装数据异常：{}, {}", JSONObject.toJSONString(task), e);
            }

        }


        //更新批次状态
        try {
            // 过期停催状态
            overdueIds.forEach(eachId -> {
                ColOutsourceTask tempTask = new ColOutsourceTask();
                tempTask.setId(eachId);
                tempTask.setEndDate(new Date());
                tempTask.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_OVERDUE.name());
                colOutsourceTaskMapper.updateByPrimaryKeySelective(tempTask);
            });

            // 异常状态
            errorIds.forEach(eachId -> {
                ColOutsourceTask tempTask = new ColOutsourceTask();
                tempTask.setId(eachId);
                tempTask.setEndDate(new Date());
                tempTask.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
                colOutsourceTaskMapper.updateByPrimaryKeySelective(tempTask);
            });

        } catch (Exception e) {
            log.error(DEVELOPER_MSG + "更新批次状态异常：{}", e);
            throw new CjjClientException(1, DEVELOPER_MSG + "更新案件数据异常");
        }

        // 请求马上接口
        if (CollectionUtils.isNotEmpty(toUpdateTaskList)) {
            try {
                BatchUpdateCallListResp updateCallListResp = msDelegator.updateCallTask(toUpdateTaskList, taskBatchBo.getTaskCode());

                if (updateCallListResp != null) {
                    if (!"10000".equals(updateCallListResp.getCode())) {
                        throw new CjjClientException(1, DEVELOPER_MSG + "更新数据失败，" + updateCallListResp.getMessage());
                    } else {
                        // 修改成功的
                        List<String> successCusNos = updateCallListResp.getData().stream()
                                .filter(each -> each.getStatus() == 1)
                                .map(each -> each.getAudioRecordCode())
                                .collect(Collectors.toList());
                        for (ColOutsourceTask task : updateOriginalTasks) {
                            if (successCusNos.contains(task.getCusNo())) {
                                ColOutsourceTask tempTask = new ColOutsourceTask();
                                tempTask.setId(task.getId());

                                // 还款停催
                                if (paymentIds.contains(task.getId())) {
                                    tempTask.setRepAmt(new BigDecimal("0.00"));
                                    tempTask.setEndDate(new Date());
                                    tempTask.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE.name());
                                } else {   // 部分还款
                                    tempTask.setRepAmt(task.getRepAmt());
                                    tempTask.setStatus(CollectionTaskBatchStatusEnum.UPDATE_CASE.name());
                                }
                                colOutsourceTaskMapper.updateByPrimaryKeySelective(tempTask);
                            }
                        }
                    }
                } else {
                    throw new CjjClientException(1, DEVELOPER_MSG + "更新数据失败，请求无应答");
                }
            } catch (Exception e) {
                log.error(DEVELOPER_MSG + "更新数据异常：{}, {}", toUpdateTaskList, e);
                throw new CjjClientException(1, DEVELOPER_MSG + "更新数据异常");
            }
        }

//        if (CollectionUtils.isNotEmpty(toDeleteTaskList)) {
//            try {
//                BatchUpdateCallListResp updateCallListResp = msDelegator.deleteCallTask(toDeleteTaskList, taskBatchBo.getTaskCode());
//                if (updateCallListResp != null) {
//                    if (!"10000".equals(updateCallListResp.getCode())) {
//                        throw new CjjClientException(1, DEVELOPER_MSG + "删除数据失败，" + updateCallListResp.getMessage());
//                    } else {
//                        //更新批次状态
//                        paymentIds.forEach(eachId -> {
//                            ColOutsourceTask tempTask = new ColOutsourceTask();
//                            tempTask.setId(eachId);
//                            tempTask.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE.name());
//                            tempTask.setRepAmt(new BigDecimal("0.00"));
//                            tempTask.setEndDate(new Date());
//                            colOutsourceTaskMapper.updateByPrimaryKeySelective(tempTask);
//                        });
//                    }
//                } else {
//                    throw new CjjClientException(1, DEVELOPER_MSG + "删除数据失败，请求无应答");
//                }
//            } catch (Exception e) {
//                log.error(DEVELOPER_MSG + "删除数据异常：{}, {}", toDeleteTaskList, e);
//                throw new CjjClientException(1, DEVELOPER_MSG + "删除数据异常");
//            }
//        }

    }
}
