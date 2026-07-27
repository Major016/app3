package cn.caijiajia.textengine.feignclient.kbcore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 查询技能详情请求
 *
 * @author zhangshixi + claude
 * @since 2026-03-03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillDetailRequest {

    /**
     * 租户标识
     */
    private String tenant;

    /**
     * 技能查询列表（至少一项）
     */
    private List<SkillQueryItem> skillQueryItems;
}
