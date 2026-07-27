package cn.caijiajia.collectioncore.common.req.cycle;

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
 * @date 2022/04/07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "RecordingCheckMainRequest", description = "组织架构对象请求主体")
public class OrganizationMainRequest {

    @NotNull
    @ApiModelProperty("请求list")
    private List<OrganizationRequest> data;
}
