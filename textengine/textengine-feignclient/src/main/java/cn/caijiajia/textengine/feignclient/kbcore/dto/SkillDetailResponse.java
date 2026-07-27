package cn.caijiajia.textengine.feignclient.kbcore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 技能详情响应
 *
 * @author zhangshixi + claude
 * @since 2026-03-03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillDetailResponse {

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
     * 技能详情内容
     */
    private String content;

    /**
     * Reference 列表（包含详情内容）
     */
    private List<ReferenceDetail> references;
}
