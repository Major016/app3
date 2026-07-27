package cn.caijiajia.collection.service;

import static cn.caijiajia.collection.common.constant.BaiRongConstants.KEY_BAI_RONG_LOGIN;
import static cn.caijiajia.collection.common.constant.BaiRongConstants.KEY_BAI_RONG_LOGIN_TOKEN_ID_TIME_OUT;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.collection.amque.domain.TCustomer;
import cn.caijiajia.collection.amque.domain.TCustomerExample;
import cn.caijiajia.collection.amque.domain.TCustomerInfoExt;
import cn.caijiajia.collection.amque.domain.TCustomerInfoExtExample;
import cn.caijiajia.collection.amque.mapper.TCustomerInfoExtMapper;
import cn.caijiajia.collection.amque.mapper.TCustomerMapper;
import cn.caijiajia.collection.bo.outsourcing.KlColRecordReq;
import cn.caijiajia.collection.bo.outsourcing.OutsourcingPojo;
import cn.caijiajia.collection.bo.outsourcing.YdmColRecordReq;
import cn.caijiajia.collection.bo.outsourcing.YdmColRecordResReq;
import cn.caijiajia.collection.bo.sftp.CuijiSftpServer;
import cn.caijiajia.collection.bo.sftp.SftpServer;
import cn.caijiajia.collection.common.constant.BaiRongDataHandlerCommonEnum;
import cn.caijiajia.collection.common.constant.BaiRongDataHandlerReturnCodeEnum;
import cn.caijiajia.collection.common.constant.BaiRongLoginReturnCodeEnum;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.constant.CollectionRecordSenderEnum;
import cn.caijiajia.collection.common.constant.CollectionTypeEnum;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.common.req.bairong.BaiRongQueryReq;
import cn.caijiajia.collection.common.resp.bairong.BaiRongDetailQueryResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.OutSourceParamConf;
import cn.caijiajia.collection.constant.outsourcing.SourceCodeEnum;
import cn.caijiajia.collection.delegator.BaiRongDelegator;
import cn.caijiajia.collection.delegator.LoanDelegator;
import cn.caijiajia.collection.delegator.YdmDelegator;
import cn.caijiajia.collection.domain.ColOutsourceTask;
import cn.caijiajia.collection.domain.CollectionTaskBatch;
import cn.caijiajia.collection.domain.CollectionTaskBatchExample;
import cn.caijiajia.collection.domain.OutsourcedCollectionRecords;
import cn.caijiajia.collection.domain.OutsourcingCollectionRecords;
import cn.caijiajia.collection.domain.OutsourcingCollectionRecordsExample;
import cn.caijiajia.collection.domain.ReminderTaskBatch;
import cn.caijiajia.collection.domain.ReminderTaskBatchExample;
import cn.caijiajia.collection.form.CommonResult;
import cn.caijiajia.collection.mapper.CollectionTaskBatchMapper;
import cn.caijiajia.collection.mapper.DbDateMapper;
import cn.caijiajia.collection.mapper.OutsourcedCollectionRecordsMapper;
import cn.caijiajia.collection.mapper.OutsourcingCollectionRecordsMapper;
import cn.caijiajia.collection.mapper.ReminderTaskBatchMapper;
import cn.caijiajia.collection.service.sftp.SftpService;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.MD5Utils;
import cn.caijiajia.collection.util.ParseCsvUtils;
import cn.caijiajia.collection.util.SFTPUtil;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.redis.client.impl.RedisClientTemplate;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSON;
import com.csvreader.CsvReader;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

/**
 * @author changyong
 * @date 2019/5/7 | 4:59 PM
 * @Description: 外包催记数据处理
 */
@Service
@Slf4j
public class OutsourcingCollectionService {

    private Logger logger = LoggerFactory.getLogger(OutsourcingCollectionService.class);

    @Autowired
    private OutsourcingCollectionRecordsMapper outsourcingCollectionRecordsMapper;

    @Autowired
    YdmDelegator ydmDelegator;

    @Autowired
    SftpService sftpService;

    @Autowired
    private DbDateMapper dbDateMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private CollectionTaskBatchMapper collectionTaskBatchMapper;

    @Autowired
    private ReminderTaskBatchMapper reminderTaskBatchMapper;

    @Autowired
    private TCustomerMapper tCustomerMapper;

    @Autowired
    private TCustomerInfoExtMapper tCustomerInfoExtMapper;

    @Autowired
    private LoanDelegator loanFeignDelegator;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private String avayaBucketName;

    @Value("${aws.s3.bucketName.tencent}")
    private String tencentBucketName;

    @Autowired
    private BaiRongDelegator baiRongDelegator;
    @Autowired
    private OutsourcedCollectionRecordsMapper outsourcedCollectionRecordsMapper;
    @Resource(name = "collectionRedisClient")
    private RedisClient redisClient;

