package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.entity.domain.UserTag;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @Auther: xiaqun
 * @Description: 案件调整类型返回对象
 * @Date: 2:49 下午 2020/11/20
 */

@Data
public class CaseAdjustTypeResponse {
    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "类型名称")
    private String name;

    @ApiModelProperty(value = "客户标签集合")
    private Set<UserTag> userTags;

    @ApiModelProperty(value = "释放的标签集合")
    private Set<UserTag> delTags;

    @ApiModelProperty(value = "at")
    private List<String> at = new ArrayList<>();

    @ApiModelProperty(value = "ct")
    private List<String> ct = new ArrayList<>();

    @ApiModelProperty(value = "释放的at")
    private List<String> delAt = new ArrayList<>();

    @ApiModelProperty(value = "释放的ct")
    private List<String> delCt = new ArrayList<>();

    @ApiModelProperty(value = "注记")
    private String note;

    @ApiModelProperty(value = "状态")
    private CommonState status;

    @ApiModelProperty(value = "审核状态")
    private ApplyStatus applyStatus;

    @ApiModelProperty(value = "修改人")
    private String agentName;

    @ApiModelProperty(value = "修改人代号")
    private String agentCode;

    @ApiModelProperty(value = "修改时间")
    private Date maintainDate;

    @ApiModelProperty(value = "复核人")
    private String reviewerName;

    @ApiModelProperty(value = "复核人代号")
    private String reviewerCode;

    @ApiModelProperty(value = "复核时间")
    private Date reviewerDate;
}
