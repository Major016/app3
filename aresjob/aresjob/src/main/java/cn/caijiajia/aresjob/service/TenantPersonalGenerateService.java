package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.collectionchannel.domain.*;
import cn.caijiajia.aresjob.collectionchannel.mapper.*;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.job.context.BatchUpdateUidContext;
import cn.caijiajia.sequence.client.SequenceClient;
import cn.caijiajia.wycustomercenter.common.dto.request.UidsByThirdUidsAndOrgRequest;
import cn.caijiajia.wycustomercenter.feignclient.WyCustomerCenterFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 租户客户生成服务
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class TenantPersonalGenerateService {
    @Resource
    private WyCustomerCenterFeignClient customerCenterFeignClient;
    @Resource
    private TenantPersonalMapper tenantPersonalMapper;
    @Resource
    private AdsAppCollectPushTobCustomerContactInfoDiMapper adsAppCollectPushTobCustomerContactInfoDiMapper;
    @Resource
    private AdsAppCollectPushTobCustomerInfoDfMapper adsAppCollectPushTobCustomerInfoDfMapper;
    @Resource
    private AdsAppCollectPushTobCustomerLabelDfMapper adsAppCollectPushTobCustomerLabelDfMapper;
    @Resource
    private AdsAppCollectPushTobModelScoreDfMapper adsAppCollectPushTobModelScoreDfMapper;
    @Resource
    private AdsAppCollectPushTobOrderInfoDfMapper adsAppCollectPushTobOrderInfoDfMapper;
    @Resource
    private AdsAppCollectPushTobOutInfoDfMapper adsAppCollectPushTobOutInfoDfMapper;
    @Resource
    private AdsAppCollectPushTobStagePlanDfMapper adsAppCollectPushTobStagePlanDfMapper;
    @Resource
    private SequenceClient sequenceClient;
    @Resource
    private Configs configs;

    /**
     * 生成租户客户
     *
     * @param context                     上下文
     * @param adsAppCollectTobUserDi      增量Tob用户
     * @param isThirdGenerateUid          是否三方客户中心生成Uid
     * @param channelCustNoAndThirdUidMap 三方客户中心生成UidMap
     * @return boolean true 生成成功 false 生成失败
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public boolean generateTenantPersonal(BatchUpdateUidContext context, AdsAppCollectTobUserDi adsAppCollectTobUserDi,
                                          boolean isThirdGenerateUid, Map<String, String> channelCustNoAndThirdUidMap) {
        String tenantCode = context.getTenantCode();
        String batchNo = context.getBatchNo();
        String channelUid = adsAppCollectTobUserDi.getChannelUid();
        String channelCustNo = adsAppCollectTobUserDi.getChannelCustNo();
        String uid;
        String caseNumber;
        // 是否三方生成Uid
        if (isThirdGenerateUid) {
            uid = channelCustNoAndThirdUidMap.get(channelCustNo);
            // 三方是否生成了Uid
            if (StringUtils.isBlank(uid)) {
                // 未生成则不处理
                return false;
            }
            // 生成客户号
            caseNumber = this.generateCaseNumber(tenantCode);
        } else {
            // 生成客户号
            caseNumber = this.generateCaseNumber(tenantCode);
            // 生成Uid
            uid = caseNumber;
        }
        if (StringUtils.isBlank(caseNumber) || StringUtils.isBlank(uid)) {
            return false;
        }
        // 插入数据
        TenantPersonal tenantPersonal = new TenantPersonal();
        tenantPersonal.setChannelCustNo(channelCustNo);
        tenantPersonal.setChannelUid(channelUid);
        tenantPersonal.setTenantCode(tenantCode);
        tenantPersonal.setUid(uid);
        tenantPersonal.setCaseNumber(caseNumber);
        tenantPersonalMapper.insertSelective(tenantPersonal);

        // 生成的催收客户号、Uid回填其他表
        this.updateCustomerContactInfo(batchNo, tenantCode, channelCustNo, caseNumber, uid);
        this.updateCustomerInfo(batchNo, tenantCode, channelCustNo, caseNumber, uid);
        this.updateCustomerLabelInfo(batchNo, tenantCode, channelCustNo, caseNumber, uid);
        this.updateModelScoreInfo(batchNo, tenantCode, channelCustNo, caseNumber, uid);
        this.updateOrderInfo(batchNo, tenantCode, channelCustNo, caseNumber, uid);
        this.updateOutInfo(batchNo, tenantCode, channelCustNo, caseNumber, uid);
        this.updateStagePlanInfo(batchNo, tenantCode, channelCustNo, caseNumber, uid);
        return true;
    }

    /**
     * 回写分期计划
     *
     * @param batchNo    批次号
     * @param tenantCode 租户Code
     * @param custNo     渠道客户号
     * @param caseNumber 催收客户号
     * @param uid        催收uid
     */
    private void updateStagePlanInfo(String batchNo, String tenantCode, String custNo, String caseNumber, String uid) {
        AdsAppCollectPushTobStagePlanDfExample example = new AdsAppCollectPushTobStagePlanDfExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andTenantCodeEqualTo(tenantCode).andChannelCustNoEqualTo(custNo);
        List<AdsAppCollectPushTobStagePlanDf> planDfs = adsAppCollectPushTobStagePlanDfMapper.selectByExample(example);
        if (!CollectionUtils.isEmpty(planDfs)) {
            planDfs.forEach(adsAppCollectPushTobStagePlanDf -> {
                adsAppCollectPushTobStagePlanDf.setCaseNo(caseNumber);
                adsAppCollectPushTobStagePlanDf.setCuid(uid);
                adsAppCollectPushTobStagePlanDf.setUpdatedAt(new Date());
                adsAppCollectPushTobStagePlanDfMapper.updateByPrimaryKey(adsAppCollectPushTobStagePlanDf);
            });
        }
    }


    /**
     * 回写出催信息
     *
     * @param batchNo    批次号
     * @param tenantCode 租户Code
     * @param custNo     渠道客户号
     * @param caseNumber 催收客户号
     * @param uid        催收uid
     */
    private void updateOutInfo(String batchNo, String tenantCode, String custNo, String caseNumber, String uid) {
        AdsAppCollectPushTobOutInfoDfExample example = new AdsAppCollectPushTobOutInfoDfExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andTenantCodeEqualTo(tenantCode).andChannelCustNoEqualTo(custNo);
        List<AdsAppCollectPushTobOutInfoDf> outInfoDfs = adsAppCollectPushTobOutInfoDfMapper.selectByExample(example);
        if (!CollectionUtils.isEmpty(outInfoDfs)) {
            outInfoDfs.forEach(adsAppCollectPushTobOutInfoDf -> {
                adsAppCollectPushTobOutInfoDf.setCaseNo(caseNumber);
                adsAppCollectPushTobOutInfoDf.setCuid(uid);
                adsAppCollectPushTobOutInfoDf.setUpdatedAt(new Date());
                adsAppCollectPushTobOutInfoDfMapper.updateByPrimaryKey(adsAppCollectPushTobOutInfoDf);
            });
        }
    }

    /**
     * 回写入催订单
     *
     * @param batchNo    批次号
     * @param tenantCode 租户Code
     * @param custNo     渠道客户号
     * @param caseNumber 催收客户号
     * @param uid        催收uid
     */
    private void updateOrderInfo(String batchNo, String tenantCode, String custNo, String caseNumber, String uid) {
        AdsAppCollectPushTobOrderInfoDfExample example = new AdsAppCollectPushTobOrderInfoDfExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andTenantCodeEqualTo(tenantCode).andChannelCustNoEqualTo(custNo);
        List<AdsAppCollectPushTobOrderInfoDf> orderInfoDfs = adsAppCollectPushTobOrderInfoDfMapper.selectByExample(example);
        if (!CollectionUtils.isEmpty(orderInfoDfs)) {
            orderInfoDfs.forEach(adsAppCollectPushTobOrderInfoDf -> {
                adsAppCollectPushTobOrderInfoDf.setCaseNo(caseNumber);
                adsAppCollectPushTobOrderInfoDf.setCuid(uid);
                adsAppCollectPushTobOrderInfoDf.setUpdatedAt(new Date());
                adsAppCollectPushTobOrderInfoDfMapper.updateByPrimaryKey(adsAppCollectPushTobOrderInfoDf);
            });
        }
    }

    /**
     * 回写模型分
     *
     * @param batchNo    批次号
     * @param tenantCode 租户Code
     * @param custNo     渠道客户号
     * @param caseNumber 催收客户号
     * @param uid        催收uid
     */
    private void updateModelScoreInfo(String batchNo, String tenantCode, String custNo, String caseNumber, String uid) {
        AdsAppCollectPushTobModelScoreDfExample example = new AdsAppCollectPushTobModelScoreDfExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andTenantCodeEqualTo(tenantCode).andChannelCustNoEqualTo(custNo);
        List<AdsAppCollectPushTobModelScoreDf> modelScoreDfs = adsAppCollectPushTobModelScoreDfMapper.selectByExample(example);
        if (!CollectionUtils.isEmpty(modelScoreDfs)) {
            modelScoreDfs.forEach(adsAppCollectPushTobModelScoreDf -> {
                adsAppCollectPushTobModelScoreDf.setCaseNo(caseNumber);
                adsAppCollectPushTobModelScoreDf.setCuid(uid);
                adsAppCollectPushTobModelScoreDf.setUpdatedAt(new Date());
                adsAppCollectPushTobModelScoreDfMapper.updateByPrimaryKey(adsAppCollectPushTobModelScoreDf);
            });
        }
    }

    /**
     * 回写客户标签
     *
     * @param batchNo    批次号
     * @param tenantCode 租户Code
     * @param custNo     渠道客户号
     * @param caseNumber 催收客户号
     * @param uid        催收uid
     */
    private void updateCustomerLabelInfo(String batchNo, String tenantCode, String custNo, String caseNumber, String uid) {
        AdsAppCollectPushTobCustomerLabelDfExample example = new AdsAppCollectPushTobCustomerLabelDfExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andTenantCodeEqualTo(tenantCode).andChannelCustNoEqualTo(custNo);
        List<AdsAppCollectPushTobCustomerLabelDf> customerLabelDfs = adsAppCollectPushTobCustomerLabelDfMapper.selectByExample(example);
        if (!CollectionUtils.isEmpty(customerLabelDfs)) {
            customerLabelDfs.forEach(adsAppCollectPushTobCustomerLabelDf -> {
                adsAppCollectPushTobCustomerLabelDf.setCaseNo(caseNumber);
                adsAppCollectPushTobCustomerLabelDf.setCuid(uid);
                adsAppCollectPushTobCustomerLabelDf.setUpdatedAt(new Date());
                adsAppCollectPushTobCustomerLabelDfMapper.updateByPrimaryKey(adsAppCollectPushTobCustomerLabelDf);
            });
        }
    }

    /**
     * 回写入催客户信息
     *
     * @param batchNo    批次号
     * @param tenantCode 租户Code
     * @param custNo     渠道客户号
     * @param caseNumber 催收客户号
     * @param uid        催收uid
     */
    private void updateCustomerInfo(String batchNo, String tenantCode, String custNo, String caseNumber, String uid) {
        AdsAppCollectPushTobCustomerInfoDfExample example = new AdsAppCollectPushTobCustomerInfoDfExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andTenantCodeEqualTo(tenantCode).andChannelCustNoEqualTo(custNo);
        List<AdsAppCollectPushTobCustomerInfoDf> customerInfoDfs = adsAppCollectPushTobCustomerInfoDfMapper.selectByExample(example);
        if (!CollectionUtils.isEmpty(customerInfoDfs)) {
            customerInfoDfs.forEach(adsAppCollectPushTobCustomerInfoDf -> {
                adsAppCollectPushTobCustomerInfoDf.setCaseNo(caseNumber);
                adsAppCollectPushTobCustomerInfoDf.setCuid(uid);
                adsAppCollectPushTobCustomerInfoDf.setUpdatedAt(new Date());
                adsAppCollectPushTobCustomerInfoDfMapper.updateByPrimaryKey(adsAppCollectPushTobCustomerInfoDf);
            });
        }
    }

    /**
     * 回写入催客户联系人信息
     *
     * @param batchNo    批次号
     * @param tenantCode 租户Code
     * @param custNo     渠道客户号
     * @param caseNumber 催收客户号
     * @param uid        催收uid
     */
    private void updateCustomerContactInfo(String batchNo, String tenantCode, String custNo, String caseNumber, String uid) {
        AdsAppCollectPushTobCustomerContactInfoDiExample example = new AdsAppCollectPushTobCustomerContactInfoDiExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andTenantCodeEqualTo(tenantCode).andChannelCustNoEqualTo(custNo);
        List<AdsAppCollectPushTobCustomerContactInfoDi> customerContactInfoDis = adsAppCollectPushTobCustomerContactInfoDiMapper.selectByExample(example);
        if (!CollectionUtils.isEmpty(customerContactInfoDis)) {
            customerContactInfoDis.forEach(adsAppCollectPushTobCustomerContactInfoDi -> {
                adsAppCollectPushTobCustomerContactInfoDi.setCaseNo(caseNumber);
                adsAppCollectPushTobCustomerContactInfoDi.setCuid(uid);
                adsAppCollectPushTobCustomerContactInfoDi.setUpdatedAt(new Date());
                adsAppCollectPushTobCustomerContactInfoDiMapper.updateByPrimaryKey(adsAppCollectPushTobCustomerContactInfoDi);
            });
        }
    }

    /**
     * 获取本地已有租户客户数据
     *
     * @param channelCustNoList 渠道客户列表
     * @param tenantCode        租户Code
     * @return Map<String, TenantPersonal>
     */
    public Map<String, TenantPersonal> getTenantPersonal(List<String> channelCustNoList, String tenantCode) {
        TenantPersonalExample tenantPersonalExample = new TenantPersonalExample();
        tenantPersonalExample.createCriteria()
                .andChannelCustNoIn(channelCustNoList)
                .andTenantCodeEqualTo(tenantCode);
        List<TenantPersonal> tenantPersonalDBList = tenantPersonalMapper.selectByExample(tenantPersonalExample);
        if (CollectionUtils.isEmpty(tenantPersonalDBList)) {
            return Collections.emptyMap();
        }
        return tenantPersonalDBList.stream()
                .collect(Collectors.toMap(TenantPersonal::getChannelCustNo, item -> item, (k1, k2) -> k2));
    }

    /**
     * 获取三方客户中心生成的Uid
     *
     * @param tenantCode 租户Code
     * @param thirdUids  渠道唯一客户标识
     * @return Map<String, String>
     */
    public Map<String, String> getUidByThirdCustomerCenter(String tenantCode, List<String> thirdUids) {
        UidsByThirdUidsAndOrgRequest request = new UidsByThirdUidsAndOrgRequest();
        request.setChannelCode(tenantCode);
        request.setOrgCode(tenantCode);
        request.setThirdUids(thirdUids);
        return customerCenterFeignClient.getUidsByThirdUidsAndOrg(request);
    }

    /**
     * 生成催收客户号
     *
     * @param pre 前缀
     * @return String
     */
    private String generateCaseNumber(String pre) {
        long seq;
        String key = configs.getAresSequenceKey();
        try {
            seq = sequenceClient.getNormalSeqNum(key);
        } catch (Exception e) {
            log.error("序列号生成失败：key = {},pre = {}", key, pre);
            seq = RandomUtils.nextLong(1000, 10000);
        }
        return pre + "0200" + seq;
    }
}
