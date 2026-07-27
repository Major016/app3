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
public class Record {

    @JSONField(name = "agentid")
    private String agentId;
    @JSONField(name = "antime")
    private String antime;
    @JSONField(name = "called")
    private String called;
    @JSONField(name = "caller")
    private String caller;
    @JSONField(name = "callflag")
    private String callFlag;
    @JSONField(name = "callid")
    private String callId;
    @JSONField(name = "cause")
    private String cause;
    private String device;
    private String dir;
    @JSONField(name = "phone")
    private String phone;
    private String duration;
    private String etime;
    private String stime;
    @JSONField(name = "mediano")
    private String mediaNo;
    private String recordUrl;


}
