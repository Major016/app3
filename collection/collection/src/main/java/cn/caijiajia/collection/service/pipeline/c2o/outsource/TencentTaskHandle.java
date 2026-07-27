package cn.caijiajia.collection.service.pipeline.c2o.outsource;

//import cn.caijiajia.awsservice.S3Service;
//import cn.caijiajia.collection.amque.domain.*;
//import cn.caijiajia.collection.amque.mapper.TCustContactLinkInfoMapper;
//import cn.caijiajia.collection.amque.mapper.TCustomerInfoExtMapper;
//import cn.caijiajia.collection.amque.mapper.TCustomerMapper;
//import cn.caijiajia.collection.amque.mapper.TCustomerPhoneInfoMapper;
//import cn.caijiajia.collection.bo.CustomerExceedInfo;
//import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
//import cn.caijiajia.collection.bo.outsource.ContractInfoBo;
//import cn.caijiajia.collection.common.constant.Col2OutsourceTaskStatusEnum;
//import cn.caijiajia.collection.common.constant.CollectionTaskBatchStatusEnum;
//import cn.caijiajia.collection.common.constant.DistributedLockConstant;
//import cn.caijiajia.collection.configuration.C2OParamConf;
//import cn.caijiajia.collection.configuration.Configs;
//import cn.caijiajia.collection.configuration.OutSourceParamConf;
//import cn.caijiajia.collection.delegator.LoanDelegator;
//import cn.caijiajia.collection.delegator.TencentDelegator;
//import cn.caijiajia.collection.domain.ColOutsourceTask;
//import cn.caijiajia.collection.domain.ColOutsourceTaskExample;
//import cn.caijiajia.collection.domain.ColOutsourceTaskMock;
//import cn.caijiajia.collection.collectionengine.domain.CollectionCaseInfo;
//import cn.caijiajia.collection.mapper.ColOutsourceTaskMapper;
//import cn.caijiajia.collection.mapper.ColOutsourceTaskMockMapper;
//import cn.caijiajia.collection.service.OrderInfoService;
//import cn.caijiajia.collection.service.batch.TCollectionTaskService;
//import cn.caijiajia.collection.util.DateUtils;
//import cn.caijiajia.collection.util.DesensitizedUtils;
//import cn.caijiajia.loan.common.req.loan.CustomerResp;
//import cn.caijiajia.mvc.exceptions.CjjClientException;
//import cn.caijiajia.mvc.exceptions.CjjServerException;
//import cn.caijiajia.rabbitmq.utils.CollectionUtil;
//import cn.caijiajia.redis.client.DistributedLock;
//import com.alibaba.excel.ExcelWriter;
//import com.alibaba.excel.metadata.Sheet;
//import com.alibaba.excel.support.ExcelTypeEnum;
//import com.alibaba.fastjson.JSONObject;
//import com.csvreader.CsvWriter;
//import com.google.common.base.Preconditions;
//import com.google.common.collect.Lists;
//import com.tencentcloudapi.cr.v20180321.models.DescribeTaskStatusResponse;
//import com.tencentcloudapi.cr.v20180321.models.UploadDataFileResponse;
import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.collections.CollectionUtils;
//import org.apache.commons.io.FileUtils;
//import org.apache.commons.lang3.StringUtils;
//import org.joda.time.DateTime;
//import org.joda.time.LocalDate;
//import org.joda.time.LocalDateTime;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

//import java.io.ByteArrayOutputStream;
//import java.io.File;
//import java.io.IOException;
//import java.math.BigDecimal;
//import java.nio.charset.Charset;
//import java.util.*;

/**
 * @author changyong
 * @date 2019/7/1 | 7:33 PM
 * @Description
 */
