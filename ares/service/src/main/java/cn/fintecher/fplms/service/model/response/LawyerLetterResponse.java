package cn.fintecher.fplms.service.model.response;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class LawyerLetterResponse {

    @ApiModelProperty("电子律师函首次查阅时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date openLawyerLetterFirstTime;
    @ApiModelProperty("电子律师函发送短信时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date sendMsgTime;
    @ApiModelProperty("电子律师函流水号")
    private String lawyerLetterSerial;

}
