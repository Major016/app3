package cn.caijiajia.aresplus.dto.resp.approval;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 审批文件上传响应
 *
 * @author shijianpeng
 */
@ApiModel(description = "审批文件上传响应")
@Data
public class ApprovalUploadFileResp implements Serializable {
    private static final long serialVersionUID = 5837008637558248062L;
    @ApiModelProperty("文件Id")
    private Long fileId;
}