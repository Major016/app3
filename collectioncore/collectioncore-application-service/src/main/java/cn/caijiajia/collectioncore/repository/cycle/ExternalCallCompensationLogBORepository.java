package cn.caijiajia.collectioncore.repository.cycle;

import cn.caijiajia.collectioncore.common.req.cycle.ExternalCallCompensationLogRequest;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.cycle.ExternalCallCompensationLogStructMapper;
import cn.caijiajia.collectioncore.common.resp.cycle.ExternalCallCompensationLogResp;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle.ExternalCallCompensationLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.ExternalCallCompensationLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import com.github.pagehelper.page.PageMethod;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/02
 */
@Repository
public class ExternalCallCompensationLogBORepository {
    @Autowired
    private ExternalCallCompensationLogMapper externalCallCompensationLogMapper;

    @Autowired
    private ExternalCallCompensationLogStructMapper externalCallCompensationLogStructMapper;

    @Autowired
    private Configs configs;

    public Integer add(ExternalCallCompensationLog externalCallCompensationLog) {
        externalCallCompensationLogMapper.setCharsetToUtf8mb4();
        return externalCallCompensationLogMapper.save(externalCallCompensationLog);
    }

    public Integer update(ExternalCallCompensationLog externalCallCompensationLog) {
        externalCallCompensationLog.setUpdatedAt(new Date());
        return externalCallCompensationLogMapper.updateByPrimaryKey(externalCallCompensationLog);
    }

    public Integer delete(Long id) {
        return externalCallCompensationLogMapper.deleteByPrimaryKey(id);
    }

    public List<ExternalCallCompensationLogResp> queryExternalCallCompensationLog(ExternalCallCompensationLogRequest request) {
        List<ExternalCallCompensationLogResp> result = new ArrayList<>();
        Integer pageSize;
        if (request.getPageSize() != null) {
            pageSize = request.getPageSize();
        } else {
            pageSize = configs.getPageSize() == null ? 100 : configs.getPageSize();
        }
        Condition<ExternalCallCompensationLog> graphCondition = new Condition<>(ExternalCallCompensationLog.class);
        if (StringUtils.isNotBlank(request.getChannel())) {
            graphCondition.and().andEqual(ExternalCallCompensationLog::getChannel, request.getChannel());
        }
        if (StringUtils.isNotBlank(request.getBizId())) {
            graphCondition.and().andEqual(ExternalCallCompensationLog::getBizId, request.getBizId());
        }
        if (StringUtils.isNotBlank(request.getInterfaceKey())) {
            graphCondition.and().andEqual(ExternalCallCompensationLog::getInterfaceKey, request.getInterfaceKey());
        }
        if (StringUtils.isNotBlank(request.getBeanName())) {
            graphCondition.and().andEqual(ExternalCallCompensationLog::getBeanName, request.getBeanName());
        }
        if (request.getCompensationNum() != null) {
            graphCondition.and().andEqual(ExternalCallCompensationLog::getCompensationNum, request.getCompensationNum());
        }
        Long total = externalCallCompensationLogMapper.countByCondition(graphCondition);
        long loadNum = (total % pageSize) == 0 ? (total / pageSize) : (total / pageSize + 1);
        Integer pageNo = 1;
        for (int i = 0; i < loadNum; i++) {
            PageMethod.startPage(pageNo, pageSize);
            List<ExternalCallCompensationLog> resultList = externalCallCompensationLogMapper.findAllByConditionHints(graphCondition, new Hints<>().addSort("created_at", Direction.DESC));
            if (CollectionUtil.isNotEmpty(resultList)) {
                resultList.forEach(item -> {
                    ExternalCallCompensationLogResp resp = externalCallCompensationLogStructMapper.mapExternalCallCompensationLogResp(item);
                    result.add(resp);
                });
            }
            pageNo++;
        }
        return result;
    }
}
