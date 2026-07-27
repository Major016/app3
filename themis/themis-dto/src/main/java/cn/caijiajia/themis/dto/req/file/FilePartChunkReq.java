package cn.caijiajia.themis.dto.req.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * FilePartChunkReq
 *
 * @author shijianpeng
 */
@ApiModel(value = "FilePartChunkReq", description = "分片上传文件")
@Data
public class FilePartChunkReq implements Serializable {
    private static final long serialVersionUID = -3418241076145257574L;
    @ApiModelProperty("文件临时Id，前端生成，保证全局唯一")
    @NotBlank(message = "文件临时Id不能为空")
    private String uploadId;
    @ApiModelProperty("分块序号从1开始")
    @NotNull(message = " 分块序号不能为空")
    private Integer partNumber;
    @ApiModelProperty("分块大小")
    @NotNull(message = "分块大小不能为空")
    private Integer partSize;
    @ApiModelProperty("文件")
    @NotNull(message = "文件不能为空")
    private MultipartFile file;
    @ApiModelProperty("上传地址")
    private String key;
}
