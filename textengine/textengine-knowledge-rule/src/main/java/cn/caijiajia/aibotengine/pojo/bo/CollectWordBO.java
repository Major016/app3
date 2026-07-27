package cn.caijiajia.aibotengine.pojo.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 收集单词博
 *
 * @author wangdayong
 * @date 2025/11/17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CollectWordBO {


    //UED http://wiki.caijj.net/pages/viewpage.action?pageId=354372526
    /**
     * 用户连续输入次数阈值
     */
    private String inquiryFrequencyThreshold;
    /**
     * 要收集的词槽
     */
    private String collectedWordSlots;
    /**
     * 要收集的词槽话术
     */
    private String wordSlotsSpeech;
}
