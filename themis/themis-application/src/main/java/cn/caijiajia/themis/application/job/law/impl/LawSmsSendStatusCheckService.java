package cn.caijiajia.themis.application.job.law.impl;

import cn.caijiajia.redis.client.IRedisClient;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.caijiajia.smsgateway.constant.SmsRecordInfo;
import cn.caijiajia.smsgateway.constant.SmsSendStatusEnum;
import cn.caijiajia.smsgateway.feignclient.SmsgatewayFeignClient;
import cn.caijiajia.smsgateway.req.SmsRecordQueryReq;
import cn.caijiajia.smsgateway.resp.SmsRecordQueryResp;
import cn.caijiajia.themis.application.manager.law.LawCaseTurnManager;
import cn.caijiajia.themis.domain.config.SmsSendConfig;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.SmsRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * The type Law sms send status check service.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /10/11
 */
@Slf4j
@Service
public class LawSmsSendStatusCheckService {
    @Resource
    private SmsRecordDAO smsRecordDAO;
    @Resource
    private Configs configs;
    @Autowired
    private SmsgatewayFeignClient smsgatewayFeignClient;
    @Resource
    private LawCaseInfoDAO lawCaseInfoDAO;
    @Resource
    private AssetCaseInfoDAO assetCaseInfoDAO;
    @Resource
    private LawCaseTurnManager lawCaseTurnManager;
    @Resource(name = "stringStringRedis")
    private IRedisClient<String, String> stringStringRedisClient;

    /**
     * Run.
     *
     * @param shardingContext the sharding context
     */
    public void run(ShardingContext shardingContext) {
        // 获取短信记录
        SmsSendConfig smsSendConfig = configs.getSmsSendConfig();
        List<SmsRecord> smsRecordSharding = smsRecordDAO.getSimpleSmsRecordSharding(shardingContext.getShardingTotal(),
                shardingContext.getShardingItem(),
                SmsStatus.SENDING.getCode(),
                smsSendConfig.getCheckLimit());
        if (CollectionUtils.isEmpty(smsRecordSharding)) {
            log.debug("无处理记录");
            return;
        }
        for (SmsRecord smsRecord : smsRecordSharding) {
            try {
                // 校验短信
                this.checkSmsAndUpdateCase(smsRecord);
            } catch (Exception e) {
                log.error("check sms error,orderNo:{}", smsRecord.getOrderNo(), e);
            }
        }
    }

    /**
     * 校验sms、并且更新案件
     *
     * @param smsRecord 短信
     */
    private void checkSmsAndUpdateCase(SmsRecord smsRecord) {
        String orderNo = smsRecord.getOrderNo();
        // 更新短信状态
        SmsRecord updateSmsRecord = this.updateSmsStatus(smsRecord);
        if (StringUtils.isNotBlank(updateSmsRecord.getSmsStatus())) {
            // 短信记录更新
            smsRecordDAO.updateByPrimaryKeySelective(updateSmsRecord);
        }
        String smsStatus = updateSmsRecord.getSmsStatus();
        // 短信发送成功
        if (!SmsStatus.SUCCESS.name().equals(smsStatus)) {
            log.warn("not suc,orderNo:{},smsStatus:{}", orderNo, smsStatus);
            return;
        }
        String smsTypeStr = smsRecord.getSmsType();
        SmsType smsType = SmsType.getByCode(smsTypeStr);
        if (smsType == null) {
            log.warn("unknown sms type,orderNo:{},smsTypeStr:{}", orderNo, smsTypeStr);
            return;
        }
        // 业务类型
        String businessType = smsRecord.getBusinessType();
        if (BusinessType.ASSET.getCode().equals(businessType)) {
            this.assetSmsSendSuc(smsType, orderNo);
            return;
        }
        this.lawSmsSendSuc(smsType, orderNo);
    }

