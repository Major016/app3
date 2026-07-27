package cn.caijiajia.aresplus.domain.bo.file;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * FileUrlInfo
 *
 * @author shijianpeng
 */
@Data
public class FileOssInfo implements Serializable {
    private static final long serialVersionUID = 7871639352837264810L;
    /**
     * 文件名称
     */
    @ApiModelProperty(value = "文件名称")
    private String fileName;
    /**
     * oss路径
     */
    @ApiModelProperty(value = "oss路径")
    private String ossPath;

    /**
     * 桶名字
     */
    @ApiModelProperty(value = "桶名字")
    private String bucketName;
}