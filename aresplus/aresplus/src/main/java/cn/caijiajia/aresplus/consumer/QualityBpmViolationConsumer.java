package cn.caijiajia.aresplus.consumer;

import cn.caijiajia.aresplus.application.service.exam.ExamService;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.RedisLockKey;
import cn.caijiajia.collectioncore.domain.bo.QualityViolationResultMq;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 质检单完成消息
 *
 * @author shijianpeng
 */
@Component
@Slf4j
public class QualityBpmViolationConsumer implements MessageListener {
    @Resource
    private ExamService examService;
    @Resource
    private DistributedLock distributedLock;

    @Override
    public void onMessage(Message message) {
        // 消息体
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("message:{}", messageBody);
        if (StringUtils.isBlank(messageBody)) {
            // 消息体为空
            return;
        }
        // 解析
        QualityViolationResultMq qualityViolationResultMq = JsonUtil.readValue(messageBody, QualityViolationResultMq.class);
        if (qualityViolationResultMq == null) {
            // 解析失败
            log.error("message body parse error,message:{}", messageBody);
            return;
        }
        // 处理数据
        try {
            this.tryCreateExamByQualityViolation(qualityViolationResultMq);
        } catch (Exception e) {
            log.error("deal screen assist msg error", e);
        }
    }

    /**
     * 尝试创建考试
     *
     * @param qualityViolationResultMq 质检单结果
     */
    public void tryCreateExamByQualityViolation(QualityViolationResultMq qualityViolationResultMq) {
        // 是否有违规项
        List<QualityViolationResultMq.ViolationItem> violationItems = qualityViolationResultMq.getViolationItems();
        if (CollectionUtils.isEmpty(violationItems)) {
            log.debug("no violationItems, qualityViolationResultMq:{}", qualityViolationResultMq);
            return;
        }
        // 限制违规项的级别
        final int violationLevelCode = 5;
        Integer minViolationLevelCode = violationItems.stream()
                .map(QualityViolationResultMq.ViolationItem::getViolationLevelCode)
                .min(Integer::compareTo)
                .orElseThrow(() -> new IllegalArgumentException("violationLevelCode 不存在"));
        if (minViolationLevelCode < violationLevelCode) {
            log.debug("violationLevelCode not expect, minViolationLevelCode:{}", minViolationLevelCode);
            return;
        }
        // 自定义字段
        Map<String, Object> customFields = qualityViolationResultMq.getCustomFields();
        // 用户名
        String userName = customFields.get("zj_wgr") == null ? null : customFields.get("zj_wgr").toString();
        if (StringUtils.isBlank(userName)) {
            log.debug("userName is blank");
            return;
        }
        // 是否免考
        boolean isExemption = examService.isExemption(userName);
        if (isExemption) {
            log.info("user exemption, userName:{}", userName);
            return;
        }
        // 违规项名称
        List<QualityViolationResultMq.ViolationItem> examViolationItems = violationItems.stream()
                .filter(violationItem -> violationItem.getViolationLevelCode() >= violationLevelCode)
                .collect(Collectors.toList());
        // 加锁
        String key = RedisLockKey.QUALITY_VIOLATION_USER.getCode() + userName;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            // 锁失败
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.BUSY_OPERATION_MSG);
        }
        try {
            examService.tryCreateExamByQualityViolation(userName, examViolationItems);
        } finally {
            distributedLock.unlock(key);
        }
    }
}