    public void rsyncYdmCuiji(CollectionTaskBatch collectionTaskBatch) {
        Map<String, String> param = Maps.newHashMap();
        param.put("aCaseId", collectionTaskBatch.getCaseId().toString());
        param.put("batchNo", collectionTaskBatch.getBatchNo());
        YdmColRecordReq ydmColRecordReq = ydmDelegator.getCollectionChatRecordList(param);

        ydmColRecordReq.setBatchNo(collectionTaskBatch.getBatchNo());
        ydmColRecordReq.setCaseId(collectionTaskBatch.getCaseId());

        if (ydmColRecordReq != null && ydmColRecordReq.isSuccess()) {
            if (ydmColRecordReq.getData() != null) {
                CollectionTaskBatchExample example = new CollectionTaskBatchExample();
                example.createCriteria()
                        .andBatchNoEqualTo(ydmColRecordReq.getData().getBatchNo())
                        .andCaseIdEqualTo(Long.parseLong(ydmColRecordReq.getData().getACaseId()));
                List<CollectionTaskBatch> collectionTaskBatches = collectionTaskBatchMapper.selectByExample(example);

                if (!CollectionUtils.isEmpty(collectionTaskBatches)) {
                    if (StringUtils.isNotEmpty(collectionTaskBatches.get(0).getCusNo())) {
                        ydmColRecordReq.setCustNo(collectionTaskBatches.get(0).getCusNo());

                        TCustomerExample tCustomerExample = new TCustomerExample();
                        tCustomerExample.createCriteria()
                                .andCustomerCodeEqualTo(collectionTaskBatches.get(0).getCusNo());
                        List<TCustomer> tCustomers = tCustomerMapper.selectByExample(tCustomerExample);

                        if (!CollectionUtils.isEmpty(tCustomers)) {
                            TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
                            tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(tCustomers.get(0).getId());

                            List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(
                                    tCustomerInfoExtExample);
                            if (!CollectionUtils.isEmpty(tCustomerInfoExts)) {
                                ydmColRecordReq.setUid(tCustomerInfoExts.get(0).getUid());
                            }

                        }

                    }

                }

            }
            saveOutsourcingCollectionRecords(ydmColRecordReq);
        } else {
            log.warn("云电猫获取催记信息异常：{}", JSONObject.toJSONString(ydmColRecordReq));
        }

    }

    /**
     * 接收鲲鲤AI实时催收记录
     */
    public CommonResult saveKlCollectionRecords(KlColRecordReq recordReq) {

        Map<String, String> klCollectionStatusConfig = configs.getKlCollectionStatusConfig();
        Map<String, Map<String, String>> statusEnumConfig = configs.getKlColStatusEnumConfig();
        Map<String, String> contactStatusMap = statusEnumConfig.get("contactStatus");

        List<OutsourcingCollectionRecords> recordList = Lists.newArrayList();
        doPreValidate(recordReq);
        recordReq.getCollectionRecordList()
                .stream()
                .filter(collectionRecord -> doValidate_CollectionRecord(collectionRecord))
                .forEach(collectionRecord -> {
                    collectionRecord.getCollectionDetailRecordList().stream().filter(collectionDetail -> {
                        if (collectionDetail == null || collectionDetail.getSessionId() == null
                                || !doValidate_CollectionDetail(collectionDetail)
                                || outsourcingCollectionRecordsMapper.existedBySessionIdAndSourceId(String.valueOf(
                                collectionDetail.getSessionId()), SourceCodeEnum.KL.name())) {
                            log.warn("[KL]上传无效数据; data: {},", JSON.toJSONString(recordReq));
                            return false;
                        } else {
                            return true;
                        }
                    }).forEach(collectionDetail -> {
                        OutsourcingCollectionRecords record = OutsourcingCollectionRecords.builder()
                                .batchNo(recordReq.getBatchNo())
                                .tag(recordReq.getLabel())
                                .contactsName(collectionRecord.getContactName())
                                .contactsTelphone(collectionRecord.getContactPhone())
                                .contactsRelationShip(collectionRecord.getRemark())
                                .sessionId(String.valueOf(collectionDetail.getSessionId()))
                                .sender(CollectionRecordSenderEnum.getLabelByCode(collectionDetail.getType()))
                                .collectionType(CollectionTypeEnum.getLabelByCode(collectionDetail.getSendWay()))
                                .collectionStatus(collectionDetail.getSendResult() == null ? null
                                        : klCollectionStatusConfig.get(String.valueOf(collectionDetail.getSendResult())))
                                .collectionContent(collectionDetail.getContent())
                                .collectionAt(new Date(collectionDetail.getTime()))
                                .sourceId(SourceCodeEnum.KL.name())
                                .contactsStatus(contactStatusMap.get(collectionDetail.getContactStatus()))
                                .build();
                        if ("本人".equals(collectionRecord.getRemark())) {
                            record.setSelfName(collectionRecord.getContactName());
                            record.setSelfTelphone(collectionRecord.getContactPhone());
                        }

                        // 补全客户号
                        // 逾期数据 aCaseId对应 collection_task_batch表的cust_id
                        // 提醒数据 aCaseId对应 reminder_task_batch表的case_id
                        CollectionTaskBatchExample example = new CollectionTaskBatchExample();
                        example.createCriteria()
                                .andBatchNoEqualTo(recordReq.getBatchNo())
                                .andCustIdEqualTo(Long.valueOf(recordReq.getACaseId()));
                        List<CollectionTaskBatch> collectionTaskBatches = collectionTaskBatchMapper.selectByExample(
                                example);

                        // 先去collection_task_batch表查询客户号，查不到则去collection_task_batch表
                        if (!CollectionUtils.isEmpty(collectionTaskBatches)) {
                            record.setCustNo(collectionTaskBatches.get(0).getCusNo());
                        } else {
                            try {
                                ReminderTaskBatchExample reminderExample = new ReminderTaskBatchExample();
                                reminderExample.createCriteria()
                                        .andBatchNoEqualTo(recordReq.getBatchNo())
                                        .andCaseIdEqualTo(Long.valueOf(recordReq.getACaseId()));
                                List<ReminderTaskBatch> reminderTaskBatches = reminderTaskBatchMapper.selectByExample(
                                        reminderExample);
                                if (!CollectionUtils.isEmpty(reminderTaskBatches)) {
                                    record.setCustNo(reminderTaskBatches.get(0).getCusNo());
                                } else {
                                    log.warn("collection_task_batch 表中不存在该客户号记录");
                                }
                            } catch (Exception e) {
                            }
                        }

                        // 没查到客户号的也入库
                        recordList.add(record);
                    });
                });
        if (CollectionUtils.isEmpty(recordList)) {
            log.warn("接收无效数据；data:{}", JSON.toJSONString(recordReq));
            throw new CjjServerException(ErrorResponseConstants.DATA_INVALID_CODE,
                    ErrorResponseConstants.DATA_INVALID_MESSAGE);
        }
        int count = outsourcingCollectionRecordsMapper.batchInsert(recordList);
        log.info("接收鲲鲤催记信息入库{}条", count);
        return new CommonResult(true, 200, "success");
    }

