package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xiongzixuan.
 * @date 2022/3/18.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkPhoneTaskInfoReq {

    /**
     * 任务id
     */
    private String taskId;

    /**
     * 表示任务是否成果
     */
    private Boolean success;

    /**
     * 任务失败的原因
     */
    private String errMsg;

    /**
     * 扩展信息
     */
    private String extra;

    /**
     * 状态字段，code=0时表示成果
     */
    private String code;

    /**
     * 操作类型：dial-电话，sendSms-短信
     */
    private String operateType;

    private String id;          // 事件id, 这是一个UUID
    private String occurTime;   // 事件发生时间, 是一个long型时间戳
    private String type;       // 事件类型, 一个字符串表明
    private String tenantId;   // 事件租户ID
    private String eventVersion; // 事件版本号
}
