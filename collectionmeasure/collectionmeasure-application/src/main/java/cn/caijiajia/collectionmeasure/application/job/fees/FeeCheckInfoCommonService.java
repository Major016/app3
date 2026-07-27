package cn.caijiajia.collectionmeasure.application.job.fees;

import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.application.utils.JsonUtil;
import cn.caijiajia.collectionmeasure.domain.enums.RedisCacheKey;
import cn.caijiajia.collectionmeasure.dto.vo.FeeTypeInfoVo;
import cn.caijiajia.collectionmeasure.infrastructure.dao.CheckInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeePriceDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeeSupplierBasicInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeeTypeInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.*;
import cn.caijiajia.redis.client.IRedisClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
public class FeeCheckInfoCommonService {
    @Resource
    private FeeTypeInfoDAO feeTypeInfoDAO;
    @Resource(name = "stringObjectRedis")
    private IRedisClient<String, FeeTypeInfo> stringObjectRedisClient;
    @Resource(name = "stringStringRedis")
    private IRedisClient<String, String> stringStringRedisClient;
    @Resource
    private FeeSupplierBasicInfoDAO supplierBasicInfoDAO;
    @Resource
    private FeePriceDAO priceDAO;
    @Resource
    private CheckInfoDAO checkInfoDAO;

    /**
     * 根据供应商名称、费用类型名称，查询费用类型Code
     *
     * @param supplierName 供应商名称
     * @param feeName      费用类型名称
     * @return String 费用类型Code
     */
    public String queryFeeCodeByName(String supplierName, String feeName) {
        FeeTypeInfo feeTypeInfo = this.queryFeeTypeInfoBySupplierAndFeeNameCache(supplierName, feeName);
        if (feeTypeInfo == null) {
            return null;
        }
        return feeTypeInfo.getFeeCode();
    }

    /**
     * 根据供应商名称、费用类型名称，查询费用类型
     *
     * @param supplierName 供应商名称
     * @param feeName      费用类型名称
     * @return FeeTypeInfo
     */
    public FeeTypeInfo queryFeeTypeInfoBySupplierAndFeeNameCache(String supplierName, String feeName) {
        // 缓存key
        String key = RedisCacheKey.FEE_TYPE_INFO.getCode() + supplierName + feeName;
        // 读取缓存
        FeeTypeInfo feeTypeInfo = null;
        try {
            feeTypeInfo = stringObjectRedisClient.getRedisOps().opsForValue().get(key);
        } catch (Exception e) {
            // 确保缓存读取失败，可自修复
            log.warn("redis cache mismatch,supplierName:{},feeName:{}", supplierName, feeName, e);
        }
        if (feeTypeInfo != null) {
            log.debug("cache hit,key:{},value:{}", key, JsonUtil.writeValueAsString(feeTypeInfo));
            return feeTypeInfo;
        }
        // 获取供应商
        FeeSupplierBasicInfo feeSupplierBasicInfo = supplierBasicInfoDAO.selectBySupplierShortName(supplierName);
        if (feeSupplierBasicInfo == null) {
            log.debug("supplier basic is null,supplierName:{},feeName:{}", supplierName, feeName);
            return null;
        }
        String supplierCode = feeSupplierBasicInfo.getSupplierCode();
        // 获取费用类型
        feeTypeInfo = feeTypeInfoDAO.selectByFeeNameAndSupplierCode(feeName, supplierCode);
        if (feeTypeInfo == null) {
            log.debug("fee type info is null,supplierName:{},feeName:{},supplierCode:{}", supplierName, feeName, supplierCode);
            return null;
        }
        stringObjectRedisClient.getRedisOps().opsForValue().set(key, feeTypeInfo, RedisCacheKey.FEE_TYPE_INFO.getExpire(),
                RedisCacheKey.FEE_TYPE_INFO.getTimeUnit());
        log.info("fee type write cache suc,key:{},value:{}", key, JsonUtil.writeValueAsString(feeTypeInfo));
        return feeTypeInfo;
    }

