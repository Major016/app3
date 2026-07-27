package cn.caijiajia.collectioncore.consumer;

import cn.caijiajia.campaignconf.common.cockpit.constant.DeletedEnum;
import cn.caijiajia.collectioncore.common.req.deepspeaker.AiRobotGrayReleaseReq;
import cn.caijiajia.collectioncore.domain.enums.aibot.AiRobotBpmType;
import cn.caijiajia.collectioncore.domain.enums.aibot.AiRobotStatus;
import cn.caijiajia.collectioncore.domain.enums.aibot.AiRobotVersionStatus;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotBaseInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotBpmLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotVersionInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotBaseInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotVersionInfo;
import cn.caijiajia.collectioncore.service.aibot.AiRobotManageService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.telmarketengine.common.constant.BpmInfoConfConst;
import com.alibaba.fastjson.JSONObject;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 外呼机器人审批流程
 * 创建日期：2026/05/06
 * 作者：pf
 */
@Component
@Slf4j
public class AiCallRobotBpmConsumer {

    @Resource
    private AiRobotVersionInfoMapper aiRobotVersionInfoMapper;

    @Resource
    private AiRobotManageService aiRobotManageService;

    @Autowired
    private AiRobotBaseInfoMapper aiRobotBaseInfoMapper;

    @Autowired
    private AiRobotBpmLogMapper aiRobotBpmLogMapper;
    /**
     * 消息处理
     * @param msg Map<String, Object>
     */
    public void processBpmMsg(@Payload Map<String, Object> msg){
        JSONObject object = JSONObject.parseObject(JSONObject.toJSONString(msg));
        log.info("AI call bpm消息数据:{}", object);
        if(Objects.isNull(object)){
            log.error("AI call bpm消息数据返回为空");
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
            log.error("AI call bpm消息数据返回diy为空：工单号:{}", bpmProcessNo);
            return;
        }
        String aiRobotId = dataMap.getString("aiRobotId");// 机器人id
        String aiRobotVersions = dataMap.getString("aiRobotVersions");// 涉及到的机器人所有版本
        String approvalVersion = dataMap.getString("approvalVersion");// 审批版本
        String type = dataMap.getString("type");// 审批类型

        if (Objects.isNull(aiRobotId) || Objects.isNull(approvalVersion)|| Objects.isNull(type)) {
            log.error("AI call bpm消息数据返回aiRobotId或aiRobotVersion或type为空：工单号:{}", bpmProcessNo);
            return;
        }

        // 版本号
        List<Integer> versions = JSONObject.parseArray(aiRobotVersions, Integer.class);

        // 查询机器人
        Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
        condition.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId).andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotBaseInfo aiRobotBaseInfo = aiRobotBaseInfoMapper.findOne(condition);

