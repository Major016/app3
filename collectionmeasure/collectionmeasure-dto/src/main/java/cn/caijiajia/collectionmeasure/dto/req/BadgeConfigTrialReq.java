package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * 勋章试算请求参数
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/24 15:34
 */
@Data
public class BadgeConfigTrialReq implements Serializable {
    private static final long serialVersionUID = -7483198568719586138L;
    @ApiModelProperty("勋章code")
    @NotNull(message = "勋章code不能为空")
    private String badgeKey;

    @ApiModelProperty("业务线")
    @NotNull(message = "业务线不能为空")
    private String tenantCode;

    @ApiModelProperty("试算日期")
    @NotNull(message = "试算日期不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date measureDate;
}
