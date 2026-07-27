package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 勋章详情
 * @author sukailiang
 * @date 2023/09/08
 * description: SupplierAddReq
 */
@Getter
@Setter
public class BadgeConfigListShowResp {

    @ApiModelProperty("徽章代码")
    private String badgeKey;

    @ApiModelProperty("徽章名称")
    private String badgeName;

    @ApiModelProperty("徽章展示名称")
    private String badgeShowName;

    @ApiModelProperty("徽章类型")
    private Integer badgeType;

    @ApiModelProperty("徽章类型描述")
    private String badgeTypeDesc;

    @ApiModelProperty("状态")
    private Integer status;

    @ApiModelProperty("状态描述")
    private String statusDesc;

    @ApiModelProperty("有效期时间描述")
    private String expirationDateDesc;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("更新人")
    private String updatedBy;

    @ApiModelProperty("业务线(租户)")
    private String tenantCode;

    @ApiModelProperty("业务线(租户)描述")
    private String tenantCodeDesc;

}