    private void doPreValidate(KlColRecordReq colRecordReq) {
        Preconditions.checkState(!CollectionUtils.isEmpty(colRecordReq.getCollectionRecordList()),
                "collectionRecordList is null");
        Preconditions.checkState(StringUtils.isNotBlank(colRecordReq.getACaseId()), "aCaseId is null");
        Preconditions.checkState(StringUtils.isNotBlank(colRecordReq.getBatchNo()), "batchNo is null");
        Preconditions.checkState(StringUtils.isNotBlank(colRecordReq.getLabel()), "tag is null");
    }

    private boolean doValidate_CollectionRecord(KlColRecordReq.CollectionRecord collectionRecord) {
        try {
            Preconditions.checkState(StringUtils.isNotBlank(collectionRecord.getContactName()), "contactName is null");
            Preconditions.checkState(StringUtils.isNotBlank(collectionRecord.getContactPhone()),
                    "contactPhone is null");
            Preconditions.checkState(!CollectionUtils.isEmpty(collectionRecord.getCollectionDetailRecordList()),
                    "collectionDetailRecordList is null");
        } catch (Exception e) {
            log.error("collectionRecord is not validated; collectionRecord:{}", JSON.toJSONString(collectionRecord), e);
            return false;
        }
        return true;
    }

    private boolean doValidate_CollectionDetail(KlColRecordReq.CollectionRecord.CollectionDetail collectionDetail) {
        try {
            Preconditions.checkState(!(collectionDetail.getSessionId() == null), "sessionId is null");
            Preconditions.checkState(StringUtils.isNotBlank(collectionDetail.getContent()), "content is null");
            Preconditions.checkState(!(collectionDetail.getSendResult() == null), "sendResult is null");
            Preconditions.checkState(!(collectionDetail.getTime() == null), "time is null");
            Preconditions.checkState(!(collectionDetail.getType() == null), "type is null");
        } catch (Exception e) {
            log.error("collectionDetail is not validated; collectionDetail:{}", JSON.toJSONString(collectionDetail), e);
            return false;
        }
        return true;
    }

    public void saveOutsourcingCollectionRecords(OutsourcingPojo outsourcingPojo) {
        List<OutsourcingCollectionRecords> records = outsourcingPojo.getOutsourcingCol();
        for (OutsourcingCollectionRecords outsourcingCollectionRecords : records) {
            if (StringUtils.isNotEmpty(outsourcingCollectionRecords.getContactsName())) {
                outsourcingCollectionRecordsMapper.insertSelective(outsourcingCollectionRecords);
            }
        }

        // 每种催记同步之后有差异
        // 云电猫的需要处理委外数据
        if (SourceCodeEnum.YDM.name().equals(outsourcingPojo.getSourceId())) {
            YdmColRecordReq ydmColRecordReq = (YdmColRecordReq) outsourcingPojo;

            CollectionTaskBatch record = new CollectionTaskBatch();
            record.setRsyncCuiji(1);
            CollectionTaskBatchExample example = new CollectionTaskBatchExample();
            example.createCriteria()
                    .andBatchNoEqualTo(ydmColRecordReq.getBatchNo())
                    .andCaseIdEqualTo(ydmColRecordReq.getCaseId());
            collectionTaskBatchMapper.updateByExampleSelective(record, example);
        }

    }

