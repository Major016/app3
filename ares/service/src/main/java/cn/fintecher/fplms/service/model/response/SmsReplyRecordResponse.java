package cn.fintecher.fplms.service.model.response;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;


/**
 * AI催记响应
 *
 * @author qiumingli
 */
@Data
public class SmsReplyRecordResponse implements Serializable {
    private static final long serialVersionUID = 5028531372424919570L;
    @ApiModelProperty("总记录数")
    private Long totalElements;
    @ApiModelProperty("短信回复数据")
    private List<Info> content;

    /**
     * 短信回复数据
     */
    @Data
    public static class Info implements Serializable {
        private static final long serialVersionUID = 5073800082208714396L;
        @ApiModelProperty("通知中心回复流水id")
        private String id;
        @ApiModelProperty("号码")
        private String mobile;
        @ApiModelProperty("催收时间")
        @JSONField(format = "yyyy-MM-dd HH:mm:ss")
        private Date time;
        @ApiModelProperty("内容")
        private String content;
    }
}
