package cn.caijiajia.aresplus.dto.req.outsource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * 通过机构Id获取公司Id请求
 *
 * @author shijianpeng
 */
@ApiModel(value = "OutSourceCompanyIdReq", description = "通过机构Id获取公司Id请求")
@Data
public class OutSourceCompanyIdReq implements Serializable {
    private static final long serialVersionUID = -8823831087778597099L;
    @ApiModelProperty(value = "机构Id")
    @NotEmpty(message = "机构Id不能为空")
    private List<Long> deptIdList;
}