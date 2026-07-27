package cn.caijiajia.collection.service;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.collection.ares.domain.*;
import cn.caijiajia.collection.ares.mapper.PlcCaseInfoMapper;
import cn.caijiajia.collection.ares.mapper.PlcCaseInfoRecordMapper;
import cn.caijiajia.collection.ares.mapper.PlcMsgNoticeMapper;
import cn.caijiajia.collection.ares.mapper.PlcUserMapper;
import cn.caijiajia.collection.bo.BeanValidMsg;
import cn.caijiajia.collection.bo.outsource.CustomerInfoBo;
import cn.caijiajia.collection.common.constant.*;
import cn.caijiajia.collection.common.req.ColRecordCallbackReq;
import cn.caijiajia.collection.common.req.RecordInfoReq;
import cn.caijiajia.collection.common.req.ares.CaseImportReq;
import cn.caijiajia.collection.common.req.yundianmao.StopCallReq;
import cn.caijiajia.collection.common.req.yundianmao.UpdateCaseReq;
import cn.caijiajia.collection.common.resp.ColRecordCallbackResp;
import cn.caijiajia.collection.common.resp.Page;
import cn.caijiajia.collection.common.resp.RecordInfoDateResp;
import cn.caijiajia.collection.common.resp.record.RecordInfoResp;
import cn.caijiajia.collection.common.resp.yundianmao.UpdateCaseResp;
import cn.caijiajia.collection.common.utils.ShortUUID;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.constant.MsgNoticeConstant;
import cn.caijiajia.collection.delegator.YdmDelegator;
import cn.caijiajia.collection.domain.*;
import cn.caijiajia.collection.domain.batch.MoreInformation;
import cn.caijiajia.collection.domain.batch.PushQualityMsg;
import cn.caijiajia.collection.feign.AresCaseImportFeignClient;
import cn.caijiajia.collection.mapper.*;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.ValidateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.redis.client.DistributedLock;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.google.common.primitives.Longs;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.joda.time.LocalDateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Auther: changyong
 * @Date: 2018/8/14 下午6:09
 * @Description: 客户信息服务
 */
@Component
@Slf4j
public class RecordInfoService {

    @Autowired
    private S3Service s3Service;
    @Autowired
    private String avayaBucketName;

    @Autowired
    private RecordInfoMapper recordInfoMapper;

    @Autowired
    private AvayaRecordMapper avayaRecordMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    RealTimeOutsourcedCollectionRecordsMapper realTimeRecordsMapper;

    @Autowired
    @Qualifier("transactionManager0")
    private DataSourceTransactionManager transactionManager;

    @Autowired
    PlcCaseInfoMapper plcCaseInfoMapper;

    private static ExecutorService AI_TRANSFER_EXECUTOR = new ThreadPoolExecutor(5, 10, 60,
            TimeUnit.SECONDS, new LinkedBlockingQueue<>(1000));

    @Autowired
    private AresCaseImportFeignClient aresCaseImportFeignClient;

    @Autowired
    private YdmDelegator ydmDelegator;

    @Autowired
    private CollectionTaskBatchMapper collectionTaskBatchMapper;

    @Autowired
    private ColOutsourceTaskMapper colOutsourceTaskMapper;

    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;

    @Autowired
    private PlcMsgNoticeMapper plcMsgNoticeMapper;

    @Autowired
    private PlcUserMapper plcUserMapper;

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;


