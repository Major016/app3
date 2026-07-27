package cn.caijiajia.collection.common.resp.mashang;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class OpenCallTaskResp {
    private String code;

    private String message;

    private OpenCallTaskRespDetail data;


    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class OpenCallTaskRespDetail {
        private String taskCode;	               // 任务编码，长度32位
        private String taskName;	               // 任务名称
        private int taskStaus;                  // 任务状态（1-未开始，2-进行中，3-已完成，4-已终止、5-排队中、6-手动暂停、7-自动暂停）
        private int taskType;	               // 任务启动方式，1手动 2定时
        private String tenantId; 	           // 租户id
        private String robotId;	               // 机器人id
        private String robotName;	           // 机器人名称
        private String outboundNo;	           // 外呼号码
        private int outboundTotal;       	   // 外呼数量
        private int outboundProgress;     	   // 外呼进度
        private int outboundCircleType;		   // 外呼周期，默认1，weekday，目前只支持weekday=1
        private String outboundCircleValue;     // 与outboundCircleType联动，值为：1,2,3,4,5,6,7
        private String outboundTimeInterval;    // 外呼时段：[\"09:00-11:30\",\"13:30-14:00\",\"16:30-18:00\"]
        private int aiSeatsNum;     		       // ai座席数
        private int aiSeatsFlag;		           // ai资源不够是否允许拨打，默认允许 1，0不允许
        private String recallStatus;            // 允许重呼状态 15:关机 14:停机 9:占线 12:无法接通 5:未接 10:用户挂断 6:拨打失败 16:呼损 3:正在通话中
        private int maxRecallTimes;		       // 重呼次数，默认0
        private int recallPeriodMin;            // 重呼间隔（分钟），最小5分钟
    }
}
