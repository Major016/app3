package cn.caijiajia.collectionengine.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/12/30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendModelMsg {
    private List<RecommendScoreInfoBo> data;
    private Long createTime;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecommendScoreInfoBo{

        private Long agent;

        private String uid;

        private String caseNumber;

        private Double score;
    }
}
