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
 * @author liuxiang2640
 * @date 2022/3/31
 * description: 获取Asr识别结果请求实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AsrResultRequest", description = "获取Asr识别结果请求实体")
public class AsrResultRequest {

    @NotNull
    @ApiModelProperty("source_id集合")
    private List<String> data;



}
