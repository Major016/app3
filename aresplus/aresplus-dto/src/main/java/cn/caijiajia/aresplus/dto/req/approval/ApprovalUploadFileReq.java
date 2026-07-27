package cn.caijiajia.aresplus.dto.req.approval;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;

/**
 * 审批文件上传请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "审批文件上传请求")
@Data
public class ApprovalUploadFileReq implements Serializable {
    private static final long serialVersionUID = -6536997202408646490L;
    @ApiModelProperty(value = "文件")
    @NotEmpty(message = "文件不能为空")
    private byte[] file;
    @ApiModelProperty(value = "文件名称")
    @NotBlank(message = "文件名称不能为空")
    private String fileName;
    @ApiModelProperty(value = "文件头")
    private String fileContentType;
}