    /**
     * 根据费用编码和业务触发时间获取单价，走缓存
     * @param feeCode      费用编码
     * @param businessTime 业务触发时间
     * @return String 单价
     */
    public String getPrice(String feeCode, Date businessTime){
        String price=null;
        if(StringUtils.isNotBlank(feeCode) && businessTime!=null){
            // 缓存key
            String key = RedisCacheKey.FEE_PRICE_INFO.getCode() + feeCode + DateUtils.convert2Str(businessTime);
            // 读取缓存
            try {
                price = stringStringRedisClient.getRedisOps().opsForValue().get(key);
            } catch (Exception e) {
                // 确保缓存读取失败，可自修复
                log.warn("redis cache mismatch,feeCode:{},businessTime:{}", feeCode, businessTime, e);
            }
            if (StringUtils.isNotEmpty(price)) {
                log.debug("cache hit,key:{},value:{}", key, price);
                return price;
            }
            FeePriceInfoExample example =new FeePriceInfoExample();
            example.createCriteria().andFeeCodeEqualTo(feeCode).andEffectiveTimeLessThanOrEqualTo(businessTime).andInvainTimeGreaterThanOrEqualTo(businessTime);
            log.info("业务发生时间businessTime:{}", JSON.toJSONString(businessTime));
            List<FeePriceInfo> feePriceInfos = priceDAO.selectByExample(example);
            if(CollectionUtils.isNotEmpty(feePriceInfos)){
                price=feePriceInfos.get(0).getPrice();
            }
            if(StringUtils.isEmpty(price)){
                log.debug("price is null,feeCode:{},businessTime:{}", feeCode, businessTime);
                return price;
            }
            stringStringRedisClient.getRedisOps().opsForValue().set(key, price, RedisCacheKey.FEE_PRICE_INFO.getExpire(),
                    RedisCacheKey.FEE_PRICE_INFO.getTimeUnit());
        }
        return price;
    }

    /**
     * 根据bizId、bizScene，查询数据
     *
     * @param bizId    业务唯一Id
     * @param bizScene 业务场景
     * @return FeeCheckInfo
     */
    public FeeCheckInfo checkVosId(String bizId, String bizScene) {
        return checkInfoDAO.selectByBizIdAndBizScene(bizId, bizScene);
    }

    public String checkBatchNo(){
        FeeCheckInfoExample example=new FeeCheckInfoExample();
        example.createCriteria().andCreatedAtGreaterThanOrEqualTo(DateUtils.getTimeAtStartOfDay(new Date()));
        example.setOrderByClause("updated_at desc");
        List<FeeCheckInfo> feeCheckInfos = checkInfoDAO.selectByExample(example);
        String today = DateUtils.convert2Str(new Date(), DateUtils.YMD);
        if(CollectionUtils.isNotEmpty(feeCheckInfos)){
            FeeCheckInfo feeCheckInfo = feeCheckInfos.get(0);
            String batchNo = feeCheckInfo.getBatchNo();
            String substring = batchNo.substring(batchNo.length() - 3);
            int newNo = Integer.parseInt(substring)+1;
            return String.format(today+"%03d", newNo);
        }
        return today+"001";
    }

    /**
     * 根据供应商简称和费用名称删除缓存
     * @param feeCode           费用编码
     */
    public void deleteFeeTypeInRedis(String cacheKey, String feeCode, String supplierShortName, String feeName){
        if(RedisCacheKey.FEE_PRICE_INFO.getCode().equals(cacheKey)){
            //健壮性校验
            if(StringUtils.isEmpty(feeCode)) return;
            // 缓存key 删除单价redis缓存
            String keyPattern = cacheKey + feeCode + "*";
            Set<String> keySet = stringStringRedisClient.keys(keyPattern);
            if(CollectionUtils.isEmpty(keySet)){
                log.info("feeCode:{} no have Redis keys:", feeCode);
                return;
            }
            String[] keys = keySet.toArray(new String[0]);
            stringStringRedisClient.delete(keys);
            log.info("delete redis. keys:" + JSON.toJSONString(keys));
        } else if(RedisCacheKey.FEE_TYPE_INFO.getCode().equals(cacheKey)){
            //健壮性校验
            if(StringUtils.isAllEmpty(supplierShortName, feeName)) return;
            List<FeeTypeInfoVo> feeTypeInfoVos;
            if(StringUtils.isEmpty(feeName)){
                //如果feeName为空，说明是从供应商页面来的，获取供应商下所有费用类型
                feeTypeInfoVos = feeTypeInfoDAO.selectFeeNamesBySupplierNameOrFeeCode(supplierShortName, null);
            } else {
                //这里说明是从费用列表过来的，supplierShortName，feeName都有
                FeeTypeInfoVo vo = new FeeTypeInfoVo();
                vo.setFeeName(feeName);
                vo.setSupplierShortName(supplierShortName);
                feeTypeInfoVos = Lists.newArrayList(vo);
            }
            String[] keys = new String[feeTypeInfoVos.size()];
            for(int i = 0; i < feeTypeInfoVos.size(); i++){
                keys[i] = cacheKey + feeTypeInfoVos.get(i).getSupplierShortName() + feeTypeInfoVos.get(i).getFeeName();
            }
            stringObjectRedisClient.delete(keys);
            log.info("delete redis. keys:" + JSON.toJSONString(keys));
        }

    }
}
