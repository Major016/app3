package cn.caijiajia.aresplus.domain.bo.file;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * FileInfo
 *
 * @author shijianpeng
 */
@Data
public class FileInfo implements Serializable {
    private static final long serialVersionUID = 8438083543754532968L;
    /**
     * 文件IdEn
     */
    @ApiModelProperty(value = "文件IdEn")
    private String fileIdEn;
    /**
     * 文件名称
     */
    @ApiModelProperty(value = "文件名称")
    private String fileName;
    /**
     * 文件内容[Base64]
     */
    @ApiModelProperty(value = "文件内容[Base64]")
    private String fileBase64;
}
