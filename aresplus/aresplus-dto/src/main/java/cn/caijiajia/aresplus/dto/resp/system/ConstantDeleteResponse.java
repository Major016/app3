package cn.caijiajia.aresplus.dto.resp.system;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 常量删除
 *
 * @author shijianpeng
 */
@Data
public class ConstantDeleteResponse implements Serializable {
    private static final long serialVersionUID = -7659697046306279399L;
    @ApiModelProperty("错误Id")
    private List<String> errorList;
}
