package cn.caijiajia.aresjob.job.sync;

import cn.caijiajia.aresjob.ares.domain.PlcSyncData;
import cn.caijiajia.aresjob.ares.domain.PlcSyncDataExample;
import cn.caijiajia.aresjob.ares.mapper.PlcSyncDataMapper;
import cn.caijiajia.aresjob.constant.RedisConstant;
import cn.caijiajia.aresjob.util.DateUtil;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
@Slf4j
@Component
public abstract class SyncDataAbstractService {

    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private PlcSyncDataMapper plcSyncDataMapper;
    public void runJob(String businessName) {
        //加锁获取记录
        String redisKey = RedisConstant.REDIS_KEY_PREFIX+"syncData"+businessName;
        if(!distributedLock.tryLock(redisKey)){
            return;
        }
        Long syncDataId = null;
        try{
            PlcSyncDataExample plcSyncDataExample = new PlcSyncDataExample();

            plcSyncDataExample.createCriteria().andSyncStatusEqualTo("INIT").andBusinessNameEqualTo(businessName);
            plcSyncDataExample.setOrderByClause(" sync_level desc limit 1 ");
            List<PlcSyncData> plcSyncDataList= plcSyncDataMapper.selectByExample(plcSyncDataExample);
            if(CollectionUtils.isEmpty(plcSyncDataList)){
                return;
            }
            PlcSyncData plcSyncData = plcSyncDataList.get(0);
            plcSyncData.setSyncStatus("PROCESSING");
            plcSyncData.setUpdatedAt(new Date());
            plcSyncDataMapper.updateByPrimaryKey(plcSyncData);
            syncDataId = plcSyncData.getId();
        }finally {
            distributedLock.unlock(redisKey);
        }

        String status="HOLD";
        try{
            //执行方法
            PlcSyncData plcSyncData = plcSyncDataMapper.selectByPrimaryKey(syncDataId);
            int num = execute(plcSyncData);
            log.info("{}更新了{}条记录,当前id:{}",plcSyncData.getBusinessName(),num,plcSyncData.getId());
            status="DONE";
        }catch (Exception e){
            log.error("类型:{}，id:{},错误信息:{}",businessName,syncDataId,e.getMessage());
        }finally {
            PlcSyncData plcSyncData = new PlcSyncData();
            plcSyncData.setSyncStatus(status);
            plcSyncData.setId(syncDataId);
            plcSyncDataMapper.updateByPrimaryKeySelective(plcSyncData);
        }
    }


    public abstract int execute(PlcSyncData plcSyncData);

    /**
     * 设置跑批前拆分数据的bounds
     *
     * @return 数值
     */
    public int dataSplitQuantity(){
        return 200;
    }


}
