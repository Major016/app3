package cn.caijiajia.themis.application.manager.sms;

import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.themis.application.manager.general.TransferSubjectManager;
import cn.caijiajia.themis.domain.config.SmsSendConfig;
import cn.caijiajia.themis.domain.config.SmsTemplateConfig;
import cn.caijiajia.themis.domain.config.TransferSubjectConfig;
import cn.caijiajia.themis.domain.enums.AssetCaseStatus;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.domain.enums.SmsStatus;
import cn.caijiajia.themis.dto.req.law.SendTransferSmsReq;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.SmsRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.SmsRecord;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * SmsManger
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class SmsManger {
    @Resource
    private SmsRecordDAO smsRecordDAO;
    @Resource
    private TransferSubjectManager transferSubjectManager;
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;
    @Resource
    private Configs configs;

    /**
     * 根据案件，获取短信模板配置
     *
     * @param caseStatus 案件状态
     * @param subMai     债权主体
     * @param guaCmp     担保标识
     * @return SmsTemplateConfig
     */
    public SmsTemplateConfig getSmsTemplateByCase(String caseStatus, String subMai, String guaCmp) {
        // by 债权主体取
        TransferSubjectConfig transferSubjectConfig = transferSubjectManager.getTransferSubjectConfigByTransferSubject(subMai);
        // 短信配置
        List<SmsTemplateConfig> smsTemplateConfigList = transferSubjectConfig.getSms();
        if (CollectionUtils.isEmpty(smsTemplateConfigList)) {
            throw new CjjClientException(ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getCode(), ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getMsg());
        }
        SmsSendConfig smsSendConfig = configs.getSmsSendConfig();
        // 有无担保
        Boolean supportGua = transferSubjectConfig.getSupportGua();
        // 债转主体支持担保 & 案件处于待发送债转短信 & 案件担保标识是否支持担保
        boolean isGua = supportGua && AssetCaseStatus.TO_SEND_TRANSFER_MSG.getCode().equals(caseStatus)
                && !smsSendConfig.getNoGuaName().equals(guaCmp);
        String gua = isGua ? CommonFlag.YES.name() : CommonFlag.NO.name();
        // by 状态&有无担保取
        Optional<SmsTemplateConfig> smsTemplateConfigOptional = smsTemplateConfigList.stream()
                .filter(sms -> sms.getBatchStatus().equals(caseStatus) && sms.getGua().equals(gua))
                .findFirst();
        if (!smsTemplateConfigOptional.isPresent()) {
            throw new CjjClientException(ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getCode(), ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getMsg());
        }
        return smsTemplateConfigOptional.get();
    }

    /**
     * 根据债权主体、批次状态，获取短信配置
     *
     * @param transferSubject 债权主体
     * @param batchStatus     批次状态
     * @return List<SmsTemplateConfig>
     */
    public List<SmsTemplateConfig> getSmsTemplateConfigs(String transferSubject, String batchStatus) {
        // by 债权主体取
        List<SmsTemplateConfig> smsTemplateConfigList = this.getSmsTemplateByTransferSubject(transferSubject);
        if (CollectionUtils.isEmpty(smsTemplateConfigList)) {
            throw new CjjClientException(ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getCode(), ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getMsg());
        }
        // by 状态取
        return smsTemplateConfigList.stream()
                .filter(sms -> sms.getBatchStatus().equals(batchStatus))
                .collect(Collectors.toList());
    }

    /**
     * 根据债权主体，获取短信配置
     *
     * @param transferSubject 债权主体
     * @return List<SmsTemplateConfig>
     */
    public List<SmsTemplateConfig> getSmsTemplateByTransferSubject(String transferSubject) {
        // 债权主体
        TransferSubjectConfig transferSubjectConfig = transferSubjectManager.getTransferSubjectConfigByTransferSubject(transferSubject);
        // 短信配置
        return transferSubjectConfig.getSms();
    }

    /**
     * 发送消息-案件债转短信
     *
     * @param smsRecord       短信
     * @param transferSubject 债转主体
     * @param assetCaseInfo   案件信息
     */
    public void sendCaseTransferSmsMq(SmsRecord smsRecord, String transferSubject, AssetCaseInfo assetCaseInfo) {
        // 债权主体公司全称 hgzt
        SmsSendConfig smsSendConfig = configs.getSmsSendConfig();
        TransferSubjectConfig transferSubjectConfig = transferSubjectManager.getTransferSubjectConfigByTransferSubject(transferSubject);
        // 发送
        try {
            SendTransferSmsReq req = new SendTransferSmsReq();
            // 债转信息
            String hgzt = transferSubjectConfig.getName();
            req.setHgzt(hgzt);
            // 短信字段
            req.setUid(smsRecord.getUid());
            req.setBizId(smsRecord.getBizNo());
            req.setRecMobile(smsRecord.getPhone());
            req.setTrigger(smsRecord.getTemplateCode());
            req.setOrd_no(smsRecord.getOrderNo());
            req.setCus_nam(smsRecord.getCusNam());
            req.setZr_nam(smsRecord.getAssignedSubject());
            // 案件信息
            req.setRd_nam(assetCaseInfo.getGuaCmp());
            req.setBnk_no(assetCaseInfo.getBnkNam());
            log.info("send sms-start:{},exchange:{}", req, smsSendConfig.getExchange());
            rabbitTemplate.convertAndSend(smsSendConfig.getExchange(), null, req);
        } catch (Exception e) {
            log.error("发送债转短信异常,orderNo:{}", assetCaseInfo.getOrderNo(), e);
            smsRecord.setSmsStatus(SmsStatus.FAIL.name());
            smsRecord.setSendMessage("债转短信消息发送失败");
        }
        // 保存发送记录
        smsRecordDAO.insertSelective(smsRecord);
    }

    /**
     * 根据流水判断是否能发短信
     * 有发送成功、发送中的不可发短信
     *
     * @param smsStatusList 短信
     * @return boolean
     */
    public boolean isSmsCanSend(List<String> smsStatusList) {
        if (CollectionUtils.isEmpty(smsStatusList)) {
            return true;
        }
        for (String smsStatus : smsStatusList) {
            if (SmsStatus.SUCCESS.name().equals(smsStatus) || SmsStatus.SENDING.name().equals(smsStatus)) {
                return false;
            }
        }
        return true;
    }

}
