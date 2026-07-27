package cn.caijiajia.collection.service;

import cn.caijiajia.collection.common.req.callassist.QueryCircuitConfReq;
import cn.caijiajia.collection.common.resp.callassist.QueryCircuitConfResp;
import cn.caijiajia.collection.common.vo.PhoneCircuitConfVo;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.dto.SupplierConnectRateDto;
import cn.caijiajia.collection.dto.SupplierConnectRateQuery;
import cn.caijiajia.collection.feign.CallassistFeignClient;
import cn.caijiajia.collection.mapper.VosCallHistoryMapper;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collectionbase.config.CollectionRedisKey;
import cn.caijiajia.collectionbase.enums.SupplierConnectRateRedisSuffix;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 供应商连接率统计
 */
@Slf4j
@Component
public class SupplierConnectRateService {

    @Resource
    private Configs configs;

    @Resource
    private DistributedLock distributedLock;

    @Resource(name = "amqueHistory")
    private RedisClient redisClient;

    @Resource
    private VosCallHistoryMapper vosCallHistoryMapper;
    @Resource
    private CallassistFeignClient callassistFeignClient;

    private static final String DISTRIBUTE_LOCK_CONSTANT = "collection:supplierConnectRate:clear:job:lock";

    /**
     * 供应商连接率统计
     */
    public void execute() {
        //获取简易配置项中汇总的配置
        Map<String, List<String>> supplierConnectRateJobSumTime = configs.getSupplierConnectRateJobSumTime();
        if(CollectionUtils.isEmpty(supplierConnectRateJobSumTime)){
            log.warn("没有配置供应商连接率统计的汇总时间");
            return;
        }
        log.info("supplierConnectRateJobSumTime:" + supplierConnectRateJobSumTime);
        //redis锁保证当前执行时间段内只有一个线程执行
        distributedLock.lock(DISTRIBUTE_LOCK_CONSTANT);
        try {
            //判断当前执行的时间是否在配置的时间段内
            Date now = new Date();
            supplierConnectRateJobSumTime.forEach((k,v)->{
                if(CollectionUtils.isEmpty(v) || v.size() != 2){
                    //时间段设置不对，跳过
                    return;
                }
                String hourAndMin = DateUtils.convert2Str(now, "HHmm");
                String startHour = v.get(0).replace(":", "");
                if(hourAndMin.compareTo(startHour) > 0){
                    //是的话，先执行callassist的接口获取数据，数据结构为list<data> data:{supplier,phoneCircuitPrefix}
                    QueryCircuitConfResp circuitResp = callassistFeignClient.getCircuitList(QueryCircuitConfReq.builder().status("ENABLED").bizCodes(Lists.newArrayList("postLoan")).build());
                    if(circuitResp == null){
                        log.warn("callassist is null, time:{}", v);
                        return;
                    }
                    log.info("callassist list:{}", JSON.toJSONString(circuitResp));
                    String[] firstSplit = v.get(0).split(":");
                    int firstHour = Integer.parseInt(firstSplit[0]);
                    int firstMinute = Integer.parseInt(firstSplit[1]);
                    String[] secondSplit = v.get(1).split(":");
                    int secondHour = Integer.parseInt(secondSplit[0]);
                    int secondMinute = Integer.parseInt(secondSplit[1]);
                    //把时间区间变成当天的时间
                    Date startDate = DateUtils.specifyDate(now, firstHour, firstMinute, 0);
                    Date endDate = DateUtils.specifyDate(now, secondHour, secondMinute, 0);
                    List<PhoneCircuitConfVo> list = circuitResp.getData();
                    List<SupplierConnectRateDto> dtoConnectRateDtoList =  list.parallelStream().map(phoneCircuitConfVo -> {
                        SupplierConnectRateQuery supplierConnectRateQuery = new SupplierConnectRateQuery();
                        supplierConnectRateQuery.setStartDate(startDate);
                        supplierConnectRateQuery.setEndDate(endDate);
                        supplierConnectRateQuery.setPhoneCircuitPrefix(phoneCircuitConfVo.getPhoneCircuitPrefix());
                        supplierConnectRateQuery.setSupplier(phoneCircuitConfVo.getSupplier());
                        //然后根据返回的值，去vos_call_history表中获取连接率
                         return vosCallHistoryMapper.getSupplierConnectRate(supplierConnectRateQuery);
                    })
                    .filter(Objects::nonNull).collect(Collectors.toList());
                    //然后把结果添加到redis中
                    if(CollectionUtils.isEmpty(dtoConnectRateDtoList)){
                        log.warn("dtoConnectRateDtoList is null, time:{}", v);
                        return;
                    }
                    log.info("dtoConnectRateDtoList:" + JSON.toJSONString(dtoConnectRateDtoList));
                    //然后再判断k是否再简易配置项中
                    SupplierConnectRateRedisSuffix redisSuffix = SupplierConnectRateRedisSuffix.findByType(k);
                    if(redisSuffix == null){
                        log.warn("redisSuffix is null, sumTimeKey:{}", k);
                        return;
                    }
                    String redisKey = CollectionRedisKey.SupplierConnectRate.REDIS_KEY_PREFIX + redisSuffix.getType();
                    //redisKey的过期时间为当天23点
                    Long timeDifference = DateUtils.getTimeDifference(now, DateUtils.specifyDate(now, 23, 0, 0));
                    redisClient.getRedisOps().opsForValue().set(redisKey, JSON.toJSONString(dtoConnectRateDtoList), timeDifference, TimeUnit.MILLISECONDS);
                }
                //不是直接结束
            });
        } catch (Exception e){
            log.error("SupplierConnectRateService is fail",e);
        } finally {
            distributedLock.unlock(DISTRIBUTE_LOCK_CONSTANT);
        }
    }


}
