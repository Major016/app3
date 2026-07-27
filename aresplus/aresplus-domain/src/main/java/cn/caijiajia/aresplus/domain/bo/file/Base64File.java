package cn.caijiajia.aresplus.domain.bo.file;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * Base64File
 *
 * @author shijianpeng
 */
@Data
public class Base64File implements Serializable {
    private static final long serialVersionUID = -1969669174390105042L;
    @ApiModelProperty(value = "文件头")
    private String contentType;
    @ApiModelProperty(value = "文件Base64")
    private String fileBase64;
}
