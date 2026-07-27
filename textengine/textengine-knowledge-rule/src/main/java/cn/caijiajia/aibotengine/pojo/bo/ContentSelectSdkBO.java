package cn.caijiajia.aibotengine.pojo.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * 内容选择 SDK BO
 *
 * @author zengfan
 * @date 2026/04/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentSelectSdkBO {

    private String cardType;
    private String onlyResult;
    private String noResult;
    private int inquiryFrequencyThreshold;
    private List<ApiFieldMapping> apiFieldMappingList;
    private String customApi;
    private String uniqueField;
    private String resultText;
    private List<String> levelStringResult;
    private List<TableRender> tableRenderList;

    /**
     * API字段映射
     *
     * @author zengfan
     * @date 2026/04/20
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ApiFieldMapping {
        private String apiType;
        private String apiField;
    }

    /**
     * 表格渲染
     *
     * @author zengfan
     * @date 2026/04/20
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TableRender {
        private String key;
        private String value;
    }


}
