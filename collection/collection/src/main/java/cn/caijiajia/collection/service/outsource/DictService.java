package cn.caijiajia.collection.service.outsource;

import cn.caijiajia.collection.common.constant.outsource.BatchStatusEnum;
import cn.caijiajia.collection.common.constant.outsource.CustomerStatusEnum;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.OutSourceCompany;
import cn.caijiajia.collection.domain.OutSourceCompanyExample;
import cn.caijiajia.collection.mapper.OutSourceCompanyMapper;
import com.alibaba.fastjson.JSON;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DictService {

    @Autowired
    private Configs configs;

    private Cache<String,Object> cache = CacheBuilder.newBuilder()
            .expireAfterWrite(1, TimeUnit.HOURS)
            .build();

    @Autowired
    private OutSourceCompanyMapper outSourceCompanyMapper;

    /**
     * 获得手别管理-客户字段
     */
    public Object getHandCountField() {
        return configs.getOutsourceHandCountField();
    }


    /**
     * 获得手别管理公司映射
     */
    public Object getCompanyDict() {
        // 目前不需要做同步处理
        Object companyCache = null;
        try {
            companyCache = cache.getIfPresent("company");
        } catch (Exception e) {
            log.warn("查询公司映射缓存失败");
        }

        if (companyCache != null) {
            return JSON.parseObject(JSON.toJSONString(companyCache), Map.class);
        }

        OutSourceCompanyExample example = new OutSourceCompanyExample();
        example.createCriteria().andIsDeletedEqualTo("N");
        List<OutSourceCompany> outSourceCompanyList = outSourceCompanyMapper.selectByExample(example);
        Map<Long, String> map = outSourceCompanyList.stream().collect(Collectors.toMap(OutSourceCompany::getUnitId, OutSourceCompany::getUnitName));
        cache.put("company", map);

        return map;
    }

    /**
     * 客户状态字典
     */
    public Object getCustomerStatusDict() {
        Object customerStatusCache = null;
        try {
            customerStatusCache = cache.getIfPresent("customer_status");
        } catch (Exception e) {
            log.warn("查询客户状态映射缓存失败");
        }

        if (customerStatusCache != null) {
            return JSON.parseObject(JSON.toJSONString(customerStatusCache), Map.class);
        }

        Map<String, String> map = EnumUtils.getEnumList(CustomerStatusEnum.class).stream()
                .collect(Collectors.toMap(CustomerStatusEnum::getValue, CustomerStatusEnum::getLabel));
        cache.put("customer_status", map);

        return map;
    }

    /**
     * 客户状态字典
     */
    public Object getBatchStatusDict() {
        Object customerStatusCache = null;
        try {
            customerStatusCache = cache.getIfPresent("batch_status");
        } catch (Exception e) {
            log.warn("查询批次状态映射缓存失败");
        }

        if (customerStatusCache != null) {
            return JSON.parseObject(JSON.toJSONString(customerStatusCache), Map.class);
        }

        Map<String, String> map = EnumUtils.getEnumList(BatchStatusEnum.class).stream()
                .collect(Collectors.toMap(BatchStatusEnum::getValue, BatchStatusEnum::getLabel));
        cache.put("batch_status", map);

        return map;
    }
}
