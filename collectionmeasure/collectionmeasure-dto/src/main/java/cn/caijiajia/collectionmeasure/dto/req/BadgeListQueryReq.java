package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 勋章查询请求参数
 * @author sukailiang
 * @date 2023/09/08
 * description: SupplierAddReq
 */
@Getter
@Setter
public class BadgeListQueryReq extends PageRequest{

    private static final long serialVersionUID = -997601836188337032L;

    @ApiModelProperty("徽章代码")
    private String badgeKey;

    @ApiModelProperty("徽章流水号")
    private String achieveNo;

    @ApiModelProperty("用户名列表")
    private List<String> userNames;

    @ApiModelProperty("达成起始日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtStart;

    @ApiModelProperty("达成结束日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtEnd;

    @ApiModelProperty("发放起始日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date grantDateStart;

    @ApiModelProperty("发放结束日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date grantDateEnd;

    @ApiModelProperty("状态")
    private List<Integer> statuses;

    @ApiModelProperty("业务线(租户)")
    private List<String> tenantCodes;
}
