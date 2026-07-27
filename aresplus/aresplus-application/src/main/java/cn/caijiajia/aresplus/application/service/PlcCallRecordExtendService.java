package cn.caijiajia.aresplus.application.service;

import cn.caijiajia.aresplus.dto.enums.RedisLockKey;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCallRecordExtMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCallRecordExt;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCallRecordExtExample;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * plc_call_record_ext 操作
 *
 */
@Service
@Slf4j
public class PlcCallRecordExtendService {

    @Autowired
    private PlcCallRecordExtMapper plcCallRecordExtMapper;
    @Resource
    private DistributedLock distributedLock;

    /**
     * 保存调用记录扩展信息。
     *
     * @param plcCallRecordExt 包含PLC调用记录的扩展信息的对象。此参数用于将关于PLC调用的额外信息保存到某种持久化存储中。
     *                         该对象应包含所有必要的调用细节，以便于后续查询和分析。
     *
     * 本方法不返回任何值，其主要作用是将PLC调用的相关信息记录下来，供后续使用。
     * 例如，可用于调试、监控PLC的运行状态，或为历史调用记录提供数据支持。
     */
    public void savePlcCallRecordExtend(PlcCallRecordExt plcCallRecordExt) {
        //加锁
        String lockKey = RedisLockKey.CALL_RECORD_EXT_LOCK + plcCallRecordExt.getCallId();
        boolean isLock = distributedLock.tryLock(lockKey);
        if(isLock){
            try{
                PlcCallRecordExtExample example = new PlcCallRecordExtExample();
                example.createCriteria().andCallIdEqualTo(plcCallRecordExt.getCallId());
                int count = plcCallRecordExtMapper.countByExample(example);
                if(count==0){
                    plcCallRecordExtMapper.insert(plcCallRecordExt);
                }
            }catch (Exception e){
                log.warn("savePlcCallRecordExtend error:{}",plcCallRecordExt,e);
            }finally {
                distributedLock.unlock(lockKey);
            }
        }

    }
}
