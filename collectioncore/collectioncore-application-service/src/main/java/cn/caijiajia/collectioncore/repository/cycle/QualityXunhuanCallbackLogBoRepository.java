package cn.caijiajia.collectioncore.repository.cycle;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle.QualityXunhuanCallbackLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.QualityXunhuanCallbackLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;


@Repository
public class QualityXunhuanCallbackLogBoRepository {
    @Autowired
    private QualityXunhuanCallbackLogMapper callbackLogMapper;


    public void add(QualityXunhuanCallbackLog callbackLog) {
        callbackLogMapper.save(callbackLog);
    }


    public void update(QualityXunhuanCallbackLog callbackLog) {
        callbackLog.setUpdatedAt(new Date());
        callbackLogMapper.updateByPrimaryKey(callbackLog);
    }


    public Long saveCallbackLog(String sourceId,String checkListId,String qualityMetaDataType, String callBackType,String queryStatus) {
        QualityXunhuanCallbackLog callbackLog=QualityXunhuanCallbackLog.builder()
                .sourceId(sourceId)
                .checkListId(checkListId)
                .metaDataType(qualityMetaDataType)
                .callBackType(callBackType)
                .queryStatus(queryStatus).build();
        callbackLogMapper.save(callbackLog);
        return callbackLog.getId();
    }


}
