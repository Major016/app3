package cn.caijiajia.collectioncore.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @author wdy
 * @date 2022-02-23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualitySelfParamVo{

    @ApiModelProperty("自定义参数编码")
    private String selfParamCode;

    @ApiModelProperty("自定义参数名称")
    private String selfParamName;

    @ApiModelProperty("自定义参数类型")
    private String selfParamType;

    private List<SelfParam> paramList;

    @ApiModelProperty("自定义参数为枚举类型的枚举值")
    private List<Map<String, String>> enumItemMapList;

    @ApiModelProperty("自定义参数枚举类值")
    private List<SelfParamValues> paramValuesList;

    @Data
    public static class SelfParam{
        @ApiModelProperty("自定义参数编码")
        private String selfParamCode;

        @ApiModelProperty("自定义参数名称")
        private String selfParamName;

        private List<SelfParamValues> enumItemList;
    }

    @Data
    public static class SelfParamValues{
        private String enumCode;

        private String enumName;

        private String enabled;
    }
}
