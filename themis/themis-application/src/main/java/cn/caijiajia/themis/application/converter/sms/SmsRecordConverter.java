package cn.caijiajia.themis.application.converter.sms;

import cn.caijiajia.themis.application.utils.PrivacyUtil;
import cn.caijiajia.themis.domain.enums.SmsStatus;
import cn.caijiajia.themis.domain.enums.SmsType;
import cn.caijiajia.themis.dto.resp.sms.SmsRecordResp;
import cn.caijiajia.themis.dto.vo.law.LawSmsReceiptExcelVo;
import cn.caijiajia.themis.dto.vo.law.SmsTemplateVO;
import cn.caijiajia.themis.domain.config.SmsTemplateConfig;
import cn.caijiajia.themis.infrastructure.themis.pojo.SmsRecord;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import java.util.List;
import java.util.Objects;

/**
 * SmsRecordConverter
 *
 * @author dengyuanshuai
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SmsRecordConverter {

    /**
     * To sms template vo list.
     *
     * @param smsTemplateConfigList the sms template config list
     * @return the list
     */
    List<SmsTemplateVO> toSmsTemplateVO(List<SmsTemplateConfig> smsTemplateConfigList);

    /**
     * smsRecord2LawSmsReceiptExcelVo
     *
     * @param smsRecord the sms record
     * @return LawSmsReceiptExcelVo law sms receipt excel vo
     */
    LawSmsReceiptExcelVo smsRecord2LawSmsReceiptExcelVo(SmsRecord smsRecord);

    /**
     * smsRecord2LawSmsReceiptExcelVo后置操作
     *
     * @param smsRecord            the sms record
     * @param lawSmsReceiptExcelVo the law sms receipt excel vo
     */
    @AfterMapping
    default void smsRecord2LawSmsReceiptExcelVoAfter(SmsRecord smsRecord, @MappingTarget LawSmsReceiptExcelVo lawSmsReceiptExcelVo) {
        if (StringUtils.isNotBlank(smsRecord.getPhone())) {
            lawSmsReceiptExcelVo.setPhone(PrivacyUtil.encryptMobile(smsRecord.getPhone()));
        }
    }

    /**
     * smsRecord2LawSmsRecordResp
     *
     * @param smsRecord the sms record
     * @return SmsRecordResp
     */
    SmsRecordResp smsRecord2LawSmsRecordResp(SmsRecord smsRecord);

    /**
     * smsRecord2LawSmsRecordResp 后置操作
     *
     * @param smsRecord     the sms record
     * @param smsRecordResp the law sms record resp
     */
    @AfterMapping
    default void smsRecord2LawSmsRecordRespAfter(SmsRecord smsRecord, @MappingTarget SmsRecordResp smsRecordResp) {
        // 手机号脱敏
        if (StringUtils.isNotBlank(smsRecord.getPhone())) {
            smsRecordResp.setPhone(PrivacyUtil.encryptMobile(smsRecord.getPhone()));
        }
        // 短信类型
        SmsType smsType = SmsType.getByCode(smsRecord.getSmsType());
        if (Objects.nonNull(smsType)) {
            smsRecordResp.setSmsType(smsType.getDesc());
        }
        // 短信状态
        SmsStatus smsStatus = SmsStatus.getByName(smsRecord.getSmsStatus());
        if ((Objects.nonNull(smsStatus))) {
            smsRecordResp.setSmsStatus(smsStatus.getDesc());
        }
    }


}
