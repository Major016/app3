package cn.caijiajia.collectioncore.consumer;

import cn.caijiajia.collectioncore.domain.enums.aibot.AiRobotVersionStatus;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotVersionInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotVersionInfo;
import cn.caijiajia.collectioncore.service.aibot.AiRobotManageService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.telmarketengine.common.constant.BpmInfoConfConst;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

/**
 * 文件名：AiRobotBpmConsumer
 * 创建日期：2025/11/10
 * 作者：wangtianqi
 */
@Component
@Slf4j
public class AiRobotBpmConsumer {

    @Resource
    private AiRobotVersionInfoMapper aiRobotVersionInfoMapper;

    @Resource
    private AiRobotManageService aiRobotManageService;


    /**
     * 消息处理
     * @param msg Map<String, Object>
     */
    public void processBpmMsg(@Payload Map<String, Object> msg){
        JSONObject object = JSONObject.parseObject(JSONObject.toJSONString(msg));
        log.info("bpm消息数据:{}", object);
        if(Objects.isNull(object)){
            log.error("bpm消息数据返回为空");
            return;
        }
        //工单状态
        String bpmStatus = object.getString(BpmInfoConfConst.BPM_STATUS);
        //工单号
        String bpmProcessNo = object.getString(BpmInfoConfConst.BPM_ORDER_NO);
        //备注
        String remark = object.getString(BpmInfoConfConst.REASON);
        //diy
        JSONObject dataMap = object.getJSONObject("dataMap");
        if(Objects.isNull(dataMap)){
            log.error("bpm消息数据返回diy为空：工单号:{}", bpmProcessNo);
            return;
        }
        String aiRobotId = dataMap.getString("aiRobotId");
        String aiRobotVersion = dataMap.getString("aiRobotVersion");
        if (Objects.isNull(aiRobotId) || Objects.isNull(aiRobotVersion)) {
            log.error("bpm消息数据返回aiRobotId或aiRobotVersion为空：工单号:{}", bpmProcessNo);
            return;
        }
        Condition<AiRobotVersionInfo> queryCondition = new Condition<>(AiRobotVersionInfo.class);
        queryCondition.and()
                .andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId)
                .andEqual(AiRobotVersionInfo::getVersion, Integer.parseInt(aiRobotVersion));
        AiRobotVersionInfo versionInfo = aiRobotVersionInfoMapper.findOne(queryCondition);

        if(Objects.nonNull(versionInfo)  && !Objects.equals(versionInfo.getStatus(), AiRobotVersionStatus.IN_APPROVE.getCode())) {
            log.warn("bpm消息数据已处理: 工单号:{}, 备注:{}", bpmProcessNo, remark);
            return;
        }
        log.info("bpm消息数据dataMap:{}", dataMap);
        if (!(BpmInfoConfConst.BPM_STATUS_APPROVED.equals(bpmStatus))) {
            log.error("bpm消息数据返回审批不通过: 工单号:{}, 备注:{}", bpmProcessNo, remark);
            aiRobotManageService.resetAiRobotVersionStatus(versionInfo);
        } else {
            log.info("bpm消息数据返回审批通过: 工单号:{}, 备注:{}", bpmProcessNo, remark);
            aiRobotManageService.onLineVersion(aiRobotId, versionInfo.getVersion());
        }
    }



}