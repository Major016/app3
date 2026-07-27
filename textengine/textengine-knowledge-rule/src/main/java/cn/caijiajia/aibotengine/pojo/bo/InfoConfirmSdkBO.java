package cn.caijiajia.aibotengine.pojo.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * 信息确认SDK BO
 *
 * @author zengfan
 * @date 2026/04/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InfoConfirmSdkBO {


    /**
     * UED http://wiki.caijj.net/pages/viewpage.action?pageId=354372526
     * 信息展示模板
     */
    private String informationDisplayModule;
    /**
     * 用户连续输入阈值
     */
    private String inquiryFrequencyThreshold;
    /**
     * 不确认时回复话术
     */
    private String unsureReplyScript;
    /**
     * 语料标签
     */
    private List<CorpusLabel> corpusLabelList;


    /**
     * 语料库标签
     *
     * @author zengfan
     * @date 2026/04/20
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CorpusLabel {
        private String corpus;
        private String labelStatus;
    }


}
