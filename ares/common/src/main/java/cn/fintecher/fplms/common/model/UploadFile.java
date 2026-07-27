package cn.fintecher.fplms.common.model;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author
 * Created by ChenChang on 2017/12/22.
 */
@Data
public class UploadFile implements Serializable {
    private static final long serialVersionUID = -1L;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty("文件名称")
    private String fileName;

    @ApiModelProperty("原始文件名")
    private String originalName;

    @ApiModelProperty("扩展名")
    private String extensionName;

    @ApiModelProperty("访问地址 相对地址")
    private String url;

    private String filedId;

}
