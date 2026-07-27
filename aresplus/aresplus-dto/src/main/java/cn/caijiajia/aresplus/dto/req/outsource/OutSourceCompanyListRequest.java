package cn.caijiajia.aresplus.dto.req.outsource;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * OutSourceCompanyRequest
 *
 * @author shijianpeng
 */
@ApiModel(value = "OutSourceCompanyListRequest", description = "公司列表请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class OutSourceCompanyListRequest extends PageRequest {
    private static final long serialVersionUID = -1031258561871722949L;
    @ApiModelProperty(value = "适用手别")
    private String handLevelLike;
    @ApiModelProperty(value = "公司简称")
    private String companyName;
    @ApiModelProperty(value = "公司Code")
    private List<String> companyCodeList;
    @ApiModelProperty(value = "状态")
    private String status;
}
