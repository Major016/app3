package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 勋章新增或者修改req
 * @author sukailiang
 * @date 2023/09/08
 * description: SupplierAddReq
 */
@Getter
@Setter
public class BadgeConfigAddOrUpdateReq {

    @NotNull
    @ApiModelProperty("徽章代码")
    private String badgeKey;

    @NotNull
    @ApiModelProperty("徽章名称")
    private String badgeName;

    @NotNull
    @ApiModelProperty("徽章展示名称")
    private String badgeShowName;

    @NotNull
    @ApiModelProperty("徽章类型")
    private Integer badgeType;

    @NotNull
    @ApiModelProperty("徽章图片地址")
    private String badgeIconUrl;

    @ApiModelProperty("长期有效 1：长期有效，2：短期有效")
    private Integer validType;

    @ApiModelProperty("有效期开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date effectTime;

    @ApiModelProperty("有效期结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date expireTime;

    @NotNull
    @ApiModelProperty("达成描述")
    private String achieveDesc;

    @NotNull
    @ApiModelProperty("发放方式")
    private Integer issueType;

    @NotNull
    @ApiModelProperty("方案")
    private String planCode;

    @NotNull
    @ApiModelProperty("运算符号")
    private String achieveSymbol;

    @ApiModelProperty("达成条件")
    private String achieveResult;

    @NotNull
    @ApiModelProperty("业务线(租户)")
    private String tenantCode;

}