    /**
     * @param recordInfoReq
     * @return 列表查询音频文件
     */
    public RecordInfoDateResp listRecordInfo(RecordInfoReq recordInfoReq) {

        RecordInfoExample recordInfoExample = new RecordInfoExample();

        RecordInfoExample.Criteria criteria = recordInfoExample.createCriteria();

        if (StringUtils.isNotEmpty(recordInfoReq.getAgentId())) {
            criteria.andAgentIdEqualTo(recordInfoReq.getAgentId());
        }

        if (StringUtils.isNotEmpty(recordInfoReq.getCalled())) {
            criteria.andCalledEqualTo(recordInfoReq.getCalled());
        }

        if (recordInfoReq.getAvayaRecordId() != null) {
            criteria.andAvayaRecordIdEqualTo(recordInfoReq.getAvayaRecordId());
        }

        if (StringUtils.isNotEmpty(recordInfoReq.getDevice())) {
            criteria.andDeviceEqualTo(recordInfoReq.getDevice());
        }

        criteria.andRecordCreatedAtBetween(recordInfoReq.getStartDate() == null ? DateUtils.getExecuteDate("19970101000000") : recordInfoReq.getStartDate(), recordInfoReq.getEndDate() == null ? new Date() : recordInfoReq.getEndDate());

        Integer recordTotalCount = recordInfoMapper.countByExample(recordInfoExample);
        recordInfoExample.setOrderByClause(" id desc ");

        PageHelper.startPage(recordInfoReq.getCurrentPage() == null ? 1 : recordInfoReq.getCurrentPage(), configs.getPageConf().getPageSize());
        List<RecordInfo> recordInfos = recordInfoMapper.selectByExample(recordInfoExample);

        if (CollectionUtils.isNotEmpty(recordInfos)) {
            List<RecordInfoResp> recordInfoRespList = Lists.newArrayList();
            for (RecordInfo recordInfo : recordInfos) {
                RecordInfoResp recordInfoResp = new RecordInfoResp();
                BeanUtils.copyProperties(recordInfo, recordInfoResp);
                recordInfoRespList.add(recordInfoResp);
            }

            return RecordInfoDateResp.builder()
                    .recordCount(configs.getPageConf().getPageSize())
                    .recordTotalCount(recordTotalCount)
                    .recordInfoResps(recordInfoRespList)
                    .build();
        }

        return null;
    }

