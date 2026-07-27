package cn.caijiajia.collection.service;

//import cn.caijiajia.awsservice.S3Service;
//import cn.caijiajia.batchexecutor.BatchExecutorService;
//import cn.caijiajia.collection.amque.mapper.TCustomerMapper;
//import cn.caijiajia.collection.bo.outsource.CustomerInfoBo;
//import cn.caijiajia.collection.bo.outsourcing.TencentRecordsResultBo;
//import cn.caijiajia.collection.common.constant.CollectionConstants;
//import cn.caijiajia.collection.configuration.Configs;
//import cn.caijiajia.collection.configuration.OutSourceParamConf;
//import cn.caijiajia.collection.constant.outsourcing.SourceCodeEnum;
//import cn.caijiajia.collection.delegator.TencentDelegator;
//import cn.caijiajia.collection.domain.*;
//import cn.caijiajia.collection.mapper.DbDateMapper;
//import cn.caijiajia.collection.mapper.OutsourcedCollectionRecordsMapper;
//import cn.caijiajia.collection.mapper.TencentBestResultMapper;
//import cn.caijiajia.collection.mapper.TencentWebResultMapper;
//import cn.caijiajia.collection.service.executor.c2o.tencent.DownRecordFileExecutor;
//import cn.caijiajia.collection.util.CommonUtils;
//import cn.caijiajia.collection.util.DateUtils;
//import cn.caijiajia.collection.util.FileUtils;
//import cn.caijiajia.collection.util.Zip4jUtil;
//import cn.caijiajia.mvc.exceptions.CjjClientException;
//import cn.caijiajia.redis.client.DistributedLock;
//import com.alibaba.excel.ExcelReader;
//import com.alibaba.excel.context.AnalysisContext;
//import com.alibaba.excel.event.AnalysisEventListener;
//import com.alibaba.excel.metadata.Sheet;
//import com.alibaba.excel.support.ExcelTypeEnum;
//import com.alibaba.fastjson.JSONObject;
//import com.google.common.collect.Lists;
//import com.google.common.primitives.Ints;
//import com.tencentcloudapi.cr.v20180321.models.*;
import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.collections.CollectionUtils;
//import org.apache.commons.lang3.StringUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.cloud.client.loadbalancer.ServiceInstanceChooser;
import org.springframework.stereotype.Component;

//import java.io.*;
//import java.net.URL;
//import java.util.*;
//import java.util.stream.Collectors;
//
//import static cn.caijiajia.collection.common.constant.CollectionConstants.MYSQL_INSERT_BATCH_LIMIT;

