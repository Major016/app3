package cn.caijiajia.aresplus.dto.resp.outsource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 通过机构Id获取公司Id响应
 *
 * @author shijianpeng
 */
@ApiModel(value = "OutSourceCompanyIdResp", description = "通过机构Id获取公司Id响应")
@Data
public class OutSourceCompanyIdResp implements Serializable {
    private static final long serialVersionUID = -1962151635040992476L;
    @ApiModelProperty(value = "公司Id")
    private List<Long> companyIdList;
}