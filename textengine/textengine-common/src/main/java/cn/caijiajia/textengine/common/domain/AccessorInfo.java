package cn.caijiajia.textengine.common.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 接入方信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccessorInfo {

    /**
     * 接入方ID
     */
    private Long id;

    /**
     * 接入方编码
     */
    private String accessorCode;

    /**
     * 接入方名称
     */
    private String accessorName;

    /**
     * API密钥
     */
    private String apiKey;
}
