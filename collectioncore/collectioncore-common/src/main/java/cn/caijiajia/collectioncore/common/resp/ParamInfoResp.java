package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParamInfoResp {

    /**
     * 参数key
     */
    private String apiField;

    /**
     * 参数名字
     */
    private String fieldName;

    /**
     * 标签key
     */
    private String featureKey;

    /**
     * 取数来源
     */
    private String fetchValueSource;

    /**
     * 创建人
     */
    private String updatedBy;
    /**
     * 是否强校验
     */
    private Boolean required;
    /**
     * 非强校验时兜底默认值
     */
    private String defaultValue;
}
