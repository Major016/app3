package cn.caijiajia.collectionchannel.dto.req.file;

import cn.caijiajia.collectionchannel.dto.req.PageBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 文件列表查询接口请求
 *
 * @author shijianpeng
 */
@ApiModel("文件列表查询接口请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class BpoFileListReq extends PageBaseReq {
    private static final long serialVersionUID = 9160725296930648763L;
    @ApiModelProperty("文件名称")
    private String fileName;
    @ApiModelProperty("任务状态")
    private String status;
    @ApiModelProperty("操作人姓名")
    private String operatorName;
    @ApiModelProperty("操作开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startCreateAt;
    @ApiModelProperty("操作结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endCreateAt;
}
