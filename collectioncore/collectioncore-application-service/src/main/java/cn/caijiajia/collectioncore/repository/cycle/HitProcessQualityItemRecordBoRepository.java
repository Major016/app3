package cn.caijiajia.collectioncore.repository.cycle;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle.HitProcessQualityItemRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.HitProcessQualityItemRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author andone1024
 * @date 2022/4/6
 * description: Repository
 */
@Repository
public class HitProcessQualityItemRecordBoRepository {

    @Autowired
    private HitProcessQualityItemRecordMapper mapper;


    public  void saveAll(List<HitProcessQualityItemRecord> hitProcessQualityItemRecordList) {
        if (CollectionUtils.isNotEmpty(hitProcessQualityItemRecordList)){
           // mapper.saveAllByHints(hitProcessQualityItemRecordList,new Hints().ignoreNullValue(false)); saveAll saveAllByHints方法都有bug
            hitProcessQualityItemRecordList.forEach(hitProcessQualityItemRecord -> mapper.save(hitProcessQualityItemRecord));
        }
    }

    public List<HitProcessQualityItemRecord> selectHitProcessRecord(Long qualityResultInfoId) {
        Condition<HitProcessQualityItemRecord> condition = new Condition<>(HitProcessQualityItemRecord.class);
        condition.and().andEqual(HitProcessQualityItemRecord::getQualityResultInfoId, qualityResultInfoId);
        return mapper.findAllByCondition(condition);
    }
}
