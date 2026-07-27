package cn.caijiajia.collectionmeasure.application.job.perform.config;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * 身份管理平台数据资源配置
 * @author sukailiang
 * @date 2025/08/25
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthDataSourceConfigDTO {
    /**
     * 资源树编码
     */
    @ApiModelProperty(value = "资源树编码")
    private String resourceTreeCode;

    /**
     * 数据资源类型编码
     */
    @ApiModelProperty(value = "数据资源类型编码")
    private String dataResourceTypeCode;

    /**
     * 数据资源列表
     */
    @ApiModelProperty(value = "数据资源列表")
    private List<DataNode> dataNodes;

    /**
     * 身份管理平台数据资源配置节点信息
     * @author sukailiang
     * @date 2025/08/25
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DataNode {

        /**
         * 数据资源类型编码
         */
        @ApiModelProperty(value = "数据资源编码")
        private String dataResourceCode;

        /**
         * 数据资源类型编码
         */
        @ApiModelProperty(value = "数据资源名称")
        private String dataResourceName;

        /**
         * 资源树节点编码
         */
        @ApiModelProperty(value = "资源树节点编码")
        private String resourceTreeNodeCode;
    }
}
