package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.domain.QFlowTask;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @Author: jian.li
 * @Description: 审批流查询Request
 * @Date 2018/10/18
 */
@Data
public class FlowTaskQueryRequestBase extends BaseCommonSearchRequest {

    @ApiModelProperty(notes = "任务名称")
    private String taskName;

    @ApiModelProperty(notes = "任务类型")
    private ApplyCategory applyCategory;

    @ApiModelProperty(value = "状态")
    private CommonState commonState;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QFlowTask qFlowTask = QFlowTask.flowTask;
        if (StringUtils.isNotBlank(this.taskName)) {
            booleanBuilder.and(qFlowTask.taskName.contains(StringUtils.trim(this.taskName)));
        }
        if (Objects.nonNull(this.applyCategory)) {
            booleanBuilder.and(qFlowTask.applyCategory.eq(this.applyCategory));
        }
        if (Objects.nonNull(this.commonState)) {
            booleanBuilder.and(qFlowTask.commonState.eq(this.commonState));
        }
        return booleanBuilder;
    }
}
