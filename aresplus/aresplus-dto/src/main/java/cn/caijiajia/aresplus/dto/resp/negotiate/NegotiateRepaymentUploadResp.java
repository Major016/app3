package cn.caijiajia.aresplus.dto.resp.negotiate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentUploadResp implements Serializable {
    private static final long serialVersionUID = 2049291027448511240L;
    @ApiModelProperty(value = "文件")
    private Long fileId;
}
