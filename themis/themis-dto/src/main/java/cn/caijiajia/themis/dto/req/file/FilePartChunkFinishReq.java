package cn.caijiajia.themis.dto.req.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * FilePartChunkFinishReq
 *
 * @author qiumingli
 */
@ApiModel(value = "FilePartChunkFinishReq", description = "分片上传文件完成")
@Data
public class FilePartChunkFinishReq implements Serializable {
    private static final long serialVersionUID = -3418241076145257574L;
    @ApiModelProperty("文件临时Id，前端生成，保证全局唯一")
    @NotBlank(message = "文件临时Id不能为空")
    private String uploadId;
    @ApiModelProperty("分块大小")
    @NotNull(message = "分块大小不能为空")
    private List<ETagReq> partList;
    @ApiModelProperty("文件名称，包含文件后缀")
    private String fileName;
    @ApiModelProperty("文件地址")
    private String key;

    @Data
    public static class ETagReq {
        @ApiModelProperty("分块编号")
        @NotBlank(message = "分块编号不能为空")
        private int partNumber;
        @ApiModelProperty("文件的内容戳")
        @NotBlank(message = "文件的内容戳不能为空")
        private String eTag;
        @ApiModelProperty("分块大小")
        private long partSize;
        @ApiModelProperty("分块CRC")
        private Long partCRC;
    }
}
