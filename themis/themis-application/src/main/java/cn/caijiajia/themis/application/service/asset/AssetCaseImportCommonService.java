package cn.caijiajia.themis.application.service.asset;

import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.IRedisClient;
import cn.caijiajia.themis.application.utils.OldDateUtil;
import cn.caijiajia.themis.domain.asset.AssetCaseCheckBo;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.constant.RedisCacheKey;
import cn.caijiajia.themis.domain.enums.AssetCaseStatus;
import cn.caijiajia.themis.domain.enums.AssetImportType;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 资处案件数据导入基础服务
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class AssetCaseImportCommonService {
    @Resource(name = "stringObjectRedis")
    private IRedisClient<String, String> stringObjectRedisClient;

    /**
     * 校验案件状态是否允许更新
     * @param assetCaseCheckBo assetCaseCheckBo
     */
    public void checkAssetCaseStatus(AssetCaseCheckBo assetCaseCheckBo){
        String orderNo = assetCaseCheckBo.getOrderNo();
        String dpUid = assetCaseCheckBo.getDpUid();
        String dbUid = assetCaseCheckBo.getDbUid();
        String dbBatchNo = assetCaseCheckBo.getDbBatchNo();
        String dpBatchNo = assetCaseCheckBo.getDpBatchNo();
        String caseStatus = assetCaseCheckBo.getCaseStatus();
        String importCode = assetCaseCheckBo.getImportCode();
        Map<String, String> fieldMap = assetCaseCheckBo.getFieldMap();
        // 是否非剔除
        if(!AssetCaseStatus.ELIMINATE.getCode().equals(caseStatus)){
            if (!dbUid.equals(dpUid)) {
                String warnMsg = String.format("asset caseData uid different ,orderNo:%s, dpUid:%s, dbUid:%s, importCode:%s, caseStatus:%s", orderNo, dpUid, dbUid, importCode, caseStatus);
                log.warn(warnMsg);
                // 日志告警
                Map<String, Object> jsonMap = new HashMap<>();
                jsonMap.put("fieldMap", fieldMap);
                MetricsLogger.logJson(Constants.THEMIS_ASSET_CASE_INFO_UID_NO_MATCH_KEY, jsonMap);
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), warnMsg);
            }
        }
        //状态为已封包的特殊处理，对应案件导入的数据
        if(AssetCaseStatus.PACKET.getCode().equals(caseStatus)){
            if(AssetImportType.ASSET_CASE_INFO_IMPORT.getCode().equals(importCode) || AssetImportType.ASSET_REPAY_INFO_IMPORT.getCode().equals(importCode)){
                String warnMsg = String.format("asset caseData packet update fail ,importCode:%s,orderNo:%s,caseStatus:%s, dpBatchNo:%s", importCode, orderNo, caseStatus, dpBatchNo);
                //要还要判断uid和dbUid一致，batchNO要一致
                if(StringUtils.isEmpty(dpBatchNo) || !dpBatchNo.equals(dbBatchNo)){
                    log.warn(warnMsg);
                    // 日志告警
                    Map<String, Object> jsonMap = new HashMap<>();
                    jsonMap.put("fieldMap", fieldMap);
                    MetricsLogger.logJson(Constants.THEMIS_ASSET_CASE_BREAK_KEY, jsonMap);
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), warnMsg);
                }
                return;
            }
        }

        //状态为待发送债转短信，已出让时，只有证据材料才能更新
        String warnMsg = String.format("asset caseData break ,importCode:%s,orderNo:%s,caseStatus:%s", importCode, orderNo, caseStatus);
        ArrayList<String> list = Lists.newArrayList(AssetCaseStatus.SOLD.getCode(), AssetCaseStatus.TO_SEND_TRANSFER_MSG.getCode(), AssetCaseStatus.PACKET.getCode());
        if(list.contains(caseStatus)){
            if(!AssetImportType.ASSET_EVIDENCE_INFO_IMPORT.getCode().equals(importCode)){
                log.warn(warnMsg);
                // 日志告警
                Map<String, Object> jsonMap = new HashMap<>();
                jsonMap.put("fieldMap", fieldMap);
                MetricsLogger.logJson(Constants.THEMIS_ASSET_CASE_BREAK_KEY, jsonMap);
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), warnMsg);
            }
        }
        //状态为已结清，封包审批中，出让审批中
        ArrayList<String> caseStatusList = Lists.newArrayList(AssetCaseStatus.SQUARE.getCode(), AssetCaseStatus.PACKET_APPLYING.getCode(), AssetCaseStatus.SOLD_APPLYING.getCode());
        if(caseStatusList.contains(caseStatus)){
            log.warn(warnMsg);
            // 日志告警
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("fieldMap", fieldMap);
            MetricsLogger.logJson(Constants.THEMIS_ASSET_CASE_BREAK_KEY, jsonMap);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), warnMsg);
        }
    }

    /**
     * 保存今日存在的dpBatchNo
     *
     * @param dpBatchNos dpBatchNos
     */
    public void saveTodayDpBatchNo(Set<String> dpBatchNos) {
        try {
            if (CollectionUtils.isEmpty(dpBatchNos)) {
                // 空
                return;
            }
            // 追加写入缓存
            String redisKey = RedisCacheKey.THEMIS_ASSET_DP_BATCH_NO_LIST;
            stringObjectRedisClient.getRedisOps().opsForSet().add(redisKey, dpBatchNos.toArray(new String[0]));
            log.info("update redis data suc,dpBatchNos:{}", dpBatchNos);
            // 设置当日有效
            stringObjectRedisClient.getRedisOps().expire(redisKey, OldDateUtil.remainderTodayTime(new Date()), TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            // 异常
            log.error("update redis data error,dpBatchNos:{}", dpBatchNos, e);
        }
    }

    /**
     * 获取今日存在的dpBatchNo
     */
    public Set<String> getTodayDpBatchNo() {
        // 从缓存读取
        return stringObjectRedisClient.getRedisOps().opsForSet().members(RedisCacheKey.THEMIS_ASSET_DP_BATCH_NO_LIST);
    }
}
