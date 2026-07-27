package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 手动触发Job的req
 */
@Data
@ToString
public class RunJobReq {

    @ApiModelProperty("Job名称")
    @NotEmpty(message = "Job名称不能为空")
    private String JobName;

    @ApiModelProperty("线路场景")
    @NotEmpty(message = "线路场景不能为空")
    private String bizScene;

    @ApiModelProperty("batchNo")
    private String batchNo;
}
