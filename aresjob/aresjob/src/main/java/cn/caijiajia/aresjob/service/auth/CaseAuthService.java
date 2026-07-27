package cn.caijiajia.aresjob.service.auth;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfoRecord;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoRecordExtMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.collectionbase.config.CollectionRedisKey;
import cn.caijiajia.redis.client.IRedisClient;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.redis.connection.RedisStringCommands;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * Case auth
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class CaseAuthService {
    @Resource
    private PlcCaseInfoRecordExtMapper plcCaseInfoRecordExtMapper;
    @Resource(name = "aresJobObject")
    private IRedisClient<String, Object> redisClient;
    @Resource
    private Configs configs;

    /**
     * 初始化案件的授权信息
     *
     * @param caseInfoRecordIdList 分案表Id
     * @return long 总数
     */
    public long tryInitCaseAuthById(List<Long> caseInfoRecordIdList) {
        long size = caseInfoRecordIdList.size();
        try {
            List<PlcCaseInfoRecord> plcCaseInfoRecordList = plcCaseInfoRecordExtMapper.selectSimpleById(caseInfoRecordIdList);
            if (CollectionUtils.isEmpty(plcCaseInfoRecordList)) {
                return 0;
            }
            // 根据id范围获取record记录
            this.tryInitCaseAuthByCaseInfoRecord(plcCaseInfoRecordList);
            log.info("case auth sharding end,total:{}", size);
            return size;
        } catch (Exception e) {
            log.info("case auth sharding error,total:{}", size, e);
            return 0;
        }
    }

    /**
     * 初始化案件的授权信息
     *
     * @param plcCaseInfoRecordList 分案表List
     */
    @SuppressWarnings("unchecked")
    public void tryInitCaseAuthByCaseInfoRecord(List<PlcCaseInfoRecord> plcCaseInfoRecordList) {
        List<List<PlcCaseInfoRecord>> allDataPage = Lists.partition(plcCaseInfoRecordList, configs.getAresJobRedisPipelinedSize());
        allDataPage.forEach(item ->
                redisClient.getRedisOps().executePipelined((RedisCallback<String>) redisConnection -> {
                    RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisClient.getRedisOps().getKeySerializer();
                    RedisSerializer<Object> valueSerializer = (RedisSerializer<Object>) redisClient.getRedisOps().getValueSerializer();
                    // 计算Redis到期时间：当日到期
                    DateTime dateTime = DateUtil.endOfDay(new Date());
                    long expiredTime = DateUtil.between(new Date(), dateTime, DateUnit.SECOND);
                    String key;
                    Map<String, Object> value;
                    for (PlcCaseInfoRecord caseInfoRecord : item) {
                        try {
                            key = CollectionRedisKey.Auth.CACHE_CASE_PREFIX + caseInfoRecord.getCaseNumber();
                            // 生成数据权限
                            value = this.initCaseAuthByCaseInfoRecord(caseInfoRecord);
                            redisConnection.set(Objects.requireNonNull(keySerializer.serialize(key)), Objects.requireNonNull(valueSerializer.serialize(value)),
                                    Expiration.seconds(expiredTime), RedisStringCommands.SetOption.UPSERT);
                            log.info("case-redis,key:{},value:{}", key, value);
                        } catch (Exception e) {
                            log.error("error,caseInfoRecord:{}", caseInfoRecord, e);
                        }
                    }
                    return null;
                }));
    }

    /**
     * 初始化案件的授权信息
     *
     * @param caseInfoRecord 分案表
     * @return Map<String, Object>
     */
    public Map<String, Object> initCaseAuthByCaseInfoRecord(PlcCaseInfoRecord caseInfoRecord) {
        List<String> majorList = new ArrayList<>();
        Object currentCollectorIdObj = caseInfoRecord.getCurrentCollectorId();
        if (null != currentCollectorIdObj && 1 != Long.parseLong(currentCollectorIdObj.toString())) {
            // 获取主催的部门信息
            majorList.add(currentCollectorIdObj.toString());
        }
        Map<String, Object> value = new HashMap<>();
        value.put(CollectionRedisKey.Auth.MAJOR_KEY, majorList);
        Object currentDeptIdObj = caseInfoRecord.getCurrentDeptId();
        if (null != currentDeptIdObj) {
            value.put(CollectionRedisKey.Auth.MAJOR_DEPT_KEY, currentDeptIdObj);
        }
        Object assistCollectorIdObj = caseInfoRecord.getAssistCollectorId();
        Object assistDeptIdObj = caseInfoRecord.getAssistDeptId();
        List<String> assistList = new ArrayList<>();
        if (null != assistCollectorIdObj) {
            String assistId = assistCollectorIdObj.toString();
            assistList.add(assistId);
            value.put(CollectionRedisKey.Auth.ASSIST_DEPT_KEY, assistDeptIdObj);
        }
        value.put(CollectionRedisKey.Auth.ASSIST_KEY, assistList);
        return value;
    }

}
