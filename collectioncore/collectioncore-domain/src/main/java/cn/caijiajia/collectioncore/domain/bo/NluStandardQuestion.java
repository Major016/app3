package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * NluStandardQuestion
 * @author liuxiang2640
 * @date 2024/6/21
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NluStandardQuestion {

    /**
     * 标准问
     */
    private List<String> standardQuestion;
    /**
     * 捷通表中是否查到了标准问
     */
    private Boolean queryStandardQuestionSuccess;

}
