package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.model.SmsTemplateEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @ Author     ：mmzs.
 * @ Date       ：Created in 12:00 2020/12/8
 * @ Description：
 * @ Modified By：
 * @Version: $
 */
@Data
public class SmsTemplateResponse extends SmsTemplateEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("模板代码")
    private String templateCode;

    @ApiModelProperty("模板名称")
    private String templateName;

    @ApiModelProperty("逾期阶段")
    private String overdueStage;

    @ApiModelProperty("模板内容")
    private String templateContent;
}