    // 获取状态未处理的云电猫数据
    public List<OutsourcingCollectionRecords> getYdmOutRecordNullStatus(Integer batchLimit) {
        OutsourcingCollectionRecordsExample example = new OutsourcingCollectionRecordsExample();
        example.createCriteria().andSourceIdEqualTo(SourceCodeEnum.YDM.name()).andCollectionStatusIsNull();
        example.setOrderByClause("id ASC LIMIT " + batchLimit);
        return outsourcingCollectionRecordsMapper.selectByExample(example);
    }

    public void updateYdmCuiStatus(OutsourcingCollectionRecords data) {
//        发送短信：发送成功
//        发送语音：failed
//        回复：成功
        OutsourcingCollectionRecords temp = new OutsourcingCollectionRecords();
        temp.setId(data.getId());
        if ("发送语音".equals(data.getCollectionType())) {
            // 调取云电猫催收查询接口获取状态
            Map<String, String> param = Maps.newHashMap();
            param.put("aCaseId", data.getCaseId());
            param.put("batchNo", data.getBatchNo());

            YdmColRecordResReq collectionRecordList = ydmDelegator.getCollectionRecordList(param);
            temp.setCollectionStatus("fail");
            if (collectionRecordList != null) {
                List<OutsourcingCollectionRecords> outsourcingCol = collectionRecordList.getOutsourcingCol();
                if (!CollectionUtils.isEmpty(outsourcingCol)) {
                    temp.setCollectionStatus(outsourcingCol.get(0).getCollectionStatus());
                }
            }

        } else if ("发送短信".equals(data.getCollectionType())) {
            temp.setCollectionStatus("发送成功");
        } else if ("回复".equals(data.getCollectionType())) {
            temp.setCollectionStatus("收到");
        }
        if (StringUtils.isNotEmpty(temp.getCollectionStatus())) {
            outsourcingCollectionRecordsMapper.updateByPrimaryKeySelective(temp);
        }

    }

    public void rsyncSftpCuiji(String externalData) {

        // 1、组装下载sftp的文件夹
        Date executeDate = dbDateMapper.getDate();
        if (org.apache.commons.lang.StringUtils.isNotEmpty(externalData)) {
            executeDate = DateUtils.getExecuteDate(externalData, DateUtils.YMD_FORMATTER);
        }

        // avaya推送的是前一天的数据，需要日期-1天
        executeDate = org.apache.commons.lang3.time.DateUtils.addDays(executeDate, -1);

        String batchNo = DateUtils.convert2Str(executeDate);

        CuijiSftpServer cuijiSftpServer = configs.getCuijiSftpServer();
        Map<String, CuijiSftpServer.SftpAccount> sftpAccountMap = cuijiSftpServer.getSftpAccount();
        Iterator<String> iterator = sftpAccountMap.keySet().iterator();
        while (iterator.hasNext()) {
            String key = iterator.next();
            CuijiSftpServer.SftpAccount sftpAccount = sftpAccountMap.get(key);
            if (sftpAccount.isHandleHouSCJ()) {
                try {
                    analysisCuijiFile(batchNo, sftpAccount);
                } catch (Exception e) {
                    logger.warn("解析催记数据异常,批次号：{}, 外包公司：{}", batchNo, key, e);
                }
            }

        }

    }

