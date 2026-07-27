package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.managentment.QSystemParam;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.annotation.Id;

import javax.validation.constraints.NotNull;
import java.util.Objects;

/**
 * @Author : SunHao
 * @Description : 系统参数查询请求
 * @Date : 2018/9/5.
 */

@Data
public class SearchSystemParamRequestBase extends BaseCommonSearchRequest {
    @Id
    @ApiModelProperty(notes = "id")
    @NotNull(message = "{id.is.required}")
    private Long id;

    @ApiModelProperty(notes = "参数名称")
    private String paramName;

    @ApiModelProperty(notes = "参数状态")
    private CommonState paramStatus;

    @ApiModelProperty(notes = "参数Code")
    private String paramCode;

    @ApiModelProperty(notes = "参数值")
    private String paramValue;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QSystemParam qSystemParam = QSystemParam.systemParam;
        if (StringUtils.isNotBlank(this.paramName)) {
            booleanBuilder.and(qSystemParam.paramName.contains(this.paramName));
        }
        if (Objects.nonNull(this.paramStatus)) {
            booleanBuilder.and(qSystemParam.paramStatus.eq(this.paramStatus));
        }
        if (StringUtils.isNotBlank(this.paramCode)) {
            booleanBuilder.and(qSystemParam.paramCode.contains(this.paramCode));
        }
        if (StringUtils.isNotBlank(this.paramValue)) {
            booleanBuilder.and(qSystemParam.paramValue.eq(this.paramValue));
        }
        return booleanBuilder;
    }
}
