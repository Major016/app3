package cn.caijiajia.aresplus.dto.model;

import lombok.Data;

/**
 * @author admin
 */
@Data
public class NotarySignStatusCallbackReq {

    /**
     * 借款人单笔借款对应的借据号/订单号/业务编号
     */
    private String ioUid;

    /**
     * 公证业务ID
     */
    private String busId;

    /**
     * 签署状态事件类型
     */
    private String eventType;

    /**
     * 事件的时间
     */
    private String time;

    /**
     * 事件名称，主要包含如下三种事件：
     * - 预览法律文书
     * - 点击“同意签署”按钮
     * - 意愿视频核验
     */
    private String event;

    /**
     * 事件描述，返回意愿视频核验的结果
     */
    private String description;
}