    public void rsyncSftpCuijiWav(String externalData) {
        Integer criticalId = null;
        try {
            Map<String, String> timeRangeByAssignDate = DateUtils.getTimeRangeByAssignDate(externalData);
            String leftTime = timeRangeByAssignDate.get("leftTime");
            String rightTime = timeRangeByAssignDate.get("rightTime");
            // 先根据时间范围找到最小id
            criticalId = outsourcingCollectionRecordsMapper.selectMinIdByCreatedAt(leftTime, rightTime);
            Preconditions.checkArgument(criticalId != null, "未查询到当前时间范围的最小催记id");
        } catch (Exception e) {
            log.warn("根据外部参数获取最小id异常", e);
        }

        CuijiSftpServer cuijiSftpServer = configs.getCuijiSftpServer();
        List<String> collectionType = cuijiSftpServer.getCollectionType();
        if (!CollectionUtils.isEmpty(collectionType)) {
            Map<String, CuijiSftpServer.SftpAccount> sftpAccount = cuijiSftpServer.getSftpAccount();
            Iterator<String> iterator = sftpAccount.keySet().iterator();
            while (iterator.hasNext()) {

                try {
                    String sourceId = iterator.next();
                    // 不是打开的就跳出去
                    if (!sftpAccount.get(sourceId).isHandleHouSCJ()) {
                        continue;
                    }
                    CuijiSftpServer.SftpAccount sftpAccountTmp = sftpAccount.get(sourceId);
                    SftpServer sftpServer = SftpServer.builder()
                            .host(sftpAccountTmp.getHost())
                            .port(sftpAccountTmp.getPort())
                            .username(sftpAccountTmp.getUsername())
                            .password(sftpAccountTmp.getPassword())
                            .build();
                    SFTPUtil sftp = new SFTPUtil(sftpServer);
                    try {
                        sftp.login();
                        OutsourcingCollectionRecordsExample example = new OutsourcingCollectionRecordsExample();
                        // 无外部参数时 每天处理昨天之后上传的
                        example.createCriteria()
                                .andCollectionTypeIn(collectionType)
                                .andCollectionRecordingUrlIsNull()
                                .andIdGreaterThan(criticalId - 1)
                                .andSourceIdEqualTo(sourceId);
                        example.setOrderByClause(" id asc limit 1000");
                        List<OutsourcingCollectionRecords> outsourcingCollectionRecordsList =
                                outsourcingCollectionRecordsMapper
                                .selectByExample(example);
                        while (!CollectionUtils.isEmpty(outsourcingCollectionRecordsList)) {
                            for (OutsourcingCollectionRecords outsourcingCollectionRecords :
                                    outsourcingCollectionRecordsList) {
                                try {
                                    // 2、文件上传到s3
                                    String s3Name = CollectionConstants.CUIJI_AUDIO_FILE + "/"
                                            + outsourcingCollectionRecords.getSourceId();
                                    // 该操作真的是为了兼容sftp数据不合理
                                    // 业务给到sftp数据中，csv中存的录音名称有的没有加.wav后缀，导致录音无法获取，这里做兼容
                                    String recordAdrReal =
                                            outsourcingCollectionRecords.getRecordAdr().indexOf(".") < 0 ?
                                                    outsourcingCollectionRecords.getRecordAdr() + ".wav"
                                                    : outsourcingCollectionRecords.getRecordAdr();
                                    InputStream fileStream = sftp.downloadForIs(
                                            sftpAccountTmp.getPath1() + "/" + recordAdrReal);

                                    if (fileStream != null) {
                                        s3Service.uploadFile(avayaBucketName,
                                                s3Name,
                                                recordAdrReal,
                                                fileStream,
                                                "wav",
                                                150000000);
                                    }

                                    // 3、更新outsourcingCollectionRecords的s3地址
                                    OutsourcingCollectionRecords temp = new OutsourcingCollectionRecords();
                                    temp.setId(outsourcingCollectionRecords.getId());
                                    temp.setCollectionRecordingUrl(s3Name + "/" + recordAdrReal);
                                    outsourcingCollectionRecordsMapper.updateByPrimaryKeySelective(temp);
                                } catch (Exception e) {
                                    log.warn("同步后手段{}催记录音异常：{}",
                                            sourceId,
                                            JSONObject.toJSONString(outsourcingCollectionRecords),
                                            e);
                                }
                            }

                            // 取出最大id作为下次查询条件
                            criticalId = outsourcingCollectionRecordsList.get(
                                    outsourcingCollectionRecordsList.size() - 1).getId();
                            OutsourcingCollectionRecordsExample exampleTemp = new OutsourcingCollectionRecordsExample();
                            exampleTemp.createCriteria()
                                    .andCollectionTypeIn(collectionType)
                                    .andCollectionRecordingUrlIsNull()
                                    .andIdGreaterThan(criticalId)
                                    .andSourceIdEqualTo(sourceId);
                            exampleTemp.setOrderByClause(" id asc limit 1000");
                            outsourcingCollectionRecordsList = outsourcingCollectionRecordsMapper.selectByExample(
                                    exampleTemp);
                        }

                    } catch (Exception e) {
                        log.warn("同步后手段{}催记录音异常", sourceId, e);
                    } finally {
                        sftp.logout();
                    }
                } catch (Exception e) {
                    logger.warn("同步催收外包催记录音文件据数据异常", e);
                }
            }
        }

    }

    // 解析处理sftp中的文件
    private void analysisCuijiFile(String batchNo, CuijiSftpServer.SftpAccount sftpAccount) {
        //1.sftp获取文件
        CuijiSftpServer cuijiSftpServer = configs.getCuijiSftpServer();
        SftpServer sftpServer = SftpServer.builder()
                .host(sftpAccount.getHost())
                .port(sftpAccount.getPort())
                .username(sftpAccount.getUsername())
                .password(sftpAccount.getPassword())
                .build();
        SFTPUtil sftp = new SFTPUtil(sftpServer);
        try {
            String sftpName = "records.csv";

            sftp.login();
            InputStream sftpIs = sftp.downloadForIs(sftpAccount.getPath1() + "/" + batchNo + "/" + sftpName);
//            loadFile(CollectionConstants.TMP_CUIJI_FILE_FOLDER + "/" + sftpName, "/" + batchNo + "/" + sftpName,
//            username);

            CsvReader csvReader = new CsvReader(sftpIs, ',', Charset.forName(cuijiSftpServer.getCharset()));
            csvReader.readHeaders();

            OutsourcingCollectionRecords record = new OutsourcingCollectionRecords();
            Map<String, String> fileParse = cuijiSftpServer.getSftpFileParse();
            while (csvReader.readRecord()) {
                ParseCsvUtils.setAllFieldValue(record, csvReader, fileParse);
                record.setSourceId(sftpAccount.getUsername());
                try {
                    CustomerResp customerResp = loanFeignDelegator.getCustomerByUid(record.getUid());
                    if (customerResp != null) {
                        record.setSelfName(customerResp.getName());
                        record.setSelfTelphone(customerResp.getMobile());
                    }
                } catch (Exception e) {
                }

                if (StringUtils.isNotEmpty(record.getRecordAdr())) {
                    record.setRecordAdr(batchNo + "/" + record.getRecordAdr());
                }
                OutsourcingCollectionRecordsExample example = new OutsourcingCollectionRecordsExample();
                example.createCriteria()
                        .andBatchNoEqualTo(record.getBatchNo())
                        .andCaseIdEqualTo(record.getCaseId())
                        .andSourceIdEqualTo(record.getSourceId());
                List<OutsourcingCollectionRecords> outsourcingCollectionRecordsList = outsourcingCollectionRecordsMapper
                        .selectByExample(example);
                if (CollectionUtils.isEmpty(outsourcingCollectionRecordsList)) {
                    outsourcingCollectionRecordsMapper.insertSelective(record);
                }

            }
            csvReader.close();
        } catch (Exception e) {
            logger.warn("解析批次{}数据异常", batchNo, e);
        } finally {
            sftp.logout();
        }

    }

//    /**
//     * 从sftp下载对应的文件
//     *
//     * @param localPath
//     * @param sftpName
//     * @throws IOException
//     */
//    private void loadFile(String localPath, String sftpName, String username) throws IOException {
//        InputStream is = null;
//        OutputStream os = null;
//        try {
//            is = cuijiSftpService.get(username, sftpName);
//            os = new FileOutputStream(localPath);
//            IOUtils.copy(is, os);
//        } finally {
//            if (is != null) {
//                is.close();
//            }
//            if (os != null) {
//                os.close();
//            }
//        }
//    }

