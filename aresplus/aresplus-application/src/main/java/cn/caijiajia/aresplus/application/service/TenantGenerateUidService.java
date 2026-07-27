package cn.caijiajia.aresplus.application.service;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.dto.enums.RedisLockKey;
import cn.caijiajia.aresplus.dto.req.TenantMqUidReq;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcTenantCustomerMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcTenantCustomer;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcTenantCustomerExample;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.sequence.client.SequenceClient;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 租户生成唯一用户标识服务
 * 该类提供了用于生成唯一用户标识(UID)的服务，确保在不同租户环境下用户标识的唯一性
 */
@Slf4j
@Service
public class TenantGenerateUidService {

    @Autowired
    private Configs configs;
    @Autowired
    private SequenceClient sequenceClient;
    @Resource
    private DistributedLock distributedLock;

    @Autowired
    private PlcTenantCustomerMapper plcTenantCustomerMapper;

    /**
     * 生成租户消息的唯一ID
     * 该方法用于根据传入的租户消息请求对象生成唯一的ID
     * 主要目的是确保每个租户的消息在系统中具有唯一的标识符
     *
     * @param msg 租户消息请求对象，包含了生成唯一ID所需的必要信息
     */
    public void generateUid(TenantMqUidReq msg){

        String key = RedisLockKey.TENANT_GENERATE_UID.getCode() + msg.getBizSerial();

        try{
            //根据流水号加锁
            distributedLock.tryLock(key);
            //判断流水号是否存在
            PlcTenantCustomerExample example = new PlcTenantCustomerExample();
            example.createCriteria().andBizSerialEqualTo(msg.getBizSerial());
            int num = plcTenantCustomerMapper.countByExample(example);
            if(num!=0){
                log.info("流水号{}已存在",msg.getBizSerial());
                return;
            }
            long seqNum = sequenceClient.getNormalSeqNum(configs.getTenantUidNoKey())+1;
            String formatSeqNo = StrUtil.padPre(String.valueOf(seqNum), 9, '0');
            String uid = msg.getTenantCode() + formatSeqNo;
            PlcTenantCustomer record = new PlcTenantCustomer();
            record.setUid(uid);
            record.setCaseNumber(uid);
            record.setBizSerial(msg.getBizSerial());
            record.setChannel(msg.getChannel());
            record.setChannelCustNo(msg.getChannelCustNo());
            record.setTenantCode(msg.getTenantCode());
            plcTenantCustomerMapper.insertSelective(record);
        }catch (Exception e){
            log.error("生成客户信息异常:{}",msg,e);
        }finally {
            distributedLock.unlock(key);
        }
    }
}
