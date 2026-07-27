package cn.caijiajia.collectioncore.repository.dxaicall;

import cn.caijiajia.collectioncore.common.req.AiCallRecordQueryRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallRecordResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.config.structmap.AiCallRecordStructMapper;
import cn.caijiajia.collectioncore.domain.enums.CallStatus;
import cn.caijiajia.collectioncore.domain.enums.ExecStatus;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.dxaicll.DxAiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx.DxAiCallRecord;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * DxAiCallRecordRepository
 * @author liuxiang2640
 * @date 2024/09/04
 */
@Slf4j
@Repository
public class DxAiCallRecordRepository {

    @Resource
    private DxAiCallRecordMapper dxAiCallRecordMapper;
    @Resource
    private AiCallRecordStructMapper aiCallRecordStructMapper;

    /**
     * 特别注意此方法只适用于单呼场景（对应的模板配置是OUTBOUNDCALL_SEND）
     * 根据 业务流水号 查询 电销ai外呼记录
     *
     * @param bizSerial 业务流水号
     * @return {@link DxAiCallRecord }
     */
    public DxAiCallRecord queryRecordByBizSerial(String bizSerial) {
        Condition<DxAiCallRecord> graphCondition = new Condition<>(DxAiCallRecord.class);
        graphCondition.and()
                .andEqual(DxAiCallRecord::getBizSerial, bizSerial);
        return dxAiCallRecordMapper.findOne(graphCondition);
    }
    /**
     *根据名单id查询
     * @param orderId 名单id
     * @return {@link DxAiCallRecord }
     */
    public DxAiCallRecord queryRecordByOrderId(String orderId) {
        Condition<DxAiCallRecord> graphCondition = new Condition<>(DxAiCallRecord.class);
        graphCondition.and()
                .andEqual(DxAiCallRecord::getOrderId, orderId);
        return dxAiCallRecordMapper.findOne(graphCondition);
    }

    /**
     * 按主键更新
     *
     * @param dxAiCallRecord 记录
     */
    public void updateByPrimaryKey(DxAiCallRecord dxAiCallRecord) {
        dxAiCallRecordMapper.updateByPrimaryKey(dxAiCallRecord);
    }

    public void save(DxAiCallRecord aiCallRecordAdd) {
        dxAiCallRecordMapper.save(aiCallRecordAdd);
    }

    public List<DxAiCallRecord> queryNotDownloadRecord(Date beginTime, Date endTime) {
        Condition<DxAiCallRecord> graphCondition = new Condition<>(AiCallRecord.class);
        graphCondition.and()
                .andGreaterThanEqual(DxAiCallRecord::getUpdatedAt,beginTime)
                .andLessThanEqual(DxAiCallRecord::getUpdatedAt,endTime)
                .andIsNotNull(DxAiCallRecord::getRecordUrl)
                .andIsNull(DxAiCallRecord::getRecordLocalUrl);
        return dxAiCallRecordMapper.findAllByCondition(graphCondition);
    }

