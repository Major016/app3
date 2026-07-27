package cn.caijiajia.aresplus.dto.req.negotiate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;

/**
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentUploadReq implements Serializable {
    private static final long serialVersionUID = -3142549297787585503L;
    @ApiModelProperty(value = "文件")
    @NotEmpty
    private byte[] file;
    @ApiModelProperty(value = "名称")
    @NotBlank
    private String fileName;
    @ApiModelProperty(value = "文件头")
    private String fileContentType;
}
