package cn.caijiajia.aresplus.domain.bo.file;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * PictureFile
 *
 * @author shijianpeng
 */
@Data
public class PictureFile implements Serializable {
    private static final long serialVersionUID = -7433172493903856339L;
    @ApiModelProperty(value = "图片类型")
    private String photoType;
    @ApiModelProperty(value = "文件Base64")
    private String fileBase64;
}