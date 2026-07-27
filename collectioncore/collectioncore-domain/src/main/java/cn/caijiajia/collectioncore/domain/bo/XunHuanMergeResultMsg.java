package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class XunHuanMergeResultMsg {


    /**
     * 文本会话id
     */
    private Long textId;

    /**
     * 文本类型（短信 MSG、微信 WECHAT）
     */
    private String textType;

    /**
     * 客户uid
     */
    private String uid;

    /**
     * 坐席userName
     */
    private String staffId;

    /**
     * 文本日期
     */
    private String textDate;

}
