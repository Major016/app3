package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.InnerCaseState;
import cn.fintecher.fplms.common.enums.ReasonCode;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author: chengyuanbo
 * @Description: 案件查找request
 * @Date 2020/12/01
 */
@Data
public class CaseQueryRequest {

    @ApiModelProperty(value = "案件号")
    private String caseNumber;

    @ApiModelProperty(value = "事件类型")
    private String eventType;

    @ApiModelProperty(value = "事件详情")
    private String eventDetail;

}
