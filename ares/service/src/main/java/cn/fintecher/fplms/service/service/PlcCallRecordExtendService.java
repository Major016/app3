package cn.fintecher.fplms.service.service;

import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.entity.domain.PlcCallRecordExt;
import cn.fintecher.fplms.service.repository.PlcCallRecordExtendRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * plc_call_record_ext 操作
 *
 */
@Service
@Slf4j
public class PlcCallRecordExtendService {

    @Autowired
    private PlcCallRecordExtendRepository plcCallRecordExtendRepository;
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
        String lockKey = DistributedLockConstant.CALL_RECORD_EXT_LOCK + plcCallRecordExt.getCallId();
        boolean isLock = distributedLock.tryLock(lockKey);
        if(isLock){
            try{
                if(plcCallRecordExtendRepository.countCaseCallId(plcCallRecordExt.getCallId())==0){
                    plcCallRecordExtendRepository.saveAndFlush(plcCallRecordExt);
                }
            }catch (Exception e){
                log.warn("savePlcCallRecordExtend error:{}",plcCallRecordExt,e);
            }finally {
                distributedLock.unlock(lockKey);
            }
        }

    }
}
