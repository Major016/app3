package cn.caijiajia.collectioncore.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author wdy
 * @date 2022-02-21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClassifyDefineVo implements Serializable {

    private static final long serialVersionUID = -8624771630134987397L;

    @ApiModelProperty("违规分类编码")
    private String classifyCode;

    @ApiModelProperty("违规分类名称")
    private String classifyName;
}
