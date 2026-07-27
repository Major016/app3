package cn.caijiajia.themis.dto.vo.system;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 字典
 *
 * @author shijianpeng
 */
@Data
public class DictVO implements Serializable {
    private static final long serialVersionUID = 2529132155784557053L;
    @ApiModelProperty("名称")
    private String name;
    @ApiModelProperty("code")
    private String code;
}
