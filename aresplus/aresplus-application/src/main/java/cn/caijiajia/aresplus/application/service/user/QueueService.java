package cn.caijiajia.aresplus.application.service.user;

import cn.caijiajia.aresplus.application.service.personmgm.ConstantConfigService;
import cn.caijiajia.aresplus.domain.vo.QueueNameRuleCodeVo;
import cn.caijiajia.aresplus.domain.vo.QueueRuleCodeVo;
import cn.caijiajia.aresplus.dto.common.Constants;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * QueueService
 *
 * @author shijianpeng
 */
@Service
public class QueueService {
    @Resource
    private ConstantConfigService constantConfigService;

    /**
     * 获取队列名称-规则码映射关系
     *
     * @return List<QueueNameRuleCodeVo>
     */
    public List<QueueNameRuleCodeVo> getQueueNameRuleCodeList() {
        List<QueueRuleCodeVo> queueRuleCodeVoList = constantConfigService.queryALlQueueRuleCode();
        Map<String, String> queueNameRuleCodesList = queueRuleCodeVoList.stream()
                .collect(Collectors.groupingBy(QueueRuleCodeVo::getQueueName,
                        Collectors.mapping(QueueRuleCodeVo::getRuleCode, Collectors.joining(Constants.COMMA_EN))));
        List<QueueNameRuleCodeVo> queueNameRuleCodeVoList = new ArrayList<>();
        queueNameRuleCodesList.forEach((queueName, ruleCodes) -> {
            QueueNameRuleCodeVo queueNameRuleCodeVo = new QueueNameRuleCodeVo();
            queueNameRuleCodeVo.setQueueName(queueName);
            queueNameRuleCodeVo.setRuleCode(ruleCodes);
            queueNameRuleCodeVoList.add(queueNameRuleCodeVo);
        });
        return queueNameRuleCodeVoList;
    }

    /**
     * 根据规则码获取队列信息
     *
     * @param ruleCode 规则码
     * @return QueueRuleCodeVo
     */
    public QueueRuleCodeVo getQueueRuleCodeByRuleCode(String ruleCode) {
        Optional<QueueRuleCodeVo> queueRuleCodeVoOptional = constantConfigService.getQueueRuleCodeByRule(ruleCode);
        return queueRuleCodeVoOptional.orElse(null);
    }
}
