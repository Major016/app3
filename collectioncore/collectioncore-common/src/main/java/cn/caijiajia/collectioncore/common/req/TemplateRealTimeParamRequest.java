package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author andone1024
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TemplateRealTimeParamRequest {



    @NotBlank
    @ApiModelProperty("uid")
    private String uid;


    @NotEmpty
    @ApiModelProperty("模板参数列表key")
    private List<String> templateRealTimeParamKeys;


}
