package cn.caijiajia.aresplus.dto.vo.contract;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * FaceAgreementVO
 *
 * @author shijianpeng
 */
@Data
public class FaceAgreementVO implements Serializable {
    private static final long serialVersionUID = 3577018085720287054L;
    @ApiModelProperty(value = "协议名称")
    private String name;
    @ApiModelProperty(value = "协议内容")
    private String content;
}