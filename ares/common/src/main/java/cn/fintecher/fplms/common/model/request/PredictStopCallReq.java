package cn.fintecher.fplms.common.model.request;

import lombok.Data;

@Data
public class PredictStopCallReq {
    /**
     * 指旺联系人id
     */
    private Long contId;
    /**
     * 客户的uid
     */
    private String uid;
    /**
     * 联系人姓名
     */
    private String name;
    /**
     * 联系人电话
     */
    private String phone;
    /**
     * 停催方式
     */
    private String type;
}
