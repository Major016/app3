package cn.caijiajia.textengine.feignclient.kbcore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 技能元数据响应
 *
 * @author zhangshixi + claude
 * @since 2026-03-03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillMetaResponse {

    /**
     * 技能编码
     */
    private String skillCode;

    /**
     * 技能名称
     */
    private String skillName;

    /**
     * 技能描述
     */
    private String skillDesc;

    /**
     * Tools 列表
     */
    private List<String> tools;

    /**
     * 等级标签列表
     */
    private List<String> levelTags;

    /**
     * 技能分类
     */
    private String category;

    /**
     * Reference 列表（仅名称和描述）
     */
    private List<RefMeta> references;
}
