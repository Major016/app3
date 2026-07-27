package cn.caijiajia.aresplus.domain.vo;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YiXunCallRecordVo {

    /**
     * 亿讯返回唯一标识
     */
    private String connId;

    /**
     * 呼叫类型
     */
    private String callType;

    /**
     * 催收电话流水id
     */
    private String callId;


    /**
     * 主叫号码
     *
     */
    private String ani;

    /**
     * 被叫号码
     */
    private String dnis;

    /**
     * 拨打时间
     */
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date  callDialTime;

    /**
     * 应答时间
     */
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date callAnswerTime;

    /**
     * 开始时间
     */
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date callStartTime;

    /**
     * 结束时间
     */
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date callEndTime;

    /**
     * 振铃时长
     */
    private String ringDuration;
    /**
     * 通话时长
     */
    private String callDuration;
    /**
     * 外呼结果
     */
    private String callResult;
    /**
     * 联系人id
     */
    private String contId;

    /**
     * 亿讯uuid
     */
    private String callUUID;

    /**
     * 客户号
     */
    private String caseNumber;

    private String userData;
}
