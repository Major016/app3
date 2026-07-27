package cn.caijiajia.aresplus.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author shijianpeng
 */
@ApiModel("通用文件上传方法【字节流】响应")
@Data
public class FileUploadResp implements Serializable {
    private static final long serialVersionUID = -5772005614516851594L;
    @ApiModelProperty("文件Id密文")
    private String fileIdEn;
}
