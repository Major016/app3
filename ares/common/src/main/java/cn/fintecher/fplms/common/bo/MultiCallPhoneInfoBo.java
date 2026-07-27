package cn.fintecher.fplms.common.bo;

import cn.fintecher.fplms.common.annotation.ExcelAnno;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.PhoneType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.Date;

/**
 * MultiCallPhoneInfoBo
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MultiCallPhoneInfoBo {

    private Long id;


    /**
     * 客户号，也是案件号
     */
    private String caseNumber ;

    /**
     * 客户姓名
     */
    private String customerName;


    /**
     * 联系人姓名
     */
    private String contName;

    /**
     * 联系人信息值，也就是手机号
     */
    private String contValue;

    /**
     * 社会关系
     */
    private String socialRelation;

    /**
     * 号码关系：本人、紧急联系人、一般联系人
     */
    private String contactRelation;

    /**
     * 号码新旧类型
     */
    private String type;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 联系人电话类型
     */
    private PhoneType phoneType;

    /**
     * 最近联系时间
     */
    private Date latelyContactTime;

    /**
     * 最近接通时间
     */
    private Date latelyAnswerTime;

    /**
     * 最近电话码
     */

    private String phoneCode;


    /**
     * 停催短信标记
     */
    private CommonFlag pauseSms;

    /**
     * 停催短信时间
     */
    private Date pauseSmsDate;

    /**
     * 停催短信到期时间
     */
    private Date pauseSmsDueDate;

    /**
     * 停催电话标记
     */
    private CommonFlag pausePhone;

    /**
     * 停催电话时间
     */
    private Date pausePhoneDate;

    /**
     * 停催电话到期时间
     */
    private Date pausePhoneDueDate;

    /**
     * 催记同步标志
     */
    private String syncFlag;

    /**
     * 操作人Id
     */
    private Long operatorId;

    /**
     * 操作人姓名
     */
    private String operatorRealName;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改时间
     */
    private Date updatedAt;

    /**
     * 通话id
     */
    private String callId;

    /**
     * 线路前缀
     */
    private String phoneCircuitPrefix;

    /**
     * 外显号码
     */
    private String callingNumber;

    /**
     * 业务场景码
     */
    private String businessCode;

    /**
     * 是否参与策略展示1:参与，0不参与
     */
    private Integer showStrategyFlag;
}
