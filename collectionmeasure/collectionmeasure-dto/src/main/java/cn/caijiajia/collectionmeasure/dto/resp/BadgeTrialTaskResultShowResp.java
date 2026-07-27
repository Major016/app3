package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * BadgeTrialTaskResultShowResp
 * @author sukailiang
 * @date 2023/09/08
 * description: SupplierAddReq
 */
@Getter
@Setter
public class BadgeTrialTaskResultShowResp {

    @ApiModelProperty("序号")
    private String index;

    @ApiModelProperty("用户名")
    private String userName;

    @ApiModelProperty("徽章代码")
    private String badgeKey;

    @ApiModelProperty("徽章名称")
    private String badgeName;

    @ApiModelProperty("徽章达成时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("用户方案值")
    private String planResult;
}
