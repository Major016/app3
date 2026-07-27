package cn.caijiajia.collectioncore.domain.bo;

import cn.caijiajia.collectioncore.common.req.deepspeaker.AiRobotDialogueStep;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 场景详情配置
 * 包含性格类型、社会身份、用户画像和对话流程
 *
 * @author system
 * @date 2025/10/22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScenarioDetail {

    /**
     * 性格类型列表
     * 例如：怀疑型、犹豫型、专业型、价格敏感型
     */
    @Builder.Default
    private List<String> personalityType = new ArrayList<>();

    /**
     * 社会身份列表
     * 例如：个体经营户、宝妈、宝爸、上班族、待业中
     */
    @Builder.Default
    private List<String> socialIdentity = new ArrayList<>();

    /**
     * 用户画像配置
     * Key: 字段名称
     * Value: 字段配置详情
     */
    @Builder.Default
    private Map<String, UserProfileField> userProfile = new HashMap<>();

    /**
     * 对话流程步骤列表
     * 按顺序定义对话的各个阶段
     */
    @Builder.Default
    private List<AiRobotDialogueStep> conversationFlow = new ArrayList<>();

    /**
     * 获取指定字段的用户画像配置
     *
     * @param fieldName 字段名称
     * @return 字段配置，如果不存在返回null
     */
    public UserProfileField getUserProfileField(String fieldName) {
        if (fieldName == null || userProfile == null) {
            return null;
        }
        return userProfile.get(fieldName);
    }

    /**
     * 检查是否包含指定性格类型
     *
     * @param personality 性格类型
     * @return 是否包含
     */
    public boolean hasPersonalityType(String personality) {
        return personalityType != null && personalityType.contains(personality);
    }

    /**
     * 检查是否包含指定社会身份
     *
     * @param identity 社会身份
     * @return 是否包含
     */
    public boolean hasSocialIdentity(String identity) {
        return socialIdentity != null && socialIdentity.contains(identity);
    }
}