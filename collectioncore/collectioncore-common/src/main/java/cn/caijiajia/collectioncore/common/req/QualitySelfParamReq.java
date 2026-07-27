package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author wdy
 * @date 2022-03-01
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QualitySelfParamReq{

    @ApiModelProperty("自定义参数编码")
    private String selfParamCode;

    @ApiModelProperty("自定义参数输入值")
    private List<String> selfParamInputValue;
}
