package cn.caijiajia.themis.application.service.ruleCode;

import cn.caijiajia.aresplus.dto.resp.rule.RuleCodeResponse;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.collectionbase.enums.RuleCategory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 规则码
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class RuleCodeService {
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;

    /**
     * 获取启用的调解规则码
     *
     * @return Map<String, RuleCodeResponse>
     */
    public Map<String, RuleCodeResponse> getEnableMediationRuleCode() {
        // 获取调解规则码
        ResponseEntity<List<RuleCodeResponse>> ruleEntity = aresPlusFeignClient.getRuleCodesByType(RuleCategory.MEDIATION.name());
        if (ruleEntity == null) {
            log.info("get ruleCode empty");
            return new HashMap<>();
        }
        List<RuleCodeResponse> ruleCodeResponseList = ruleEntity.getBody();
        // 是否为空
        if (CollectionUtils.isEmpty(ruleCodeResponseList)) {
            log.info("get ruleCode empty");
            return new HashMap<>();
        }
        // 转为Map
        return ruleCodeResponseList.stream()
                .collect(Collectors.toMap(RuleCodeResponse::getRuleCode, item -> item,
                        (k1, k2) -> k2));
    }

}