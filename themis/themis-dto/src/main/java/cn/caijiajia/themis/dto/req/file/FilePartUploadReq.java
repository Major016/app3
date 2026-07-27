package cn.caijiajia.themis.dto.req.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * FilePartUploadReq
 *
 * @author shijianpeng
 */
@ApiModel(value = "FilePartUploadReq", description = "分片上传文件请求")
@Data
public class FilePartUploadReq implements Serializable {
    private static final long serialVersionUID = -3418241076145257574L;
    @ApiModelProperty("文件临时Id，前端生成，保证全局唯一")
    @NotBlank(message = "文件临时Id不能为空")
    private String fileTmpId;
    @ApiModelProperty("文件名称，包含文件后缀")
    private String fileName;
    @ApiModelProperty("文件总份数")
    @NotNull(message = "文件总份数不能为空")
    private Integer totalPart;
    @ApiModelProperty("当前份数")
    @NotNull(message = "当前份数不能为空")
    private Integer currentPart;
    @ApiModelProperty("文件")
    @NotNull(message = "文件不能为空")
    private MultipartFile file;
}
