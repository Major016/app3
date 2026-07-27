package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.PredictCallStopRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallStopRecord;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

@Repository
public class PredictCallStopRecordBoRepository {

    @Resource
    private PredictCallStopRecordMapper predictCallStopRecordMapper;


    public int saveAll(List<PredictCallStopRecord> predictCallStopRecords){
        return predictCallStopRecordMapper.saveAll(predictCallStopRecords);
    }
}
