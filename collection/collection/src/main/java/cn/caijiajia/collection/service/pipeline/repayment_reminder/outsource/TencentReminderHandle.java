package cn.caijiajia.collection.service.pipeline.repayment_reminder.outsource;

//import cn.caijiajia.collection.amque.domain.TCollectionTask;
//import cn.caijiajia.collection.amque.domain.TCustomer;
//import cn.caijiajia.collection.amque.domain.TCustomerInfoExt;
//import cn.caijiajia.collection.amque.domain.TCustomerInfoExtExample;
//import cn.caijiajia.collection.amque.mapper.TCollectionCaseMapper;
//import cn.caijiajia.collection.amque.mapper.TCustomerInfoExtMapper;
//import cn.caijiajia.collection.amque.mapper.TCustomerMapper;
//import cn.caijiajia.collection.bo.CustomerExceedInfo;
//import cn.caijiajia.collection.bo.reminder.ReminderTaskBatchBo;
//import cn.caijiajia.collection.common.constant.Col2OutsourceTaskStatusEnum;
//import cn.caijiajia.collection.common.constant.CollectionTaskBatchStatusEnum;
//import cn.caijiajia.collection.common.constant.DistributedLockConstant;
//import cn.caijiajia.collection.configuration.Configs;
//import cn.caijiajia.collection.configuration.OutSourceParamConf;
//import cn.caijiajia.collection.configuration.ReminderTaskConf;
//import cn.caijiajia.collection.delegator.LoanDelegator;
//import cn.caijiajia.collection.delegator.TencentDelegator;
//import cn.caijiajia.collection.domain.ColOutsourceTaskMock;
//import cn.caijiajia.collection.domain.ReminderTaskBatch;
//import cn.caijiajia.collection.domain.ReminderTaskBatchExample;
//import cn.caijiajia.collection.collectionengine.domain.CollectionCaseInfo;
//import cn.caijiajia.collection.mapper.ColOutsourceTaskMockMapper;
//import cn.caijiajia.collection.mapper.ReminderTaskBatchMapper;
//import cn.caijiajia.collection.service.OrderInfoService;
//import cn.caijiajia.collection.service.batch.TCollectionTaskService;
//import cn.caijiajia.collection.util.DateUtils;
//import cn.caijiajia.collection.util.DesensitizedUtils;
//import cn.caijiajia.collection.util.IdNoUtils;
//import cn.caijiajia.loan.common.req.loan.CustomerResp;
//import cn.caijiajia.mvc.exceptions.CjjServerException;
//import cn.caijiajia.rabbitmq.utils.CollectionUtil;
//import cn.caijiajia.redis.client.DistributedLock;
//import com.alibaba.excel.ExcelWriter;
//import com.alibaba.excel.metadata.Sheet;
//import com.alibaba.excel.support.ExcelTypeEnum;
//import com.alibaba.fastjson.JSON;
//import com.alibaba.fastjson.JSONObject;
//import com.google.common.base.Preconditions;
//import com.google.common.collect.Lists;
//import com.tencentcloudapi.common.exception.TencentCloudSDKException;
//import com.tencentcloudapi.cr.v20180321.models.DescribeTaskStatusResponse;
//import com.tencentcloudapi.cr.v20180321.models.UploadDataFileResponse;
import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.collections.CollectionUtils;
//import org.apache.commons.lang3.StringUtils;
//import org.joda.time.DateTime;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

//import java.io.ByteArrayOutputStream;
//import java.io.IOException;
//import java.math.BigDecimal;
//import java.util.*;

