package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.domain.QApplyCategoryConfig;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Objects;

/**
 * @Author: jian.li
 * @Description: 审批类型查询Request
 * @Date 2018/10/23
 */
@Data
public class ApplyCategoryConfigQueryRequestBase extends BaseCommonSearchRequest {


    @ApiModelProperty(notes = "审批类型")
    private ApplyCategory applyCategory;

    @ApiModelProperty(value = "状态")
    private CommonState commonState;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QApplyCategoryConfig qApplyCategoryConfig = QApplyCategoryConfig.applyCategoryConfig;

        if (Objects.nonNull(this.applyCategory)) {
            booleanBuilder.and(qApplyCategoryConfig.applyCategory.eq(this.applyCategory));
        }
        if (Objects.nonNull(this.commonState)) {
            booleanBuilder.and(qApplyCategoryConfig.commonState.eq(this.commonState));
        }
        return booleanBuilder;
    }
}
