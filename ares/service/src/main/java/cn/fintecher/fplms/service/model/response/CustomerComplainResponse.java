package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.entity.domain.CustomerComplain;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import java.util.Date;
@Data
public class CustomerComplainResponse extends CustomerComplain {
    @ApiModelProperty("最近处理人代号")
    @Column(columnDefinition = "bigint(20) comment '最近处理人代号'")
    private Long latestHandleNo;

    @ApiModelProperty("最近处理时间")
    private Date latestHandleTime;

}
