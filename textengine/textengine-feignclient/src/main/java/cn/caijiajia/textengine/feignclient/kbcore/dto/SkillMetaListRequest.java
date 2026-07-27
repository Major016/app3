package cn.caijiajia.textengine.feignclient.kbcore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 查询技能列表请求
 *
 * @author zhangshixi + claude
 * @since 2026-03-03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillMetaListRequest {

    /**
     * 租户标识
     */
    private String tenant;

    /**
     * 等级标签列表
     */
    private List<String> levelTags;
}
