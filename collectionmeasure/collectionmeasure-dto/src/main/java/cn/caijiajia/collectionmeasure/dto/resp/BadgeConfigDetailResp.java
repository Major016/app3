package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 勋章详情
 * @author sukailiang
 * @date 2023/09/08
 * description: SupplierAddReq
 */
@Getter
@Setter
public class BadgeConfigDetailResp {

    @ApiModelProperty("徽章代码")
    private String badgeKey;

    @ApiModelProperty("徽章名称")
    private String badgeName;

    @ApiModelProperty("徽章展示名称")
    private String badgeShowName;

    @ApiModelProperty("徽章类型")
    private Integer badgeType;

    @ApiModelProperty("徽章图片地址")
    private String badgeIconUrl;

    @ApiModelProperty("有效期开始时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date effectTime;

    @ApiModelProperty("有效期结束时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date expireTime;

    @ApiModelProperty("达成描述")
    private String achieveDesc;

    @ApiModelProperty("发放方式")
    private Integer issueType;

    @ApiModelProperty("方案")
    private String planCode;

    @ApiModelProperty("方案描述")
    private String planCodeDesc;

    @ApiModelProperty("运算符号")
    private String achieveSymbol;

    @ApiModelProperty("达成条件")
    private String achieveResult;

    @ApiModelProperty("业务线(租户)")
    private String tenantCode;

    @ApiModelProperty("有效期类型")
    private String validType;

}
