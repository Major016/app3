package cn.caijiajia.collection.form;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by xuhualong on 2017/2/11.
 */
@ApiModel(value = "录音记录")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RecordV2 {

    private String id;
    private String callid;
    private String device;
    private String caller;
    private String duration;
    private String companyid;
    private String groupid;
    @JSONField(name = "record_start_time")
    private String recordStartTime;
    private String agentid;
    private String qtimestart;
    private String qtimeent;
    @JSONField(name = "caller_province")
    private String callerProvince;
    private String dir;
    @JSONField(name = "caller_city")
    private String callerCity;
    private String createtime;
    private String mediano;
    private String called;
    @JSONField(name = "hangup_cause")
    private String hangupCause;
    @JSONField(name = "start_stamp")
    private String startStamp;
    @JSONField(name = "ringing_stamp")
    private String ringingStamp;
    @JSONField(name = "answer_stamp")
    private String answerStamp;
    @JSONField(name = "end_stamp")
    private String endStamp;
    private String keypress;
    private String operatorId;
    private String recordurl;


}
