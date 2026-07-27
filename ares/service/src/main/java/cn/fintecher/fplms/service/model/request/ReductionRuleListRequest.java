package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.domain.QReductionRule;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 减免规则列表请求
 *
 * @author shijianpeng
 */
@ApiModel(value = "ReductionRuleListRequest", description = "减免规则列表请求")
@Data
public class ReductionRuleListRequest implements Serializable {
    private static final long serialVersionUID = 4320578012775256624L;
    @ApiModelProperty(value = "规则代码")
    private List<String> codes;
    @ApiModelProperty(value = "规则名称")
    private List<String> names;
    @ApiModelProperty(value = "状态")
    private Integer status;
    @ApiModelProperty(value = "页码")
    @NotNull
    private Integer page;
    @ApiModelProperty(value = "页大小")
    @NotNull
    private Integer size;

    public BooleanBuilder generateBooleanBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (CollectionUtils.isNotEmpty(codes)) {
            if (codes.size() == 1) {
                booleanBuilder.and(QReductionRule.reductionRule.code.like(codes.get(0) + "%"));
            } else {
                booleanBuilder.and(QReductionRule.reductionRule.code.in(codes));
            }
        }
        if (CollectionUtils.isNotEmpty(names)) {
            if (names.size() == 1) {
                booleanBuilder.and(QReductionRule.reductionRule.name.like(names.get(0) + "%"));
            } else {
                booleanBuilder.and(QReductionRule.reductionRule.name.in(names));
            }
        }
        if (status != null) {
            booleanBuilder.and(QReductionRule.reductionRule.status.eq(status));
        }
        return booleanBuilder;
    }

}