@Component
@Slf4j
public class TencentReminderHandle  {
//    @Autowired
//    TencentDelegator tencentDelegator;
//
//    @Autowired
//    LoanDelegator loanFeignDelegator;
//
//    @Autowired
//    private ReminderTaskBatchMapper reminderTaskBatchMapper;
//
//    @Autowired
//    private TCollectionCaseMapper tCollectionCaseMapper;
//
//    @Autowired
//    private TCustomerMapper tCustomerMapper;
//
//    @Autowired
//    private Configs configs;
//
//    @Value("${aws.s3.bucketName.tencent}")
//    private String tencentBucketName;
//
//    @Autowired
//    private DistributedLock distributedLock;
//
//    @Autowired
//    TCollectionTaskService tCollectionTaskService;
//
//    @Autowired
//    private TCustomerInfoExtMapper tCustomerInfoExtMapper;
//
//    @Autowired
//    private OrderInfoService orderInfoService;
//
//    @Autowired
//    private ColOutsourceTaskMockMapper colOutsourceTaskMockMapper;
//
//    @Override
//    public int countReminderTask(ReminderTaskBatchBo taskBo, ReminderTaskConf.OutSourceConf outSourceConf) {
//        return tCollectionTaskService.countC2OTask(outSourceConf.getQueueId());
//    }
//
//    @Override
//    public String getBatchNo(ReminderTaskBatchBo taskBatchBo) {
//        return taskBatchBo.getOutSourceId() + new DateTime(new Date()).toString(DateUtils.YMD);
//    }
//
//    @Override
//    public void saveTaskForCollection(TCollectionTask data, ReminderTaskBatchBo param) {
//        Long custId = data.getCustId();
//
//        //redis锁
//        String key = DistributedLockConstant.REM_SAVE_TASK_LOCK + custId;
//
//        try {
//            //开启锁，防止重复入库
//            distributedLock.lock(key);
//            //1、查询客户信息
//            ReminderTaskBatch batch = buildColOutsourceTaskInfo(data);
//
//            //查询数据库是否存已经存储了该数据
//            //collection.collection_task_batch中的t_collection_task_id为amque.t_collection_task中的id
//            // 需要按客户催收，把订单按照cus_no合并了，这里需要去重
//            ReminderTaskBatchExample example = new ReminderTaskBatchExample();
//            example.createCriteria()
//                    .andCusNoEqualTo(batch.getCusNo())
//                    .andBatchNoEqualTo(param.getBatchNo());
//            List<ReminderTaskBatch> reminderTaskBatchList = reminderTaskBatchMapper.selectByExample(example);
//
//            //不存在则入库
//            if (CollectionUtils.isEmpty(reminderTaskBatchList)) {
//                batch.setBatchNo(param.getBatchNo());
//                batch.setOutsourceId(param.getOutSourceId());
//                reminderTaskBatchMapper.insertSelective(batch);
//            }
//        } catch (Exception e) {
//            log.warn("腾讯云提醒还款推送-amq2rem数据异常：{}", JSONObject.toJSONString(data), e);
//        } finally {
//            //释放锁
//            distributedLock.unlock(key);
//        }
//    }
//
//    @Override
//    public void saveAresTaskForCollection(CollectionCaseInfo data, ReminderTaskBatchBo param) {
//
//    }
//
//    private ReminderTaskBatch buildColOutsourceTaskInfo(TCollectionTask data) {
//        ReminderTaskBatch batch = new ReminderTaskBatch();
//
//        TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(data.getCustId());
//
//        TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
//        tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());
//        List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);
//        Preconditions.checkArgument(CollectionUtils.isNotEmpty(tCustomerInfoExts)
//                , "tCustomerInfoExts信息为空：" + JSONObject.toJSONString(data));
//
//        batch.settCollectionTaskId(data.getId());
//        batch.setCaseId(data.getCaseId());
//        batch.setCustId(data.getCustId());
//        batch.setCusNo(tCustomer.getCustomerCode());
//
//        //身份证保证同一个custId是一个，所以查询原来是否分派，分派即使用以前的，没有就新生成
//        ReminderTaskBatchExample example = new ReminderTaskBatchExample();
//        example.createCriteria().andCustIdEqualTo(data.getCustId()).andCertCodeIsNotNull();
//        List<ReminderTaskBatch> collectionTaskBatches = reminderTaskBatchMapper.selectByExample(example);
//        if (collectionTaskBatches != null && collectionTaskBatches.size() > 0) {
//            batch.setCertCode(collectionTaskBatches.get(0).getCertCode());
//        } else {
//            batch.setCertCode(DesensitizedUtils.desensitization(tCustomer.getCertCode()));
//        }
//
//        try {
//            CustomerExceedInfo customerExceedInfo = orderInfoService.getCustT0Info(tCustomerInfoExts.get(0).getUid());
//            if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
//                batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
//                batch.setEndDate(new Date());
//            } else {
//                batch.setStatus(Col2OutsourceTaskStatusEnum.INIT.name());
//            }
//
//            batch.setRepAmt(new BigDecimal("0.0"));
//
//            // 需要提醒还款金额
//            batch.setOverdueAmount(customerExceedInfo.getLeftAmount());
//        } catch (Exception e) {
//            log.warn("外包[腾讯云]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
//            batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_EXCEPTION.name());
//            batch.setEndDate(new Date());
//        }
//
//        return batch;
//    }
//
//    @Override
//    public void uploadData(List<ReminderTaskBatch> data, ReminderTaskBatchBo taskBatchBo) {
//        if (CollectionUtils.isNotEmpty(data)) {//有在init的数据，就上传
//            ReminderTaskConf.OutSourceConf outSourceConf = configs.getReminderTaskConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
//            // 1、生成cvs文件
//            StringBuffer sb = new StringBuffer();
//            sb.append("H,SERVICE_TYPE,ACCT_UID,FULLNAME,GENDER,CARD_BINDED_MOBILE,REGISTER_MOBILE,PRODUCT_CHANNEL,PRODUCT_CD,DUE_DAYS,CURR_PAY_AMT,LOAN_TOTAL_AMT,APPLY_DATE,CURR_PAY_DATE");
//            sb.append("\r\n");
//
//            // 异常订单
//            List<Long> errorIds = Lists.newArrayList();
//            // 推送期间还款了，就停止推送
//            List<Long> paymentIds = Lists.newArrayList();
//            List<Long> successIds = Lists.newArrayList();
//            List<ColOutsourceTaskMock> colOutsourceTaskMockList = new ArrayList<>();
//            for (ReminderTaskBatch a : data) {
//                try {
//                    CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(a.getCusNo());
//                    if (customerResp == null) {
//                        log.error("该用户没有客户层信息：{}", JSON.toJSONString(a));
//                        throw new CjjServerException(100010, "该用户没有客户层信息："+ JSON.toJSONString(a));
//                    }
//
//                    CustomerExceedInfo customerExceedInfo = orderInfoService.getCustT0Info(customerResp.getUid());
//
//                    // 说明过程中已经还款
//                    if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
//                        paymentIds.add(a.getId());
//                        continue;
//                    }
//                    StringBuffer line = new StringBuffer();
//                    line.append(",N,");
//                    line.append(a.getCusNo());
//                    line.append(",");
//                    //                sb.append(CardUtils.desNo(tCustomerInfoExts.get(0).getDeductCardNo()));
//                    //                sb.append(",");
//                    line.append(customerResp.getName());
//                    line.append(",");
//                    if (StringUtils.isNotEmpty(customerResp.getIdentificationNo())) {
//                        line.append(IdNoUtils.idNOToSex(customerResp.getIdentificationNo()) == 0 ? "F" : "M");
//                    } else {
//                        log.warn("上传数据到腾讯云，查询loan系统，身份证为空，异常：{}", JSONObject.toJSONString(a));
//                        //客户信息
//                        TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(a.getCustId());
//                        if (tCustomer != null) {
//                            line.append((tCustomer.getGender() == null || tCustomer.getGender() == 527) ? "M" : "F");
//                        } else {
//                            line.append("M");
//                        }
//                    }
//
//                    line.append(",");
//                    line.append(customerResp.getMobile());
//                    line.append(",");
//                    line.append(customerResp.getMobile());
//                    line.append(",022,");
////                    sb.append("SHHB");
//                    line.append(outSourceConf.getProductCd());
//                    line.append(",");
//                    line.append(0);
//                    line.append(",");
//                    try {
//                        line.append(customerExceedInfo.getLeftAmount().doubleValue());
//                    } catch (Exception e) {
//                    }
//                    line.append(",");
//                    try {
//                        line.append(customerExceedInfo.getLeftAmount().doubleValue());
//                    } catch (Exception e) {
//                    }
//                    line.append(",");
//                    try {
//                        line.append(DateUtils.convert2Str(customerExceedInfo.getMinCreatedDate()));
//                    } catch (Exception e) {
//                    }
//                    line.append(",");
//                    try {
//                        line.append(DateUtils.convert2Str(customerExceedInfo.getMinRepaymentDate()));
//                    } catch (Exception e) {
//                    }
//                    sb.append(line);
//                    if (configs.getSaveReqFlag() == 1) {
//                        try {
//                            ColOutsourceTaskMock colOutsourceTaskMock = new ColOutsourceTaskMock();
//                            colOutsourceTaskMock.setAcctUid(a.getCusNo());
//                            colOutsourceTaskMock.setEnterNumDate(Long.parseLong(DateUtils.convert2Str(new Date())));
//                            colOutsourceTaskMock.setSourceId("tencent");
//                            colOutsourceTaskMock.setType("old");
//                            colOutsourceTaskMock.setUploadJson(line.toString());
//                            colOutsourceTaskMockList.add(colOutsourceTaskMock);
//                        } catch (Exception e) {
//                            log.error("colOutsourceTaskMock={}", e);
//                        }
//                    }
//                    sb.append("\r\n");
//                    successIds.add(a.getId());
//                } catch (Exception e) {
//                    errorIds.add(a.getId());
//                    log.error("上传数据到腾讯云，组装csv文件异常：{}", JSONObject.toJSONString(a) ,e);
//                }
//            }
//
//            if (CollectionUtil.isNotEmpty(colOutsourceTaskMockList)) {
//                try {
//                    colOutsourceTaskMockMapper.batchInsert(colOutsourceTaskMockList);
//                } catch (Exception e) {
//                    log.error("colOutsourceTaskMock batchInsert ={}", e);
//                }
//            }
//
//            String fileName = UUID.randomUUID().toString() + ".csv";
//
//            // 2、直接上传文件二进制数据
//            if (StringUtils.isNotEmpty(sb.toString())) {
//
//                //3、调取腾讯云上传接口，上传数据
//                try {
//                    if (configs.getOldSupplierMock() == 0) {
//                        Map<String, OutSourceParamConf> outSourceParamConfMap = configs.getOutSourceParamConfMap();
//                        OutSourceParamConf outSourceParamConf = outSourceParamConfMap.get(outSourceConf.getSourceId());
//                        UploadDataFileResponse uploadDataFileResponse =
//                                tencentDelegator.importCase(
//                                        outSourceParamConf,
//                                        sb.toString().getBytes("GBK"),
//                                        fileName);
//                        int no = 0;
//                        DescribeTaskStatusResponse taskStatus = tencentDelegator.getTaskStatus(outSourceParamConf, uploadDataFileResponse.getDataResId());
//
//                        while (!(taskStatus.getTaskResult().indexOf("File Uploading Task Success") >= 0)) {
//                            Thread.sleep(2000);
//                            taskStatus = tencentDelegator.getTaskStatus(outSourceParamConf, uploadDataFileResponse.getDataResId());
//                            if (taskStatus.getTaskResult().indexOf("上传文件处理失败") >= 0) {
//                                throw new CjjServerException(100010, "上传数据到腾讯云处理文件异常：" + JSONObject.toJSONString(taskStatus));
//                            }
//
//                            if (no++ > 600) {
//                                log.warn("上传数据到腾讯云处理入催文件异常：{}", JSONObject.toJSONString(taskStatus));
//                                throw new CjjServerException(100013, "上传数据到腾讯云处理入催文件异常：" + JSONObject.toJSONString(taskStatus));
//                            }
//                        }
//                    }
//                    for (ReminderTaskBatch a : data) {
//                        //更新批次状态
//                        ReminderTaskBatch temp = new ReminderTaskBatch();
//                        temp.setId(a.getId());
//                        if (errorIds.contains(a.getId())) {
//                            temp.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
//                            temp.setEndDate(new Date());
//                        } else if (paymentIds.contains(a.getId())) {
//                            temp.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
//                            temp.setEndDate(new Date());
//                        } else if (successIds.contains(a.getId())){
//                            temp.setStatus(CollectionTaskBatchStatusEnum.UPLOADED.name());
//                            temp.setUploadAt(new Date());
//                        }
//
//                        reminderTaskBatchMapper.updateByPrimaryKeySelective(temp);
//                    }
//                } catch (TencentCloudSDKException e) {
//                    log.error("上传数据到腾讯云异常：{}" ,e.toString());
//                    throw new CjjServerException(100011, "上传数据到腾讯云异常：", e);
//                } catch (Exception e) {
//                    log.error("上传数据到腾讯云异常：" ,e);
//                    throw new CjjServerException(100012, "上传数据到腾讯云异常：", e);
//                }
//            }
//
//        }
//    }
//
//    @Override
//    public void uploadAresData(List<ReminderTaskBatch> data, ReminderTaskBatchBo taskBatchBo) {
//
//    }
//
//    @Override
//    public void updateOutsourceData(List<ReminderTaskBatch> colOutsourceTaskList, ReminderTaskBatchBo taskBatchBo) {
//        if (CollectionUtils.isNotEmpty(colOutsourceTaskList)) {
//
//            List<ReminderTaskBatch> result = Lists.newArrayList();
//            ReminderTaskConf.OutSourceConf outSourceConf = configs.getReminderTaskConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
//            Map<String, OutSourceParamConf> outSourceParamConfMap = configs.getOutSourceParamConfMap();
//            OutSourceParamConf outSourceParamConf = outSourceParamConfMap.get(outSourceConf.getSourceId());
//            Integer overdueHour = outSourceConf.getOverdueHour();
//
//            //3、调取腾讯云更新接口，更新数据
//            //3.1 封装请求参数
//            // 1、生成cvs文件
//            List<String> head = Lists.newArrayList();
//            head.add("RECORD_TYPE");
//            head.add("ACCT_UID");
//            head.add("PASS_DUE_AMT");
//            head.add("TERMINATE_FLAG");
//
//            List<List<String>> body = Lists.newArrayList();
//            for (ReminderTaskBatch a : colOutsourceTaskList) {
//                List<String> b = Lists.newArrayList();
//                b.add("D");
//                b.add(a.getCusNo());
//
//                if ((System.currentTimeMillis() - a.getCreatedAt().getTime())
//                        / (1000 * 3600)
//                        >= overdueHour) {//过期了停催
//                    b.add("0");
//                    b.add("Y");
//                    a.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_OVERDUE.toString());
//                    a.setEndDate(new Date());
//                } else {
//                    CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(a.getCusNo());
//                    if (customerResp == null) {
//                        log.error("该用户没有客户层信息：{}", JSON.toJSONString(a));
//                        throw new CjjServerException(100010, "该用户没有客户层信息："+ JSON.toJSONString(a));
//                    }
//                    CustomerExceedInfo customerExceedInfo = orderInfoService.getCustT0InfoNoPayoff(customerResp.getUid());
//                    // 应还金额为0，就停止催收
//                    if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
//                        b.add("0");
//                        b.add("Y");
//                        a.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE.toString());
//                        a.setEndDate(new Date());
//                        a.setRepAmt(new BigDecimal("0"));
//                    } else {
//                        a.setRepAmt(customerExceedInfo.getLeftAmount());
//                        a.setStatus(CollectionTaskBatchStatusEnum.UPDATE_CASE.toString());
//                        b.add(customerExceedInfo.getLeftAmount().toPlainString());
//                        b.add("N");
//                    }
//                }
//
//                result.add(a);
//                body.add(b);
//            }
//            try {
//                byte[] fileByte = writeV2007(head, body);
//
//                String fileName = UUID.randomUUID().toString() + ".xlsx";
//
//                // 2、直接上传文件二进制数据
//                if (fileByte.length > 0) {
//
//                    //3、调取腾讯云上传接口，上传数据
//                    try {
//                        UploadDataFileResponse uploadDataFileResponse
//                                = tencentDelegator.updateCase(
//                                outSourceParamConf,
//                                fileByte,
//                                fileName);
//                        int no = 0;
//                        DescribeTaskStatusResponse taskStatus = tencentDelegator.getTaskStatus(outSourceParamConf, uploadDataFileResponse.getDataResId());
//
//                        while (!(taskStatus.getTaskResult().indexOf("File Uploading Task Success") >= 0)) {
//                            Thread.sleep(2000);
//                            taskStatus = tencentDelegator.getTaskStatus(outSourceParamConf, uploadDataFileResponse.getDataResId());
//
//                            if (no++ > 600) {
//                                log.warn("上传数据到腾讯云处理还款文件异常：{}", JSONObject.toJSONString(taskStatus));
//                                throw new CjjServerException(100013, "上传数据到腾讯云处理还款文件异常：" + JSONObject.toJSONString(taskStatus));
//                            }
//                        }
//
//                        for (ReminderTaskBatch colOutsourceTask : result) {
//                            //更新批次状态
//                            ReminderTaskBatch temp = new ReminderTaskBatch();
//                            temp.setId(colOutsourceTask.getId());
//                            temp.setStatus(colOutsourceTask.getStatus());
//                            temp.setRepAmt(colOutsourceTask.getRepAmt());
//                            temp.setEndDate(new Date());
//                            reminderTaskBatchMapper.updateByPrimaryKeySelective(temp);
//                        }
//
//                    } catch (Exception e) {
//                        log.error("更新数据到腾讯云异常：" ,e);
//                        throw new CjjServerException(100011, "更新数据到腾讯云异常", e);
//                    }
//                }
//            } catch (IOException e) {
//                log.error("更新数据到腾讯云异常：" ,e);
//                throw new CjjServerException(100012, "更新数据到腾讯云异常", e);
//            }
//
//        }
//    }
//
//    public byte[] writeV2007(List<String> head, List<List<String>> body) throws IOException {
//        ByteArrayOutputStream out = new ByteArrayOutputStream();
//        ExcelWriter writer = new ExcelWriter(out, ExcelTypeEnum.XLSX, false);
//        Sheet sheet1 = new Sheet(1, 0);
//        sheet1.setSheetName("DATA");
//
//        List<List<String>> data = new ArrayList<>();
//        data.add(head);
//
//        for (List<String> b : body) {
//            data.add(b);
//        }
//        writer.write0(data, sheet1);
//        writer.finish();
//
//        out.close();
//
//        return out.toByteArray();
//    }


}
