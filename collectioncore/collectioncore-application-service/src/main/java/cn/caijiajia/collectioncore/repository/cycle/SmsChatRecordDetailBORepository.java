package cn.caijiajia.collectioncore.repository.cycle;

import cn.caijiajia.collectioncore.config.configuration.SwitchConfigs;
import cn.caijiajia.collectioncore.domain.bo.XunHuanMergeResultMsg;
import cn.caijiajia.collectioncore.domain.enums.cycle.QualityDataTypeEnum;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle.SmsChatRecordDetailMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcPhoneMsg;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.SmsChatRecordDetail;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.SmsChatRecordMain;
import cn.caijiajia.collectioncore.producer.XunHuanMergeProducer;
import cn.caijiajia.collectioncore.service.cycle.PushQualityOrderService;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/08
 */
@Repository
@Slf4j
public class SmsChatRecordDetailBORepository {

    public static final String STAFF = "s";

    public static final String CUSTOMER = "c";

    @Autowired
    private SmsChatRecordDetailMapper smsChatRecordDetailMapper;

    @Autowired
    private SmsChatRecordMainBORepository smsChatRecordMainBORepository;

    @Autowired
    private XunHuanMergeProducer xunHuanMergeProducer;

    @Autowired
    private SwitchConfigs switchConfigs;

    public Integer add(SmsChatRecordDetail smsChatRecordDetail) {
        if (Objects.nonNull(smsChatRecordDetail)) {
            return smsChatRecordDetailMapper.save(smsChatRecordDetail);
        }
        return 0;
    }

    public Integer addAll(List<SmsChatRecordDetail> smsChatRecordDetails) {
        if (CollectionUtils.isNotEmpty(smsChatRecordDetails)) {
            smsChatRecordDetailMapper.setCharsetToUtf8mb4();
            return smsChatRecordDetailMapper.saveAll(smsChatRecordDetails);
        }
        return 0;
    }

    public List<SmsChatRecordDetail> loadBySessionId(String sessionId) {
        Condition<SmsChatRecordDetail> condition = new Condition<>(SmsChatRecordDetail.class);
        condition.and().andEqual(SmsChatRecordDetail::getSmsSessionId, sessionId);
        return smsChatRecordDetailMapper.findAllByCondition(condition);
    }

    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public boolean addSmsInfo(SmsChatRecordMain smsChatRecordMain, List<PcPhoneMsg> pcPhoneMsgs) {
        if (smsChatRecordMain == null || CollectionUtils.isEmpty(pcPhoneMsgs)) {
            log.error("param is null,smsChatRecordMain[{}],pcPhoneMsgs size[{}]", smsChatRecordMain, CollectionUtils.isEmpty(pcPhoneMsgs) ? 0 : pcPhoneMsgs.size());
            return Boolean.FALSE;
        }
        SmsChatRecordMain sameData = smsChatRecordMainBORepository.loadByCondition(smsChatRecordMain);
        if (sameData != null) {
            log.error("smsChatRecordMain is already exist [{}]", JSON.toJSONString(sameData));
            return Boolean.TRUE;
        }
        List<SmsChatRecordDetail> smsChatRecordDetailList = new ArrayList<>();
        Integer addSmsChatRecordMainResult = smsChatRecordMainBORepository.add(smsChatRecordMain);
        if (addSmsChatRecordMainResult.equals(1)) {
            pcPhoneMsgs.forEach(item -> {
                SmsChatRecordDetail smsChatRecordDetail = SmsChatRecordDetail.builder()
                        .smsSessionId(smsChatRecordMain.getId())
                        .role(item.isSend() ? STAFF : CUSTOMER)
                        .sendTime(item.getSendOrReceiveDate() == 0 ? null : new Date(item.getSendOrReceiveDate()))
                        .contentType(QualityDataTypeEnum.TEXT.getCode())
                        .content(item.getMsgContent())
                        .externalId(item.getPhoneMsgId())
                        .build();
                smsChatRecordDetailList.add(smsChatRecordDetail);
            });
        } else {
            log.error("add smsChatRecordMain error,body[{}]", JSON.toJSONString(smsChatRecordMain));
        }
        if (CollectionUtils.isNotEmpty(smsChatRecordDetailList)) {
            Integer addSmsChatRecordDetailResult = addAll(smsChatRecordDetailList);
            if (addSmsChatRecordDetailResult.equals(smsChatRecordDetailList.size())) {
                return Boolean.TRUE;
            } else {
                log.error("addSmsChatRecordDetail fail,smsSessionId[{}],success num:[{}]", smsChatRecordMain.getId(), smsChatRecordDetailList.size());
                throw new CjjClientException(ErrorResponseConstant.INSERT_SMS_OR_WECHAT_DETAIL_ERROR_CODE, ErrorResponseConstant.INSERT_SMS_OR_WECHAT_DETAIL_ERROR_MSG);
            }
        } else {
            log.error("sms detail is null,wechatSessionId[{}]", smsChatRecordMain.getId());
            throw new CjjClientException(ErrorResponseConstant.INSERT_SMS_OR_WECHAT_DETAIL_ERROR_CODE, ErrorResponseConstant.INSERT_SMS_OR_WECHAT_DETAIL_ERROR_MSG);
        }
    }

    public void sendTextMq(SmsChatRecordMain smsChatRecordMain) {
        if (Boolean.TRUE.equals(switchConfigs.getMerseSmsSwitch())) {
            XunHuanMergeResultMsg xunHuanMergeResultMsg = XunHuanMergeResultMsg.builder()
                    .uid(StringUtils.isEmpty(smsChatRecordMain.getUid()) ? PushQualityOrderService.UNKNOWN_999 : smsChatRecordMain.getUid())
                    .staffId(smsChatRecordMain.getStaffId())
                    .textId(smsChatRecordMain.getId())
                    .textType(QualityDataTypeEnum.MSG_TYPE.getCode())
                    .textDate(DateUtil.convertDateToStr(smsChatRecordMain.getBeginTime(), DateUtil.DATE_FORMAT))
                    .build();
            xunHuanMergeProducer.sendMergeSmsOrWechatResultEvent(xunHuanMergeResultMsg);
        }
    }

}
