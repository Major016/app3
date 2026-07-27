package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 勋章试算列表参数
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/24 15:34
 */
@Data
public class BadgeTrialQueryReq extends PageRequest {

    private static final long serialVersionUID = -997600836181337032L;

    @ApiModelProperty("租户")
    @NotNull(message = "tenantCode不能为空")
    private String tenantCode;

    @ApiModelProperty("徽章编码")
    @NotNull(message = "badgeKey不能为空")
    private String badgeKey;

    @ApiModelProperty("状态")
    private List<Integer> taskStatuses;

    @ApiModelProperty("创建起始日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtStart;

    @ApiModelProperty("创建结束日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtEnd;
}
