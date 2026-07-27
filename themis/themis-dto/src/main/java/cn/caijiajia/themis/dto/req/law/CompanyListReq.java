package cn.caijiajia.themis.dto.req.law;

import cn.caijiajia.themis.dto.req.PageReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * CompanyListReq
 *
 * @author shijianpeng
 */
@ApiModel(value = "CompanyListReq", description = "公司列表请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class CompanyListReq extends PageReq {
    private static final long serialVersionUID = 6691904168944271032L;
    @ApiModelProperty("公司简称")
    private String shortName;
    @ApiModelProperty("公司Code")
    private String companyCode;
    @ApiModelProperty("状态")
    private String status;
    @ApiModelProperty("公司类型")
    private String type;
}
