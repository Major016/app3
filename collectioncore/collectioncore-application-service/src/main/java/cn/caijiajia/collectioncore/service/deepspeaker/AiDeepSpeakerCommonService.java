package cn.caijiajia.collectioncore.service.deepspeaker;

import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiDeepSpeakerCallNumberResp;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aicall.AibotCallNumberMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AibotCallNumber;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;

/**
 * 文件名：AiDeepSpeakerCommonService
 * 创建日期：2025/5/22
 * 作者：wangtianqi
 */
@Service
@Slf4j
public class AiDeepSpeakerCommonService {

    @Resource
    private DistributedLock distributedLock;
    @Autowired
    private Configs configs;
    @Resource
    private AibotCallNumberMapper aibotCallNumberMapper;


    /**
     * 获取分机号码
     * @return 分机号码
     */
    public AiDeepSpeakerCallNumberResp callNumber() {
        String operatorId = ParameterThreadLocal.getUid();
        // 查询是否已存在分机号
        AibotCallNumber aibotCallNumber = aibotCallNumberMapper.selectByUserId(operatorId);
        if(Objects.nonNull(aibotCallNumber)) {
            return AiDeepSpeakerCallNumberResp.builder()
                    .callNumber(aibotCallNumber.getAgentDn())
                    .agentDomain(configs.getAibotAgentDnDomain())
                    .needTip(false)
                    .build();
        }
        // 分配分机号
        String redisKey = "AI_DEEP_SPEAKER_AGENT_DN";
        try {
            boolean isLock = distributedLock.tryLock(redisKey, 30, 7200);
            if (!isLock) {
                log.info("agentDn no lock get");
                throw new CjjServerException(500, "分机号分配异常，请重试");
            }
            String agentDn = aibotCallNumberMapper.selectRecycleAgentDn();
            if (Objects.nonNull(agentDn) && Integer.parseInt(agentDn) > 0) {
                saveAgent(operatorId, agentDn);
                return AiDeepSpeakerCallNumberResp.builder()
                        .callNumber(agentDn)
                        .agentDomain(configs.getAibotAgentDnDomain())
                        .needTip(true)
                        .build();
            }
            String maxAgentDn = aibotCallNumberMapper.selectMaxAgentDn();
            Integer newAgentDn = getNewAgentDn(maxAgentDn);
            saveAgent(operatorId, String.valueOf(newAgentDn));
            return AiDeepSpeakerCallNumberResp.builder()
                    .callNumber(String.valueOf(newAgentDn))
                    .agentDomain(configs.getAibotAgentDnDomain())
                    .needTip(true)
                    .build();
        } catch (InterruptedException e) {
            log.error("agentDn lock error", e);
            throw new CjjServerException(500, "分机号分配异常，请重试");
        } finally {
            distributedLock.unlock(redisKey);
        }

    }

    private void saveAgent(String operatorId, String newAgentDn) {
        AibotCallNumber info = AibotCallNumber.builder()
                .agentDn(String.valueOf(newAgentDn))
                .createdAt(new Date())
                .createdBy(operatorId)
                .deleted((byte)0)
                .userId(operatorId)
                .updatedAt(new Date())
                .updatedBy(operatorId)
                .build();
        aibotCallNumberMapper.insertSelective(info);
    }

    private Integer getNewAgentDn(String maxAgentDn) {
        String aibotAgentDnConfig = configs.getAibotAgentDn();
        String[] agentConfig = aibotAgentDnConfig.split(",");
        int newAgentDn = 0;
        if (StringUtils.isEmpty(maxAgentDn)) {
            newAgentDn = Integer.parseInt(agentConfig[0]);
        } else if (Integer.parseInt(maxAgentDn) < Integer.parseInt(agentConfig[1])) {
            newAgentDn = Integer.parseInt(maxAgentDn) + 1;
        }
        if (newAgentDn > Integer.parseInt(agentConfig[1]) ||  newAgentDn < Integer.parseInt(agentConfig[0])) {
            throw new CjjServerException(500, "分机号已满");
        }
        return newAgentDn;
    }
}