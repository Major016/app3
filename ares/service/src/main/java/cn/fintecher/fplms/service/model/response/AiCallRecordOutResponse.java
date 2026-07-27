
package cn.fintecher.fplms.service.model.response;

import cn.caijiajia.riskfeaturecube.common.utils.PageBean;
import cn.fintecher.fplms.service.utils.DateUtils;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * AI催记外部响应
 *
 * @author shijianpeng
 */
public class AiCallRecordOutResponse extends CollectionCoreResultResponse<PageBean<AiCallRecordOutResponse.AiCallRecordDto>> {
    private static final long serialVersionUID = -6489121613280061727L;

    @Data
    public static class AiCallRecordDto {

        @ApiModelProperty("渠道名称")
        private String channelName;

        @ApiModelProperty("手机号码")
        private String mobile;

        @ApiModelProperty("接听状态")
        private String answerStatus;

        @ApiModelProperty("供应商实际拨打出去的时间")
        @JSONField(format = DateUtils.YMDHMS2)
        private Date callTime;

        @ApiModelProperty("沟通结果")
        private String communicationResult;

        @ApiModelProperty("客户标签")
        private String customTag;

        @ApiModelProperty("AI呼叫任务流水号")
        private String bizSerial;

        @ApiModelProperty("本地录音URL")
        private String recordLocalUrl;

        @ApiModelProperty("供应商侧话务结果唯一流水号")
        private String callSerial;
    }
}
