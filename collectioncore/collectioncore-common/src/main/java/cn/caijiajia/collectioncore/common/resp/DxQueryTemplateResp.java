package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 该类用于表示查询模板的响应对象
 * 它包含了查询模板操作的返回信息和数据
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DxQueryTemplateResp {

    /**
     * 话术模板code
     */
    private String code;

    /**
     * 话术模板描述
     */
    private String desc;
}
