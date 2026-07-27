package cn.caijiajia.collectioncore.repository.dxaicall;

import cn.caijiajia.collectioncore.common.req.ChatLog;
import cn.caijiajia.collectioncore.config.structmap.dxaicall.DxAiCallChatLogStructMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.dxaicll.DxAiCallChatLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx.DxAiCallChatLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DxAiCallChatLogRepository
 * @author liuxiang2640
 * @date 2024/09/04
 */
@Slf4j
@Repository
public class DxAiCallChatLogRepository {

    @Resource
    private DxAiCallChatLogMapper dxAiCallChatLogMapper;

    @Autowired
    private DxAiCallChatLogStructMapper dxAiCallChatLogStructMapper;


    /**
     * 通过getByCallSerial获取电销ai外呼聊天记录
     * @param callSerial 呼叫流水号
     * @return asr流水
     */
    public List<DxAiCallChatLog> getByCallSerial(String callSerial) {
        Condition<DxAiCallChatLog> graphCondition = new Condition<>(DxAiCallChatLog.class);
        graphCondition.and()
                .andEqual(DxAiCallChatLog::getCallSerial, callSerial);
        return dxAiCallChatLogMapper.findAllByConditionHints(graphCondition, new Hints<>().addSort("begin_time", Direction.ASC));
    }

    /**
     * 按主键删除
     *
     * @param bizSerial biz 系列
     */
    public void deleteByBizSerial(String bizSerial) {
        Condition<DxAiCallChatLog> condition = new Condition<>(DxAiCallChatLog.class);
        condition.and().andEqual(DxAiCallChatLog::getBizSerial, bizSerial);
        List<DxAiCallChatLog> chatLogList = dxAiCallChatLogMapper.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(chatLogList)) {
            return;
        }
        List<Long> idList = chatLogList.stream().map(DxAiCallChatLog::getId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(idList)) {
            log.info("电销ai外呼：删除语句表记录bizSerial:{},ids:{}", bizSerial, JSON.toJSONString(idList));
            dxAiCallChatLogMapper.deleteByPrimaryKeys(idList);
        }
    }

    /**
     * 转换且插入
     *
     * @param chatLogList 聊天记录列表
     * @param callSerial  呼叫流水号
     */
    public void convertAndInsert(List<ChatLog> chatLogList, String callSerial) {
        if (CollectionUtils.isEmpty(chatLogList)) {
            return;
        }
        for (ChatLog chatLog : chatLogList) {
            DxAiCallChatLog dxAiCallChatLog = dxAiCallChatLogStructMapper.mapDxAiCallChatLogByChatLog(chatLog);
            dxAiCallChatLog.setCallSerial(callSerial);
            if (StringUtils.isNotEmpty(chatLog.getIntention()) && chatLog.getIntention().length() > 200) {
                chatLog.setIntention(chatLog.getIntention().substring(0, 200));
            }
            this.insert(dxAiCallChatLog);
        }
    }

    /**
     * 插入
     *
     * @param dxAiCallChatLog 电销ai通话聊天记录
     */
    public void insert(DxAiCallChatLog dxAiCallChatLog) {
        dxAiCallChatLogMapper.save(dxAiCallChatLog);
    }

}