    /**
     * 法诉短信发送成功
     *
     * @param smsType 短信类型
     * @param orderNo 订单号
     */
    private void lawSmsSendSuc(SmsType smsType, String orderNo) {
        LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
        String sourceLawCaseStatus;
        String targetLawCaseStatus;
        boolean recycleEliminate = false;
        Object recycleEliminateRealName = null;
        LawCaseInfo lawCaseInfo = null;
        switch (smsType) {
            case SELL:
                sourceLawCaseStatus = LawCaseStatus.TO_SEND_TRANSFER_MSG.getCode();
                targetLawCaseStatus = LawCaseStatus.ENTRUSTED.getCode();
                break;
            case BUY_BACK:
                sourceLawCaseStatus = LawCaseStatus.TO_SEND_BUY_BACK_MSG.getCode();
                targetLawCaseStatus = LawCaseStatus.RECYCLE.getCode();
                // 是否回收时，勾选需要剔除
                recycleEliminateRealName = stringStringRedisClient.getRedisOps().opsForHash().get(RedisCacheConfig.LAW_RECYCLE_ELIMINATE_LIST.getCode(), orderNo);
                recycleEliminate = recycleEliminateRealName != null && StringUtils.isNotBlank(recycleEliminateRealName.toString());
                if (recycleEliminate) {
                    // 剔除
                    targetLawCaseStatus = LawCaseStatus.ELIMINATE.getCode();
                    lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(orderNo);
                }
                updateLawCaseInfo.setBatchNo(StringUtils.EMPTY);
                updateLawCaseInfo.setCompanyCode(StringUtils.EMPTY);
                updateLawCaseInfo.setCompanyShortName(StringUtils.EMPTY);
                updateLawCaseInfo.setCaseProgress(StringUtils.EMPTY);
                break;
            default:
                log.warn("sms type skip,orderNo:{}", orderNo);
                return;
        }
        // 案件更新
        updateLawCaseInfo.setCaseStatus(targetLawCaseStatus);
        LawCaseInfoExample lawCaseInfoExample = new LawCaseInfoExample();
        lawCaseInfoExample.createCriteria()
                .andOrderNoEqualTo(orderNo)
                .andCaseStatusEqualTo(sourceLawCaseStatus);
        int row = lawCaseInfoDAO.updateByExampleSelective(updateLawCaseInfo, lawCaseInfoExample);
        if (row == 0) {
            log.error("update suc,orderNo:{},row:{},smsType:{}", orderNo, row, smsType);
            return;
        }
        // 是否回收时，勾选需要剔除
        if (recycleEliminate) {
            // 生成剔除流水
            LawCaseTurnRecord lawCaseTurnRecord = LawCaseTurnManager.getLawCaseTurnRecord(lawCaseInfo, LawCaseTurnType.TURN_OUT, LawCaseTurnAction.ELIMINATE, recycleEliminateRealName.toString());
            lawCaseTurnManager.insertCaseTurnRecordSync(lawCaseTurnRecord);
            // 清除缓存
            stringStringRedisClient.getRedisOps().opsForHash().delete(RedisCacheConfig.LAW_RECYCLE_ELIMINATE_LIST.getCode(), orderNo);
            log.debug("update eliminate suc,orderNo:{},row:{},smsType:{}", orderNo, row, smsType);
            return;
        }
        log.debug("update suc,orderNo:{},row:{},smsType:{}", orderNo, row, smsType);
    }

    /**
     * 资处短信发送成功
     *
     * @param smsType 短信类型
     * @param orderNo 订单号
     */
    private void assetSmsSendSuc(SmsType smsType, String orderNo) {
        // 案件更新
        AssetCaseInfo updateAssetCaseInfo = new AssetCaseInfo();
        updateAssetCaseInfo.setCaseStatus(AssetCaseStatus.SOLD.getCode());
        // 条件
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        assetCaseInfoExample.createCriteria()
                .andOrderNoEqualTo(orderNo)
                .andCaseStatusEqualTo(AssetCaseStatus.TO_SEND_TRANSFER_MSG.getCode());
        int row = assetCaseInfoDAO.updateByExampleSelective(updateAssetCaseInfo, assetCaseInfoExample);
        log.debug("update suc,orderNo:{},row:{},smsType:{}", orderNo, row, smsType);
    }

