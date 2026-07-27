package cn.caijiajia.collectioncore.job;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.enums.ExecStatus;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.service.aicall.CollectionCoreService;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/26 13:09
 */

@Slf4j
@JobInfo(jobName = "obtainSendResultJob")
public class ObtainSendResultJob extends JobExecutor {

    @Autowired
    private CollectionCoreService collectionCoreService;

    @Autowired
    private AiCallRecordMapper aiCallRecordMapper;

    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(String externalData) {
        try {
            ObtainSendResultJobContext obtainSendResultJobContext = new ObtainSendResultJobContext();
            if (StringUtils.isNotEmpty(externalData)) {
                obtainSendResultJobContext = JSON.parseObject(externalData, ObtainSendResultJobContext.class);
            }
            Date beginTime=null;
            Date endTime=null;
            if(Objects.isNull(obtainSendResultJobContext.getBeginTime())){
                //解决扫描数据过多 慢sql占用资源
                beginTime= DateUtil.getStartOfDay(new Date());
                obtainSendResultJobContext.setBeginTime(beginTime);
            }
            if(Objects.isNull(obtainSendResultJobContext.getEndTime())){
                //解决数据刚推送给供应商就去查，部分供应商会返回未查询到此数据并且不符合接口数据结构，cn.caijiajia.collectioncore.common.resp.AiCallQueryStatusResp.status 此字段拆箱将导致空指针异常
                endTime= DateUtil.subtractMinutes(new Date(),configs.getObtainSendResultJobEndTimeLimit());
                obtainSendResultJobContext.setEndTime(endTime);
            }

            Condition<AiCallRecord> graphCondition = new Condition<>(AiCallRecord.class);
            graphCondition.and()
                    .andEqual(AiCallRecord::getDelFlag, 1)
                    .andEqual(AiCallRecord::getExecStatus, ExecStatus.PROCESSING.name())
                    .andGreaterThanEqual(AiCallRecord::getCreatedAt,obtainSendResultJobContext.getBeginTime())
                    .andLessThanEqual(AiCallRecord::getCreatedAt,obtainSendResultJobContext.getEndTime())
                    //解决推送过程中节点（AiCallRuleProcess、AiCallSendPreProcess）异常的数据（根本就没推送给供应商）也去查供应商状态接口
                    .andIsNotNull(AiCallRecord::getCallStatus);
            List<AiCallRecord> aiCallRecordList=aiCallRecordMapper.findAllByConditionHints(graphCondition, new Hints<>().addSort("created_at", Direction.DESC));
            if(CollectionUtil.isNotEmpty(aiCallRecordList)){
                log.info("ObtainSendResultJob aiCallRecordList size,{}",aiCallRecordList.size());
                aiCallRecordList.forEach(item->{
                    collectionCoreService.obtainSendResult(item);
                });
            }
        } catch (Exception e) {
            log.error("ObtainSendResultJob错误", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
