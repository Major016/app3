package cn.caijiajia.collectioncore.repository.cycle;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle.HitFeatureRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.HitFeatureRecord;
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
public class HitFeatureRecordBoRepository {

    @Autowired
    private HitFeatureRecordMapper hitFeatureRecordMapper;


    public void saveList(List<HitFeatureRecord> hitFeatureRecordList) {
        // hitFeatureRecordMapper.saveAllByHints(hitFeatureRecordList,new Hints().ignoreNullValue(false)); saveAll和saveAllByHints都有bug 慎用
        if (CollectionUtils.isNotEmpty(hitFeatureRecordList)){
            hitFeatureRecordList.forEach(hitFeatureRecord -> hitFeatureRecordMapper.save(hitFeatureRecord));
        }
    }

    public List<HitFeatureRecord> selectHitFeatureRecord(Long qualityResultInfoId) {
        Condition<HitFeatureRecord> condition = new Condition<>(HitFeatureRecord.class);
        condition.and().andEqual(HitFeatureRecord::getQualityResultInfoId, qualityResultInfoId);
        return hitFeatureRecordMapper.findAllByCondition(condition);
    }
}