@Component
@Slf4j
public class TencentService {

//    @Autowired
//    private TencentDelegator tencentDelegator;
//    @Autowired
//    private Configs configs;
//
//    @Autowired
//    private DbDateMapper dbDateMapper;
//
//    @Autowired
//    private DistributedLock distributedLock;
//
//    @Autowired
//    private TencentBestResultMapper tencentBestResultMapper;
//
//    @Autowired
//    private TencentWebResultMapper tencentWebResultMapper;
//
//    @Autowired
//    private ServiceInstanceChooser serviceInstanceChooser;
//
//    @Autowired
//    private TCustomerMapper customerMapper;
//
//    @Autowired
//    private OutsourcedCollectionRecordsMapper collectionRecordsMapper;
//
//    @Autowired
//    private BatchExecutorService batchService;
//
//    @Autowired
//    private DownRecordFileExecutor downRecordFileExecutor;
//
//    @Autowired
//    private S3Service s3Service;
//
//    @Value("${aws.s3.bucketName.tencent}")
//    private String tencentBucketName;
//
//    public void downloadReport(String externalStr) {
//        // 1、组装拉去批次日期格式
//        Date executeDate = dbDateMapper.getDate();
//        if (org.apache.commons.lang.StringUtils.isNotEmpty(externalStr)) {
//            executeDate = DateUtils.getExecuteDate(externalStr, DateUtils.YMD_FORMATTER);
//        }
//
//        executeDate = org.apache.commons.lang3.time.DateUtils.addDays(executeDate, -1);
//
//        String batchNo = DateUtils.convert2Str(executeDate, DateUtils.YMD2);
//
//        String downTencentReportLockKey = CollectionConstants.TENCENT + "_DOWN_REPORT";
//
//        // 可以设置多个配置，这里取腾讯云其中一个配置
//        Map<String, OutSourceParamConf> outSourceParamConfMap = configs.getOutSourceParamConfMap();
//        OutSourceParamConf outSourceParamConf = outSourceParamConfMap.get("tencent_ai");
//
//        File folder = new File(CollectionConstants.TENCENT_REPORT_FOLDER);
//        if (!folder.exists()) {
//            folder.mkdirs();
//        }
//
//        try {
//            distributedLock.lock(downTencentReportLockKey);
//
//            DownloadReportResponse downloadReportResponse = tencentDelegator.downloadReport(outSourceParamConf, batchNo);
//
//            String dailyReportUrl = downloadReportResponse.getDailyReportUrl();
//            String resultReportUrl = downloadReportResponse.getResultReportUrl();
//            // 该报告为空，不处理
//            String detailReportUrl = downloadReportResponse.getDetailReportUrl();
//
//            if (StringUtils.isNotEmpty(dailyReportUrl)) {
//                downFile (getEgressgatewayUrl(dailyReportUrl, outSourceParamConf.getDownTencentApiMap()), CollectionConstants.TENCENT_REPORT_FOLDER+"/dailyReport.zip");
//                s3Service.uploadFile(tencentBucketName, CollectionConstants.TENCENT + "/report/" + batchNo, new File(CollectionConstants.TENCENT_REPORT_FOLDER+"/dailyReport.zip"));
//                Zip4jUtil.unZip(new File(CollectionConstants.TENCENT_REPORT_FOLDER+"/dailyReport.zip"), outSourceParamConf.getTencentZipPwd(), CollectionConstants.TENCENT_REPORT_FOLDER);
//
//                // 解析文件信息入库
//                excelHandle(CollectionConstants.TENCENT_REPORT_FOLDER+"/webResult.xlsx", "webResult", "tencent_"+batchNo);
//            } else {
//                log.warn("下载腾讯AI催收报告dailyReportUrl异常，为空：{}", JSONObject.toJSONString(batchNo));
//            }
//
//            if (StringUtils.isNotEmpty(resultReportUrl)) {
//                downFile (getEgressgatewayUrl(resultReportUrl, outSourceParamConf.getDownTencentApiMap()), CollectionConstants.TENCENT_REPORT_FOLDER+"/resultReport.zip");
//                s3Service.uploadFile(tencentBucketName, CollectionConstants.TENCENT + "/report/" + batchNo, new File(CollectionConstants.TENCENT_REPORT_FOLDER+"/resultReport.zip"));
//                Zip4jUtil.unZip(new File(CollectionConstants.TENCENT_REPORT_FOLDER+"/resultReport.zip"), outSourceParamConf.getTencentZipPwd(), CollectionConstants.TENCENT_REPORT_FOLDER);
//
//                // 解析文件信息入库
//                excelHandle(CollectionConstants.TENCENT_REPORT_FOLDER+"/bestResultFile.xlsx", "bestResultFile", "tencent_"+batchNo);
//            } else {
//                log.warn("下载腾讯AI催收报告resultReportUrl异常，为空：{}", JSONObject.toJSONString(batchNo));
//            }
//
//            if (StringUtils.isNotEmpty(detailReportUrl)) {
//                downFile (getEgressgatewayUrl(detailReportUrl, outSourceParamConf.getDownTencentApiMap()), CollectionConstants.TENCENT_REPORT_FOLDER+"/detailReport.zip");
//                s3Service.uploadFile(tencentBucketName, CollectionConstants.TENCENT + "/report/" + batchNo, new File(CollectionConstants.TENCENT_REPORT_FOLDER+"/detailReport.zip"));
//                Zip4jUtil.unZip(new File(CollectionConstants.TENCENT_REPORT_FOLDER+"/detailReport.zip"), outSourceParamConf.getTencentZipPwd(), CollectionConstants.TENCENT_REPORT_FOLDER);
//
//                // 解析文件信息入库
//                excelHandle(CollectionConstants.TENCENT_REPORT_FOLDER+"/allResultFile.xlsx", "detailResultFile", "tencent_"+batchNo);
//            }
//
//        } catch (Exception e) {
//            log.warn("下载腾讯AI催收报告异常：{}", JSONObject.toJSONString(batchNo), e);
//            throw new CjjClientException(100013, "下载腾讯AI催收报告异常");
//        } finally {
//            try {
//                FileUtils.deleteAllFilesOfDir(folder);
//            } catch (Exception e) {
//                log.error("删除文件失败", e);
//            }
//
//            distributedLock.unlock(downTencentReportLockKey);
//        }
//
//    }
//
//    private void downFile (String urlStr, String file) throws IOException {
//        URL url = new URL(urlStr);
//        File dist=new File(file);
//        FileUtils.copyFile(url.openStream(), dist);
//    }
//
//    private void excelHandle (String filePath, String reportType, String batchNo) throws Exception {
//
//        switch (reportType) {
//            case "webResult":
//                try (InputStream in = new FileInputStream(filePath)) {
//                    AnalysisEventListener<TencentWebResult> listener = new AnalysisEventListener<TencentWebResult>() {
//                        String resultType = "";
//                        @Override
//                        public void invoke(TencentWebResult tencentWebResult, AnalysisContext context) {
//                            if (StringUtils.isNotEmpty(tencentWebResult.getResultDesc())) {
//                                TencentWebResultExample example = new TencentWebResultExample();
//                                example.createCriteria().andBatchNoEqualTo(batchNo).andCallResultEqualTo(tencentWebResult.getCallResult());
//                                List<TencentWebResult> tencentWebResults = tencentWebResultMapper.selectByExample(example);
//                                if (CollectionUtils.isEmpty(tencentWebResults)) {
//                                    tencentWebResult.setBatchNo(batchNo);
//                                    tencentWebResult.setResultType(resultType);
//                                    tencentWebResultMapper.insertSelective(tencentWebResult);
//                                }
//
//                            } else {
//                                resultType = tencentWebResult.getCallResult();
//                            }
//
//                        }
//
//                        @Override
//                        public void doAfterAllAnalysed(AnalysisContext context) {
//
//                        }
//                    };
//
//                    ExcelReader reader = new ExcelReader(in, ExcelTypeEnum.XLSX, null, listener);
//                    reader.read(new Sheet(1, 1, TencentWebResult.class));
//                }
//                break;
//            case "bestResultFile":
//
//                try (InputStream in = new FileInputStream(filePath)) {
//                    AnalysisEventListener<TencentBestResult> listener = new AnalysisEventListener<TencentBestResult>() {
//
//                        @Override
//                        public void invoke(TencentBestResult tencentBestResult, AnalysisContext context) {
//
//                            TencentBestResultExample example = new TencentBestResultExample();
//                            example.createCriteria()
//                                    .andAcctUidEqualTo(tencentBestResult.getAcctUid())
//                                    .andBatchNoEqualTo(batchNo)
//                                    .andBestContactMethodEqualTo(tencentBestResult.getBestContactMethod());
//                            List<TencentBestResult> tencentBestResults = tencentBestResultMapper.selectByExample(example);
//                            if (CollectionUtils.isEmpty(tencentBestResults)) {
//                                tencentBestResult.setBatchNo(batchNo);
//                                tencentBestResultMapper.insertSelective(tencentBestResult);
//                            }
//
//                        }
//
//                        @Override
//                        public void doAfterAllAnalysed(AnalysisContext context) {
//
//                        }
//                    };
//
//                    ExcelReader reader = new ExcelReader(in, ExcelTypeEnum.XLSX, null, listener);
//                    reader.read(new Sheet(1, 1, TencentBestResult.class));
//                }
//                break;
//            case "RECORD_LIST":
//
//                try (InputStream in = new FileInputStream(filePath)) {
//                    AnalysisEventListener<TencentRecordsResultBo> listener = new AnalysisEventListener<TencentRecordsResultBo>() {
//
//                        @Override
//                        public void invoke(TencentRecordsResultBo tencentRecordsResultBo, AnalysisContext context) {
//                            collectionRecordsMapper.updateContentByContactInfo(tencentRecordsResultBo.getCustNo(), DateUtils.convert2Str(tencentRecordsResultBo.getCollectionAt(), DateUtils.YMDHMS2),
//                                    null, tencentRecordsResultBo.getMemo(), tencentRecordsResultBo.getRecordAdr(), null);
//                        }
//
//                        @Override
//                        public void doAfterAllAnalysed(AnalysisContext context) {
//
//                        }
//                    };
//
//                    ExcelReader reader = new ExcelReader(in, ExcelTypeEnum.XLSX, null, listener);
//                    reader.read(new Sheet(1, 1, TencentRecordsResultBo.class));
//                }
//                break;
//
//            case "detailResultFile":
//
//                try (InputStream detailReportInput = new FileInputStream(filePath)) {
//                    AnalysisEventListener<TencentDetailReport> listener = new AnalysisEventListener<TencentDetailReport>() {
//
//                        // 原始催记明细数据集
//                        List<TencentDetailReport > detailReportList = Lists.newArrayList();
//
//                        @Override
//                        public void invoke(TencentDetailReport detailReport, AnalysisContext context) {
//                           detailReportList.add(detailReport);
//
//                        }
//
//                        @Override
//                        public void doAfterAllAnalysed(AnalysisContext context) {
//
//                            // 提取所有客户号作补全信息查询
//                            List<String> cusNoList = detailReportList.stream()
//                                    .filter(each -> StringUtils.isNotBlank(each.getAcctUid()))
//                                    .map(each -> each.getAcctUid())
//                                    .collect(Collectors.toList());
//                            List<List<String>> groupCusNos = Lists.partition(cusNoList, CollectionConstants.MYSQL_QUERY_BATCH_LIMIT);
//                            // 客户信息
//                            List<CustomerInfoBo> nameAndUidList = Lists.newArrayList();
//                            List<CustomerInfoBo> phoneList = Lists.newArrayList();
//                            groupCusNos.forEach(eachGroup -> {
//                                nameAndUidList.addAll(customerMapper.queryUidByCusNo(eachGroup));
//                                phoneList.addAll(customerMapper.queryMobileByCusNo(eachGroup));
//                            });
//
//                            Map<String, String> nameInfoMap = new HashMap<>(nameAndUidList.stream().collect(Collectors.toMap(CustomerInfoBo::getCustomerNo, CustomerInfoBo::getName, (key1, key2) -> key2)));
//                            Map<String, String> uidInfoMap = new HashMap<>(nameAndUidList.stream().collect(Collectors.toMap(CustomerInfoBo::getCustomerNo, CustomerInfoBo::getUid, (key1, key2) -> key2)));
//                            Map<String, String> phoneInfoMap = new HashMap<>(phoneList.stream().collect(Collectors.toMap(CustomerInfoBo::getCustomerNo, CustomerInfoBo::getMobile, (key1, key2) -> key2)));
//
//                            // 待插入数据集
//                            List<OutsourcedCollectionRecords> recordsList = Lists.newArrayList();
//                            detailReportList.stream().forEach(detailReport -> {
//                                OutsourcedCollectionRecords record = OutsourcedCollectionRecords.builder()
//                                        .batchNo(batchNo)
//                                        .sourceCode(SourceCodeEnum.TENCENT_AI.name())
//                                        .operator(SourceCodeEnum.TENCENT_AI.name())
//                                        .sourceName(SourceCodeEnum.TENCENT_AI.getChannel())
//                                        .collectionType("VOICE")
//                                        .collectionCategory(1)
//                                        .operationId(CollectionConstants.TENCENT + "_" + System.currentTimeMillis())
//                                        .contactRelationship(1)
//                                        .uid(uidInfoMap.get(detailReport.getAcctUid()))
//                                        .contactName(nameInfoMap.get(detailReport.getAcctUid()))
//                                        .contactMobile(phoneInfoMap.get(detailReport.getAcctUid()))
//
//                                        // 从excel取值
//                                        .serviceType(detailReport.getServiceType())
//                                        .cusNo(detailReport.getAcctUid())
//                                        .collectionDirection(StringUtils.isBlank(detailReport.getDirection()) ? null : "O".equals(detailReport.getDirection()) ? 1 : 2)
//                                        .phoneResultCode(detailReport.getResultCode())
//                                        .collectionResultCode(detailReport.getInteractCode())
//                                        .collectionResultDesc(detailReport.getInteractCodeDescription())
//                                        .duration(StringUtils.isBlank(detailReport.getDuration()) ? null : Ints.tryParse(detailReport.getDuration()))
//                                        // 有录音的则取录音开始时间为；联系时间
//                                        .collectionAt(StringUtils.isBlank(detailReport.getStartTime())
//                                                ? DateUtils.parseDateTime(detailReport.getContactTime(), DateUtils.YMDHMS2)
//                                                : DateUtils.parseDateTime(detailReport.getStartTime(), DateUtils.YMDHMS2))
//                                        .promisePayTime(DateUtils.parseDateTime(detailReport.getPtpDate(), DateUtils.YMD))
//                                        .callerMobile(detailReport.getCallerPhoneNo())
//                                        .build();
//                                recordsList.add(record);
//
//                                // 避免随机生成的operationId重复
//                                CommonUtils.pauseNicely(1);
//                            });
//
//                            nameInfoMap.clear();
//                            uidInfoMap.clear();
//                            phoneInfoMap.clear();
//
//                            int successCount = 0;
//                            List<List<OutsourcedCollectionRecords>> parts = Lists.partition(recordsList, MYSQL_INSERT_BATCH_LIMIT);
//                            for (List<OutsourcedCollectionRecords> part : parts) {
//                                if (org.springframework.util.CollectionUtils.isEmpty(part)) {
//                                    continue;
//                                }
//                                successCount += collectionRecordsMapper.batchInsert(part);
//                                CommonUtils.pauseNicely(50);
//                            }
//                            detailReportList.clear();
//
//                            log.info("腾讯云催记明细同步成功，入库{} 条", successCount);
//                        }
//                    };
//
//                    ExcelReader reader = new ExcelReader(detailReportInput, ExcelTypeEnum.XLSX, null, listener);
//                    reader.read(new Sheet(1, 1, TencentDetailReport.class));
//                } catch (Exception e) {
//                    log.warn("腾讯云催记明细同步异常", e);
//                }
//
//                break;
//
//            default:
//                break;
//        }
//    }
//
//
//    public void downloadAllReport(String externalStr) {
//
//        List<String> batchNoList = DateUtils.getAssignDatesV2(externalStr);
//
//        for (String batchNo : batchNoList) {
//            try {
//                downloadReport(batchNo);
//            } catch (Exception e) {
//                log.warn("同步腾讯AI催收明细异常：{}", batchNo, e);
//            }
//
//        }
//
//    }
//
//    public void downRecordsByRecordList(String externalStr) {
//
//        String downTencentRecordsLockKey = CollectionConstants.TENCENT + "_DOWN_RECORD_BY_RECORD_LIST";
//
//        // 1、组装拉去批次日期格式
//        Date executeDate = dbDateMapper.getDate();
//        if (org.apache.commons.lang.StringUtils.isNotEmpty(externalStr)) {
//            executeDate = DateUtils.getExecuteDate(externalStr, DateUtils.YMD_FORMATTER);
//        }
//
//        executeDate = org.apache.commons.lang3.time.DateUtils.addDays(executeDate, -1);
//
//        String batchNo = DateUtils.convert2Str(executeDate, DateUtils.YMD2);
//
//        File folder = new File(CollectionConstants.TENCENT_RECORD_FOLDER);
//        if (!folder.exists()) {
//            folder.mkdirs();
//        }
//
//        try {
//            distributedLock.lock(downTencentRecordsLockKey);
//
//            // 下载录音列表地址文件
//            Map<String, OutSourceParamConf> outSourceParamConfMap = configs.getOutSourceParamConfMap();
//            OutSourceParamConf outSourceParamConf = outSourceParamConfMap.get("tencent_ai");
//            DownloadRecordListResponse downloadRecordList = tencentDelegator.getDownloadRecordList(outSourceParamConf, batchNo);
//            String recordListUrl = downloadRecordList.getRecordListUrl();
//
//            if (StringUtils.isNotEmpty(recordListUrl)) {
//                downFile (getEgressgatewayUrl(recordListUrl, outSourceParamConf.getDownTencentApiMap()), CollectionConstants.TENCENT_RECORD_FOLDER+"/recordlist.zip");
//                s3Service.uploadFile(tencentBucketName, CollectionConstants.TENCENT + "/recordlist/" + batchNo, new File(CollectionConstants.TENCENT_RECORD_FOLDER+"/recordlist.zip"));
//                Zip4jUtil.unZip(new File(CollectionConstants.TENCENT_RECORD_FOLDER+"/recordlist.zip"), outSourceParamConf.getTencentZipPwd(), CollectionConstants.TENCENT_RECORD_FOLDER);
//
//                File fileList = new File(CollectionConstants.TENCENT_RECORD_FOLDER);
//                String[] fileNameArr = fileList.list();
//                String fileNameStr = null;
//                for (int i = 0; i < fileNameArr.length; i++) {
//                    if (fileNameArr[i].indexOf(".xlsx") > 0) {
//                        fileNameStr = fileNameArr[i];
//                        break;
//                    }
//                }
//                // 解析文件信息入库
//                excelHandle(CollectionConstants.TENCENT_RECORD_FOLDER+"/"+fileNameStr, "RECORD_LIST", "tencent_"+batchNo);
//
//                // 解析之后，同步下载录音文件
//                downRecordFile("tencent_"+batchNo);
//            }
//
//        } catch (Exception e) {
//            log.warn("下载腾讯AI催收语音异常：{}", JSONObject.toJSONString(batchNo), e);
//            throw new CjjClientException(100013, "下载腾讯AI催收语音异常");
//        } finally {
//            try {
//                FileUtils.deleteAllFilesOfDir(folder);
//            } catch (Exception e) {
//                log.error("删除文件失败", e);
//            }
//
//            distributedLock.unlock(downTencentRecordsLockKey);
//        }
//    }
//
//    private void downRecordFile(String batchNo) {
//
//        batchService.execute(downRecordFileExecutor, batchNo);
//
//    }
//
//    // 按照时间拉去的录音文件，分页查询的，不如文件地址列表的好用，弃用
//    @Deprecated
//    public void downRecordsByDescribe(String externalStr) {
//
//        String downTencentRecordsLockKey = CollectionConstants.TENCENT + "_DOWN_RECORD_BY_DESCRIBE";
//
//        // 1、组装拉去批次日期格式
//        Date executeDate = dbDateMapper.getDate();
//        if (org.apache.commons.lang.StringUtils.isNotEmpty(externalStr)) {
//            executeDate = DateUtils.getExecuteDate(externalStr, DateUtils.YMD_FORMATTER);
//        }
//
//        executeDate = org.apache.commons.lang3.time.DateUtils.addDays(executeDate, -1);
//
//        String batchNo = DateUtils.convert2Str(executeDate, DateUtils.YMD2);
//
//        String startBizDate = batchNo;
//        String endBizDate = batchNo;
//
//        File folder = new File(CollectionConstants.TENCENT_RECORD_FOLDER);
//        if (!folder.exists()) {
//            folder.mkdirs();
//        }
//
//        try {
//            distributedLock.lock(downTencentRecordsLockKey);
//
//            // 下载录音列表地址文件
//            Map<String, OutSourceParamConf> outSourceParamConfMap = configs.getOutSourceParamConfMap();
//            OutSourceParamConf outSourceParamConf = outSourceParamConfMap.get("tencent_ai");
//            DescribeRecordsResponse describeRecords = tencentDelegator.getDescribeRecords(outSourceParamConf, startBizDate, endBizDate);
//            SingleRecord[] recordList = describeRecords.getRecordList();
//            Integer totalCount = describeRecords.getTotalCount();
//
//        } catch (Exception e) {
//            log.warn("下载腾讯AI催收语音异常：{}", JSONObject.toJSONString(batchNo), e);
//            throw new CjjClientException(100013, "下载腾讯AI催收语音异常");
//        } finally {
//            try {
//                FileUtils.deleteAllFilesOfDir(folder);
//            } catch (Exception e) {
//                log.error("删除文件失败", e);
//            }
//
//            distributedLock.unlock(downTencentRecordsLockKey);
//        }
//    }
//
//    public void downloadAllRecords(String externalStr) {
//
//        List<String> batchNoList = DateUtils.getAssignDatesV2(externalStr);
//
//        for (String batchNo : batchNoList) {
//            try {
//                downRecordsByRecordList(batchNo);
//
//            } catch (Exception e) {
//                log.warn("同步腾讯AI催收历史录音异常：{}", batchNo, e);
//            }
//
//        }
//
//    }
//
//    public void downDialogueText(String externalStr) {
//
//        String downDialogueTextLockKey = CollectionConstants.TENCENT + "_DOWN_DIALOGUE_TEXT";
//
//        // 1、组装拉去批次日期格式
//        Date executeDate = dbDateMapper.getDate();
//        if (org.apache.commons.lang.StringUtils.isNotEmpty(externalStr)) {
//            executeDate = DateUtils.getExecuteDate(externalStr, DateUtils.YMD_FORMATTER);
//        }
//
//        executeDate = org.apache.commons.lang3.time.DateUtils.addDays(executeDate, -1);
//
//        String batchNo = DateUtils.convert2Str(executeDate, DateUtils.YMD2);
//
//        File folder = new File(CollectionConstants.TENCENT_DIALOGUE_FOLDER);
//        if (!folder.exists()) {
//            folder.mkdirs();
//        }
//
//        try {
//            distributedLock.lock(downDialogueTextLockKey);
//
//            // 下载录音列表地址文件
//            Map<String, OutSourceParamConf> outSourceParamConfMap = configs.getOutSourceParamConfMap();
//            OutSourceParamConf outSourceParamConf = outSourceParamConfMap.get("tencent_ai");
//            DownloadDialogueTextResponse downloadDialogueText = tencentDelegator.getDownloadDialogueText(outSourceParamConf, batchNo);
//            String textReportUrl = downloadDialogueText.getTextReportUrl();
//
//            downFile (getEgressgatewayUrl(textReportUrl, outSourceParamConf.getDownTencentApiMap()), CollectionConstants.TENCENT_DIALOGUE_FOLDER+"/dialogue.zip");
//            s3Service.uploadFile(tencentBucketName, CollectionConstants.TENCENT + "/dialoguetext/" + batchNo, new File(CollectionConstants.TENCENT_DIALOGUE_FOLDER+"/dialogue.zip"));
//            Zip4jUtil.unZip(new File(CollectionConstants.TENCENT_DIALOGUE_FOLDER+"/dialogue.zip"), outSourceParamConf.getTencentZipPwd(), CollectionConstants.TENCENT_DIALOGUE_FOLDER);
//
//            // 保存到新的表
//            saveDialogueText(CollectionConstants.TENCENT_DIALOGUE_FOLDER+"/SHKJ." + batchNo + ".txt", "tencent_"+batchNo);
//        } catch (Exception e) {
//            log.warn("下载腾讯AI催收语音异常：{}", JSONObject.toJSONString(batchNo), e);
//            throw new CjjClientException(100013, "下载腾讯AI催收语音异常");
//        } finally {
//            try {
//                FileUtils.deleteAllFilesOfDir(folder);
//            } catch (Exception e) {
//                log.error("删除文件失败", e);
//            }
//
//            distributedLock.unlock(downDialogueTextLockKey);
//        }
//    }
//
//    private void saveDialogueText(String filePath, String batchNo) {
//        // 同步对话文本
//        try (BufferedReader bf = new BufferedReader(new InputStreamReader(new FileInputStream(filePath)))) {
//            // 按行读取字符串
//            String str;
//            StringBuilder content = null;
//            String cusNo = null;
//            String collectionAt = null;
//
//            while ((str = bf.readLine()) != null) {
//                if (StringUtils.isNotEmpty(str)) {
//                    String[] split = str.split("\\+");
//                    if (split.length == 2) {
//                        if (StringUtils.isNotBlank(cusNo) && StringUtils.isNotBlank(collectionAt) && StringUtils.isNotBlank(content)) {
//                            collectionRecordsMapper.updateContentByContactInfo(cusNo, collectionAt, content.toString(), null, null, null);
//                        }
//
//                        cusNo = split[0];
//                        collectionAt = split[1];
//                        content = new StringBuilder();
//                    } else {
//                        content.append(str + " ");
//                    }
//                }
//            }
//        } catch (Exception e) {
//            log.error("解析腾讯AI对话文本异常：{}, {}", batchNo, e);
//        }
//
//    }
//
//    public void downloadAllDialogueText(String externalStr) {
//
//        List<String> batchNoList = DateUtils.getAssignDatesV2(externalStr);
//
//        for (String batchNo : batchNoList) {
//            try {
//                downDialogueText(batchNo);
//            } catch (Exception e) {
//                log.warn("同步腾讯AI催收对话文本异常：{}", batchNo, e);
//            }
//
//        }
//
//
//    }
//
//    private String getEgressgatewayUrl(String url, Map<String, String> downApiMap){
//        Iterator<String> iterator = downApiMap.keySet().iterator();
//        while (iterator.hasNext()) {
//            String next = iterator.next();
//            url = url.replace(next, downApiMap.get(next));
//        }
//        return serviceInstanceChooser.choose("egressgateway").getUri().toString()+url;
//    }


}
