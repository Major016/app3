package cn.caijiajia.collection.common.constant.outsource;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BatchStatusEnum {

    INIT(1, "INIT", "初始化"),
    SYNCING(2, "SYNCING", "同步中"),
    SYNC_COMPLETE(3, "SYNC_COMPLETE", "同步完成"),
    SYNC_FAILURE(4, "SYNC_FAILURE", "同步失败"),
    OUTSOURCING(5, "OUTSOURCING", "委外中"),
    OUTSOURCED(6, "OUTSOURCED", "委外完成"),
    OUTSOURCING_FAILURE(7, "OUTSOURCING_FAILURE", "委外失败"),
    REPOST_COMPLETE(9, "REPOST_COMPLETE", "补推成功"),
    REPOST_FAILURE(10, "REPOST_FAILURE", "补推失败"),
    DELETE(8, "DELETE", "已作废");

    private int code;
    private String value;
    private String label;

}
