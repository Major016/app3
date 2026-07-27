package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.State;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Data
public class PhoneCodeResponse {

    @ApiModelProperty("电话码id")
    private Long id;

    @ApiModelProperty("电话码")
    private String phoneCode;

    @ApiModelProperty("电话码释义")
    private String phoneCodeParaphrase;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    private Date updatedAt;

    @ApiModelProperty("行动码")
    private String actionCode;

    @ApiModelProperty("行动码释义")
    private String actionCodeParaphrase;

    @ApiModelProperty("是否联系到人")
    private String isCanContactPerson;

    @ApiModelProperty("是否联系到本人")
    private State isCanContactSelf;

    @ApiModelProperty("优先级")
    private String priority;

    @ApiModelProperty("启用状态")
    @Enumerated(EnumType.STRING)
    private CommonState enabledStatus;


    @ApiModelProperty("操作人Id")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    private String operatorRealName;

}
