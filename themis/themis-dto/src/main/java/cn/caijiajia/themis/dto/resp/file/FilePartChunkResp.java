package cn.caijiajia.themis.dto.resp.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * FilePartChunkResp
 *
 * @author qiumingli
 */
@ApiModel(value = "FilePartChunkResp", description = "分片上传文件")
@Data
public class FilePartChunkResp implements Serializable {
    private static final long serialVersionUID = -3418241076145257574L;
    @ApiModelProperty("分块编号")
    private int partNumber;
    @ApiModelProperty("文件的内容戳")
    private String eTag;
    @ApiModelProperty("分块大小")
    private long partSize;
    @ApiModelProperty("分块CRC")
    private Long partCRC;
}
