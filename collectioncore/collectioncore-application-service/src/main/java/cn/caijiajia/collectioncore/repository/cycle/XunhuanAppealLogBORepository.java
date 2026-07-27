package cn.caijiajia.collectioncore.repository.cycle;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle.XunhuanAppealLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.XunhuanAppealLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2023/05/04
 */
@Repository
@Slf4j
public class XunhuanAppealLogBORepository {
    @Autowired
    private XunhuanAppealLogMapper xunhuanAppealLogMapper;

    public Integer add(XunhuanAppealLog xunhuanAppealLog) {
        return xunhuanAppealLogMapper.save(xunhuanAppealLog);
    }

    public Integer update(XunhuanAppealLog xunhuanAppealLog) {
        xunhuanAppealLog.setUpdatedAt(new Date());
        return xunhuanAppealLogMapper.updateByPrimaryKey(xunhuanAppealLog);
    }

    public XunhuanAppealLog loadDataByAppealId(String appealId) {
        Condition<XunhuanAppealLog> condition = new Condition<>(XunhuanAppealLog.class);
        condition.and().andEqual(XunhuanAppealLog::getAppealId, appealId);
        return xunhuanAppealLogMapper.findOne(condition);
    }
}
