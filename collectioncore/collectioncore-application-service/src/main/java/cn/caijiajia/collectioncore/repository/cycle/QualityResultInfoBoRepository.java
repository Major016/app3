package cn.caijiajia.collectioncore.repository.cycle;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle.QualityResultInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.QualityResultInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 * @author andone1024
 * @date 2022/4/6
 * description: Repository
 */
@Repository
public class QualityResultInfoBoRepository {

    @Autowired
    private QualityResultInfoMapper qualityResultInfoMapper;


    public void save(QualityResultInfo qualityResultInfo) {
        qualityResultInfoMapper.save(qualityResultInfo);
    }

    public QualityResultInfo getById(Long id){
        return qualityResultInfoMapper.findByPrimaryKey(id);
    }
}