    public void getFileInfoByS3(String filePath, HttpServletResponse response) throws IOException {

        if (filePath == null) {
            throw new CjjClientException(ErrorResponseConstants.DOWN_SFTP_ERROR_CODE,
                    ErrorResponseConstants.DOWN_SFTP_ERROR_MSG + "id不能为空");
        }

        InputStream is = null;
        ServletOutputStream out = response.getOutputStream();

        try {
            is = s3Service.downloadFile(tencentBucketName, filePath);

            response.reset();
            response.setHeader("content-Type", "application/octet-stream");
            response.setHeader("content-disposition",
                    "attachment;filename=" + filePath.substring(filePath.lastIndexOf("/") + 1, filePath.length()));

            int length = 0;
            byte[] content = new byte[1024];
            while ((length = is.read(content)) != -1) {
                out.write(content, 0, length);
            }
            out.flush();

        } catch (Exception e) {
            log.warn("下载文件异常：{}", filePath, e);
            throw new CjjClientException(e);
        } finally {
            if (out != null) {
                out.close();
            }

            if (is != null) {
                is.close();
            }
        }
    }

    /**
     * rsyncBaiRongCuiji,百融催记处理
     *
     * @param colOutsourceTask {@link ColOutsourceTask}
     */
    public void rsyncBaiRongCuiji(ColOutsourceTask colOutsourceTask) {

        OutSourceParamConf outSourceParamConf = this.configs.getOutSourceParamConfMap()
                .get(SourceCodeEnum.BAI_RONG.getFullName());

        BaiRongQueryReq.Info info = BaiRongQueryReq.Info.builder()
                .caseNum(colOutsourceTask.getCusNo() + System.currentTimeMillis())
                //TODO
                .dialLogId("1")
                .build();
        BaiRongQueryReq.Param param = BaiRongQueryReq.Param.builder()
                .info(info)
                .method(BaiRongDataHandlerCommonEnum.CALL_DETAIL.getMethod())
                .build();
        //dataQueryHandlerRetry
        BaiRongDetailQueryResp baiRongDetailQueryResp = this.dataQueryHandlerRetry(outSourceParamConf, param);

        List<OutsourcedCollectionRecords> outsourcedCollectionRecordsList = new ArrayList<>();
        baiRongDetailQueryResp.getData().getCallBackList().forEach(x -> {
            //保存查询的响应信息并且入库处理
            OutsourcedCollectionRecords outsourcedCollectionRecords = new OutsourcedCollectionRecords();
            outsourcedCollectionRecords.setServiceType(x.getServiceType());
            outsourcedCollectionRecords.setBatchNo(x.getBatchNo());
            outsourcedCollectionRecords.setCusNo(x.getCusNo());
            outsourcedCollectionRecords.setUid(x.getUid());
            outsourcedCollectionRecords.setSourceName(x.getSourceName());
            outsourcedCollectionRecords.setSourceCode(x.getSourceCode());
            outsourcedCollectionRecords.setContactName(x.getContactName());
            outsourcedCollectionRecords.setCollectionCategory(x.getCollectionCategory());
            outsourcedCollectionRecords.setCollectionAt(x.getCollectionAt());
            outsourcedCollectionRecords.setCollectionType(x.getCollectionType());
            outsourcedCollectionRecords.setCollectionDirection(x.getCollectionDirection());
            outsourcedCollectionRecords.setContactRelationship(x.getContactRelationShip());
            outsourcedCollectionRecords.setContactMobile(x.getContactMobile());
            outsourcedCollectionRecords.setPhoneResultCode(x.getPhoneResultCode());
            outsourcedCollectionRecords.setPhoneResultDesc(x.getPhoneResultDesc());
            outsourcedCollectionRecords.setCollectionResultCode(x.getCollectionResultCode());
            outsourcedCollectionRecords.setCollectionResultDesc(x.getCollectionResultDesc());
            outsourcedCollectionRecords.setOperator(x.getOperator());
            outsourcedCollectionRecords.setCollectionContent(x.getCollectionContent());
            outsourcedCollectionRecords.setRecordSftpUrl(x.getRecordingUrl());
            outsourcedCollectionRecords.setDuration(x.getDuration());
            outsourcedCollectionRecords.setRecordOssUrl(StringUtils.EMPTY);
            outsourcedCollectionRecords.setLabel(x.getLabel());
            outsourcedCollectionRecords.setPromisePayTime(x.getPromisePayTime());
            outsourcedCollectionRecords.setCallerMobile(x.getCallerMobile());
            outsourcedCollectionRecords.setCustomerReceiveTime(x.getCustomerReceiveTime());
            outsourcedCollectionRecords.setOperationId(x.getOperationId());
            outsourcedCollectionRecords.setMemo(StringUtils.EMPTY);
            outsourcedCollectionRecords.setDeletedFlag(0);
            outsourcedCollectionRecords.setCreatedAt(new Date());
            outsourcedCollectionRecords.setUpdatedAt(new Date());
            outsourcedCollectionRecords.setDeletedAt(new Date());

            outsourcedCollectionRecordsList.add(outsourcedCollectionRecords);
        });

        this.outsourcedCollectionRecordsMapper.batchInsert(outsourcedCollectionRecordsList);
        //异步Runnable下载文件
        CompletableFuture.runAsync(() -> this.rsyncBaiRongCuiJiFile(outsourcedCollectionRecordsList));
    }

