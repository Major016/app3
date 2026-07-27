package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.TagLevel;
import cn.fintecher.fplms.entity.domain.QTagLog;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.Column;
import java.util.Date;
import java.util.Objects;

/**
 * @Auther: xiaqun
 * @Description: 查询标签日志请求参数
 * @Date: 5:59 下午 2020/12/1
 */

@Data
public class FindTagLogRequest {
    @ApiModelProperty(value = "标签层级")
    private TagLevel tagLevel;

    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty(value = "客户号")
    private String personalNo;

    @ApiModelProperty(value = "客户姓名")
    private String customerName;

    @ApiModelProperty(value = "身份证号")
    private String idCard;

    @ApiModelProperty(value = "手机号")
    private String phoneNo;

    @ApiModelProperty(value = "currentAt")
    private String currentAt;

    @ApiModelProperty(value = "currentCt")
    private String currentCt;

    @ApiModelProperty(value = "前一次at")
    private String lastAt;

    @ApiModelProperty(value = "前一次ct")
    private String lastCt;

    @ApiModelProperty(value = "最小更新时间")
    private Date minUpdateTime;

    @ApiModelProperty(value = "最大更新时间")
    private Date maxUpdateTime;

    @ApiModelProperty(value = "申请经办代号")
    private String agentCode;

    @ApiModelProperty("申请经办姓名")
    private String agentName;

    public BooleanBuilder getBuilder() {
        BooleanBuilder builder = new BooleanBuilder();
        QTagLog qTagLog = QTagLog.tagLog;
        if (StringUtils.isNoneBlank(this.caseNumber)) {
            builder.and(qTagLog.caseInfo.caseNumber.eq(this.caseNumber));
        }
        if (StringUtils.isNoneBlank(this.personalNo)) {
            builder.and(qTagLog.personalId.eq(this.personalNo));
        }
        if (StringUtils.isNoneBlank(this.customerName)) {
            builder.and(qTagLog.customerName.like(this.customerName+"%"));
        }
        if (StringUtils.isNoneBlank(this.idCard)) {
            builder.and(qTagLog.idCard.eq(this.idCard));
        }
        if (StringUtils.isNoneBlank(this.phoneNo)) {
            builder.and(qTagLog.phoneNo.eq(this.phoneNo));
        }
        if (StringUtils.isNoneBlank(this.currentCt)) {
            builder.and(qTagLog.currentCt.like(this.currentCt+"%"));
        }
        if (StringUtils.isNoneBlank(this.currentAt)) {
            builder.and(qTagLog.currentAt.like(this.currentAt+"%"));
        }
        if (StringUtils.isNoneBlank(this.lastCt)) {
            builder.and(qTagLog.lastCt.like(this.lastCt+"%"));
        }
        if (StringUtils.isNoneBlank(this.lastAt)) {
            builder.and(qTagLog.lastAt.like(this.lastAt+"%"));
        }
        if (Objects.nonNull(this.minUpdateTime)) {
            builder.and(qTagLog.updatedAt.goe(this.minUpdateTime));
        }
        if (Objects.nonNull(this.maxUpdateTime)) {
            builder.and(qTagLog.updatedAt.loe(this.maxUpdateTime));
        }
        if (StringUtils.isNoneBlank(this.agentCode)) {
            builder.and(qTagLog.agentCode.like(this.agentCode+"%"));
        }
        if (StringUtils.isNoneBlank(this.agentName)) {
            builder.and(qTagLog.agentName.like(this.agentName+"%"));
        }
        return builder;
    }
}
