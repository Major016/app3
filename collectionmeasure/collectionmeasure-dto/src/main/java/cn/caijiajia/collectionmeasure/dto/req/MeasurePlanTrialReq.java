package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/24 15:34
 */
@Data
public class MeasurePlanTrialReq implements Serializable {
    private static final long serialVersionUID = -7483198568719586138L;
    @ApiModelProperty("方案code")
    @NotNull(message = "方案code不能为空")
    private String planCode;
    @ApiModelProperty("试算日期")
    @NotNull(message = "试算日期不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date measureDate;
    @ApiModelProperty("试跑员工工号集合")
    private List<String> employeeNos;
}
