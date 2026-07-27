package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 勋章展示返回参数
 */
@Data
public class BadgeShowResp {
    @ApiModelProperty("勋章码")
    private String badgeKey;

    @ApiModelProperty("勋章展示名称")
    private String badgeShowName;

    @ApiModelProperty("勋章名称")
    private String badgeName;

    @ApiModelProperty("勋章图标")
    private String badgeIconUrl;

    @ApiModelProperty("勋章达成描述")
    private String achievementDescription;

    @ApiModelProperty("发放时间")
    @JSONField(format = "yyyy.MM.dd")
    private Date grantDate;

    @ApiModelProperty("勋章佩戴状态")
    private String badgeAdornStatus;

    @ApiModelProperty("勋章佩戴状态描述")
    private String badgeAdornStatusDesc;

    @ApiModelProperty("徽章流水号")
    private String badgeSerial;

    @ApiModelProperty("用户达成值")
    private String userAchievement;

}
