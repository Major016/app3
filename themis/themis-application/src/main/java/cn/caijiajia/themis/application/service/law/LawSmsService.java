package cn.caijiajia.themis.application.service.law;

import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.themis.application.converter.sms.SmsRecordConverter;
import cn.caijiajia.themis.application.manager.law.LawBatchAuthManager;
import cn.caijiajia.themis.application.manager.law.LawCaseAuthManager;
import cn.caijiajia.themis.application.manager.general.TransferSubjectManager;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.application.utils.OldDateUtil;
import cn.caijiajia.themis.application.utils.TimeCostUtils;
import cn.caijiajia.themis.domain.config.SmsSendConfig;
import cn.caijiajia.themis.domain.config.SmsTemplateConfig;
import cn.caijiajia.themis.domain.config.TransferSubjectConfig;
import cn.caijiajia.themis.domain.constant.ThreadPoolConstants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.law.SendBuyBackSmsReq;
import cn.caijiajia.themis.dto.req.law.SendTransferSmsReq;
import cn.caijiajia.themis.dto.vo.law.SmsTemplateVO;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.LawBatchInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.SmsRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawBatchInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.SmsRecord;
import cn.caijiajia.themis.infrastructure.themis.pojo.SmsRecordExample;
import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.ibatis.cursor.Cursor;
import org.apache.ibatis.session.SqlSession;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The type Law sms service.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /10/8
 */
