package cn.caijiajia.aresplus.dto.req.ai;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * ai查询相似度真正访问ai接口的请求参数
 */
@Data
public class AiViewSimilarityReq {

    @ApiModelProperty(value = "用户id")
    private List<String> uids;

    @ApiModelProperty(value = "图片base64编码")
    private List<String> base64_images;

}
