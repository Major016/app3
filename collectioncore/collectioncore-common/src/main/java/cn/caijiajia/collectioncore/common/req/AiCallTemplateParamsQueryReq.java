package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author xiongzixuan
 * @date 2021/7/12 2:11 PM
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiCallTemplateParamsQueryReq {

    /**
     * api标识符
     */
    @ApiParam("api标识符")
    private String apiField;

    /**
     * 字段名称
     */
    @ApiParam("字段名称")
    private String fieldName;

    /**
     * 页码
     */
    @ApiParam("页码")
    @NotNull(message = "pageNum not null")
    private Integer pageNum=1;

    /**
     * 页面大小
     */
    @ApiParam("页面大小")
    @NotNull(message = "pageSize not null")
    private Integer pageSize=10;
}
