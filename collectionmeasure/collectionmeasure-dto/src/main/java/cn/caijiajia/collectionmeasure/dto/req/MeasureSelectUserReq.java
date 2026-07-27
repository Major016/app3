package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @Auther: Vinson
 * @Description: 测算方案管理获取用户信息请求
 * @Date: 10:58 2023/08/05
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(value = "MeasureSelectUserReq", description = "方案管理获取用户信息请求")
public class MeasureSelectUserReq extends PageRequest{
    private static final long serialVersionUID = -7073883842285712616L;
    @NotNull(message = "测算日期不能为空")
    @ApiModelProperty(value = "测算日期", required = true)
    private Date measureDate;
    @ApiModelProperty("用户名集合")
    private List<String> userNames;
    @ApiModelProperty("队列")
    private List<String> queueNames;
    @ApiModelProperty("作业标签")
    private List<String> jobLabels;
    @ApiModelProperty("职场")
    private List<String> jobMarkets;
    @ApiModelProperty("业务线")
    private String tenantCode;
}
