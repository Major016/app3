package cn.caijiajia.collectioncore.repository.cycle;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle.QualityAsrInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.QualityAsrInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author andone1024
 * @date 2022/4/1
 * description: Repository
 */
@Repository
public class QualityAsrInfoBoRepository {
    @Autowired
    private QualityAsrInfoMapper qualityAsrInfoMapper;



    public void saveAll(List<QualityAsrInfo> qualityAsrInfos) {
        if (CollectionUtils.isNotEmpty(qualityAsrInfos)){
            qualityAsrInfoMapper.saveAll(qualityAsrInfos);
        }
    }

    public List<QualityAsrInfo> latestAsrText(Long callbackLogId, String sourceId) {
        if(Objects.isNull(callbackLogId)){
            return Collections.emptyList();
        }
        Condition<QualityAsrInfo> condition = new Condition<>(QualityAsrInfo.class);
        condition.and().andEqual(QualityAsrInfo::getQualityCallbackLogId, callbackLogId);
        condition.and().andEqual(QualityAsrInfo::getSourceId, sourceId);
        Hints<QualityAsrInfo> hints = new Hints<>();
        hints.addSort(QualityAsrInfo::getStatementBegin, Direction.ASC);
        return qualityAsrInfoMapper.findAllByConditionHints(condition,hints);
    }

    public Long latestCallbackId(String sourceId) {
        if(StringUtils.isBlank(sourceId)){
            return null;
        }
        return qualityAsrInfoMapper.latestCallbackId(sourceId);
    }
}
