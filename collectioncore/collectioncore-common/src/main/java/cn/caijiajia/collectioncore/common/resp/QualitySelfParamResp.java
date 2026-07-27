package cn.caijiajia.collectioncore.common.resp;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author wdy
 * @date 2022-06-28
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "QualitySelfParamResp", description = "自定义参数定义响应实体")
public class QualitySelfParamResp {

    /**
     * code
     */
    private String code="200";
    /**
     * msg
     */
    private String msg="ok";
    /**
     * data
     */
    private List<QualitySelfParam> data;


    @NoArgsConstructor
    @Data
    public static class QualitySelfParam{
        /**
         * key
         */
        private String key;
        /**
         * name
         */
        private String name;
        /**
         * type
         */
        private String type;
        /**
         * required
         */
        private Boolean required;
    }
}