        if(AiRobotBpmType.gray.getCode().equals( type)){
            if (!(BpmInfoConfConst.BPM_STATUS_APPROVED.equals(bpmStatus))) {
                log.error("AI call bpm消息数据返回审批不通过: 工单号:{}, 备注:{}", bpmProcessNo, remark);
                // 查询机器人版本信息
                Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
                versionInfoCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId).andEqual(AiRobotVersionInfo::getVersion, approvalVersion).andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
                AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
                // 状态设置成审批失败
                aiRobotManageService.resetAiRobotVersionStatus(aiRobotVersionInfo);
                // 更新审批失败
                aiRobotBpmLogMapper.updateStatusByBpmProcessNo(bpmProcessNo,4,"SYS");
                return;
            }
            // 灰度上线处理逻辑
            for(Integer version: versions){
                handleGrayRelease(aiRobotId, version, aiRobotBaseInfo, Integer.parseInt(approvalVersion));
            }
            // 更新审批成功
            aiRobotBpmLogMapper.updateStatusByBpmProcessNo(bpmProcessNo, 5,"SYS");
        }else if (AiRobotBpmType.online.getCode().equals( type)){
            if (BpmInfoConfConst.BPM_STATUS_APPROVED.equals(bpmStatus)) {
                // 版本上线处理逻辑
                for(Integer version: versions){
                    handleOnline(aiRobotId, version, aiRobotBaseInfo,Integer.parseInt(approvalVersion));
                }
                // 更新审批成功
                aiRobotBpmLogMapper.updateStatusByBpmProcessNo(bpmProcessNo, 5,"SYS");
            }else{
                // 更新审批失败
                aiRobotBpmLogMapper.updateStatusByBpmProcessNo(bpmProcessNo,4,"SYS");
            }
        }else if (AiRobotBpmType.offline.getCode().equals( type)){
            if (BpmInfoConfConst.BPM_STATUS_APPROVED.equals(bpmStatus)) {
                // 版本下线处理逻辑
                for(Integer version: versions){
                    handleOffline(aiRobotId, version, aiRobotBaseInfo,Integer.parseInt(approvalVersion));
                }
                // 更新审批成功
                aiRobotBpmLogMapper.updateStatusByBpmProcessNo(bpmProcessNo,5,"SYS");
            }else{
                // 更新审批失败
                aiRobotBpmLogMapper.updateStatusByBpmProcessNo(bpmProcessNo,4,"SYS");
            }
        }else{
            log.error("AI call bpm消息数据返回审批类型错误：工单号:{}", bpmProcessNo);
        }
    }
    /**
     * 处理机器人灰度发布逻辑
     * <p>
     * 该方法主要负责审批通过后，更新机器人版本的状态和灰度比例信息。
     * 根据灰度比例是否为100%，决定是将状态设置为灰度发布中还是直接生效。
     * </p>
     *
     * @param aiRobotId 机器人ID
     * @param version 版本号
     * @param aiRobotBaseInfo 机器人基础信息对象，当灰度比例为100%时会更新其状态为生效中
     */
    private void handleGrayRelease(String aiRobotId,Integer version, AiRobotBaseInfo aiRobotBaseInfo,Integer approvalVersion) {
        // 查询机器人版本信息
        Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
        versionInfoCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId).andEqual(AiRobotVersionInfo::getVersion, version).andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
        if (aiRobotVersionInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人版本数据异常");
        }

        Integer status  =aiRobotVersionInfo.getStatus();
        // 更新版本状态，并设置更新人和更新时间
        Integer statusF = null;
        if(aiRobotVersionInfo.getVersion().equals(approvalVersion)){
            // 审批通过需要处理的逻辑
            statusF = AiRobotVersionStatus.GRAY_RELEASE.getCode();
            if(BigDecimal.valueOf(100).compareTo(aiRobotVersionInfo.getGrayRatioAfter()) == 0){
                statusF = AiRobotVersionStatus.EFFECTIVE.getCode();// 直接转成生效中
                // base也需要改成生效
                aiRobotBaseInfo.setStatus(AiRobotStatus.ACTIVE.getCode());
                aiRobotBaseInfo.setUpdatedAt(new Date());
                aiRobotBaseInfoMapper.updateByPrimaryKey(aiRobotBaseInfo);
            }
            aiRobotVersionInfo.setStatus(statusF);
        }

        // 审批通过需要处理的逻辑
        aiRobotVersionInfo.setGrayRatioBefore(aiRobotVersionInfo.getGrayRatioAfter());
        aiRobotVersionInfoMapper.updateByPrimaryKey(aiRobotVersionInfo);
    }

    /**
     * 处理机器人上线逻辑
     * <p>
     * 该方法负责处理机器人版本上线的审批通过逻辑：
     * - 如果是指定版本，将灰度比例设置为100%，状态设置为生效中，同时更新机器人基础信息为生效状态
     * - 如果是其他版本，将灰度比例设置为0，状态设置为下线
     * </p>
     *
     * @param aiRobotId 机器人ID
     * @param version 版本号
     * @param aiRobotBaseInfo 机器人基础信息对象，当为指定版本时会更新其状态为生效中
     * @param approvalVersion 当前审批版本
     */
    private void handleOnline(String aiRobotId,Integer version, AiRobotBaseInfo aiRobotBaseInfo,Integer approvalVersion) {
        // 查询机器人版本信息
        Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
        versionInfoCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId).andEqual(AiRobotVersionInfo::getVersion, version).andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
        if (aiRobotVersionInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人版本数据异常");
        }
        if (aiRobotVersionInfo.getVersion().equals(approvalVersion)) {
            aiRobotVersionInfo.setGrayRatioBefore(new BigDecimal("100"));
            aiRobotVersionInfo.setStatus(AiRobotVersionStatus.EFFECTIVE.getCode());

            aiRobotBaseInfo.setStatus(AiRobotStatus.ACTIVE.getCode());
            aiRobotBaseInfo.setUpdatedAt(new Date());
            aiRobotBaseInfoMapper.updateByPrimaryKey(aiRobotBaseInfo);
        }else {
            // 其他版本机器人全部下线
            aiRobotVersionInfo.setGrayRatioBefore(BigDecimal.ZERO);
            aiRobotVersionInfo.setGrayRatioAfter(BigDecimal.ZERO);
            aiRobotVersionInfo.setStatus(AiRobotVersionStatus.OFFLINE.getCode());
        }
        aiRobotVersionInfo.setUpdatedAt(new Date());
        aiRobotVersionInfoMapper.updateByPrimaryKey(aiRobotVersionInfo);

    }

    /**
     * 处理机器人下线逻辑
     * <p>
     * 该方法负责处理机器人版本下线的审批通过逻辑：
     * - 如果是审批通过的版本，将状态设置为下线
     * - 所有版本都会更新灰度比例，将之前的灰度比例保存到before字段
     * </p>
     *
     * @param aiRobotId 机器人ID
     * @param version 当前版本号
     * @param aiRobotBaseInfo 机器人基础信息对象
     * @param approvalVersion 审批通过的版本号
     */
    private void handleOffline(String aiRobotId,Integer version, AiRobotBaseInfo aiRobotBaseInfo,Integer approvalVersion) {
        // 查询机器人版本信息
        Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
        versionInfoCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId).andEqual(AiRobotVersionInfo::getVersion, version).andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
        if (aiRobotVersionInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人版本数据异常");
        }
        if (aiRobotVersionInfo.getVersion().equals(approvalVersion)) {
            aiRobotVersionInfo.setStatus(AiRobotVersionStatus.OFFLINE.getCode());
            aiRobotVersionInfo.setGrayRatioBefore(aiRobotVersionInfo.getGrayRatioAfter());
        }else {
            // 其他版本机器人全部下线
            aiRobotVersionInfo.setGrayRatioBefore(aiRobotVersionInfo.getGrayRatioAfter());
        }
        aiRobotVersionInfo.setUpdatedAt(new Date());
        aiRobotVersionInfoMapper.updateByPrimaryKey(aiRobotVersionInfo);
    }
}