    /**
     * dataQueryHandlerRetry,数据查询处理并重试通用方法
     *
     * @param outSourceParamConf {@link OutSourceParamConf}
     * @param jsonData {@link BaiRongQueryReq.Param}
     * @return {@link BaiRongDetailQueryResp}
     */
    private BaiRongDetailQueryResp dataQueryHandlerRetry(OutSourceParamConf outSourceParamConf,
                                                         BaiRongQueryReq.Param jsonData) {

        //调用查询数据处理接口
        BaiRongDetailQueryResp baiRongDetailQueryResp = this.dataQueryHandler(outSourceParamConf, jsonData);
        //重试一次调用查询数据处理接口
        return this.retryQueryDataHandler(outSourceParamConf, jsonData, baiRongDetailQueryResp);
    }

    /**
     * dataQueryHandler
     *
     * @param outSourceParamConf {@link OutSourceParamConf}
     * @param jsonData {@link BaiRongQueryReq.Param}
     * @return {@link BaiRongDetailQueryResp}
     */
    private BaiRongDetailQueryResp dataQueryHandler(OutSourceParamConf outSourceParamConf, BaiRongQueryReq.Param jsonData) {

        String tokenId = this.getTokenId(true);
        BaiRongQueryReq baiRongQueryReq = BaiRongQueryReq.builder()
                .apiCode(outSourceParamConf.getApiBairongCode())
                .tokenid(tokenId)
                .jsonData(JSON.toJSONString(jsonData))
                .checkCode(this.generateCheckCode(jsonData, outSourceParamConf.getApiBairongCode(), tokenId))
                .build();
        return this.baiRongDelegator.queryRecordDetail(baiRongQueryReq);
    }

    /**
     * retryDataHandlerCommon
     *
     * @param outSourceParamConf {@link OutSourceParamConf}
     * @param jsonData {@link BaiRongQueryReq.Param}
     * @param baiRongDetailQueryResp {@link BaiRongDetailQueryResp}
     * @return {@link BaiRongDetailQueryResp}
     */
    private BaiRongDetailQueryResp retryQueryDataHandler(OutSourceParamConf outSourceParamConf,
                                                         BaiRongQueryReq.Param jsonData, BaiRongDetailQueryResp baiRongDetailQueryResp) {

        if (BaiRongLoginReturnCodeEnum.ERROR5.getCode().equals(baiRongDetailQueryResp.getCode())) {
            String newTokenId = this.getTokenId(false);
            BaiRongQueryReq baiRongQueryReq = BaiRongQueryReq.builder()
                    .apiCode(outSourceParamConf.getApiBairongCode())
                    .tokenid(newTokenId)
                    .jsonData(JSON.toJSONString(jsonData))
                    .checkCode(this.generateCheckCode(jsonData, outSourceParamConf.getApiBairongCode(), newTokenId))
                    .build();
            BaiRongDetailQueryResp queryRecordDetail = this.baiRongDelegator.queryRecordDetail(baiRongQueryReq);
            if (!BaiRongDataHandlerReturnCodeEnum.SUCCESS.getCode().equals(queryRecordDetail.getCode())) {
                log.error("重试一次调用百融查询接口出现异常,请检查,Req: {},Resp: {}",
                        JSON.toJSONString(baiRongQueryReq),
                        JSON.toJSONString(queryRecordDetail));
                throw new CjjServerException(500,
                        "重试一次调用百融查询接口出现异常,请检查,Req: " + JSON.toJSONString(baiRongQueryReq) + ",Resp: "
                                + JSON.toJSONString(queryRecordDetail));
            } else {
                return queryRecordDetail;
            }
        } else {
            return baiRongDetailQueryResp;
        }
    }

