package cn.caijiajia.aresplus.dto.resp.notary;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;


/**
 * 文件信息返回类
 * @author liuyafei
 */
@Data
public class FileInfoResponse{

    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty(value = "阶段")
    private String stage;

    @ApiModelProperty(value = "文件类型 业务类型")
    private String fileType;

    @ApiModelProperty(value = "文件名字")
    private String fileName;

    @ApiModelProperty(value = "上传时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty(value = "文件类型")
    private String type;

    @ApiModelProperty(value = "文件路径")
    private String filePath;




}
