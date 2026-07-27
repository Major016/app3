package cn.caijiajia.collectioncore.common.resp;

import cn.caijiajia.collectioncore.common.vo.AiCallTemplateParamsVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author xiongzixuan
 * @date 2021/7/12 5:32 PM
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AiCallTemplateParamsListResp",description = "模版管理列表返回体")
public class AiCallTemplateParamsListResp {

    /**
     * 分页总数
     */
    @ApiModelProperty("分页总数")
    private long total;

    /**
     * 当前页数据
     */
    @ApiModelProperty("当前页数据")
    private List<AiCallTemplateParamsVo> data;
}
