package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 奖惩列表查询请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BehaviorListReq extends PageRequest{

    private static final long serialVersionUID = 7744996999312581735L;

    @ApiModelProperty("处理日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date dealDate;

    @ApiModelProperty("员工号")
    private String employeeNo;

    @ApiModelProperty("员工姓名")
    private String realName;

    @ApiModelProperty("业务线")
    private String tenantCode;

}