@Slf4j
@Service
public class LawSmsService {
    @Resource
    private SmsRecordDAO smsRecordDAO;
    @Resource
    private LawBatchInfoDAO lawBatchInfoDAO;
    @Resource
    private LawCaseInfoDAO lawCaseInfoDAO;
    @Resource
    private LawCaseAuthManager lawCaseAuthManager;
    @Resource
    private LawBatchAuthManager lawBatchAuthManager;
    @Resource
    private TransferSubjectManager transferSubjectManager;
    @Resource
    private SqlSessionTemplate sqlSessionTemplate;
    @Resource
    private Configs configs;
    @Resource
    private SmsRecordConverter smsRecordConverter;
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;
    @Resource(name = ThreadPoolConstants.THEMIS_CORE_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Resource(name = ThreadPoolConstants.THEMIS_TASK_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolCommonTaskExecutor;

    /**
     * 短信发送统计
     *
     * @param batchNo   批次号
     * @param smsStatus 短信状态
     * @param smsType   the sms type
     * @return the sms send count by batch no and status
     */
    public int getSmsSendCountByBatchNoAndStatus(String batchNo, SmsStatus smsStatus, SmsType smsType) {
        SmsRecordExample smsRecordExample = new SmsRecordExample();
        smsRecordExample.createCriteria().andBatchNoEqualTo(batchNo)
                .andSmsStatusEqualTo(smsStatus.name())
                .andSmsTypeEqualTo(smsType.name());
        return smsRecordDAO.countByExample(smsRecordExample);
    }

    /**
     * 根据案件号获取短信模板数据
     *
     * @param orderNo 订单号
     * @return the sms template by order no
     */
    public SmsTemplateVO getSmsTemplateByOrderNo(String orderNo) {
        LawCaseInfo lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(orderNo);
        if (Objects.isNull(lawCaseInfo)) {
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        SmsTemplateConfig smsTemplateConfig = this.getSmsTemplateByCase(lawCaseInfo);
        SmsTemplateVO smsTemplateVO = new SmsTemplateVO();
        smsTemplateVO.setTemplateCode(smsTemplateConfig.getTemplateCode());
        smsTemplateVO.setTemplateName(smsTemplateConfig.getTemplateName());
        return smsTemplateVO;
    }

    /**
     * 根据批次号, 获取短信模板
     *
     * @param batchNo 批次号
     * @return the sms template by batch no
     */
    public List<SmsTemplateConfig> getSmsTemplateByBatchNo(String batchNo) {
        LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(batchNo);
        if (Objects.isNull(lawBatchInfo)) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        // by 债权主体取
        List<SmsTemplateConfig> smsTemplateConfigList = this.getSmsTemplateByTransferSubject(lawBatchInfo.getTransferSubject());
        // by 状态取
        List<SmsTemplateConfig> smsTemplateConfigs = smsTemplateConfigList.stream()
                .filter(sms -> sms.getBatchStatus().equals(lawBatchInfo.getBatchStatus()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(smsTemplateConfigs)) {
            throw new CjjClientException(ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getCode(), ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getMsg());
        }
        return smsTemplateConfigs;
    }

    /**
     * 根据债权主体，校验短信模板是否配置
     *
     * @param transferSubject 债权主体
     */
    public void checkSmsTemplateByTransferSubject(String transferSubject) {
        // by 债权主体取
        List<SmsTemplateConfig> smsTemplateConfigList = this.getSmsTemplateByTransferSubject(transferSubject);
        // 校验需要的状态下面，是否均配置了短信
        Map<String, List<SmsTemplateConfig>> smsTemplateConfigMap = smsTemplateConfigList.stream()
                .collect(Collectors.groupingBy(SmsTemplateConfig::getBatchStatus));
        Arrays.asList(LawCaseStatus.TO_SEND_TRANSFER_MSG.getCode(), LawCaseStatus.TO_SEND_BUY_BACK_MSG.getCode())
                .forEach(status -> {
                    if (CollectionUtils.isEmpty(smsTemplateConfigMap.get(status))) {
                        throw new CjjClientException(ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getCode(), ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getMsg());
                    }
                });
    }

    /**
     * 根据案件，获取短信模板配置
     *
     * @param lawCaseInfo 案件
     * @return SmsTemplateConfig
     */
    private SmsTemplateConfig getSmsTemplateByCase(LawCaseInfo lawCaseInfo) {
        // by 债权主体取
        TransferSubjectConfig transferSubjectConfig = transferSubjectManager.getTransferSubjectConfigByTransferSubject(lawCaseInfo.getSubMai());
        List<SmsTemplateConfig> smsTemplateConfigList = transferSubjectConfig.getSms();
        if (CollectionUtils.isEmpty(smsTemplateConfigList)) {
            throw new CjjClientException(ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getCode(), ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getMsg());
        }
        // 有无担保
        Boolean supportGua = transferSubjectConfig.getSupportGua();
        SmsSendConfig smsSendConfig = configs.getSmsSendConfig();
        boolean isGua = supportGua && LawCaseStatus.TO_SEND_TRANSFER_MSG.getCode().equals(lawCaseInfo.getCaseStatus())
                && !smsSendConfig.getNoGuaName().equals(lawCaseInfo.getGuaCmp());
        String gua = isGua ? CommonFlag.YES.name() : CommonFlag.NO.name();
        // by 状态&有无担保取
        Optional<SmsTemplateConfig> smsTemplateConfigOptional = smsTemplateConfigList.stream()
                .filter(sms -> sms.getBatchStatus().equals(lawCaseInfo.getCaseStatus()) && sms.getGua().equals(gua))
                .findFirst();
        if (!smsTemplateConfigOptional.isPresent()) {
            throw new CjjClientException(ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getCode(), ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getMsg());
        }
        return smsTemplateConfigOptional.get();
    }

    /**
     * 根据债权主体，获取短信配置
     *
     * @param transferSubjectList 债权主体
     * @param status              状态
     * @return List<SmsTemplateVO> sms template by transfer subject and status
     */
    public List<SmsTemplateVO> getSmsTemplateByTransferSubjectAndStatus(List<String> transferSubjectList, String status) {
        List<SmsTemplateVO> smsTemplateVOList = new ArrayList<>();
        transferSubjectList.forEach(transferSubject -> {
            // by 债权主体取
            List<SmsTemplateConfig> smsTemplateConfigList = this.getSmsTemplateByTransferSubject(transferSubject);
            // by 状态取
            List<SmsTemplateConfig> smsTemplateConfigs = smsTemplateConfigList.stream()
                    .filter(sms -> sms.getBatchStatus().equals(status))
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(smsTemplateConfigs)) {
                throw new CjjClientException(ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getCode(), ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getMsg());
            }
            smsTemplateVOList.addAll(smsRecordConverter.toSmsTemplateVO(smsTemplateConfigs));
        });
        if (CollectionUtils.isEmpty(smsTemplateVOList)) {
            throw new CjjClientException(ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getCode(), ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getMsg());
        }
        return smsTemplateVOList;
    }

    /**
     * 根据债权主体，获取短信配置
     *
     * @param transferSubject 债权主体
     * @return List<SmsTemplateConfig>
     */
    private List<SmsTemplateConfig> getSmsTemplateByTransferSubject(String transferSubject) {
        TransferSubjectConfig transferSubjectConfig = transferSubjectManager.getTransferSubjectConfigByTransferSubject(transferSubject);
        List<SmsTemplateConfig> smsTemplateConfigList = transferSubjectConfig.getSms();
        if (CollectionUtils.isEmpty(smsTemplateConfigList)) {
            throw new CjjClientException(ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getCode(), ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getMsg());
        }
        return smsTemplateConfigList;
    }

    /**
     * 案件发送短信
     *
     * @param orderNo 订单号
     */
    public void sendCaseSms(String orderNo) {
        SysUserBO sysUserBO = UserContext.get();
        // 案件权限check
        LawCaseInfo lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(orderNo);
        if (Objects.isNull(lawCaseInfo)) {
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        lawCaseAuthManager.checkCaseDataAuth(lawCaseInfo.getCompanyCode());
        // 批次状态限制
        if (LawCaseStatus.TO_SEND_TRANSFER_MSG.getCode().equals(lawCaseInfo.getCaseStatus())) {
            // 发送债转短信
            this.sendCaseTransferSmsByCase(lawCaseInfo, sysUserBO.getRealName());
            return;
        }
        if (LawCaseStatus.TO_SEND_BUY_BACK_MSG.getCode().equals(lawCaseInfo.getCaseStatus())) {
            // 发送回购短信：
            this.sendCaseBuyBackSmsByCase(lawCaseInfo, sysUserBO.getRealName());
            return;
        }
        throw new CjjClientException(ResponseCode.SEND_SMS_STATUS_CHECK_ERROR.getCode(), ResponseCode.SEND_SMS_STATUS_CHECK_ERROR.getMsg());
    }

    /**
     * 发送短信
     *
     * @param batchNo         批次号
     * @param lawCaseInfoList 案件
     */
    public void sendCaseSms(String batchNo, List<LawCaseInfo> lawCaseInfoList) {
        SysUserBO sysUserBO = UserContext.get();
        // 发送短信
        Runnable runnable = () -> lawCaseInfoList.forEach(lawCaseInfo -> {
            String orderNo = lawCaseInfo.getOrderNo();
            try {
                // 批次状态限制
                if (LawCaseStatus.TO_SEND_TRANSFER_MSG.getCode().equals(lawCaseInfo.getCaseStatus())) {
                    // 发送债转短信
                    this.sendCaseTransferSmsByCase(lawCaseInfo, sysUserBO.getRealName());
                    return;
                }
                if (LawCaseStatus.TO_SEND_BUY_BACK_MSG.getCode().equals(lawCaseInfo.getCaseStatus())) {
                    // 发送回购短信：
                    this.sendCaseBuyBackSmsByCase(lawCaseInfo, sysUserBO.getRealName());
                }
                throw new CjjClientException(ResponseCode.SEND_SMS_STATUS_CHECK_ERROR.getCode(), ResponseCode.SEND_SMS_STATUS_CHECK_ERROR.getMsg());
            } catch (CjjClientException e) {
                log.warn("send fail,orderNo:{}", orderNo, e);
            } catch (Exception e) {
                log.error("send fail,orderNo:{}", orderNo, e);
            }
        });
        // 异步
        threadPoolCommonTaskExecutor.execute(() -> {
            try {
                // 当前用户Wrapper
                TimeCostUtils.wrapperTimeCost(runnable, "law batch send sms", batchNo);
            } catch (Exception e) {
                log.error("law batch send sms error,batchNo:{}", batchNo, e);
            }
        });
    }

    /**
     * 短信重发
     *
     * @param createdAtStr 创建时间
     */
    public void resendCaseSms(String createdAtStr) {
        Date createdAt = OldDateUtil.convert2Date(createdAtStr, OldDateUtil.YMDHMS2);
        if (createdAt == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "创建时间格式不正确！");
        }
        // 查询指定时间后，失败的订单
        List<String> orderNoList = smsRecordDAO.selectOrderNoByStatusAndCreatedAt(SmsStatus.FAIL.getCode(), createdAt);
        if (CollectionUtils.isEmpty(orderNoList)) {
            log.info("no orderNo need resend,createdAtStr:{}", createdAtStr);
            return;
        }
        SysUserBO userBO = UserContext.get();
        threadPoolCommonTaskExecutor.execute(() -> {
            try {
                UserContext.set(userBO);
                // 发送短信
                orderNoList.forEach(orderNo -> {
                    try {
                        // 发送短信
                        this.sendCaseSms(orderNo);
                    } catch (CjjClientException e) {
                        log.warn("send fail,orderNo:{}", orderNo, e);
                    } catch (Exception e) {
                        log.error("send fail,orderNo:{}", orderNo, e);
                    }
                });
            } catch (Exception e) {
                log.error("send fail,createdAtStr:{}", createdAtStr, e);
            } finally {
                UserContext.remove();
            }
        });
    }

    /**
     * 批次发送短信
     *
     * @param batchNo 批次号
     */
    public void sendBatchSms(String batchNo) {
        SysUserBO sysUserBO = UserContext.get();
        LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(batchNo);
        if (Objects.isNull(lawBatchInfo)) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        // 批次数据权限校验
        lawBatchAuthManager.checkBatchAuth(lawBatchInfo.getCompanyCode());
        // 批次状态限制
        if (LawBatchStatus.TO_SEND_TRANSFER_MSG.getCode().equals(lawBatchInfo.getBatchStatus())) {
            // 发债转短信：更新批次状态为ENTRUSTED
            LawBatchInfo updateLawBatchInfo = new LawBatchInfo();
            updateLawBatchInfo.setId(lawBatchInfo.getId());
            updateLawBatchInfo.setBatchStatus(LawBatchStatus.ENTRUSTED.name());
            updateLawBatchInfo.setUpdatedBy(sysUserBO.getRealName());
            lawBatchInfoDAO.updateByPrimaryKeySelective(updateLawBatchInfo);
            threadPoolTaskExecutor.execute(() -> {
                try {
                    this.sendCaseTransferSmsByBatch(lawBatchInfo, sysUserBO.getRealName());
                } catch (Exception e) {
                    log.error("批次发送债转短信异常,batchNo:{}", batchNo, e);
                }
            });
            return;
        }
        if (LawBatchStatus.TO_SEND_BUY_BACK_MSG.getCode().equals(lawBatchInfo.getBatchStatus())) {
            // 发回购短信：更新批次状态为RECYCLE
            LawBatchInfo updateLawBatchInfo = new LawBatchInfo();
            updateLawBatchInfo.setId(lawBatchInfo.getId());
            updateLawBatchInfo.setBatchStatus(LawBatchStatus.RECYCLE.name());
            updateLawBatchInfo.setUpdatedBy(sysUserBO.getRealName());
            lawBatchInfoDAO.updateByPrimaryKeySelective(updateLawBatchInfo);
            threadPoolTaskExecutor.execute(() -> {
                try {
                    this.sendCaseBuyBackSmsByBatch(lawBatchInfo, sysUserBO.getRealName());
                } catch (Exception e) {
                    log.error("批次发送回购短信异常,batchNo:{}", batchNo, e);
                }
            });
            return;
        }
        throw new CjjClientException(ResponseCode.SEND_SMS_STATUS_CHECK_ERROR.getCode(), ResponseCode.SEND_SMS_STATUS_CHECK_ERROR.getMsg());
    }

    /**
     * 发送回购短信异步
     *
     * @param lawCaseInfo 案件信息
     * @param realName    当前用户
     */
    public void sendCaseBuyBackSmsAsync(LawCaseInfo lawCaseInfo, String realName) {
        threadPoolTaskExecutor.execute(() -> {
            try {
                this.sendCaseBuyBackSmsByCase(lawCaseInfo, realName);
            } catch (Exception e) {
                log.error("发送回购短信异常,orderNo:{}", lawCaseInfo.getOrderNo(), e);
            }
        });
    }

    /**
     * 发送债转短信-by案件
     *
     * @param lawCaseInfo 案件信息
     * @param realName    当前用户
     */
    private void sendCaseTransferSmsByCase(LawCaseInfo lawCaseInfo, String realName) {
        List<String> smsStatusList = smsRecordDAO.selectBatchStatus(lawCaseInfo.getBatchNo(), lawCaseInfo.getOrderNo(), SmsType.SELL.getCode());
        // 短信发送中或已发送成功，不可重复发送
        if (!this.isSmsCanSend(smsStatusList)) {
            throw new CjjClientException(ResponseCode.SEND_SMS_RECORD_CHECK_ERROR.getCode(), ResponseCode.SEND_SMS_RECORD_CHECK_ERROR.getMsg());
        }
        LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(lawCaseInfo.getBatchNo());
        if (Objects.isNull(lawBatchInfo)) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        this.sendCaseTransferSmsMq(lawBatchInfo, lawCaseInfo, realName);
    }

    /**
     * 发送回购短信-by案件
     *
     * @param lawCaseInfo 案件信息
     * @param realName    当前用户
     */
    private void sendCaseBuyBackSmsByCase(LawCaseInfo lawCaseInfo, String realName) {
        List<String> smsStatusList = smsRecordDAO.selectBatchStatus(lawCaseInfo.getBatchNo(), lawCaseInfo.getOrderNo(), SmsType.BUY_BACK.getCode());
        // 短信发送中或已发送成功，不可重复发送
        if (!this.isSmsCanSend(smsStatusList)) {
            throw new CjjClientException(ResponseCode.SEND_SMS_RECORD_CHECK_ERROR.getCode(), ResponseCode.SEND_SMS_RECORD_CHECK_ERROR.getMsg());
        }
        LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(lawCaseInfo.getBatchNo());
        if (Objects.isNull(lawBatchInfo)) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        this.sendCaseBuyBackSmsMq(lawBatchInfo, lawCaseInfo, realName);
    }

    /**
     * 发送案件债转短信-by批次
     *
     * @param lawBatchInfo 批次信息
     * @param operator     操作人
     */
    private void sendCaseTransferSmsByBatch(LawBatchInfo lawBatchInfo, String operator) {
        String batchNo = lawBatchInfo.getBatchNo();
        try (SqlSession sqlSession = sqlSessionTemplate.getSqlSessionFactory().openSession();
             Cursor<LawCaseInfo> lawCaseInfoCursor = sqlSession.getMapper(LawCaseInfoDAO.class).selectByBatchNoAndCaseStatus(batchNo, LawCaseStatus.TO_SEND_TRANSFER_MSG.getCode())) {
            int caseCount = 0;
            for (LawCaseInfo lawCaseInfo : lawCaseInfoCursor) {
                List<String> smsStatusList = smsRecordDAO.selectBatchStatus(lawCaseInfo.getBatchNo(), lawCaseInfo.getOrderNo(), SmsType.SELL.getCode());
                // 短信发送中或已发送成功，不可重复发送
                if (this.isSmsCanSend(smsStatusList)) {
                    this.sendCaseTransferSmsMq(lawBatchInfo, lawCaseInfo, operator);
                    caseCount++;
                }
            }
            log.info("batchNo:{},sendCaseTransferSmsByBatch caseSize:{}", batchNo, caseCount);
        } catch (Exception e) {
            log.error("发送债转短信异常,batchNo:{}", batchNo, e);
        }
    }

    /**
     * 发送案件回购短信-by批次
     *
     * @param lawBatchInfo 批次信息
     * @param operator     操作人
     */
    private void sendCaseBuyBackSmsByBatch(LawBatchInfo lawBatchInfo, String operator) {
        String batchNo = lawBatchInfo.getBatchNo();
        try (SqlSession sqlSession = sqlSessionTemplate.getSqlSessionFactory().openSession();
             Cursor<LawCaseInfo> lawCaseInfoCursor = sqlSession.getMapper(LawCaseInfoDAO.class).selectByBatchNoAndCaseStatus(batchNo, LawCaseStatus.TO_SEND_BUY_BACK_MSG.getCode())) {
            int caseCount = 0;
            for (LawCaseInfo lawCaseInfo : lawCaseInfoCursor) {
                List<String> smsStatusList = smsRecordDAO.selectBatchStatus(lawCaseInfo.getBatchNo(), lawCaseInfo.getOrderNo(), SmsType.BUY_BACK.getCode());
                // 短信发送中或已发送成功，不可重复发送
                if (this.isSmsCanSend(smsStatusList)) {
                    this.sendCaseBuyBackSmsMq(lawBatchInfo, lawCaseInfo, operator);
                    caseCount++;
                }
            }
            log.info("batchNo:{},sendCaseBuyBackSmsByBatch caseSize:{}", batchNo, caseCount);
        } catch (Exception e) {
            log.error("发送回购短信异常,batchNo:{}", batchNo, e);
        }
    }

    /**
     * 发送消息-案件债转短信
     *
     * @param lawBatchInfo 批次信息
     * @param lawCaseInfo  案件信息
     * @param operator     操作人
     */
    private void sendCaseTransferSmsMq(LawBatchInfo lawBatchInfo, LawCaseInfo lawCaseInfo, String operator) {
        SmsSendConfig smsSendConfig = configs.getSmsSendConfig();
        // 债权主体公司全称 hgzt
        String transferSubject = lawBatchInfo.getTransferSubject();
        TransferSubjectConfig transferSubjectConfig = transferSubjectManager.getTransferSubjectConfigByTransferSubject(transferSubject);
        String hgzt = transferSubjectConfig.getName();
        // 生成短信初始记录
        SmsRecord smsRecord = generateSmsRecord(lawBatchInfo, lawCaseInfo, operator, SmsType.SELL.name(), SmsStatus.SENDING.name());
        //发送
        try {
            SendTransferSmsReq req = new SendTransferSmsReq();
            req.setUid(lawCaseInfo.getUid());
            req.setBizId(smsRecord.getBizNo());
            req.setRecMobile(smsRecord.getPhone());
            req.setTrigger(smsRecord.getTemplateCode());
            req.setOrd_no(lawCaseInfo.getOrderNo());
            req.setCus_nam(smsRecord.getCusNam());
            req.setRd_nam(lawCaseInfo.getGuaCmp());
            req.setZr_nam(smsRecord.getAssignedSubject());
            req.setBnk_no(lawCaseInfo.getBnkNam());
            req.setHgzt(hgzt);
            log.info("send sms-start：{} {}", req, smsSendConfig.getExchange());
            rabbitTemplate.convertAndSend(smsSendConfig.getExchange(), null, req);
        } catch (Exception e) {
            log.error("发送债转短信异常,orderNo:{}", lawCaseInfo.getOrderNo(), e);
            smsRecord.setSmsStatus(SmsStatus.FAIL.name());
            smsRecord.setSendMessage("债转短信消息发送失败");
        }
        // 保存发送记录
        smsRecordDAO.insertSelective(smsRecord);
    }

    /**
     * 发送消息-案件回购短信
     *
     * @param lawBatchInfo 批次信息
     * @param lawCaseInfo  案件信息
     * @param operator     操作人
     */
    private void sendCaseBuyBackSmsMq(LawBatchInfo lawBatchInfo, LawCaseInfo lawCaseInfo, String operator) {
        // 债权主体公司全称
        String transferSubject = lawBatchInfo.getTransferSubject();
        TransferSubjectConfig transferSubjectConfig = transferSubjectManager.getTransferSubjectConfigByTransferSubject(transferSubject);
        // 生成短信初始记录
        SmsRecord smsRecord = this.generateSmsRecord(lawBatchInfo, lawCaseInfo, operator, SmsType.BUY_BACK.getCode(), SmsStatus.SENDING.getCode());
        // 发送
        try {
            SendBuyBackSmsReq req = new SendBuyBackSmsReq();
            req.setUid(lawCaseInfo.getUid());
            req.setBizId(smsRecord.getBizNo());
            req.setRecMobile(smsRecord.getPhone());
            req.setTrigger(smsRecord.getTemplateCode());
            req.setOrd_no(lawCaseInfo.getOrderNo());
            req.setCus_nam(smsRecord.getCusNam());
            req.setZr_nam(smsRecord.getAssignedSubject());
            String transferSubjectName = transferSubjectConfig.getName();
            req.setHgzt(transferSubjectName);
            SmsSendConfig smsSendConfig = configs.getSmsSendConfig();
            log.info("send sms-start:{},exchange:{}", JsonUtil.writeValueAsString(req), smsSendConfig.getExchange());
            rabbitTemplate.convertAndSend(smsSendConfig.getExchange(), null, req);
        } catch (Exception e) {
            log.error("发送回购短信异常,orderNo:{}", lawCaseInfo.getOrderNo(), e);
            smsRecord.setSmsStatus(SmsStatus.FAIL.name());
            smsRecord.setSendMessage("回购短信消息发送失败");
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
    private boolean isSmsCanSend(List<String> smsStatusList) {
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

    private SmsRecord generateSmsRecord(LawBatchInfo lawBatchInfo, LawCaseInfo lawCaseInfo, String operator, String smsType, String smsStatus) {
        SmsRecord smsRecord = new SmsRecord();
        smsRecord.setBatchNo(lawCaseInfo.getBatchNo());
        smsRecord.setUid(lawCaseInfo.getUid());
        smsRecord.setTransferSubject(lawCaseInfo.getSubMai());
        smsRecord.setAssignedSubject(lawBatchInfo.getAssignedSubject());
        smsRecord.setCompanyCode(lawCaseInfo.getCompanyCode());
        smsRecord.setBizNo(IdUtil.fastSimpleUUID());
        smsRecord.setCompanyShortName(lawCaseInfo.getCompanyShortName());
        smsRecord.setOrderNo(lawCaseInfo.getOrderNo());
        smsRecord.setPhone(lawCaseInfo.getRegMob());
        smsRecord.setCusNam(lawCaseInfo.getCusNam());
        smsRecord.setSmsType(smsType);
        smsRecord.setSmsStatus(smsStatus);
        smsRecord.setSendAt(new Date());
        smsRecord.setCreatedBy(operator);
        smsRecord.setUpdatedBy(operator);
        SmsTemplateConfig smsTemplateConfig = this.getSmsTemplateByCase(lawCaseInfo);
        smsRecord.setTemplateCode(smsTemplateConfig.getTemplateCode());
        // 法诉
        smsRecord.setBusinessType(BusinessType.LAW.getCode());
        return smsRecord;
    }

}
