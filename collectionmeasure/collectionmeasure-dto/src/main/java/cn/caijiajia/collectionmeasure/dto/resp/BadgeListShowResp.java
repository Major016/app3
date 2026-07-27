package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 勋章列表展示响应
 */
@Getter
@Setter
public class BadgeListShowResp {

    @ApiModelProperty("徽章流水号")
    private String achieveNo;

    @ApiModelProperty("用户名")
    private String userName;

    @ApiModelProperty("徽章代码")
    private String badgeKey;

    @ApiModelProperty("徽章名称")
    private String badgeName;

    @ApiModelProperty("徽章展示名称")
    private String badgeShowName;

    @ApiModelProperty("状态")
    private Integer status;

    @ApiModelProperty("状态描述")
    private String badgeStatusDesc;

    @ApiModelProperty("达成时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("发放时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date grantDate;

    @ApiModelProperty("发放审核人")
    private String grantAuditor;

    @ApiModelProperty("领取时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date receiveDate;

    @ApiModelProperty("业务线(租户)")
    private String tenantCode;

    @NotNull
    @ApiModelProperty("业务线(租户)描述")
    private String tenantCodeDesc;

}
