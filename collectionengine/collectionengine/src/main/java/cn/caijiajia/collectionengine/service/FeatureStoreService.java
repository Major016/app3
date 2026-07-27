package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.bo.CaseDecisionOfflineTagConfigBo;
import cn.caijiajia.collectionengine.common.constant.Constants;
import cn.caijiajia.collectionengine.enums.FeatureTagOnlineStatus;
import cn.caijiajia.collectionengine.util.DateUtils;
import cn.caijiajia.featurestore.common.req.query.feature.FeatureListQuery;
import cn.caijiajia.featurestore.common.resp.ResultDto;
import cn.caijiajia.featurestore.common.resp.monitor.FeatureMonitorRecord;
import cn.caijiajia.featurestore.feignclient.FeatureStoreFeignClient;
import cn.caijiajia.magicquery.constant.CallerStatusEnum;
import cn.caijiajia.magicquery.constant.CallerTypeEnum;
import cn.caijiajia.magicquery.pojo.CallerInfoReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureResultResp;
import cn.caijiajia.magicquery.service.FeatureIdTypeService;
import cn.caijiajia.magicquery.service.FeatureQueryApiService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 特征平台
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class FeatureStoreService {
    @Resource
    private FeatureQueryApiService featureQueryApiService;
    @Resource
    private FeatureIdTypeService featureIdTypeService;
    @Resource
    private FeatureStoreFeignClient featureStoreFeignClient;

    /**
     * 获取未完成的离线特征
     *
     * @param caseDecisionOfflineTagConfigBoList 特征
     * @return List<String>
     */
    public List<String> getOfflineFeatureTagNotReadyKey(List<CaseDecisionOfflineTagConfigBo> caseDecisionOfflineTagConfigBoList) {
        // 无特征
        if (CollectionUtils.isEmpty(caseDecisionOfflineTagConfigBoList)) {
            // 默认已就绪
            return Collections.emptyList();
        }
        // key=特征key，value=配置
        Map<String, CaseDecisionOfflineTagConfigBo> keyAndConfigMap = caseDecisionOfflineTagConfigBoList.stream()
                .collect(Collectors.toMap(CaseDecisionOfflineTagConfigBo::getKey, item -> item,
                        (k1, k2) -> k2));
        List<String> keys = new ArrayList<>(keyAndConfigMap.keySet());
        // 获取特征平台同步信息
        List<FeatureMonitorRecord> featureMonitorRecordList = this.getOfflineFeatureSyncInfo(keys);
        if (CollectionUtils.isEmpty(featureMonitorRecordList)) {
            // 全部未完成
            return keys;
        }
        // key=特征key，value=同步信息
        Map<String, FeatureMonitorRecord> keyAndSyncInfoMap = featureMonitorRecordList.stream()
                .collect(Collectors.toMap(FeatureMonitorRecord::getFeatureKey, item -> item,
                        (k1, k2) -> k2));
        // 当前日期
        LocalDate now = LocalDate.now();
        // 过滤掉已完成的key
        return keys.stream()
                .filter(key -> !this.isFeatureTagReady(keyAndConfigMap.get(key), keyAndSyncInfoMap.get(key), now))
                .collect(Collectors.toList());
    }

    /**
     * 是否离线特征已完成
     *
     * @param caseDecisionOfflineTagConfigBo 配置
     * @param featureMonitorRecord           离线特征同步信息
     * @param now                            当前日期
     * @return boolean true 已完成 false 未完成
     */
    private boolean isFeatureTagReady(CaseDecisionOfflineTagConfigBo caseDecisionOfflineTagConfigBo,
                                      FeatureMonitorRecord featureMonitorRecord,
                                      LocalDate now) {
        // 配置
        if (caseDecisionOfflineTagConfigBo == null) {
            return true;
        }
        // 同步信息
        if (featureMonitorRecord == null) {
            return false;
        }
        // 特征是否非上线状态：如果是，则忽略依赖
        String onlineStatus = featureMonitorRecord.getOnlineStatus();
        if (!FeatureTagOnlineStatus.ONLINE.getCode().equals(onlineStatus)) {
            log.debug("not online,key:{},onlineStatus:{}", caseDecisionOfflineTagConfigBo.getKey(), onlineStatus);
            return true;
        }
        // 最近同步日期，等同于DP的ds，即数据所属业务日期
        String bizDateStr = featureMonitorRecord.getBizDate();
        if (StringUtils.isBlank(bizDateStr)) {
            return false;
        }
        // 最近同步日期
        LocalDate bizDate = LocalDate.parse(bizDateStr, DateTimeFormatter.ofPattern(DateUtils.YMD));
        // 计算依赖的业务日期
        Integer dependency = caseDecisionOfflineTagConfigBo.getDependency();
        LocalDate dependencyDate = now.minusDays(dependency);
        // 判断是否已完成: bizDate >= dependencyDate
        return !bizDate.isBefore(dependencyDate);
    }

    /**
     * 获取离线特征同步状态
     *
     * @param featureKeySet 特征key
     * @return List<FeatureMonitorRecord>
     */
    public List<FeatureMonitorRecord> getOfflineFeatureSyncInfo(List<String> featureKeySet) {
        // 拆分查询
        List<List<String>> pages = Lists.partition(featureKeySet, 20);
        // 结果
        List<FeatureMonitorRecord> featureMonitorRecordList = new ArrayList<>(featureKeySet.size());
        // 遍历查询
        FeatureListQuery featureListQuery = new FeatureListQuery();
        pages.forEach(page -> {
            // 组装查询
            featureListQuery.setFeatureKeys(new HashSet<>(page));
            ResultDto<List<FeatureMonitorRecord>> resultDto = null;
            try {
                resultDto = featureStoreFeignClient.offlineFeatureSyncInfo(featureListQuery);
            } catch (Exception e) {
                log.error("offlineFeatureSyncInfo error,featureListQuery:{}", featureListQuery, e);
            }
            if (resultDto == null || CollectionUtils.isEmpty(resultDto.getData())) {
                return;
            }
            featureMonitorRecordList.addAll(resultDto.getData());
        });
        return featureMonitorRecordList;
    }

    /**
     * 获取特征值
     *
     * @param key        key
     * @param identifier identifier
     * @param idType     idType
     * @return Map<String, String>
     * @see FeatureStoreService#fetchFeatureValues(String, List, Map)
     */
    public Map<String, String> fetchFeatureValues(String key, String identifier, String idType) {
        // 新版本
        // 流水号
        String bizSerial = UUID.randomUUID().toString();
        // 特征key
        List<String> keys = Lists.newArrayList(key.split(Constants.COMMA_EN));
        // 参数
        Map<String, Object> params = new HashMap<>();
        params.put(featureIdTypeService.valueOf(idType).getObtainField(), identifier);
        // 获取魔方、特征值
        return this.fetchFeatureValues(bizSerial, keys, params);
    }

    /**
     * 获取输入项
     *
     * @param bizSerial bizSerial
     * @param keys      key
     * @param params    params
     * @return Map<String, String>
     */
    public Map<String, String> fetchFeatureValues(String bizSerial, List<String> keys, Map<String, Object> params) {
        // 组装调用者信息
        CallerInfoReq callerInfoReq = this.assembleSystemNormalRun();
        // 组装请求信息
        FetchFeatureReq req = FetchFeatureReq.builder()
                .callerInfo(callerInfoReq)
                .bizSerial(bizSerial)
                .featureKeyList(keys)
                .param(params)
                .build();
        // 调用
        return this.fetchFeatureValues(req);
    }

    /**
     * 获取输入项
     *
     * @param req req
     * @return Map<String, String>
     */
    private Map<String, String> fetchFeatureValues(FetchFeatureReq req) {
        // 特征Key
        List<String> keys = req.getFeatureKeyList();
        // 参数
        Map<String, Object> params = req.getParam();
        // 结果
        Map<String, FetchFeatureResultResp> result;
        try {
            // 调用特征获取
            result = featureQueryApiService.fetchFeatureValues(req);
        } catch (Exception e) {
            log.error("fetchFeatureValues error,keys:{},params:{}", keys, params, e);
            return new HashMap<>(0);
        }
        if (result == null) {
            log.error("fetchFeatureValues error,keys:{},params:{}", keys, params);
            return new HashMap<>(0);
        }
        Map<String, String> values = new HashMap<>(keys.size());
        // 遍历key，获取值
        result.forEach((key, fetchFeatureResultResp) -> {
            // 是否成功
            if (fetchFeatureResultResp.isSuccessInclude21000()) {
                Object value = fetchFeatureResultResp.getResult();
                values.put(key, value == null ? StringUtils.EMPTY : value.toString());
            }
        });
        return values;
    }

    /**
     * 组装系统、正常运行调用信息
     *
     * @return CallerInfoReq
     */
    private CallerInfoReq assembleSystemNormalRun() {
        return CallerInfoReq.builder()
                .callerType(CallerTypeEnum.SYSTEM)
                .callerStatus(CallerStatusEnum.NORMAL_RUN)
                .build();
    }

}
