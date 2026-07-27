package cn.caijiajia.collectionengine.service;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * BizFlow
 *
 * @author shijianpeng
 */
@Service
public class BizFlowService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private BizSystemTriggerService bizSystemTriggerService;

    /**
     * runBizFlow
     *
     * @param bizKey    bizKey
     * @param bizSerial bizSerial
     * @param facts     facts
     * @return BizflowResp<?>
     */
    public BizflowResp<?> runBizFlow(String bizKey, String bizSerial, Map<String, Object> facts) {
        SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                .bizKey(bizKey)
                .facts(facts)
                .bizSerial(bizSerial)
                .build();
        BizSystemBo bizSystemBo = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo);
        if (bizSystemBo == null) {
            logger.info("bizSystemBo is null,systemPlanExecBo:{}", systemPlanExecBo);
            return null;
        }
        return bizSystemBo.getBizflowResp();
    }

}
