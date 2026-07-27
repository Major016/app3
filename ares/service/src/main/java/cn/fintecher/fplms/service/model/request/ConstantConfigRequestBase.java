package cn.fintecher.fplms.service.model.request;


import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.managentment.QConstantConfig;
import cn.fintecher.fplms.entity.managentment.QSystemLog;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotBlank;
import java.util.Date;
import java.util.Objects;

/**
 * @Author: jpp
 * @Date: 2021-6-21
 * @Description:
 */
@ApiModel("常量配置")
@Data
public class ConstantConfigRequestBase extends BaseCommonSearchRequest {
    @ApiModelProperty("唯一主键")
    private Long id;

    @ApiModelProperty("主键集")
    private String idArr;

    @ApiModelProperty("常量代码")
    private String paramCode;

    @NotBlank(message = "请输入常量名称")
    @ApiModelProperty("常量名称")
    private String paramName;

    @NotBlank(message = "请输入常量值")
    @ApiModelProperty("常量值")
    private String paramValue;

    @ApiModelProperty("常量备注")
    private String description;

    @ApiModelProperty("父级常量代码")
    private String parentParamCode;

    @ApiModelProperty("常量状态(0 删除 1 启用)")
    private int paramStatus;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QConstantConfig qConstantConfig = QConstantConfig.constantConfig;
        if (StringUtils.isNotBlank(this.paramCode)) {
            booleanBuilder.and(qConstantConfig.paramCode.eq(this.paramCode.trim()));
        }
        if (StringUtils.isNotBlank(this.paramName)) {
            booleanBuilder.and(qConstantConfig.paramName.contains(this.paramName));
        }
        if (Objects.nonNull(this.parentParamCode)) {
            booleanBuilder.and(qConstantConfig.parentParamCode.eq(this.parentParamCode));
        }
        if (Objects.isNull(this.parentParamCode)) {
            booleanBuilder.and(qConstantConfig.parentParamCode.isNull().or(qConstantConfig.parentParamCode.eq("")));
        }
        if (Objects.isNull(this.paramStatus)) {
            booleanBuilder.and(qConstantConfig.paramStatus.eq(this.paramStatus));
        }
            booleanBuilder.and(qConstantConfig.paramStatus.eq(1));
        return booleanBuilder;
    }
}
