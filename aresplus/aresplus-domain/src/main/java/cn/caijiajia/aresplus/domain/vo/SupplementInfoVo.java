package cn.caijiajia.aresplus.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplementInfoVo {

    @ApiModelProperty("图片类型")
    private String ImageTypeName;

    @ApiModelProperty("图片类型")
    private String ImageType;

    @ApiModelProperty("图片id")
    private String imageId;

}