    public PageBean<AiCallRecordResp> getAiCallRecord(AiCallRecordQueryRequest aiCallRecordQueryRequest) {
        Integer pageNo = aiCallRecordQueryRequest.getPageNo() == null ? 1 : aiCallRecordQueryRequest.getPageNo();
        Integer pageSize = aiCallRecordQueryRequest.getPageSize() == null ? 10 : aiCallRecordQueryRequest.getPageSize();

        Condition<DxAiCallRecord> graphCondition = new Condition<>(DxAiCallRecord.class);
        //graphCondition.and().andEqual(AiCallRecord::getDelFlag, 1);
        if (StringUtils.isNotBlank(aiCallRecordQueryRequest.getBizserial())) {
            graphCondition.and().andEqual(DxAiCallRecord::getBizSerial, aiCallRecordQueryRequest.getBizserial());
        }
        if (StringUtils.isNotBlank(aiCallRecordQueryRequest.getCallSerial())) {
            graphCondition.and().andEqual(DxAiCallRecord::getCallSerial, aiCallRecordQueryRequest.getCallSerial());
        }
        if (StringUtils.isNotBlank(aiCallRecordQueryRequest.getTaskId())) {
            graphCondition.and().andEqual(DxAiCallRecord::getTaskId, aiCallRecordQueryRequest.getTaskId());
        }
        if (StringUtils.isNotBlank(aiCallRecordQueryRequest.getUid())) {
            graphCondition.and().andEqual(DxAiCallRecord::getUid, aiCallRecordQueryRequest.getUid());
        }
        if (CollectionUtil.isNotEmpty(aiCallRecordQueryRequest.getOutbondTargets())) {
            graphCondition.and().andIn(DxAiCallRecord::getOutboundObject, aiCallRecordQueryRequest.getOutbondTargets());
        }
        if (StringUtils.isNotBlank(aiCallRecordQueryRequest.getMobile())) {
            graphCondition.and().andEqual(DxAiCallRecord::getMobile, aiCallRecordQueryRequest.getMobile());
        }
        if (StringUtils.isNotBlank(aiCallRecordQueryRequest.getActionMode())) {
            graphCondition.and().andEqual(DxAiCallRecord::getActionMode, aiCallRecordQueryRequest.getActionMode());
        }
        if (StringUtils.isNotBlank(aiCallRecordQueryRequest.getTemplateName())) {
            graphCondition.and().andLike(DxAiCallRecord::getTemplateName, "%"+aiCallRecordQueryRequest.getTemplateName()+"%");
        }
        if (CollectionUtil.isNotEmpty(aiCallRecordQueryRequest.getStatus())) {
            graphCondition.and().andIn(DxAiCallRecord::getCallStatus, aiCallRecordQueryRequest.getStatus());
        }
        if (Objects.nonNull(aiCallRecordQueryRequest.getBeginTime())) {
            graphCondition.and().andGreaterThanEqual(DxAiCallRecord::getCreatedAt, aiCallRecordQueryRequest.getBeginTime());
        }
        if (Objects.nonNull(aiCallRecordQueryRequest.getEndTime())) {
            graphCondition.and().andLessThanEqual(DxAiCallRecord::getCreatedAt, aiCallRecordQueryRequest.getEndTime());
        }
        if (Objects.nonNull(aiCallRecordQueryRequest.getCallBeginTime())) {
            graphCondition.and().andGreaterThanEqual(DxAiCallRecord::getCallTime, aiCallRecordQueryRequest.getCallBeginTime());
        }
        if (Objects.nonNull(aiCallRecordQueryRequest.getCallEndTime())) {
            graphCondition.and().andLessThanEqual(DxAiCallRecord::getCallTime, aiCallRecordQueryRequest.getCallEndTime());
        }
        if (CollectionUtil.isNotEmpty(aiCallRecordQueryRequest.getAnswerStatus())) {
            graphCondition.and().andIn(DxAiCallRecord::getAnswerStatus, aiCallRecordQueryRequest.getAnswerStatus());
        }
        if (CollectionUtil.isNotEmpty(aiCallRecordQueryRequest.getCommunicationResult())) {
            graphCondition.and().andIn(DxAiCallRecord::getCommunicationResult, aiCallRecordQueryRequest.getCommunicationResult());
        }
        if(CollectionUtil.isNotEmpty(aiCallRecordQueryRequest.getStatusDetail())){
            graphCondition.and().andIn(DxAiCallRecord::getStatusDetail, aiCallRecordQueryRequest.getStatusDetail());
        }
        if (CollectionUtil.isNotEmpty(aiCallRecordQueryRequest.getChannelCodes())) {
            graphCondition.and().andIn(DxAiCallRecord::getChannelCode, aiCallRecordQueryRequest.getChannelCodes());
        }
        if (Objects.nonNull(aiCallRecordQueryRequest.getDurationStart())) {
            graphCondition.and().andGreaterThanEqual(DxAiCallRecord::getDuration, formatDuration(aiCallRecordQueryRequest.getDurationStart()));
        }
        if (Objects.nonNull(aiCallRecordQueryRequest.getDurationEnd())) {
            graphCondition.and().andLessThanEqual(DxAiCallRecord::getDuration, formatDuration(aiCallRecordQueryRequest.getDurationEnd()));
        }

        Long count = dxAiCallRecordMapper.countByCondition(graphCondition);

        PageHelper.startPage(pageNo, pageSize);

        List<AiCallRecordResp> aiCallRecordRespList = new ArrayList<>();

        PageBean<AiCallRecordResp> resultPage = new PageBean<>();

        List<DxAiCallRecord> aiCallRecordList = dxAiCallRecordMapper.findAllByConditionHints(graphCondition, new Hints<>().addSort(StringUtils.isNotBlank(aiCallRecordQueryRequest.getSortCondition()) ? aiCallRecordQueryRequest.getSortCondition() : "created_at", Direction.DESC));

        if (CollectionUtil.isNotEmpty(aiCallRecordList)) {
            aiCallRecordList.forEach(item -> {
                AiCallRecordResp aiCallRecordResp = aiCallRecordStructMapper.mapAiCallRecordResp2(item);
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

    /**
     * 查询等待外呼的任务
     * @param uid 用户uid
     * @return 查询等待外呼的任务列表
     */
    public List<DxAiCallRecord> queryProcessingRecords(String uid) {
        Condition<DxAiCallRecord> graphCondition = new Condition<>(DxAiCallRecord.class);
        graphCondition.and()
                .andEqual(DxAiCallRecord::getUid, uid)
                .andEqual(DxAiCallRecord::getExecStatus, ExecStatus.PROCESSING.name())
                .andEqual(DxAiCallRecord::getCallStatus, CallStatus.WAITING.name())
                .andGreaterThanEqual(DxAiCallRecord::getCreatedAt, DateUtil.dateAdd(new Date(), -1));
        List<DxAiCallRecord> aiCallRecordList = dxAiCallRecordMapper.findAllByCondition(graphCondition);
        return aiCallRecordList;
    }

    /**
     * 有录音但是没回调通知中心或者回调失败的记录
     * @param beginTime 开始
     * @param endTime 结束
     * @return 有录音但是没回调通知中心或者回调失败的记录
     */
    public List<DxAiCallRecord> queryCallBackFailRecords(Date beginTime, Date endTime) {
        Condition<DxAiCallRecord> graphCondition = new Condition<>(DxAiCallRecord.class);
        graphCondition.and()
                .andGreaterThanEqual(DxAiCallRecord::getUpdatedAt, beginTime)
                .andLessThanEqual(DxAiCallRecord::getUpdatedAt, endTime)
                .andIsNotNull(DxAiCallRecord::getRecordLocalUrl)
                .andIn(DxAiCallRecord::getCallBackMessageCenter, Arrays.asList(0, 2));
        return  dxAiCallRecordMapper.findAllByCondition(graphCondition);

    }
}