    /**
     * getTokenId,针对于第一次获取tokenid,存储到redis / 1h之内直接从redis中获取tokenid / 当携带tokenid报错的时候重新取tokenid,存储到redis
     *
     * @return {@link String} tokenId
     */
    private String getTokenId(boolean flag) {

        String tokenId = StringUtils.EMPTY;
        if (flag) {
            tokenId = this.redisClient.getRedisOps().opsForValue().get(KEY_BAI_RONG_LOGIN);
        }
        if (StringUtils.isBlank(tokenId) || !flag) {
            String loginTokenId = this.baiRongDelegator.login();
            this.redisClient.getRedisOps()
                    .opsForValue()
                    .set(KEY_BAI_RONG_LOGIN, loginTokenId, KEY_BAI_RONG_LOGIN_TOKEN_ID_TIME_OUT, TimeUnit.HOURS);
            tokenId = loginTokenId;
        }
        return tokenId;
    }

    /**
     * 校验码,MD5(jsonData+MD5(apiCode+tokenid))注：MD5为32位小写
     *
     * @return {@link String} 校验码
     */
    private String generateCheckCode(BaiRongQueryReq.Param jsonData, String apiCode, String tokenId) {

        String md5 = MD5Utils.MD5(apiCode + tokenId);
        return MD5Utils.MD5(JSON.toJSONString(jsonData) + md5);
    }

    /**
     * rsyncBaiRongCuiJiFile
     *
     * @param outsourcedCollectionRecordsList {@link List<OutsourcedCollectionRecords>}
     */
    private void rsyncBaiRongCuiJiFile(List<OutsourcedCollectionRecords> outsourcedCollectionRecordsList) {

        CuijiSftpServer cuijiSftpServer = this.configs.getCuijiSftpServer();
        List<String> collectionType = cuijiSftpServer.getCollectionType();
        if (!CollectionUtils.isEmpty(collectionType)) {
            Map<String, CuijiSftpServer.SftpAccount> sftpAccountMap = cuijiSftpServer.getSftpAccount();
            CuijiSftpServer.SftpAccount sftpAccount = sftpAccountMap.get(this.configs.getBaiRongOutsourceId());

            if (!sftpAccount.isHandleHouSCJ()) {
                return;
            }
            SftpServer sftpServer = SftpServer.builder()
                    .host(sftpAccount.getHost())
                    .port(sftpAccount.getPort())
                    .username(sftpAccount.getUsername())
                    .password(sftpAccount.getPassword())
                    .build();
            SFTPUtil sftp = new SFTPUtil(sftpServer);
            try {
                sftp.login();
                for (OutsourcedCollectionRecords outsourcedCollectionRecords : outsourcedCollectionRecordsList) {
                    try {
                        //2、文件上传到s3
                        String s3Name = CollectionConstants.CUIJI_AUDIO_FILE + "/"
                                + outsourcedCollectionRecords.getSourceCode();
                        //该操作真的是为了兼容sftp数据不合理
                        //业务给到sftp数据中,csv中存的录音名称有的没有加.wav后缀,导致录音无法获取,这里做兼容
                        String recordAdrReal =
                                outsourcedCollectionRecords.getCusNo() + System.currentTimeMillis() + ".wav";

                        //下载百融语音文件流
                        ServletOutputStream outputStream =
                                (ServletOutputStream) this.baiRongDelegator.downloadFileStream(
                                outsourcedCollectionRecords.getRecordSftpUrl());
                        //TODO 需要确认这个点
                        byte[] bytes = outputStream.toString().getBytes(StandardCharsets.UTF_8);

                        InputStream byteArrayInputStream = new ByteArrayInputStream(bytes);

                        if (null != byteArrayInputStream) {
                            this.s3Service.uploadFile(this.configs.getBaiRongBucketName(),
                                    s3Name,
                                    recordAdrReal,
                                    byteArrayInputStream,
                                    "wav",
                                    150000000);
                        }
                        //3、更新outsourcingCollectionRecords的s3地址
                        outsourcedCollectionRecords.setRecordOssUrl(s3Name + "/" + recordAdrReal);
                        this.outsourcedCollectionRecordsMapper.updateByPrimaryKey(outsourcedCollectionRecords);
                    } catch (Exception e) {
                        log.error("同步百融催记录音异常,baiRongOutsourceId: {}",
                                this.configs.getBaiRongOutsourceId(),
//                                JSON.toJSONString(outsourcedCollectionRecords),
                                e);
                    }
                }
            } catch (Exception e) {
                log.error("同步百融{}催记录音异常", this.configs.getBaiRongOutsourceId(), e);
            } finally {
                sftp.logout();
            }
        }
    }

}
