package cn.caijiajia.textengine.feignclient.kbcore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 技能查询项
 *
 * @author zhangshixi + claude
 * @since 2026-03-03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillQueryItem {

    /**
     * 技能名称
     */
    private String skillName;

    /**
     * Reference 名称列表
     */
    private List<String> refNames;
}
