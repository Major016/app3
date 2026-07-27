package cn.caijiajia.collectioncore.repository.cycle;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle.PushQualityOrderMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PushQualityOrder;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/03/31
 */
@Repository
@Slf4j
public class PushQualityOrderBORepository {
    @Autowired
    private PushQualityOrderMapper pushQualityOrderMapper;

    private static final String positive_integer_regex = "^[1-9]\\d*$";

    public Integer add(PushQualityOrder pushQualityOrder) {
        if (Objects.nonNull(pushQualityOrder)) {
            List<PushQualityOrder> pushQualityOrderList = loadByActionSerial(pushQualityOrder.getActionSerial());
            if (CollectionUtil.isNotEmpty(pushQualityOrderList)) {
                log.error("actionSerial is exist[{}]", pushQualityOrder.getActionSerial());
                return 0;
            }
            pushQualityOrderMapper.setCharsetToUtf8mb4();
            return pushQualityOrderMapper.save(pushQualityOrder);
        }
        return 0;
    }

    public Integer update(PushQualityOrder pushQualityOrder) {
        pushQualityOrder.setUpdatedAt(new Date());
        pushQualityOrderMapper.setCharsetToUtf8mb4();
        return pushQualityOrderMapper.updateByPrimaryKey(pushQualityOrder);
    }

    public List<PushQualityOrder> loadByActionSerial(String actionSerial) {
        Condition<PushQualityOrder> graphCondition = new Condition<>(PushQualityOrder.class);
        graphCondition.and()
                .andEqual(PushQualityOrder::getActionSerial, actionSerial);
        return pushQualityOrderMapper.findAllByCondition(graphCondition);
    }

    public PushQualityOrder selectBySourceId(String sourceId) {
        if (StringUtils.isBlank(sourceId) || !sourceId.matches(positive_integer_regex)) {
            return null;
        }
        long id;
        try {
            id = Long.parseLong(sourceId);
        } catch (Exception e) {
            log.warn("sourceId:{},parseToLong fail", sourceId, e);
            return null;
        }
        return pushQualityOrderMapper.findByPrimaryKey(id);
    }

    public PushQualityOrder selectByQualityDataId(String qualityDataId) {
        if (StringUtils.isBlank(qualityDataId)) {
            return null;
        }
        Condition<PushQualityOrder> graphCondition = new Condition<>(PushQualityOrder.class);
        graphCondition.and()
                .andEqual(PushQualityOrder::getQualityDataId, qualityDataId);
        List<PushQualityOrder> pushQualityOrders = pushQualityOrderMapper.findAllByCondition(graphCondition);
        log.info("qualityDataId:{},PushQualityOrders:{}", qualityDataId, pushQualityOrders);
        return CollectionUtils.isNotEmpty(pushQualityOrders) ?
                pushQualityOrders.stream().sorted(Comparator.comparing(PushQualityOrder::getCreatedAt).reversed()).collect(Collectors.toList()).get(0) : null;
    }
}
