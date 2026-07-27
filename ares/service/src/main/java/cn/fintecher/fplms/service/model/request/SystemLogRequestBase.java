package cn.fintecher.fplms.service.model.request;


import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.managentment.QSystemLog;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.Objects;

/**
 * @Author: qijigui
 * @Date: 2018-09-07 18:07
 * @Description:
 */
@ApiModel("查询日志参数")
@Data
public class SystemLogRequestBase extends BaseCommonSearchRequest {

    @ApiModelProperty("说明")
    private String remark;

    @ApiModelProperty("操作员")
    private String userRealName;

    @ApiModelProperty("操作开始时间")
    private Date operatorTimeStart;

    @ApiModelProperty("操作结束时间")
    private Date operatorTimeEnd;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QSystemLog qSystemLog = QSystemLog.systemLog;
        if (StringUtils.isNotBlank(this.remark)) {
            booleanBuilder.and(qSystemLog.remark.contains(this.remark));
        }
        if (StringUtils.isNotBlank(this.userRealName)) {
            booleanBuilder.and(qSystemLog.operatorRealName.contains(this.userRealName));
        }
        if (Objects.nonNull(this.operatorTimeStart)) {
            booleanBuilder.and(qSystemLog.operateTime.goe(this.operatorTimeStart));
        }
        if (Objects.nonNull(this.operatorTimeEnd)) {
            booleanBuilder.and(qSystemLog.operateTime.loe(this.operatorTimeEnd));
        }
        return booleanBuilder;
    }
}
