package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 下拉框回显可用方案
 * @author qiumingli
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SelectMeasurePlanResp {

    @ApiModelProperty("方案名称")
    private String planName;

    @ApiModelProperty("方案code")
    private String planCode;
}
