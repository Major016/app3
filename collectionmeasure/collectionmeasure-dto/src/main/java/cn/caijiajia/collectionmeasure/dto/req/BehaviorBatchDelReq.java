package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BehaviorBatchDelReq {

    @ApiModelProperty("ids")
    @NotNull
    private List<Long> ids;

}
