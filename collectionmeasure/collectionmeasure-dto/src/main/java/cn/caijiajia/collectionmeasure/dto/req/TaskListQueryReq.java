package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import java.util.Date;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/28 15:29
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskListQueryReq extends PageRequest {
    private static final long serialVersionUID = 6358285080115630622L;
    @ApiModelProperty("任务状态")
    private String taskStatus;
    @ApiModelProperty(value = "方案code", required = true)
    @NotBlank(message = "方案code不能为空")
    private String planCode;
    @ApiModelProperty("开始日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date timeStart;
    @ApiModelProperty("结束日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date timeEnd;

}
