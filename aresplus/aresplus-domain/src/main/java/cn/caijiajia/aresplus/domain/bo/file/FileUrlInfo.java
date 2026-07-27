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
public class FileUrlInfo implements Serializable {
    private static final long serialVersionUID = 7871639352837264810L;
    /**
     * 文件名称
     */
    @ApiModelProperty(value = "文件名称")
    private String fileName;
    /**
     * 下载Url
     */
    @ApiModelProperty(value = "下载Url")
    private String fileDownLoadUrl;
}