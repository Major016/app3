package cn.caijiajia.aresplus.dto.resp.file;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * FileResp
 *
 * @author shijianpeng
 */
@Data
public class FileResp implements Serializable {
    private static final long serialVersionUID = -5035329429481926076L;
    @ApiModelProperty("文件Id密文")
    private String fileIdEn;
    @ApiModelProperty("文件名称")
    private String fileName;
    @ApiModelProperty("文件Id")
    private Long fileId;
}
