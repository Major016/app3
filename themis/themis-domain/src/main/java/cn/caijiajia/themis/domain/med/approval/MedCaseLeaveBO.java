package cn.caijiajia.themis.domain.med.approval;

import cn.caijiajia.themis.domain.constant.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 调解案件
 *
 * @author shijianpeng
 */
@Data
public class MedCaseLeaveBO {
    // 页面展示用
    /**
     * 调解流水号
     */
    private String medSerial;
    /**
     * 调解案号
     */
    private String medNo;
    /**
     * 渠道客户唯一标识
     */
    private String channelCustNo;
    /**
     * 申请人姓名
     */
    private String applyName;
    /**
     * 被申请人姓名
     */
    private String respondentName;
    /**
     * 调解金额-元
     */
    private String medMoney;
    /**
     * 调解立案日期
     */
    @JsonFormat(pattern = Constants.YYYY_MM_DD)
    private Date medFilingDate;
    /**
     * 调解员姓名
     */
    private String medOperatorName;
}
