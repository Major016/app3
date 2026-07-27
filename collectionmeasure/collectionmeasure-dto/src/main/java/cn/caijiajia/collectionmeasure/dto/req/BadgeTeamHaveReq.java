package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Date;
import java.util.List;

/**
 * 团队徽章墙展示
 */
@Getter
@Setter
public class BadgeTeamHaveReq {

    private static final long serialVersionUID = -997601836188337032L;

    @ApiModelProperty("用户名称")
    private String userName;
    @ApiModelProperty("租户编码")
    private String tenantCode;
    @ApiModelProperty("下级名称")
    private List<String> underlingNames;
    @ApiModelProperty("数量")
    private Integer count;
}
