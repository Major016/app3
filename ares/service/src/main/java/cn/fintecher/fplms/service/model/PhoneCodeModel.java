package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.State;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author shijianpeng
 */
@Data
public class PhoneCodeModel {
    private Long id;
    @ApiModelProperty("电话码")
    private String telephoneCode;
    @ApiModelProperty("电话码释义")
    private String phoneCodeParaphrase;
    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    @ApiModelProperty("修改时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
    @ApiModelProperty("行动码")
    private String actionCode;
    @ApiModelProperty("行动码释义")
    private String actionCodeParaphrase;
    @ApiModelProperty("是否联系到人")
    private State isCanContactPerson;
    @ApiModelProperty("是否联系到本人")
    private State isCanContactSelf;
    @ApiModelProperty("优先级")
    private String priority;
    @ApiModelProperty("启用状态")
    private CommonState enabledStatus;
    @ApiModelProperty("承诺金额与复核时间是否必填")
    private CommonFlag moneyTimeRequire;
    @ApiModelProperty("操作人Id")
    private Long operatorId;
    @ApiModelProperty("操作人姓名")
    private String operatorRealName;
    @ApiModelProperty("是否是ptp YES是 NO否")
    private State ptpStatus;
    @ApiModelProperty("催收方式")
    private String collectionType;
    @ApiModelProperty("用途")
    private String purpose;
    @ApiModelProperty("systemTime")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date systemTime;
    @ApiModelProperty("是否可见")
    private Integer visible;

}
