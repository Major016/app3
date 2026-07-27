package cn.caijiajia.aresplus.application.service;

import cn.caijiajia.aresplus.dto.enums.RedisLockKey;
import cn.caijiajia.aresplus.dto.req.TenantMqOssReq;
import cn.caijiajia.aresplus.infrastructure.mapper.MedBatchResultMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.MedBatchResult;
import cn.caijiajia.aresplus.infrastructure.pojo.MedBatchResultExample;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;


/**
 * The type Tenant generate oss service.
 */
@Slf4j
@Service
public class TenantGenerateOssService {

    @Resource
    private DistributedLock distributedLock;

    @Autowired
    private MedBatchResultMapper medBatchResultMapper;


    /**
     * Save oss.
     *
     * @param msg the msg
     */
    public void saveOss(TenantMqOssReq msg){

        String key = RedisLockKey.TENANT_GENERATE_OSS.getCode() + msg.getBizSerial();
        //根据流水号加锁
        boolean bool = distributedLock.tryLock(key);
        if(!bool){
            return;
        }
        try{
            //判断流水号是否存在
            MedBatchResultExample example = new MedBatchResultExample();
            example.createCriteria().andBizSerialEqualTo(msg.getBizSerial());
            int num = medBatchResultMapper.countByExample(example);
            if(num!=0){
                log.info("流水号{}已存在",msg.getBizSerial());
                return;
            }
            MedBatchResult record = new MedBatchResult();
            record.setBizSerial(msg.getBizSerial());
            record.setFileBucket(msg.getFileBucket());
            record.setFileName(JSON.toJSONString(msg.getFileMap()));
            record.setFilePath(msg.getFilePath());
            record.setStatus("INIT");
            medBatchResultMapper.insertSelective(record);
        }catch (Exception e){
            log.error("保存oss信息异常:{}",msg,e);
        }finally {
            distributedLock.unlock(key);
        }
    }
}
