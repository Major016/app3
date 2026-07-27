package cn.caijiajia.aresplus.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;

/**
 * @author shijianpeng
 */
@ApiModel("通用文件上传方法【字节流】请求")
@Data
public class FileUploadReq implements Serializable {
    private static final long serialVersionUID = 1452391777929478361L;
    @ApiModelProperty(value = "分类")
    @NotBlank
    private String category;
    @ApiModelProperty(value = "文件")
    @NotEmpty
    private byte[] file;
    @ApiModelProperty(value = "名称")
    @NotBlank
    private String fileName;
    @ApiModelProperty(value = "文件头")
    private String fileContentType;
}
