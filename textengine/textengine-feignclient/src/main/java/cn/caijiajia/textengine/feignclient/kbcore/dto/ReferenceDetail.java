package cn.caijiajia.textengine.feignclient.kbcore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Reference 详情
 *
 * @author zhangshixi + claude
 * @since 2026-03-03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReferenceDetail {

    /**
     * Reference 编码
     */
    private String refCode;

    /**
     * Reference 名称
     */
    private String refName;

    /**
     * Reference 描述
     */
    private String refDesc;

    /**
     * Reference 详情内容
     */
    private String content;
}
