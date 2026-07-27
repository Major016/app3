package cn.caijiajia.aresplus.dto.req.outsource;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * OutSourceCompanyRequest
 *
 * @author shijianpeng
 */
@Data
public class OutSourceCompanyCodeReq implements Serializable {
    private static final long serialVersionUID = -5182247927640056549L;
    @ApiModelProperty(value = "机构Id")
    private List<Long> deptIdList;
    @ApiModelProperty(value = "公司Id")
    private List<Long> companyIdList;
}