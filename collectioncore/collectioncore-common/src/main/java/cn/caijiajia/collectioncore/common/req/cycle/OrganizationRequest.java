package cn.caijiajia.collectioncore.common.req.cycle;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "RecordingCheckRequest", description = "组织架构对象")
public class OrganizationRequest {

    @NotNull
    @ApiModelProperty("部门id")
    private String id;

    @NotNull
    @ApiModelProperty("部门名称")
    private String name;

    @NotNull
    @ApiModelProperty("父部门code，若无，则为''")
    private String parent;

    @NotNull
    @ApiModelProperty("部门leader的id")
    private String leader;
}
