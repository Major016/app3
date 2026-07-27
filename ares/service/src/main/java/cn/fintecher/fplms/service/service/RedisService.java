package cn.fintecher.fplms.service.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * redis服务类
 */
@Slf4j
@Service
public class RedisService {
    @Autowired
    private RedisTemplate<String,String> jsonRedisTemplate;;


    /**
     * 根据键获取对象。
     *
     * 此方法通过给定的键从某种存储结构（如Map或Dictionary）中检索对应的对象。
     * 它的设计意图是提供一种通用的访问方式，适用于各种类型的键值对存储。
     *
     * @param key 用于查找对象的键。键应该唯一标识一个对象。
     * @return 与给定键相关联的对象。如果找不到匹配的键，则可能返回null。
     */
    public Object getObjectByKey(String key){
        try{
            return  jsonRedisTemplate.opsForValue().get(key);
        }catch (Exception e){
            log.warn("getObjectByKey:{}",key,e);
            return null;
        }
    }

}
