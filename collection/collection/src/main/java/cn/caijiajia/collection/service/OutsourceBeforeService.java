package cn.caijiajia.collection.service;

import cn.caijiajia.collection.amque.domain.MtBatchInfoExample;
import cn.caijiajia.collection.amque.mapper.MtBatchInfoMapper;
import cn.caijiajia.collection.collectionengine.mapper.BatchJobStatusMapper;
import cn.caijiajia.collection.datahub.domain.AdsAppCollectAiDataPushRecordAiassistDiExample;
import cn.caijiajia.collection.datahub.domain.AdsAppCollectAiDataPushRecordAicooperateDiExample;
import cn.caijiajia.collection.datahub.domain.AdsAppCollectAiDataPushRecordDiExample;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectAiDataPushRecordAiassistDiMapper;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectAiDataPushRecordAicooperateDiMapper;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectAiDataPushRecordDiMapper;
import cn.caijiajia.collection.domain.PipelineTaskExample;
import cn.caijiajia.collection.collectionengine.domain.BatchJobStatusExample;
import cn.caijiajia.collection.mapper.PipelineTaskMapper;
import cn.caijiajia.collection.util.CommonUtils;
import cn.caijiajia.collection.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.joda.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * @author xiongzixuan.
 * @date 2021/4/12.
 */
@Service
@Slf4j
public class OutsourceBeforeService {

    @Resource
    private MtBatchInfoMapper mtBatchInfoMapper;

    @Resource
    private PipelineTaskMapper pipelineTaskMapper;

    @Autowired
    private BatchJobStatusMapper cebatchJobStatusMapper;
    @Autowired
    private AdsAppCollectAiDataPushRecordDiMapper adsAppCollectAiDataPushRecordDiMapper;
    @Autowired
    private AdsAppCollectAiDataPushRecordAicooperateDiMapper aicooperateDiMapper;
    @Autowired
    private AdsAppCollectAiDataPushRecordAiassistDiMapper aiassistDiMapper;

    public boolean check(Date cutDate,String taskName){
        return !isAmqueDataReady(cutDate)||hasPipeLineTask(taskName);
    }

    public boolean checkAiCoroperate(Date cutDate,String taskName,Long callRound){
        return !isDatahubCorDataReady(cutDate,callRound)||hasPipeLineTask(taskName);
    }

    public boolean checkAiAssist(Date cutDate,String taskName,Long callRound){
        return !isDatahubAiAssistDataReady(cutDate,callRound)||hasPipeLineTask(taskName);
    }

    public boolean checkAres(Date cutDate,String taskName){
        return !isAresDataReady(cutDate)||hasPipeLineTask(taskName);
    }

    /**
     * amque分案数据是否准备好
     * @param cutDate
     * @return
     */
    public boolean isAmqueDataReady(Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        MtBatchInfoExample example = new MtBatchInfoExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andBatchTypeEqualTo("1").andBatchStatusEqualTo("1");
        return mtBatchInfoMapper.countByExample(example)>0;
    }

    public boolean isDatahubCorDataReady(Date cutDate,Long callRound) {
        String dateStr = new DateTime(cutDate).toString(DateUtils.YMD);
        AdsAppCollectAiDataPushRecordAicooperateDiExample example= new AdsAppCollectAiDataPushRecordAicooperateDiExample();
        example.createCriteria().andDsEqualTo(dateStr).andTaskTypeEqualTo("AICOOPERATE").andCallRoundEqualTo(callRound);
        return aicooperateDiMapper.countByExample(example)>0;
    }

    public boolean isDatahubAiAssistDataReady(Date cutDate,Long callRound) {
        String dateStr = new DateTime(cutDate).toString(DateUtils.YMD);
        AdsAppCollectAiDataPushRecordAiassistDiExample example= new AdsAppCollectAiDataPushRecordAiassistDiExample();
        example.createCriteria().andDsEqualTo(dateStr).andTaskTypeEqualTo("AIASSIST").andCallRoundEqualTo(callRound);
        return aiassistDiMapper.countByExample(example)>0;
    }

    /**
     * 当日是否有已存在的pipelineTask
     * @param taskName
     * @return
     */
    private boolean hasPipeLineTask(String taskName){
        PipelineTaskExample example = new PipelineTaskExample();
        Date date = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        example.createCriteria().andCreatedAtGreaterThanOrEqualTo(date).andSerialEqualTo(taskName);
        return pipelineTaskMapper.countByExample(example)>0;
    }

    /**
     * ares分案数据是否准备好
     * @param cutDate
     * @return
     */
    public boolean isAresDataReady(Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        BatchJobStatusExample example = new BatchJobStatusExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andJobTypeEqualTo("CASE_DECISION_JOB").andStatusEqualTo("DONE");
        return cebatchJobStatusMapper.countByExample(example)>0;
    }

    public boolean checkManual(String taskName) {
        return !isManualDataReady()||hasPipeLineTask(taskName);
    }

    private boolean isManualDataReady() {
        Date date = new Date();
        String dateStr = new DateTime(date).toString(DateUtils.YMD);
        AdsAppCollectAiDataPushRecordDiExample example= new AdsAppCollectAiDataPushRecordDiExample();
        example.createCriteria().andDsEqualTo(dateStr).andTaskTypeEqualTo("AIOFFDUTY");
        return adsAppCollectAiDataPushRecordDiMapper.countByExample(example)>0;



    }
}
