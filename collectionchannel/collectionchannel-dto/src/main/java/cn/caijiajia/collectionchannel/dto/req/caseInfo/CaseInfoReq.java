package cn.caijiajia.collectionchannel.dto.req.caseInfo;

import cn.caijiajia.collectionchannel.dto.req.BaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 案件信息
 *
 * @author shijianpeng
 */
@ApiModel("案件信息请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class CaseInfoReq extends BaseReq {
    private static final long serialVersionUID = -1638933384680503836L;
    @ApiModelProperty("uid")
    @NotBlank
    private String uid;
    @ApiModelProperty("订单")
    private List<String> loanNoList;

    @ApiModelProperty("是否过滤过程标、处置标")
    private Boolean filterTagType = false;
}
