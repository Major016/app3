package cn.caijiajia.themis.application.service.asset;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.converter.sms.SmsRecordConverter;
import cn.caijiajia.themis.application.manager.asset.AssetBatchAuthManager;
import cn.caijiajia.themis.application.manager.sms.SmsManger;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.TimeCostUtils;
import cn.caijiajia.themis.domain.config.SmsTemplateConfig;
import cn.caijiajia.themis.domain.constant.ThreadPoolConstants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.asset.AssetCaseInfoQueryReq;
import cn.caijiajia.themis.dto.req.asset.AssetCaseSendSmsReq;
import cn.caijiajia.themis.dto.req.asset.AssetOrderNoReq;
import cn.caijiajia.themis.dto.resp.asset.AssetSendMultipleCaseSmsCountResp;
import cn.caijiajia.themis.dto.vo.law.SmsTemplateVO;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetBatchInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.SmsRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import cn.hutool.core.util.IdUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 资处短信
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class AssetSmsService {
    @Resource
    private AssetBatchInfoDAO assetBatchInfoDAO;
    @Resource
    private AssetCaseInfoDAO assetCaseInfoDAO;
    @Resource
    private SmsRecordDAO smsRecordDAO;
    @Resource
    private SmsManger smsManger;
    @Resource
    private AssetBatchAuthManager assetBatchAuthManager;
    @Resource
    private AssetCaseInfoService assetCaseInfoService;
    @Resource
    private SmsRecordConverter smsRecordConverter;
    @Resource
    private Configs configs;
    @Resource(name = ThreadPoolConstants.THEMIS_ASSET_CORE_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolAssetCoreTaskExecutor;

    /**
     * 批次模板查询
     *
     * @param batchNo 批次号
     * @return List<SmsTemplateVO>
     */
    public List<SmsTemplateVO> getSmsTemplateByBatchNo(String batchNo) {
        // 批次
        AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectByBatchNo(batchNo);
        if (assetBatchInfo == null) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        // 根据债转主体、批次状态获取短信模板配置
        List<SmsTemplateConfig> smsTemplateConfigs = smsManger.getSmsTemplateConfigs(assetBatchInfo.getTransferSubject(), assetBatchInfo.getBatchStatus());
        if (CollectionUtils.isEmpty(smsTemplateConfigs)) {
            throw new CjjClientException(ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getCode(), ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getMsg());
        }
        // 转换
        return smsRecordConverter.toSmsTemplateVO(smsTemplateConfigs);
    }

    /**
     * 根据案件号获取短信模板数据
     *
     * @param orderNo 订单号
     * @return SmsTemplateVO
     */
    public SmsTemplateVO getSmsTemplateByOrderNo(String orderNo) {
        // 案件
        AssetCaseInfo assetCaseInfo = assetCaseInfoDAO.selectByOrderNo(orderNo);
        if (assetCaseInfo == null) {
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        // 短信模板获取
        SmsTemplateConfig smsTemplateConfig = smsManger.getSmsTemplateByCase(assetCaseInfo.getCaseStatus(), assetCaseInfo.getSubMai(), assetCaseInfo.getGuaCmp());
        // 模板
        SmsTemplateVO smsTemplateVO = new SmsTemplateVO();
        smsTemplateVO.setTemplateCode(smsTemplateConfig.getTemplateCode());
        smsTemplateVO.setTemplateName(smsTemplateConfig.getTemplateName());
        return smsTemplateVO;
    }

    /**
     * 批次发送短信
     *
     * @param batchNo 批次号
     */
    public void sendBatchSms(String batchNo) {
        // 校验
        AssetBatchInfo assetBatchInfo = this.checkBeforeSendBatchSms(batchNo);
        // 发送
        this.sendBatchTransferSms(assetBatchInfo);
    }

    /**
     * 发送批次债转短信-校验
     *
     * @param batchNo 批次号
     * @return AssetBatchInfo
     */
    private AssetBatchInfo checkBeforeSendBatchSms(String batchNo) {
        // 批次校验
        AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectByBatchNo(batchNo);
        if (assetBatchInfo == null) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        // 批次数据权限校验
        assetBatchAuthManager.checkBatchAuth(assetBatchInfo.getCompanyCode());
        // 仅可以发送债转短信
        if (!AssetBatchStatus.TO_SEND_TRANSFER_MSG.getCode().equals(assetBatchInfo.getBatchStatus())) {
            throw new CjjClientException(ResponseCode.SEND_SMS_STATUS_CHECK_ERROR.getCode(), ResponseCode.SEND_SMS_STATUS_CHECK_ERROR.getMsg());
        }
        // 条件
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        assetCaseInfoExample.createCriteria()
                .andBatchNoEqualTo(assetBatchInfo.getBatchNo())
                // 待发送短信
                .andCaseStatusEqualTo(AssetCaseStatus.TO_SEND_TRANSFER_MSG.getCode())
                // 未打标成功的案件
                .andTagStatusNotEqualTo(TagStatus.SUCCESS.getCode());
        int count = assetCaseInfoDAO.countByExample(assetCaseInfoExample);
        if (count > 0) {
            throw new CjjClientException(ResponseCode.ASSET_BATCH_SEND_TRANSFER_NOT_TAG_SUC_ERROR.getCode(), ResponseCode.ASSET_BATCH_SEND_TRANSFER_NOT_TAG_SUC_ERROR.getMsg());
        }
        return assetBatchInfo;
    }

    /**
     * 发送批次债转短信
     *
     * @param assetBatchInfo 批次信息
     */
    private void sendBatchTransferSms(AssetBatchInfo assetBatchInfo) {
        String batchNo = assetBatchInfo.getBatchNo();
        // 更新数据
        SysUserBO sysUserBO = UserContext.get();
        String operatorName = sysUserBO.getRealName();
        AssetBatchInfo updateAssetBatchInfo = new AssetBatchInfo();
        // 更新批次状态为SOLD
        updateAssetBatchInfo.setBatchStatus(AssetBatchStatus.SOLD.getCode());
        updateAssetBatchInfo.setUpdatedBy(operatorName);
        // 条件
        AssetBatchInfoExample assetBatchInfoExample = new AssetBatchInfoExample();
        assetBatchInfoExample.createCriteria().andIdEqualTo(assetBatchInfo.getId())
                // 待发送债转短信
                .andBatchStatusEqualTo(AssetBatchStatus.TO_SEND_TRANSFER_MSG.getCode());
        int row = assetBatchInfoDAO.updateByExampleSelective(updateAssetBatchInfo, assetBatchInfoExample);
        if (row == 0) {
            // 批次更新失败
            throw new CjjClientException(ResponseCode.SEND_SMS_STATUS_CHECK_ERROR.getCode(), ResponseCode.SEND_SMS_STATUS_CHECK_ERROR.getMsg());
        }
        // 发送案件债转短信任务
        Runnable runnable = () -> this.sendCaseTransferSmsByBatch(assetBatchInfo, operatorName);
        // 异步发送
        threadPoolAssetCoreTaskExecutor.execute(() -> {
            try {
                // 统计耗时
                TimeCostUtils.wrapperTimeCost(runnable, "asset batch send sms", batchNo);
            } catch (Exception e) {
                log.error("asset batch send sms error,batchNo:{}", batchNo, e);
            }
        });
    }

    /**
     * 发送案件债转短信-by批次
     *
     * @param assetBatchInfo 批次信息
     * @param operator       操作人
     */
    private void sendCaseTransferSmsByBatch(AssetBatchInfo assetBatchInfo, String operator) {
        String batchNo = assetBatchInfo.getBatchNo();
        // 查询所有案件Id
        List<Long> idList = assetCaseInfoDAO.selectIdByBatchNoAndCaseStatusAndTagStatus(batchNo,
                AssetCaseStatus.TO_SEND_TRANSFER_MSG.getCode(), TagStatus.SUCCESS.getCode());
        if (CollectionUtils.isEmpty(idList)) {
            log.warn("no case need send transfer sms,batchNo:{}", batchNo);
            return;
        }
        // 分批处理
        AtomicInteger caseReadCount = new AtomicInteger();
        AtomicInteger caseSendCount = new AtomicInteger();
        List<List<Long>> pageList = Lists.partition(idList, configs.getJobConfig().getSpiltSize());
        pageList.forEach(page -> {
            // 批量查询案件
            List<AssetCaseInfo> assetCaseInfoList = assetCaseInfoDAO.selectById(page);
            for (AssetCaseInfo assetCaseInfo : assetCaseInfoList) {
                try {
                    // 读取计次
                    caseReadCount.getAndIncrement();
                    // 短信流水
                    List<String> smsStatusList = smsRecordDAO.selectBatchStatus(assetCaseInfo.getBatchNo(), assetCaseInfo.getOrderNo(), SmsType.SELL.getCode());
                    // 短信发送中或已发送成功，不可重复发送
                    if (smsManger.isSmsCanSend(smsStatusList)) {
                        // 短信模板
                        SmsTemplateConfig smsTemplateConfig = smsManger.getSmsTemplateByCase(assetCaseInfo.getCaseStatus(), assetCaseInfo.getSubMai(), assetCaseInfo.getGuaCmp());
                        // 生成短信初始记录
                        SmsRecord smsRecord = this.generateSellSmsRecord(assetBatchInfo, assetCaseInfo, smsTemplateConfig, operator);
                        // 发送
                        String transferSubject = assetBatchInfo.getTransferSubject();
                        smsManger.sendCaseTransferSmsMq(smsRecord, transferSubject, assetCaseInfo);
                        // 累加
                        caseSendCount.getAndIncrement();
                    }
                } catch (Exception e) {
                    log.error("send transfer error,batchNo:{},orderNo:{}", batchNo, assetCaseInfo.getOrderNo(), e);
                }
            }
        });
        log.info("send transfer sms suc,batchNo:{},sendCaseTransferSmsByBatch caseReadCount:{},caseSendCount:{}", batchNo, caseReadCount, caseSendCount);
    }

    /**
     * 发送案件债转短信-by案件
     *
     * @param orderNos       批量订单号
     * @param assetBatchInfo 批次
     * @param operator       操作人
     */
    private void sendCaseTransferSmsByCase(List<String> orderNos, AssetBatchInfo assetBatchInfo, String operator) {
        String batchNo = assetBatchInfo.getBatchNo();
        int caseCount = 0;
        for (String orderNo : orderNos) {
            try{
                // 短信流水
                List<String> smsStatusList = smsRecordDAO.selectBatchStatus(batchNo, orderNo, SmsType.SELL.getCode());
                // 短信发送中或已发送成功，不可重复发送
                if (smsManger.isSmsCanSend(smsStatusList)) {
                    AssetCaseInfo assetCaseInfo = assetCaseInfoDAO.selectByOrderNoAndCaseStatusAndTagStatus(orderNo, AssetCaseStatus.TO_SEND_TRANSFER_MSG.getCode(), TagStatus.SUCCESS.getCode());
                    if(Objects.isNull(assetCaseInfo)){
                        log.warn("sendCaseTransferSmsByCase:assetCaseInfo is null,orderNo:{}", orderNo);
                        continue;
                    }
                    // 短信模板
                    SmsTemplateConfig smsTemplateConfig = smsManger.getSmsTemplateByCase(assetCaseInfo.getCaseStatus(), assetCaseInfo.getSubMai(), assetCaseInfo.getGuaCmp());
                    // 生成短信初始记录
                    SmsRecord smsRecord = this.generateSellSmsRecord(assetBatchInfo, assetCaseInfo, smsTemplateConfig, operator);
                    // 发送
                    String transferSubject = assetBatchInfo.getTransferSubject();
                    smsManger.sendCaseTransferSmsMq(smsRecord, transferSubject, assetCaseInfo);
                    // 累加
                    caseCount++;
                }
            } catch (Exception e){
                log.warn("sendCaseTransferSmsByCase:send sms error,orderNo:{}", orderNo, e);
            }
        }
        log.info("send transfer sms suc,batchNo:{},sendCaseTransferSmsByBatch caseSize:{}", batchNo, caseCount);
    }

    /**
     * 生成短信记录-债转短信
     *
     * @param assetBatchInfo    批次
     * @param assetCaseInfo     案件
     * @param smsTemplateConfig 模板配置
     * @param operator          操作人
     * @return SmsRecord
     */
    private SmsRecord generateSellSmsRecord(AssetBatchInfo assetBatchInfo,
                                            AssetCaseInfo assetCaseInfo,
                                            SmsTemplateConfig smsTemplateConfig,
                                            String operator) {
        SmsRecord smsRecord = new SmsRecord();
        // 批次信息
        smsRecord.setAssignedSubject(assetBatchInfo.getAssignedSubject());
        // 案件信息
        smsRecord.setBatchNo(assetCaseInfo.getBatchNo());
        smsRecord.setUid(assetCaseInfo.getUid());
        smsRecord.setTransferSubject(assetCaseInfo.getSubMai());
        smsRecord.setCompanyCode(assetCaseInfo.getCompanyCode());
        smsRecord.setCompanyShortName(assetCaseInfo.getCompanyShortName());
        smsRecord.setOrderNo(assetCaseInfo.getOrderNo());
        smsRecord.setPhone(assetCaseInfo.getRegMob());
        smsRecord.setCusNam(assetCaseInfo.getCusNam());
        // 短信模板
        smsRecord.setTemplateCode(smsTemplateConfig.getTemplateCode());
        // 默认字段
        smsRecord.setBizNo(IdUtil.fastSimpleUUID());
        // 短信类型: 债转短信
        smsRecord.setSmsType(SmsType.SELL.getCode());
        // 短信状态: 发送中
        smsRecord.setSmsStatus(SmsStatus.SENDING.getCode());
        smsRecord.setSendAt(new Date());
        smsRecord.setCreatedBy(operator);
        smsRecord.setUpdatedBy(operator);
        // 资处
        smsRecord.setBusinessType(BusinessType.ASSET.getCode());
        return smsRecord;
    }

    /**
     * 生成短信回执-短信发送结果查询
     *
     * @param batchNo 批次号
     * @return Integer
     */
    public Integer getSmsContractCount(String batchNo) {
        SmsRecordExample smsRecordExample = new SmsRecordExample();
        smsRecordExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                // 发送成功
                .andSmsStatusEqualTo(SmsStatus.SUCCESS.name())
                // 债转短信
                .andSmsTypeEqualTo(SmsType.SELL.name());
        return smsRecordDAO.countByExample(smsRecordExample);
    }

    /**
     * 案件批量发送短信统计
     *
     * @param req req
     * @return AssetSendMultipleCaseSmsCountResp
     */
    public AssetSendMultipleCaseSmsCountResp sendMultipleCaseCount(AssetCaseInfoQueryReq req) {
        return assetCaseInfoService.sendMultipleCaseCount(req);
    }

    /**
     * 案件批量发送短信
     *
     * @param req req
     */
    public void sendMultipleCase(AssetCaseSendSmsReq req) {
        //再次校验
        AssetSendMultipleCaseSmsCountResp checkResponse =  assetCaseInfoService.sendMultipleCaseCount(req);
        if(!req.getCaseCount().equals(checkResponse.getCaseCount())
            || !req.getCustomerCount().equals(checkResponse.getCustomerCount())
            || req.getTotalUnpaidAmt().compareTo(checkResponse.getTotalUnpaidAmt()) != 0
            || req.getTotalUnpaidPrincipal().compareTo(checkResponse.getTotalUnpaidPrincipal()) != 0
            || !req.getTransferSubject().equalsIgnoreCase(checkResponse.getTransferSubject())
            || !req.getBatchNo().equals(checkResponse.getBatchNo())){
            log.warn("sendMultipleCase:checkResp and req is not equal,checkResp:{},req:{}", checkResponse, req);
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_DOUBLE_CHECK_ERROR.getCode(), ResponseCode.ASSET_CASE_INFO_DOUBLE_CHECK_ERROR.getMsg());
        }
        // 校验通过后获取符合条件的orderNos
        List<String> orderNos = assetCaseInfoService.getOrderNoBySelectParam(req);
        if(CollectionUtils.isEmpty(orderNos)){
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_DOUBLE_CHECK_ERROR.getCode(), ResponseCode.ASSET_CASE_INFO_DOUBLE_CHECK_ERROR.getMsg());
        }
        // 获取操作人
        SysUserBO sysUserBO = UserContext.get();
        AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectByBatchNo(req.getBatchNo());

        // 异步发送
        threadPoolAssetCoreTaskExecutor.execute(() -> {
            try {
                // 发送案件债转短信
                this.sendCaseTransferSmsByCase(orderNos, assetBatchInfo, sysUserBO.getRealName());
            } catch (Exception e) {
                log.error("资处批次发送债转短信异常,batchNo:{}", req.getBatchNo(), e);
            }
        });
    }

    /**
     * 案件短信发送
     *
     * @param req req
     */
    public void sendCaseSms(AssetOrderNoReq req) {


        AssetCaseInfo assetCaseInfo = assetCaseInfoDAO.selectByOrderNo(req.getOrderNo());
        if (assetCaseInfo == null) {
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_NOT_EXIST.getCode(), ResponseCode.ASSET_CASE_INFO_NOT_EXIST.getMsg());
        }
        //判断状态是否是TO_SEND_TRANSFER_MSG
        if (!AssetCaseStatus.TO_SEND_TRANSFER_MSG.getCode().equals(assetCaseInfo.getCaseStatus())) {
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_SMS_STATUS_ERROR.getCode(), ResponseCode.ASSET_CASE_INFO_SMS_STATUS_ERROR.getMsg());
        }
        //判断打标状态是否是成功
        if (!TagStatus.SUCCESS.getCode().equals(assetCaseInfo.getTagStatus())) {
            throw new CjjClientException(ResponseCode.ASSET_CASE_INFO_TAG_STATUS_NOT_SUC.getCode(), ResponseCode.ASSET_CASE_INFO_TAG_STATUS_NOT_SUC.getMsg());
        }
        // 获取操作人
        SysUserBO sysUserBO = UserContext.get();
        AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectByBatchNo(assetCaseInfo.getBatchNo());
        String orderNo = assetCaseInfo.getOrderNo();
        // 异步发送
        threadPoolAssetCoreTaskExecutor.execute(() -> {
            try {
                // 发送案件债转短信
                this.sendCaseTransferSmsByCase(Collections.singletonList(orderNo), assetBatchInfo, sysUserBO.getRealName());
            } catch (Exception e) {
                log.error("资处批次发送债转短信异常,orderNo:{}", orderNo, e);
            }
        });
    }
}
