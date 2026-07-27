package cn.fintecher.fplms.common.model.request;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 剧本推荐查询请求
 *
 * @author Vinson
 * @date 2025/09/11 15:00
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScriptRecommendQueryReq {

    /**
     * 客户uid
     */
    @ApiModelProperty(value = "客户uid")
    @NotBlank(message = "客户UID不能为空")
    private String uid;


}
