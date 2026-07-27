package cn.caijiajia.collectioncore.service.aibot;


import cn.caijiajia.collectioncore.common.req.deepspeaker.AiTaskDetailListReq;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiTaskDetailListResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotBaseInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiTaskRecordLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiTaskRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotBaseInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiTaskExecuteRule;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiTaskRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiTaskRecordLog;
import cn.caijiajia.collectioncore.util.DateUtils;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


/**
 * AI 任务明细service
 *
 * @author sukailiang
 * @date 2025/10/27
 */
@Service
@Slf4j
public class AiTaskDetailService {

    @Autowired
    private AiTaskRecordMapper aiTaskRecordMapper;

    @Autowired
    private AiTaskRecordLogMapper aiTaskRecordLogMapper;

    @Autowired
    private AiRobotBaseInfoMapper aiRobotBaseInfoMapper;

    /**
     * 分页查询任务明细信息
     *
     * @param req 查询参数
     * @return ResultDto<PageBean < AiTaskManageListResp>>
     */
    public PageBean<AiTaskDetailListResp> queryAiTaskDetailByPage(AiTaskDetailListReq req) {
        Integer pageNum = req.getPageNum() == null ? 1 : req.getPageNum();
        Integer pageSize = req.getPageSize() == null ? 10 : req.getPageSize();
        PageHelper.startPage(pageNum, pageSize);
        List<AiTaskDetailListResp> aiTaskDetailListResps = aiTaskRecordMapper.queryAiTaskRecordByCondition(req);

        // 收集所有机器人ID用于批量查询
        Set<String> robotIds = new HashSet<>();

        // 填充任务明细的额外信息
        aiTaskDetailListResps.forEach(item -> {
            // 查询最近的通话记录
            List<AiTaskRecordLog> lastedRecordLogs = aiTaskRecordLogMapper.queryLogByRecordNo(item.getRecordNo());
            if(CollectionUtils.isNotEmpty(lastedRecordLogs)) {
                item.setLastCallTime(lastedRecordLogs.get(0).getStartTime());
                item.setCallTimes(lastedRecordLogs.size());
            } else {
                item.setCallTimes(0);
            }

            // 获取评价最高分
            Integer maxScore = aiTaskRecordLogMapper.getMaxScoreByRecordNo(item.getRecordNo());
            item.setEvaluationHighestScore(maxScore != null ? maxScore : 0);

            // 从快照中解析任务规则并构建任务要求描述
            if (StringUtils.isNotEmpty(item.getTaskExecuteRuleSnapshot())) {
                try {
                    AiTaskExecuteRule ruleSnapshot = JSON.parseObject(item.getTaskExecuteRuleSnapshot(), AiTaskExecuteRule.class);
                    if (Objects.nonNull(ruleSnapshot)) {
                        // 设置机器人ID和任务类型
                        item.setAiRobotId(ruleSnapshot.getExecuteCode());
                        item.setTaskType(ruleSnapshot.getTaskType() != null ? String.valueOf(ruleSnapshot.getTaskType()) : null);

                        // 收集机器人ID
                        if (StringUtils.isNotEmpty(ruleSnapshot.getExecuteCode())) {
                            robotIds.add(ruleSnapshot.getExecuteCode());
                        }

                        // 构建任务要求描述
                        Integer frequency = ruleSnapshot.getFrequency();
                        Integer finishTime = ruleSnapshot.getFinishTime();
                        Integer totalScoreConfig = ruleSnapshot.getTotalScoreConfig();

                        StringBuilder stringBuilder = new StringBuilder();

                        // 频次部分
                        if(frequency == 1) {
                            stringBuilder.append("每日").append(finishTime).append("次");
                        } else if(frequency == 2) {
                            stringBuilder.append("每周").append(finishTime).append("次");
                        }

                        // 总分部分（只有配置了总分且总分>=0时才添加）
                        if(totalScoreConfig != null && totalScoreConfig >= 0) {
                            stringBuilder.append("，或总分").append(totalScoreConfig).append("分");
                        }

                        item.setTaskRequirement(stringBuilder.toString());
                    }
                } catch (Exception e) {
                    log.error("解析任务执行规则快照失败, recordNo: {}, snapshot: {}", item.getRecordNo(), item.getTaskExecuteRuleSnapshot(), e);
                }
            }
        });

        // 批量查询机器人名称
        if (CollectionUtils.isNotEmpty(robotIds)) {
            Condition<AiRobotBaseInfo> robotCondition = new Condition<>(AiRobotBaseInfo.class);
            robotCondition.and().andIn(AiRobotBaseInfo::getAiRobotId, new ArrayList<>(robotIds));
            List<AiRobotBaseInfo> robots = aiRobotBaseInfoMapper.findAllByCondition(robotCondition);

            // 构建机器人ID到名称的映射
            Map<String, String> robotNameMap = robots.stream()
                .collect(Collectors.toMap(AiRobotBaseInfo::getAiRobotId, AiRobotBaseInfo::getName, (n1, n2) -> n1));

            // 填充机器人名称
            aiTaskDetailListResps.forEach(item -> {
                if (StringUtils.isNotEmpty(item.getAiRobotId())) {
                    item.setAiRobotName(robotNameMap.get(item.getAiRobotId()));
                }
            });
        }

        PageInfo<AiTaskDetailListResp> pageInfo = new PageInfo<>(aiTaskDetailListResps);
        if (CollectionUtils.isNotEmpty(aiTaskDetailListResps)) {
            PageBean<AiTaskDetailListResp> resultPage = new PageBean<>();
            resultPage.setList(pageInfo.getList());
            resultPage.setTotal(pageInfo.getTotal());
            resultPage.setPageNum(pageNum);
            resultPage.setPageSize(pageSize);
            return resultPage;
        }
        return new PageBean<>(new ArrayList<>(), 0);
    }


    /**
     * 保存通话记录
     * @param recordNo 任务明细流水号
     * @param callNo 通话流水号
     */
    public void saveRecordLog(String recordNo, String callNo) {
        String operator = ParameterThreadLocal.getUid();
        // 查询记录
        Condition<AiTaskRecord> condition = new Condition<>(AiTaskRecord.class);
        condition.and().andEqual(AiTaskRecord::getRecordNo, recordNo);
        AiTaskRecord aiTaskRecord = aiTaskRecordMapper.findOne(condition);
        if (aiTaskRecord == null) {
            log.info("aiTaskRecord 记录不存在 recordNo:{}", recordNo);
            return;
        }
        AiTaskRecordLog aiTaskRecordLog = new AiTaskRecordLog();
        aiTaskRecordLog.setRecordNo(recordNo);
        aiTaskRecordLog.setCallRecordId(callNo);
        aiTaskRecordLog.setCreatedBy(operator);
        aiTaskRecordLog.setUpdatedBy(operator);
        aiTaskRecordLog.setCreatedAt(new Date());
        aiTaskRecordLog.setUpdatedAt(new Date());
        aiTaskRecordLog.setScore(0);
        aiTaskRecordLog.setDuration(0);
        aiTaskRecordLog.setStatus(0);
        aiTaskRecordLog.setBatchNo(aiTaskRecord.getBatchNo());
        aiTaskRecordLog.setTaskNo(aiTaskRecord.getTaskNo());
        aiTaskRecordLog.setCallcenterCallUuid(StringUtils.EMPTY);
        aiTaskRecordLog.setCallRecordFileInfo(StringUtils.EMPTY);
        aiTaskRecordLogMapper.save(aiTaskRecordLog);
    }


}