    public void getRecordInfo(Long id, String source, HttpServletResponse response) throws IOException {

        if (id == null) {
            throw new CjjClientException(ErrorResponseConstants.DOWN_SFTP_ERROR_CODE, ErrorResponseConstants.DOWN_SFTP_ERROR_MSG + "id不能为空");
        }

        String filePath;
        String recordSource = "record_info";
        if (recordSource.equals(source)) {
            RecordInfo recordInfo = recordInfoMapper.selectByPrimaryKey(id);
            if (recordInfo == null) {
                throw new CjjClientException(ErrorResponseConstants.HAS_NOT_RECORD_CODE, ErrorResponseConstants.HAS_NOT_RECORD_MSG);
            }
            filePath = recordInfo.getS3Url();
        } else {
            AvayaRecord recordInfo = avayaRecordMapper.selectByPrimaryKey(id);
            if (recordInfo == null) {
                throw new CjjClientException(ErrorResponseConstants.HAS_NOT_RECORD_CODE, ErrorResponseConstants.HAS_NOT_RECORD_MSG);
            }
            filePath = recordInfo.getS3Url();
        }


        InputStream is = null;
        ServletOutputStream out = response.getOutputStream();

        try {
            is = s3Service.downloadFile(avayaBucketName, filePath);

            response.reset();
            response.setHeader("content-Type", "audio/wav");
            response.setHeader("content-disposition", "attachment;filename=" + filePath.substring(filePath.lastIndexOf("\\") + 1));

            int length = 0;
            byte[] content = new byte[1024];
            while ((length = is.read(content)) != -1) {
                out.write(content, 0, length);
            }
            out.flush();

        } catch (Exception e) {
            log.warn("下载录音文件异常：{}", id, e);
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

    public void getRecordInfoByS3(String s3, HttpServletResponse response) throws IOException {

        if (s3 == null) {
            throw new CjjClientException(ErrorResponseConstants.DOWN_SFTP_ERROR_CODE, ErrorResponseConstants.DOWN_SFTP_ERROR_MSG + "id不能为空");
        }

        InputStream is = null;
        ServletOutputStream out = response.getOutputStream();

        try {
            is = s3Service.downloadFile(avayaBucketName, s3);

            response.reset();
            response.setHeader("content-Type", "audio/wav");
            response.setHeader("content-disposition", "attachment;filename=collection.wav");

            int length = 0;
            byte[] content = new byte[1024];
            while ((length = is.read(content)) != -1) {
                out.write(content, 0, length);
            }
            out.flush();

        } catch (Exception e) {
            log.warn("下载录音文件异常：{}", s3, e);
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
     * @author changyong
     * @date 2018/11/15 | 下午1:47
     * @Description: AvayaRecord 文件
     * @param:
     * @return:
     */
    public void avayaToRecordInfo(AvayaRecord data) {
        // 数据从datahub搬运到collection库中
        String key = CollectionConstants.AVAYA_RECORD_SYNC + data.getId();
        distributedLock.lock(key);

        try {
            if (StringUtils.isNotEmpty(data.getRecordUrl())) {

                RecordInfoExample recordInfoExample = new RecordInfoExample();
                recordInfoExample.createCriteria().andAvayaRecordIdEqualTo(data.getId());
                List<RecordInfo> recordInfos = recordInfoMapper.selectByExample(recordInfoExample);

                if (StringUtils.isNotEmpty(data.getS3Url())) {

                    AvayaRecordExample avayaRecordExample = new AvayaRecordExample();
                    avayaRecordExample.createCriteria().andCallIdEqualTo(data.getCallId());
                    List<AvayaRecord> avayaRecordList = avayaRecordMapper.selectByExample(avayaRecordExample);
                    if (CollectionUtils.isNotEmpty(avayaRecordList)) {

                        for (AvayaRecord a : avayaRecordList) {
                            // 数据要是同一年的，就是该录音存在录音文件的数据
                            if (StringUtils.isEmpty(a.getRecordUrl())
                                    && DateUtils.equalYear(a.getCreatedAt(), data.getCreatedAt())) {
                                data.setCalled(a.getCalled());
                                break;
                            }

                        }

                        RecordInfo recordInfo = new RecordInfo();
                        BeanUtils.copyProperties(data, recordInfo);
                        recordInfo.setId(null);
                        recordInfo.setAvayaRecordId(data.getId());
                        recordInfo.setUserId(configs.getRecordInfoSyncConf().getAgentUserId().get(data.getAgentId()));
                        recordInfo.setRecordCreatedAt(data.getCreatedAt());

                        if (CollectionUtils.isEmpty(recordInfos)) {
                            recordInfoMapper.insertSelective(recordInfo);
                        } else {
                            RecordInfo temp = new RecordInfo();
                            temp.setId(recordInfos.get(0).getId());
                            temp.setCalled(recordInfo.getCalled());
                            recordInfoMapper.updateByPrimaryKeySelective(temp);
                        }

                    }

                }
            }

        } catch (Exception e) {
            log.warn("同步音频文件{}异常：", JSONObject.toJSONString(data), e);
        } finally {
            distributedLock.unlock(key);
        }
    }


    /**
     * 根据条件查询通话记录
     * 由于avaya通话为双轨，故存在两条数据，一条为坐席端数据，一条为客户端数据，未指定被叫号码时默认只查询坐席端通话记录(87开头，可设置为cp)
     * 对于请求，需区分是否指定called，处理各不相同
     * 1 对于指定called，先判断called是否是客户端号码，如果不是，则需提示号码有误；如果是，则先查客户侧数据，根据客户侧数据查询坐席侧，进行补全
     * 2 对于未指定called，则先查坐席侧数据，再根据callid查询客户端数据进行补全
     *
     * @param recordInfoReq 请求参数
     */
    public Page getCallRecordInfo(RecordInfoReq recordInfoReq) {

        if (StringUtils.isNotBlank(recordInfoReq.getCalled()) && recordInfoReq.getCalled().startsWith(configs.getMobilePrefix())) {
            throw new CjjClientException(500, "待查询被叫号码不能以" + configs.getMobilePrefix() + "开头");
        }

        // 页码
        Integer pageNo = recordInfoReq.getCurrentPage();
        pageNo = (pageNo == null || pageNo < 0) ? 1 : pageNo;

        // 页大小
        Integer pageSize = recordInfoReq.getCurrentPageSize();
        pageSize = pageSize == null ? 10 : pageSize > 50 ? 50 : pageSize < 0 ? 10 : pageSize;

        AvayaRecordExample avayaRecordExample = new AvayaRecordExample();
        AvayaRecordExample.Criteria criteria = avayaRecordExample.createCriteria();
        if (StringUtils.isNotEmpty(recordInfoReq.getAgentId())) {
            criteria.andAgentIdEqualTo(recordInfoReq.getAgentId());
        }

        boolean calledNotEmpty = StringUtils.isNotEmpty(recordInfoReq.getCalled());
        String value = configs.getMobilePrefix() + "%";
        if (calledNotEmpty) {
            criteria.andCalledEqualTo(recordInfoReq.getCalled());
        } else {
            criteria.andCalledLike(value);
        }

        if (recordInfoReq.getStartDate() == null || recordInfoReq.getEndDate() == null) {
            LocalDateTime localDateTime = LocalDateTime.now();
            criteria.andCreatedAtBetween(localDateTime.minusWeeks(1).toDate(), localDateTime.toDate());
        } else {
            criteria.andCreatedAtBetween(recordInfoReq.getStartDate(), recordInfoReq.getEndDate());
        }

        // 一期默认只查询催收模块通话记录，后续根据各个领域拆分 avaya_cuishou_v2:迁移阿里云环境后的sourceId
        criteria.andSourceIdIn(Lists.newArrayList("avaya_cuishou_v2"));
        Integer recordTotalCount = avayaRecordMapper.countByExample(avayaRecordExample);

        avayaRecordExample.setOrderByClause(" id desc ");


        PageHelper.startPage(pageNo, pageSize);
        List<AvayaRecord> avayaRecordList = avayaRecordMapper.selectByExample(avayaRecordExample);
        if (CollectionUtils.isEmpty(avayaRecordList)) {
            return new Page();
        }
        Map<String, AvayaRecord> recordMap = avayaRecordList.stream().collect(Collectors.toMap(AvayaRecord::getCallId, Function.identity()));

        // 根据查询到的callId查询补全数据
        avayaRecordExample.clear();
        AvayaRecordExample.Criteria criteriaByCallId = avayaRecordExample.createCriteria().andCallIdIn(Lists.newArrayList(recordMap.keySet()));
        if (calledNotEmpty) {
            criteriaByCallId.andCalledLike(value);
        } else {
            criteriaByCallId.andCalledNotLike(value);
        }
        List<AvayaRecord> avayaRecordListByCallId = avayaRecordMapper.selectByExample(avayaRecordExample);
        Map<String, AvayaRecord> map = avayaRecordListByCallId.stream().collect(Collectors.toMap(AvayaRecord::getCallId, Function.identity()));

        List<RecordInfoResp> respList = calledNotEmpty ? this.recordIntegration(map, recordMap) : this.recordIntegration(recordMap, map);

        return new Page<>(Long.valueOf(recordTotalCount), pageSize, respList);
    }

    /**
     * 通话记录数据融合
     *
     * @param majorMap 主mao
     * @param minorMap 辅map
     */
    private List<RecordInfoResp> recordIntegration(Map<String, AvayaRecord> majorMap, Map<String, AvayaRecord> minorMap) {
        if (MapUtils.isEmpty(majorMap)) {
            return Lists.newArrayList();
        }

        List<RecordInfoResp> respList = majorMap.entrySet().stream()
                .map(entry -> {
                    AvayaRecord minorRecord = minorMap.get(entry.getKey());
                    AvayaRecord majorRecord = entry.getValue();

                    return RecordInfoResp.builder()
                            .id(majorRecord.getId())
                            .callId(majorRecord.getCallId())
                            .called(minorRecord != null ? minorRecord.getCalled() : majorRecord.getCalled())
                            .device(majorRecord.getDevice())
                            .recordUrl(majorRecord.getRecordUrl())
                            .s3Url(majorRecord.getS3Url())
                            .recordTime(majorRecord.getRecordTime())
                            .agentId(majorRecord.getAgentId())
                            .callFlag(majorRecord.getCallFlag())
                            .duration(majorRecord.getDuration() == null ? 0L : Longs.tryParse(majorRecord.getDuration()))
                            .userId(configs.getRecordInfoSyncConf().getAgentUserId().get(majorRecord.getAgentId()))
                            .recordCreatedAt(majorRecord.getCreatedAt())
                            .build();
                }).collect(Collectors.toList());
        return respList;
    }

    public ColRecordCallbackResp colRecordCallback(List<ColRecordCallbackReq> callbackReqList) {
        int submitCnt = callbackReqList.size();
        if (submitCnt > configs.getCallBackCount()) {
            return ColRecordCallbackResp.builder().submitCount(submitCnt).message("提交数量超上限").build();
        }
        if (CollectionUtils.isEmpty(callbackReqList)) {
            return ColRecordCallbackResp.builder().build();
        }
        String callBackUrl = configs.getRealtimeAiRecordsCallBackUrl();
        List<RealTimeOutsourcedCollectionRecords> insertList = Lists.newArrayList();
        List<RealTimeOutsourcedCollectionRecords> updateList = Lists.newArrayList();
        List<ColRecordCallbackResp.ErrorInfo> errorList = Lists.newArrayList();

        DefaultTransactionDefinition def = new DefaultTransactionDefinition();
        def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        TransactionStatus status = transactionManager.getTransaction(def);
        try {
            this.buildOperateData(callbackReqList, insertList, updateList, errorList);
            //执行保存逻辑
            if (!CollectionUtils.isEmpty(insertList)) {
                this.setCommonInfo(insertList);
                realTimeRecordsMapper.batchInsert(insertList);

                insertList.forEach(v -> {
                    if("open".equals(configs.getSendPhoneCodeMsgConfig())){
                        sendPhoneCodeMsg(v);
                    }
                    if (configs.getRealtimeAiRecordsSendMsgConfig() == 1 && StringUtils.isNotBlank(v.getRecordSftpUrl())) {
                        sendMsg(v, callBackUrl);
                    }
                });

            }
            //执行更新逻辑
            if (!CollectionUtils.isEmpty(updateList)) {
                realTimeRecordsMapper.batchUpdate(updateList);
            }
        } catch (Exception e) {
            transactionManager.rollback(status);
            log.error("催记写入异常，信息：", e);
            return ColRecordCallbackResp.builder()
                    .submitCount(submitCnt)
                    .succCount(0)
                    .message("系统内部异常")
                    .build();
        }
        transactionManager.commit(status);
        List<RealTimeOutsourcedCollectionRecords> transferList = Lists.newArrayList();
        transferList.addAll(insertList);
        transferList.addAll(updateList);
        this.dealTransferToAres(transferList);
        return ColRecordCallbackResp.builder()
                .submitCount(submitCnt)
                .succCount(submitCnt - errorList.size() > 0 ? submitCnt - errorList.size() : 0)
                .errorInfoList(errorList)
                .build();
    }

    public void sendPhoneCodeMsg(RealTimeOutsourcedCollectionRecords record){
        Map<String,Object> pushMsg = new HashMap<>();
        pushMsg.put("uid",record.getUid());
        pushMsg.put("callCode",record.getCollectionResultCode());
        pushMsg.put("callTime",record.getCollectionAt());

        rabbitTemplate.convertAndSend(RabbitMqConstants.AI_CALLBACK_INFO_EXCHANGE,null,pushMsg);

    }
    public void sendMsg(RealTimeOutsourcedCollectionRecords record, String callBackUrl) {
        MoreInformation moreInformation = MoreInformation.builder()
                .callTime(record.getCollectionAt())
                .talkLengthSecond(record.getDuration())
                .uid(record.getUid())
                .userId(record.getSourceCode())
                .staffRealName(record.getSourceName())
                .staffType("AI_ROBOT")
                .beginTime(record.getCollectionAt())
                .endTime(record.getCollectionEnd())
                .ani(StringUtils.isNotBlank(record.getCallerMobile()) ? record.getCallerMobile() : "NULL")
                .dnis(record.getContactMobile())
                .build();
        if(StringUtils.isBlank(moreInformation.getUid())){
            moreInformation.setUid("NULL");
        }
        if(moreInformation.getEndTime()==null){
            if(record.getDuration()==null){
                return;
            }
            moreInformation.setEndTime(DateUtil.offsetSecond(record.getCollectionAt(),record.getDuration()));
        }

        PushQualityMsg pushQualityMsg = PushQualityMsg.builder()
                .callId("realTime_" + record.getOperationId())
                .applicationName("collection")
                .source("AI")
                .recordHttpUrl(record.getRecordSftpUrl())
                .ossUrl(record.getRecordOssUrl())
                .bucketName("")
                .callBackUrl(callBackUrl)
                .jobType("AI")
                .callType(CallTypeEnum.AICALLOUT.toString())
                .tenant("DH")
                .moreInformation(moreInformation)
                .build();
        rabbitTemplate.convertAndSend(RabbitMqConstants.RECORD_LIB_EXCHANGE,null,pushQualityMsg);

    }

    private void dealTransferToAres(List<RealTimeOutsourcedCollectionRecords> transferList){
        // 异步转人工
        transferList.forEach(callback -> {
            if (Objects.equals("Y", callback.getAiToManu())) {
                AI_TRANSFER_EXECUTOR.submit(() -> {
                    CaseImportReq caseImportReq = new CaseImportReq();
                    caseImportReq.setCaseNumber(callback.getCusNo());
                    caseImportReq.setBizNo(callback.getAiToManBizNo());
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("aiSupplierCode", callback.getSourceCode());
                    jsonObject.put("aiSupplierName", callback.getSourceName());
                    jsonObject.put("label",callback.getLabel());
                    caseImportReq.setSceneInfo(jsonObject);
                    caseImportReq.setUid(callback.getUid());
                    caseImportReq.setTimeStamp(DateUtils.convert2Str(new Date(), DateUtils.YMDHMS2));
                    String result = aresCaseImportFeignClient.caseImport(callback.getUid(), caseImportReq);
                    log.info("案件caseNumber={}调用ares转人工,结果={}", callback.getCusNo(), result);
                });
            }
        });
    }

    private void buildOperateData(List<ColRecordCallbackReq> callbackReqList, List<RealTimeOutsourcedCollectionRecords> insertList, List<RealTimeOutsourcedCollectionRecords> updateList, List<ColRecordCallbackResp.ErrorInfo> errorList) {
        Iterator<ColRecordCallbackReq> iterator = callbackReqList.iterator();
        while (iterator.hasNext()){
            ColRecordCallbackReq callbackRecord = iterator.next();
            String validateMsg = this.checkCallbackReq(callbackRecord);
            if(StringUtils.isNotBlank(validateMsg)){
                ColRecordCallbackResp.ErrorInfo errorInfo = ColRecordCallbackResp.ErrorInfo.builder()
                        .cusNo(callbackRecord.getCusNo())
                        .operationId(callbackRecord.getOperationId())
                        .message(validateMsg)
                        .build();
                errorList.add(errorInfo);
                iterator.remove();
                continue;
            }
            RealTimeOutsourcedCollectionRecords record = new RealTimeOutsourcedCollectionRecords();
            if("BR_AI".equals(callbackRecord.getSourceCode())){
                String cusNo = callbackRecord.getCusNo();
                String brCusNo = cusNo.substring(0, cusNo.length() - 8);
                callbackRecord.setCusNo(brCusNo);
            }
            BeanUtils.copyProperties(callbackRecord,record);
            // 设置转人工bizNo 规则:caseNumber+时间戳+uuid后八位
            if (Objects.equals(record.getAiToManu(), "Y")) {
                record.setAiToManBizNo(record.getCusNo() + DateUtils.convert2Str(new Date(), DateUtils.YMDHMS) + ShortUUID.generateShortUuid());
            }
            if(this.checkExist(callbackRecord.getOperationId())){
                updateList.add(record);
            }else{
                insertList.add(record);
            }
            if(Objects.nonNull(callbackRecord.getDuration()) && callbackRecord.getDuration() > 0){
                PlcCaseInfoRecordExample plcCaseInfoRecordExample = new PlcCaseInfoRecordExample();
                plcCaseInfoRecordExample.createCriteria().andCaseNumberEqualTo(callbackRecord.getCusNo()).andCurrentCollectorIdIsNotNull();
                List<PlcCaseInfoRecord> plcCaseInfoRecords = plcCaseInfoRecordMapper.selectByExample(plcCaseInfoRecordExample);
                if (!CollectionUtils.isEmpty(plcCaseInfoRecords)) {
                    PlcCaseInfoRecord plcCaseInfoRecord = plcCaseInfoRecords.get(0);
                    PlcCaseInfoExample plcCaseInfoExample = new PlcCaseInfoExample();
                    plcCaseInfoExample.createCriteria().andCaseNumberEqualTo(plcCaseInfoRecord.getCaseNumber());

                    List<PlcCaseInfo> plcCaseInfos = plcCaseInfoMapper.selectByExample(plcCaseInfoExample);
                    if(CollectionUtils.isNotEmpty(plcCaseInfos)){
                        sendMsgNotice(plcCaseInfoRecord.getCaseNumber(), plcCaseInfoRecord.getCurrentCollectorId(),
                                plcCaseInfos.get(0).getUid(), callbackRecord.getCollectionResultDesc(),plcCaseInfos.get(0).getCustomerName());
                    }

                }
            }
        }
    }

    private void sendMsgNotice(String caseNumber, Long currentCollectorId, String uid, String collectionContent,String name) {
        Date date = new Date();
        PlcMsgNotice plcMsgNotice = PlcMsgNotice.builder().uid(uid)
                .noticeType(MsgNoticeConstant.BUSINESS)
                .caseNumber(caseNumber)
                .customerName(name)
                .msgType(MsgNoticeConstant.TRANSFER_TO_MANUAL)
                .msgName(MsgNoticeConstant.TRANSFER_TO_MANUAL_CASE)
                .msgContent("案件{"+ caseNumber + "}存在新的AI催记，催记结果为:"+ collectionContent +"，请查看并跟进！")
                .msgStatus(MsgNoticeConstant.UNREAD)
                .noticeTime(date)
                .userId(currentCollectorId)
                .createdAt(date)
                .updatedAt(date)
                .isDelete(0)
                .build();
        plcMsgNoticeMapper.insert(plcMsgNotice);
    }

    private void setCommonInfo(List<RealTimeOutsourcedCollectionRecords> callbackRecordList) {
        List<String> cusNos = callbackRecordList.stream()
                .map(ele -> ele.getCusNo())
                .collect(Collectors.toList());
        //List<CustomerInfoBo> customerInfoBos = tCustomerMapper.queryUidByCusNo(cusNos);
        //从ares中查询
        List<CustomerInfoBo> customerInfoBos = plcCaseInfoMapper.queryUidByCusNo(cusNos);
        Map<String, String> customerInfoMap = new HashMap<>(
                customerInfoBos.stream().collect(
                        Collectors.toMap(CustomerInfoBo::getCustomerNo, CustomerInfoBo::getUid, (key1, key2) -> key2)));

        callbackRecordList.stream()
                .filter(ele -> StringUtils.isBlank(ele.getUid())&& StringUtils.isNotBlank(ele.getCusNo()))
                .forEach(ele -> ele.setUid(customerInfoMap.get(ele.getCusNo())));
    }

    private boolean checkExist(String operationId) {
        if(StringUtils.isBlank(operationId)) return false;
        Condition<OutsourcedCollectionRecords> condition = new Condition<>(OutsourcedCollectionRecords.class);
        condition.and().andEqual(OutsourcedCollectionRecords::getOperationId, operationId);
        return realTimeRecordsMapper.countByCondition(condition) > 0;
    }

    private String checkCallbackReq(ColRecordCallbackReq callbackReq) {
        List<BeanValidMsg> beanValidMsgs = ValidateUtil.validate(callbackReq);
        if (CollectionUtils.isNotEmpty(beanValidMsgs)) {
            List<String> whiteList = configs.getRecordCalbackWhiteListConf().get(callbackReq.getSourceCode());
            StringBuilder sb = new StringBuilder();
            for (BeanValidMsg validMsg : beanValidMsgs) {
                if (CollectionUtils.isEmpty(whiteList) || !whiteList.contains(validMsg.getField())) {
                    sb.append(validMsg.getField()).append(":")
                            .append(validMsg.getDesc()).append("__");
                }
            }
            return sb.toString();
        }
        return null;
    }

    public UpdateCaseResp stopCall(StopCallReq stopCallReq) {
        List<String> statusList = new ArrayList<>();
        statusList.add(CollectionTaskBatchStatusEnum.UPDATE_CASE.name());
        statusList.add(CollectionTaskBatchStatusEnum.UPLOADED.name());
        statusList.add(CollectionTaskBatchStatusEnum.UPDATE_CASE_PART_TRADE.name());
        ColOutsourceTaskExample example = new ColOutsourceTaskExample();
        example.createCriteria().andCusNoEqualTo(stopCallReq.getCaseNumber()).andStatusIn(statusList).andCreatedAtGreaterThan(DateUtils.currentDay());
        List<ColOutsourceTask> colOutsourceTaskList = colOutsourceTaskMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(colOutsourceTaskList)) {
            UpdateCaseResp updateCaseResp = new UpdateCaseResp();
            updateCaseResp.setSuccess(false);
            updateCaseResp.setMsg("查不到案件");
            return updateCaseResp;
        }
        List<UpdateCaseReq.Case> updateCaseReqs = Lists.newArrayList();
        UpdateCaseReq req = new UpdateCaseReq();
        colOutsourceTaskList.forEach(v -> {
            UpdateCaseReq.Case caseReq = UpdateCaseReq.Case
                    .builder()
                    .batchNo(v.getBatchNo())
                    .caseId(v.getCusNo())
                    .caseStatus("停催")
                    .build();
            updateCaseReqs.add(caseReq);
        });
        req.setCases(updateCaseReqs);
        UpdateCaseResp res = ydmDelegator.updateCase(req);
        log.info("琨鲤停催请求参数:{}, 返回:{}", req, res);
        if (res.isSuccess()) {
            colOutsourceTaskList.forEach(v -> {
                ColOutsourceTask update = new ColOutsourceTask();
                update.setId(v.getId());
                update.setStatus(CollectionTaskBatchStatusEnum.STOP_CASE_BY_TRANSFER_TO_ARES.name());
                update.setEndDate(new Date());
                colOutsourceTaskMapper.updateByPrimaryKeySelective(update);
            });
            log.info("kunli-ai转人工停催成功,caseNumber={}", stopCallReq.getCaseNumber());
        } else {
            log.warn("caseNumber={}调取云电猫更新接口异常：{}", stopCallReq.getCaseNumber(), JSONObject.toJSONString(res));
        }
        return res;
    }

    public UpdateCaseResp stopCallByCaseNumber(String caseNumber) {
        StopCallReq stopCallReq = new StopCallReq();
        stopCallReq.setCaseNumber(caseNumber);
        return stopCall(stopCallReq);
    }
}
