package cn.caijiajia.collection.common.constant.outsource;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CustomerStatusEnum {

    SYNC_COMPLETE(1, "SYNC_COMPLETE", "同步完成"),
    SYNC_FAILURE(2, "SYNC_FAILURE", "同步失败"),
    DELETE(3, "DELETE", "已剔除"),
    EDIT_COMPLETE(4, "EDIT_COMPLETE", "编辑同步");

    private int code;
    private String value;
    private String label;
}
