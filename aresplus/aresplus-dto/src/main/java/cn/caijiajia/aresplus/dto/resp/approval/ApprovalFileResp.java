package cn.caijiajia.aresplus.dto.resp.approval;

import cn.caijiajia.aresplus.domain.bo.file.FileInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 审批文件详情响应
 *
 * @author shijianpneg
 */
@ApiModel(description = "审批文件详情响应")
@Data
public class ApprovalFileResp implements Serializable {
    private static final long serialVersionUID = -6257680809481340675L;
    @ApiModelProperty(notes = "文件")
    private FileInfo file;
}
