package cn.caijiajia.aibotengine.pojo.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 回复 SDK bo
 *
 * @author zengfan
 * @date 2026/04/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReplySdkBO {


    /**
     * 是否使用总结模型 1是 0否
     */
    private String useSummaryModel;
    /**
     * 回复内容
     */
    private String replyContent;



}
