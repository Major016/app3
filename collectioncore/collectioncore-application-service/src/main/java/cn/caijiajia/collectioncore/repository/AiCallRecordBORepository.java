package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.common.req.AiCallRecordQueryRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallRecordResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.config.structmap.AiCallRecordStructMapper;
import cn.caijiajia.collectioncore.domain.enums.CallStatus;
import cn.caijiajia.collectioncore.domain.enums.ExecStatus;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallTemplateMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import com.github.pagehelper.PageHelper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/13 13:30
 */
@Repository
public class AiCallRecordBORepository {


    @Autowired
    private AiCallRecordMapper aiCallRecordMapper;

    @Autowired
    private AiCallTemplateMapper aiCallTemplateMapper;

    @Autowired
    private AiCallRecordStructMapper aiCallRecordStructMapper;


    public AiCallRecord queryRecordByBizSerial(String bizSerial) {

        Condition<AiCallRecord> graphCondition = new Condition<>(AiCallRecord.class);
        graphCondition.and()
                .andEqual(AiCallRecord::getBizSerial, bizSerial)
                .andEqual(AiCallRecord::getDelFlag, 1);

        AiCallRecord aiCallRecord = aiCallRecordMapper.findOne(graphCondition);
        return aiCallRecord;

    }


    public List<AiCallRecord> queryRecordByUid(String uid) {

        Condition<AiCallRecord> graphCondition = new Condition<>(AiCallRecord.class);
        graphCondition.and()
                .andEqual(AiCallRecord::getUid, uid)
                .andEqual(AiCallRecord::getExecStatus, ExecStatus.PROCESSING.name())
                .andEqual(AiCallRecord::getCallStatus, CallStatus.WAITING.name())
                .andGreaterThanEqual(AiCallRecord::getCreatedAt, DateUtil.dateAdd(new Date(), -1))
                .andEqual(AiCallRecord::getDelFlag, 1);

        List<AiCallRecord> aiCallRecordList = aiCallRecordMapper.findAllByCondition(graphCondition);
        return aiCallRecordList;

    }
    public PageBean<AiCallRecordResp> queryAiCallRecord(AiCallRecordQueryRequest aiCallRecordQueryRequest) {

        Integer pageNo = aiCallRecordQueryRequest.getPageNo() == null ? 1 : aiCallRecordQueryRequest.getPageNo();
        Integer pageSize = aiCallRecordQueryRequest.getPageSize() == null ? 10 : aiCallRecordQueryRequest.getPageSize();

        Condition<AiCallRecord> graphCondition = new Condition<>(AiCallRecord.class);
        graphCondition.and()
                .andEqual(AiCallRecord::getDelFlag, 1);
        if (StringUtils.isNotBlank(aiCallRecordQueryRequest.getBizserial())) {
            graphCondition.and().andEqual(AiCallRecord::getBizSerial, aiCallRecordQueryRequest.getBizserial());
        }
        if (StringUtils.isNotBlank(aiCallRecordQueryRequest.getCallSerial())) {
            graphCondition.and().andEqual(AiCallRecord::getCallSerial, aiCallRecordQueryRequest.getCallSerial());
        }
        if (StringUtils.isNotBlank(aiCallRecordQueryRequest.getTaskId())) {
            graphCondition.and().andEqual(AiCallRecord::getTaskId, aiCallRecordQueryRequest.getTaskId());
        }
        if (StringUtils.isNotBlank(aiCallRecordQueryRequest.getUid())) {
            graphCondition.and().andEqual(AiCallRecord::getUid, aiCallRecordQueryRequest.getUid());
        }
        if (CollectionUtil.isNotEmpty(aiCallRecordQueryRequest.getOutbondTargets())) {
            graphCondition.and().andIn(AiCallRecord::getOutboundObject, aiCallRecordQueryRequest.getOutbondTargets());
        }
        if (StringUtils.isNotBlank(aiCallRecordQueryRequest.getMobile())) {
            graphCondition.and().andEqual(AiCallRecord::getMobile, aiCallRecordQueryRequest.getMobile());
        }
        if (StringUtils.isNotBlank(aiCallRecordQueryRequest.getActionMode())) {
            graphCondition.and().andEqual(AiCallRecord::getActionMode, aiCallRecordQueryRequest.getActionMode());
        }
        if (StringUtils.isNotBlank(aiCallRecordQueryRequest.getTemplateName())) {
            graphCondition.and().andLike(AiCallRecord::getTemplateName, "%"+aiCallRecordQueryRequest.getTemplateName()+"%");
        }
        if (CollectionUtil.isNotEmpty(aiCallRecordQueryRequest.getStatus())) {
            graphCondition.and().andIn(AiCallRecord::getCallStatus, aiCallRecordQueryRequest.getStatus());
        }
        if (Objects.nonNull(aiCallRecordQueryRequest.getBeginTime())) {
            graphCondition.and().andGreaterThanEqual(AiCallRecord::getCreatedAt, aiCallRecordQueryRequest.getBeginTime());
        }
        if (Objects.nonNull(aiCallRecordQueryRequest.getEndTime())) {
            graphCondition.and().andLessThanEqual(AiCallRecord::getCreatedAt, aiCallRecordQueryRequest.getEndTime());
        }
        if (Objects.nonNull(aiCallRecordQueryRequest.getCallBeginTime())) {
            graphCondition.and().andGreaterThanEqual(AiCallRecord::getCallTime, aiCallRecordQueryRequest.getCallBeginTime());
        }
        if (Objects.nonNull(aiCallRecordQueryRequest.getCallEndTime())) {
            graphCondition.and().andLessThanEqual(AiCallRecord::getCallTime, aiCallRecordQueryRequest.getCallEndTime());
        }
        if (CollectionUtil.isNotEmpty(aiCallRecordQueryRequest.getAnswerStatus())) {
            graphCondition.and().andIn(AiCallRecord::getAnswerStatus, aiCallRecordQueryRequest.getAnswerStatus());
        }
        if (CollectionUtil.isNotEmpty(aiCallRecordQueryRequest.getCommunicationResult())) {
            graphCondition.and().andIn(AiCallRecord::getCommunicationResult, aiCallRecordQueryRequest.getCommunicationResult());
        }
        if(CollectionUtil.isNotEmpty(aiCallRecordQueryRequest.getStatusDetail())){
            graphCondition.and().andIn(AiCallRecord::getStatusDetail, aiCallRecordQueryRequest.getStatusDetail());
        }
        if (CollectionUtil.isNotEmpty(aiCallRecordQueryRequest.getChannelCodes())) {
            graphCondition.and().andIn(AiCallRecord::getChannelCode, aiCallRecordQueryRequest.getChannelCodes());
        }
        if (Objects.nonNull(aiCallRecordQueryRequest.getDurationStart())) {
            graphCondition.and().andGreaterThanEqual(AiCallRecord::getDuration, formatDuration(aiCallRecordQueryRequest.getDurationStart()));
        }
        if (Objects.nonNull(aiCallRecordQueryRequest.getDurationEnd())) {
            graphCondition.and().andLessThanEqual(AiCallRecord::getDuration, formatDuration(aiCallRecordQueryRequest.getDurationEnd()));
        }

        Long count = aiCallRecordMapper.countByCondition(graphCondition);

        PageHelper.startPage(pageNo, pageSize);

        List<AiCallRecordResp> aiCallRecordRespList = new ArrayList<>();

        PageBean<AiCallRecordResp> resultPage = new PageBean<>();

        List<AiCallRecord> aiCallRecordList = aiCallRecordMapper.findAllByConditionHints(graphCondition, new Hints<>().addSort(StringUtils.isNotBlank(aiCallRecordQueryRequest.getSortCondition()) ? aiCallRecordQueryRequest.getSortCondition() : "created_at", Direction.DESC));

        if (CollectionUtil.isNotEmpty(aiCallRecordList)) {
            aiCallRecordList.forEach(item -> {
                AiCallRecordResp aiCallRecordResp = aiCallRecordStructMapper.mapAiCallRecordResp(item);
                aiCallRecordRespList.add(aiCallRecordResp);
            });
            //转换模型并返回
            resultPage.setList(aiCallRecordRespList);
            resultPage.setTotal(count);
        } else {
            resultPage.setList(new ArrayList<>());
            resultPage.setTotal(0);
        }
        return resultPage;
    }

    private String formatDuration(Integer duration) {
        int hours = duration / 3600;
        int minutes = duration % 3600 / 60;
        int seconds = duration % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    public AiCallRecord queryByCallSerial(String callSerial) {
        Condition<AiCallRecord> graphCondition = new Condition<>(AiCallRecord.class);
        graphCondition.and()
                .andEqual(AiCallRecord::getCallSerial, callSerial)
                .andEqual(AiCallRecord::getDelFlag, 1);

        return  aiCallRecordMapper.findOne(graphCondition);
    }

    public void updateByPrimaryKey(AiCallRecord updateRecord) {
        aiCallRecordMapper.updateByPrimaryKey(updateRecord);
    }
}
