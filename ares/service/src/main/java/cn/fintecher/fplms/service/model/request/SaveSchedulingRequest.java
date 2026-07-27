package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.managentment.QUser;
import cn.fintecher.fplms.entity.managentment.UserScheduling;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @Author hankins
 * @Date 2021/6/16 14:22
 * @Desc
 */
@Data
public class SaveSchedulingRequest extends BaseCommonSearchRequest {

    @ApiModelProperty("用户id")
    @NotEmpty(message = "请选择用户")
    private List<Long> userId;

    @ApiModelProperty("排班开始日期")
    @NotNull(message = "请选择开始时间和结束时间")
    private String schedulingBeginDate;

    @NotNull(message = "请选择开始时间和结束时间")
    @ApiModelProperty("排班结束日期")
    private String schedulingEndDate;

    @ApiModelProperty("是否参与分案")
    private String partScheduling;

    @ApiModelProperty("排班")
    private String scheduling;

    @ApiModelProperty("排休")
    private String schedulingRest;

    @ApiModelProperty(value = "年假")
    private String annualLeave;

    @ApiModelProperty("事假")
    private String compassionateLeave;

    @ApiModelProperty("病假")
    private String sickLeave;

    @ApiModelProperty("其他")
    private String schedulingOther;

    @ApiModelProperty("备注")
    private String remake;
    @Override
    public BooleanBuilder generateQueryBuilder() {


        return new BooleanBuilder();
    }
}