    /**
     * Update sms status sms record.
     *
     * @param smsRecord the sms record
     * @return the sms record
     */
    public SmsRecord updateSmsStatus(SmsRecord smsRecord) {
        SmsRecord updateSmsRecord = new SmsRecord();
        updateSmsRecord.setId(smsRecord.getId());
        // 短信发送成功
        SmsSendConfig smsSendConfig = configs.getSmsSendConfig();
        Date currentTime = new Date();
        Date currentSubOneDayTime = DateUtils.addDays(currentTime, -1);
        Date smsStatusCheckMinTime = DateUtils.addMinutes(currentTime, smsSendConfig.getSmsStatusCheckInterval() * (-1));
        // 当前时间之前一天的记录 pageIndex，pageSize，startDate，endDate 这四个参数必填否则返回空
        SmsRecordQueryReq smsRecordQueryReq = SmsRecordQueryReq.builder()
                .bizId(smsRecord.getBizNo())
                .pageIndex(0)
                .pageSize(1)
                .startDate(currentSubOneDayTime)
                .endDate(currentTime)
                .build();
        // 查询短信
        SmsRecordQueryResp smsRecordQueryResp = smsgatewayFeignClient.querySmsWithCallBack(smsRecordQueryReq);
        log.debug("smsRecordQueryReq{},SmsRecordQueryResp{}", smsRecordQueryReq, smsRecordQueryResp);
        if (Objects.isNull(smsRecordQueryResp)) {
            log.debug("短信回调结果为null");
            return updateSmsRecord;
        }
        List<SmsRecordInfo> smsRecordInfoList = smsRecordQueryResp.getSmsRecordInfoList();

        // 若超过指定时间仍无回调结果则置为失败
        if (CollectionUtils.isEmpty(smsRecordInfoList)
                && smsStatusCheckMinTime.after(smsRecord.getCreatedAt())) {
            log.debug("短信回调结果为空超过回调时间smsStatusCheckMinTime{} smsRecordCreatedAt{}", smsStatusCheckMinTime, smsRecord.getCreatedAt());
            updateSmsRecord.setSmsStatus(SmsStatus.FAIL.name());
            updateSmsRecord.setSendMessage("查询结果超时");
            return updateSmsRecord;
        }

        if (CollectionUtils.isNotEmpty(smsRecordInfoList)) {
            log.debug("短信回调结果{}", smsRecordInfoList);
            SmsRecordInfo smsRecordInfo = smsRecordInfoList.get(0);
            String smsStatus;
            if (checkSmsSendSuccess(smsRecordInfo)) {
                smsStatus = SmsStatus.SUCCESS.name();
            } else {
                smsStatus = SmsStatus.FAIL.name();
            }
            updateSmsRecord.setSmsStatus(smsStatus);
            updateSmsRecord.setSendMessage(smsRecordInfo.getStatusMsg());
            updateSmsRecord.setSmsContent(smsRecordInfo.getContent());
        }
        return updateSmsRecord;
    }

    /**
     * 判断是否发送成功
     * SERVICE_ERROR,SERVICE_NO_RESULT算失败
     *
     * @param smsRecordInfo the sms record info
     * @return the boolean
     */
    public boolean checkSmsSendSuccess(SmsRecordInfo smsRecordInfo) {
        String statusCode = smsRecordInfo.getStatusCode();
        if (SmsSendStatusEnum.SERVICE_ERROR.getCode().equals(statusCode)
                || SmsSendStatusEnum.SERVICE_NO_RESULT.getCode().equals(statusCode)) {
            return false;
        }
        return true;
    }
}