@Component
@Slf4j
public class TencentTaskHandle  {

//    @Autowired
//    TencentDelegator tencentDelegator;
//
//    @Autowired
//    LoanDelegator loanFeignDelegator;
//
//    @Autowired
//    private ColOutsourceTaskMapper colOutsourceTaskMapper;
//
//    @Autowired
//    private DistributedLock distributedLock;
//
//    @Autowired
//    private Configs configs;
//
//    @Autowired
//    private S3Service s3Service;
//
//    @Autowired
//    private TCustomerMapper tCustomerMapper;
//
//    @Autowired
//    private OrderInfoService orderInfoService;
//
//    @Autowired
//    TCollectionTaskService tCollectionTaskService;
//
//    @Autowired
//    private TCustomerInfoExtMapper tCustomerInfoExtMapper;
//
//    @Autowired
//    private TCustomerPhoneInfoMapper tCustomerPhoneInfoMapper;
//
//    @Autowired
//    private TCustContactLinkInfoMapper tCustContactLinkInfoMapper;
//
//    @Autowired
//    private ColOutsourceTaskMockMapper colOutsourceTaskMockMapper;
//
//    @Value("${aws.s3.bucketName.avayaFile}")
//    private String bucketName;
//
//    public static final String FILE_PREFIX = "collection_data_tencent_";
//    public static final String OSS_FILE_PATH = "collection/data/ai/tencent";
//    public static final String TENCET_API_SUCCESS_RESULT = "File Uploading Task Success";
//    public static final String TENCET_API_FAIL_RESULT = "上传文件处理失败";
//    public static final String UPLOAD_DEVELOPER_REMARK = "腾讯云ai推送";
//
//    @Override
//    public int countC2OTask(C2OTaskBatchBo taskBo, C2OParamConf.OutSourceConf outSourceConf) {
//        return tCollectionTaskService.countC2OTaskByDate(outSourceConf.getQueueId());
//    }
//
//    @Override
//    public String getBatchNo(C2OTaskBatchBo taskBatchBo) {
//        return taskBatchBo.getOutSourceId() + "_" + new DateTime(new Date()).toString(DateUtils.YMD);
//    }
//
//    /**
//     * @auther: changyong
//     * @date: 2018/5/12 下午8:31
//     * @Description: 把amque.t_collection_task的数据存储到collection.col_outsource_task
//     */
//    @Override
//    public void saveTaskForCollection(TCollectionTask data, C2OTaskBatchBo param) {
//
//        //redis锁
//        String key = DistributedLockConstant.C2O_SAVE_TASK_LOCK + data.getCustId();
//
//        try {
//            //开启锁，防止重复入库
//            distributedLock.lock(key);
//            //1、查询客户信息
//            ColOutsourceTask batch = buildColOutsourceTaskInfo(data);
//
//            //查询数据库是否存已经存储了该数据
//            //collection.collection_task_batch中的t_collection_task_id为amque.t_collection_task中的id
//            // 需要按客户催收，把订单按照cus_no合并了，这里需要去重
//            ColOutsourceTaskExample example = new ColOutsourceTaskExample();
//            example.createCriteria()
//                    .andCusNoEqualTo(batch.getCusNo())
//                    .andBatchNoEqualTo(param.getBatchNo());
//            List<ColOutsourceTask> colOutsourceTaskList = colOutsourceTaskMapper.selectByExample(example);
//
//            //不存在则入库
//            if (CollectionUtils.isEmpty(colOutsourceTaskList)) {
//                batch.setBatchNo(param.getBatchNo());
//                batch.setOutsourceId(param.getOutSourceId());
//                colOutsourceTaskMapper.insertSelective(batch);
//            }
//        } catch (Exception e) {
//            log.warn("外包[腾讯云]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
//        } finally {
//            //释放锁
//            distributedLock.unlock(key);
//        }
//    }
//
//    @Override
//    public void saveDataToCollection(CollectionCaseInfo collectionCaseInfo, C2OTaskBatchBo param) {
//
//    }
//
//    private ColOutsourceTask buildColOutsourceTaskInfo(TCollectionTask data) {
//        TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(data.getCustId());
//
//        TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
//        tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());
//
//        List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);
//        Preconditions.checkArgument(CollectionUtils.isNotEmpty(tCustomerInfoExts)
//                , "tCustomerInfoExts信息为空：" + JSONObject.toJSONString(data));
//        ColOutsourceTask batch = new ColOutsourceTask();
//
//        batch.settCollectionTaskId(data.getId());
//        batch.setCaseId(data.getCaseId());
//        batch.setCustId(data.getCustId());
//        batch.setCusNo(tCustomer.getCustomerCode());
//
//        //身份证保证同一个custId是一个，所以查询原来是否分派，分派即使用以前的，没有就新生成
//        ColOutsourceTaskExample example = new ColOutsourceTaskExample();
//        example.createCriteria().andCustIdEqualTo(data.getCustId()).andCertCodeIsNotNull();
//        List<ColOutsourceTask> collectionTaskBatches = colOutsourceTaskMapper.selectByExample(example);
//        if (collectionTaskBatches != null && collectionTaskBatches.size() > 0) {
//            batch.setCertCode(collectionTaskBatches.get(0).getCertCode());
//        } else {
//            batch.setCertCode(DesensitizedUtils.desensitization(tCustomer.getCertCode()));
//        }
//
//        try {
//            CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(tCustomerInfoExts.get(0).getUid());
//            if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
//                batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_TRADE_NO_UPLOADED.name());
//                batch.setEndDate(new Date());
//            } else {
//                batch.setStatus(Col2OutsourceTaskStatusEnum.INIT.name());
//            }
//            batch.setTemplateId(data.getTemplateId());
//            batch.setExceedDate(customerExceedInfo.getLongestExceedDate());
//            batch.setRepAmt(customerExceedInfo.getLeftAmount());
//
//            //取 欠款金额 为预期总额
//            batch.setOverdueAmount(customerExceedInfo.getLeftAmount());
//            try {
//                batch.setOverdueDates(DateUtils.daysOfTwo(new Date(), customerExceedInfo.getLongestExceedDate()));
//            } catch (Exception e) {
//                batch.setOverdueDates(1);
//            }
//        } catch (Exception e) {
//            log.warn("外包[腾讯云]推送-amq2col数据异常：{}", JSONObject.toJSONString(data), e);
//            batch.setStatus(Col2OutsourceTaskStatusEnum.STOP_CASE_BY_EXCEPTION.name());
//            batch.setEndDate(new Date());
//        }
//        return batch;
//    }
//
//
//    /**
//     * 重写上传数据方法
//     *
//     * @param dataList
//     * @param taskBatchBo 1. 准备相关数据信息： 客户及联系人基本信息（查表）、客户逾期信息（调核心接口）
//     *                    2. 按约定格式组装csv文本
//     *                    3. 调用腾讯云上传文件接口
//     *                    4. 更新数据库批次状态
//     */
//    @Override
//    public void uploadData(List<ColOutsourceTask> dataList, C2OTaskBatchBo taskBatchBo) {
//        if (CollectionUtils.isEmpty(dataList)) {
//            return;
//        }
//
//        // 异常、已还款、校验成功等场景记录
//        List<Long> errorIds = Lists.newArrayList();
//        List<Long> paymentIds = Lists.newArrayList();
//        List<Long> successIds = Lists.newArrayList();
//
//        // 相关配置信息
//        C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
//
//
//        // 待推送数据文件
//        File dataFile = null;
//        CsvWriter csvWriter = null;
//        String batchNo = LocalDateTime.now().toString(DateUtils.YMDHMS);
//        try {
//            dataFile = new File(FILE_PREFIX + batchNo +"_"+outSourceConf.getQueueId()+ ".csv");
//            log.info(UPLOAD_DEVELOPER_REMARK + " - 批次号：{} - 拟生成文件名称：{}", batchNo, dataFile.getName());
//            csvWriter = new CsvWriter(dataFile.getCanonicalPath(), ',', Charset.forName("GBK"));
//
//            // csv表头
//            String[] CSV_TITLES = {"H", "SERVICE_TYPE", "ACCT_UID", "FULLNAME", "GENDER", "CARD_BINDED_MOBILE", "REGISTER_MOBILE", "PRODUCT_CHANNEL",
//                    "PRODUCT_CD", "DUE_DAYS", "CURR_PAY_AMT", "LOAN_TOTAL_AMT", "APPLY_DATE", "CURR_PAY_DATE", "CONTACT_PERSON_MOBILE", "CONTACT_RELATION"};
//
//            String[] CSV_TITLES_CONCAT_NAME = {"H", "SERVICE_TYPE", "ACCT_UID", "FULLNAME", "GENDER", "CARD_BINDED_MOBILE", "REGISTER_MOBILE", "PRODUCT_CHANNEL",
//                    "PRODUCT_CD", "DUE_DAYS", "CURR_PAY_AMT", "LOAN_TOTAL_AMT", "APPLY_DATE", "CURR_PAY_DATE", "CONTACT_NAME", "CONTACT_PERSON_MOBILE", "CONTACT_RELATION"};
//            if (outSourceConf.isUploadConcatName()) {
//                csvWriter.writeRecord(CSV_TITLES_CONCAT_NAME);
//            } else {
//                csvWriter.writeRecord(CSV_TITLES);
//            }
//
//            List<ColOutsourceTaskMock> colOutsourceTaskMockList = new ArrayList<>();
//
//            for (ColOutsourceTask task : dataList) {
//                try {
//
//                    // 1. 客户基本信息
//                    TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(task.getCustId());
//                    Preconditions.checkArgument(tCustomer != null, "客户信息为空");
//
//                    // 2. 客户电话信息 is_cell_phone="Y"and is_default="Y" and is_available="Y"and is_deleted='N'
//                    TCustomerPhoneInfoExample example = new TCustomerPhoneInfoExample();
//                    example.createCriteria()
//                            .andCustIdEqualTo(task.getCustId())
//                            .andIsCellPhoneEqualTo("Y")
//                            .andIsDefaultEqualTo("Y")
//                            .andIsAvailableEqualTo("Y")
//                            .andIsDeletedEqualTo("N");
//                    List<TCustomerPhoneInfo> tCustomerPhoneInfoList = tCustomerPhoneInfoMapper.selectByExample(example);
//                    String mobile = null;
//                    if (CollectionUtils.isNotEmpty(tCustomerPhoneInfoList)) {
//                        mobile = tCustomerPhoneInfoList.get(0).getPhoneNumber();
//                    } else {
//                        CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(task.getCusNo());
//                        mobile = customerResp.getMobile();
//                    }
//                    Preconditions.checkArgument(StringUtils.isNotEmpty(mobile), "客户手机信息为空");
//
//                    // 3. 客户扩展信息
//                    TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
//                    tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomer.getId());
//                    List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);
//                    Preconditions.checkArgument(CollectionUtils.isNotEmpty(tCustomerInfoExts), "客户扩展信息为空");
//
//                    // 4. 联系人信息
//                    List<ContractInfoBo> linkInfoList = tCustContactLinkInfoMapper.selectOutsourceContractInfo(task.getCustId());
//                    ContractInfoBo contractInfoBo = linkInfoList.stream()
//                            .filter(each -> Objects.nonNull(each.getRelationship()) && StringUtils.isNoneBlank(each.getName(), each.getPhoneNumber()))
//                            .findFirst()
//                            .orElse(null);
//
//                    String contactName = contractInfoBo != null ? contractInfoBo.getName() : tCustomer.getName(); // 联系人姓名 默认取本人的
//                    String contactMobile = contractInfoBo != null ? contractInfoBo.getPhoneNumber() : mobile; // 联系人手机号 默认取本人的
//                    // 联系人和本人关系 关系为第一联系人时传 ‘PA’；第二联系人时传’BR' ； 本人传‘MA’
//                    String contactRelation = contractInfoBo != null ? (contractInfoBo.getRelationship() == 530 ? "PA" : "BR") : "MA";
//
//                    // 5. 查询客户逾期信息
//                    CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(tCustomerInfoExts.get(0).getUid());
//                    if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {  // 已还款
//                        paymentIds.add(task.getId());
//                        continue;
//                    }
//
//                    // 6. 组装csv文本
//                    StringBuffer line = new StringBuffer();
//                    if (configs.getSaveReqFlag() == 1) {
//                        line.append(",A,");
//                        line.append(task.getCusNo());
//                        line.append(",");
//                        line.append(tCustomer.getName());
//                        line.append(",");
//                        line.append(tCustomer.getGender() == null ? "" : tCustomer.getGender() == 527 ? "M" : "F");
//                        line.append(",");
//                        line.append(mobile);
//                        line.append(",");
//                        line.append(mobile);
//                        line.append(",");
//                        line.append("022");
//                        line.append(",");
//                        line.append(outSourceConf.getProductCd());
//                        line.append(",");
//                        line.append(task.getOverdueDates() + "");
//                        line.append(",");
//                        line.append(customerExceedInfo.getLeftAmount().doubleValue() + "");
//                        line.append(",");
//                        line.append(customerExceedInfo.getLeftAmount().doubleValue() + "");
//                        line.append(",");
//                        line.append(DateUtils.convert2Str(customerExceedInfo.getMinCreatedDate()));
//                        line.append(",");
//                        line.append(DateUtils.convert2Str(customerExceedInfo.getLongestExceedDate()));
//                        line.append(",");
//
//                    }
//                    // 服务类型  A：催收； N: 提醒
//                    csvWriter.write("");
//                    csvWriter.write("A");
//                    // 客户信息
//                    csvWriter.write(task.getCusNo());
//                    csvWriter.write(tCustomer.getName());
//                    csvWriter.write(tCustomer.getGender() == null ? "" : tCustomer.getGender() == 527 ? "M" : "F");
//                    csvWriter.write(mobile);
//                    csvWriter.write(mobile);
//                    // 产品信息
//                    csvWriter.write("022");
//                    csvWriter.write(outSourceConf.getProductCd());
//                    // 逾期信息
//                    csvWriter.write(task.getOverdueDates() + "");
//                    csvWriter.write(customerExceedInfo.getLeftAmount().doubleValue() + "");
//                    csvWriter.write(customerExceedInfo.getLeftAmount().doubleValue() + "");
//                    csvWriter.write(DateUtils.convert2Str(customerExceedInfo.getMinCreatedDate()));
//                    csvWriter.write(DateUtils.convert2Str(customerExceedInfo.getLongestExceedDate()));
//                    // 联系人信息
//                    if (outSourceConf.isUploadConcatName()) {
//                        csvWriter.write(contactName);
//                        if (configs.getSaveReqFlag() == 1) {
//                            line.append(contactName);
//                            line.append(",");
//                        }
//                    }
//                    if (configs.getSaveReqFlag() == 1) {
//                        line.append(contactMobile);
//                        line.append(",");
//                        line.append(contactRelation);
//                        ColOutsourceTaskMock colOutsourceTaskMock = new ColOutsourceTaskMock();
//                        colOutsourceTaskMock.setAcctUid(task.getCusNo());
//                        colOutsourceTaskMock.setEnterNumDate(Long.parseLong(DateUtils.convert2Str(new Date())));
//                        colOutsourceTaskMock.setSourceId("tencent");
//                        colOutsourceTaskMock.setType("old");
//                        colOutsourceTaskMock.setUploadJson(line.toString());
//                        colOutsourceTaskMockList.add(colOutsourceTaskMock);
//                    }
//                    csvWriter.write(contactMobile);
//                    csvWriter.write(contactRelation);
//                    csvWriter.endRecord();
//                    successIds.add(task.getId());
//
//                } catch (Exception e) {
//                    errorIds.add(task.getId());
//                    task.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_EXCEPTION.name());
//                    log.error(UPLOAD_DEVELOPER_REMARK + " - 批次号：{} - 循环查询组装客户信息异常", batchNo, e);
//                }
//            }
//            if (CollectionUtil.isNotEmpty(colOutsourceTaskMockList)) {
//                try {
//                    colOutsourceTaskMockMapper.batchInsert(colOutsourceTaskMockList);
//                } catch (Exception e) {
//                    log.error("colOutsourceTaskMock batchInsert ={}", e);
//                }
//            }
//
//        } catch (Exception e) {
//            log.error(UPLOAD_DEVELOPER_REMARK + " - 批次号：{} - 数据文件准备发生异常", batchNo, e);
//            throw new CjjServerException(100011, UPLOAD_DEVELOPER_REMARK + " - 批次号：" + batchNo + " - 数据文件准备发生异常");
//        } finally {
//            if (csvWriter != null) {
//                csvWriter.close();
//            }
//        }
//
//        // 上传至oss备份
//        s3Service.uploadFile(bucketName, OSS_FILE_PATH + "/" + LocalDate.now().toString(DateUtils.YMD), dataFile);
//
//        // 更新批次状态，异常和已还款的可以直接更新
//        try {
//            // 未上传停催状态
//            if (CollectionUtils.isNotEmpty(paymentIds)) {
//                colOutsourceTaskMapper.batchUpdatePaymentTask(paymentIds);
//            }
//
//            // 异常状态
//            if (CollectionUtils.isNotEmpty(errorIds)) {
//                colOutsourceTaskMapper.batchUpdateErrorTask(errorIds);
//            }
//
//        } catch (Exception e) {
//            log.error(UPLOAD_DEVELOPER_REMARK + " - 批次号：{} - 更新批次状态异常：{}", batchNo, e);
//            throw new CjjClientException(1, UPLOAD_DEVELOPER_REMARK + " - 批次号：" + batchNo + " - 更新案件数据异常");
//        }
//
//
//        // 有效数据上传
//        if (CollectionUtils.isNotEmpty(successIds)) {
//            try {
//                if (configs.getOldSupplierMock() == 0) {
//                    // 调取腾讯云上传接口，上传文件数据
//                    Map<String, OutSourceParamConf> outSourceParamConfMap = configs.getOutSourceParamConfMap();
//                    OutSourceParamConf outSourceParamConf = outSourceParamConfMap.get(outSourceConf.getSourceId());
//                    UploadDataFileResponse uploadDataFileResponse =
//                            tencentDelegator.importCase(
//                                    outSourceParamConf,
//                                    FileUtils.readFileToByteArray(dataFile),
//                                    dataFile.getName());
//                    int no = 0;
//                    DescribeTaskStatusResponse taskStatus = tencentDelegator.getTaskStatus(outSourceParamConf, uploadDataFileResponse.getDataResId());
//
//                    // 应答结果为未成功包含: 1.数据上传中； 2.上传失败
//                    while (taskStatus.getTaskResult().indexOf(TENCET_API_SUCCESS_RESULT) < 0) {
//                        if (taskStatus.getTaskResult().indexOf(TENCET_API_FAIL_RESULT) >= 0) {
//                            throw new CjjServerException(100010, UPLOAD_DEVELOPER_REMARK + " - 批次号：" + batchNo + "上传数据到腾讯云处理文件异常：" + JSONObject.toJSONString(taskStatus));
//                        }
//
//                        // 非失败也未成功的为上传中的数据
//                        Thread.sleep(2000);
//                        taskStatus = tencentDelegator.getTaskStatus(outSourceParamConf, uploadDataFileResponse.getDataResId());
//
//                        // 处理超过20分钟视为异常
//                        if (no++ > 600) {
//                            log.warn(UPLOAD_DEVELOPER_REMARK + " - 批次号：{} - 上传入催文件超时：{}", batchNo, JSONObject.toJSONString(taskStatus));
//                            throw new CjjServerException(100013, UPLOAD_DEVELOPER_REMARK + " - 批次号：" + batchNo + " - 上传入催文件超时：" + JSONObject.toJSONString(taskStatus));
//                        }
//                    }
//                }
//                // 更新批次状态
//                colOutsourceTaskMapper.batchUpdateUploadedTask(successIds);
//
//            } catch (Exception e) {
//                log.error(UPLOAD_DEVELOPER_REMARK + " - 批次号：{} - 上传数据异常：{}", batchNo, e.toString());
//                throw new CjjServerException(100011, UPLOAD_DEVELOPER_REMARK + " - 批次号：" + batchNo + " - 上传数据异常：", e);
//            } finally {
//                dataFile.delete();
//            }
//        }
//
//        log.info(UPLOAD_DEVELOPER_REMARK + " - 批次号：{} - 推送结束，原数据共{}条，有效数据{}条，异常数据{}条，已还款数据{}条", batchNo, dataList.size(), successIds.size(), errorIds.size(), paymentIds.size());
//    }
//
//    @Override
//    public void uploadAresData(List<ColOutsourceTask> data, C2OTaskBatchBo taskBatchBo) {
//
//    }
//
//    @Override
//    public void updateOutsourceData(List<ColOutsourceTask> data, C2OTaskBatchBo taskBatchBo) {
//        if (CollectionUtils.isNotEmpty(data)) {
//
//            List<ColOutsourceTask> result = Lists.newArrayList();
//            C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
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
//            head.add("REMAIN_AMT_BAL");
//            head.add("REMAIN_AMT_INT");
//            head.add("REMAIN_AMT_PEN");
//            head.add("REMAIN_AMT_OTH");
//            head.add("TERMINATE_FLAG");
//            head.add("TERMINATE_REASON");
//
//            List<List<String>> body = Lists.newArrayList();
//            for (ColOutsourceTask a : data) {
//                List<String> b = Lists.newArrayList();
//                b.add("D");
//                b.add(a.getCusNo());
//
//                if ((System.currentTimeMillis() - a.getCreatedAt().getTime())
//                        / (1000 * 3600)
//                        >= overdueHour) {//过期了停催
//                    b.add("0");
//                    b.add("0");
//                    b.add("0");
//                    b.add("0");
//                    b.add("0");
//                    b.add("Y");
//                    b.add("Y");
//                    a.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_OVERDUE.toString());
//                    a.setEndDate(new Date());
//                } else {
//                    CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(a.getCusNo());
//                    CustomerExceedInfo customerExceedInfo = orderInfoService.getCustomerExceedInfo(customerResp.getUid());
//                    // 应还金额为0，就停止催收
//                    if (customerExceedInfo.getLeftAmount().compareTo(new BigDecimal("0.00")) == 0) {
//                        b.add("0");
//                        b.add("0");
//                        b.add("0");
//                        b.add("0");
//                        b.add("0");
//                        b.add("Y");
//                        b.add("B");
//                        a.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRADE.toString());
//                        a.setEndDate(new Date());
//                        a.setRepAmt(new BigDecimal("0"));
//                    } else {
//                        a.setRepAmt(customerExceedInfo.getLeftAmount());
//                        a.setStatus(CollectionTaskBatchStatusEnum.UPDATE_CASE.toString());
//                        b.add(customerExceedInfo.getLeftAmount().toPlainString());
//                        b.add("0");
//                        b.add("0");
//                        b.add("0");
//                        b.add("0");
//                        b.add("N");
//                        b.add("B");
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
//
//                        int no = 0;
//                        DescribeTaskStatusResponse taskStatus = tencentDelegator.getTaskStatus(outSourceParamConf, uploadDataFileResponse.getDataResId());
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
//                        for (ColOutsourceTask colOutsourceTask : result) {
//                            //更新批次状态
//                            ColOutsourceTask temp = new ColOutsourceTask();
//                            temp.setId(colOutsourceTask.getId());
//                            temp.setStatus(colOutsourceTask.getStatus());
//                            temp.setRepAmt(colOutsourceTask.getRepAmt());
//                            temp.setEndDate(new Date());
//                            colOutsourceTaskMapper.updateByPrimaryKeySelective(temp);
//                        }
//
//                    } catch (Exception e) {
//                        log.error("更新数据到腾讯云异常：", e);
//                        throw new CjjServerException(100011, "更新数据到腾讯云异常", e);
//                    }
//                }
//            } catch (IOException e) {
//                log.error("更新数据到腾讯云异常：", e);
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
