package cn.caijiajia.themis.dto.resp.file;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 批次材料列表响应
 *
 * @author shijianpeng
 */
@ApiModel("批次材料列表响应")
@Data
public class SftpPushRecordListResp implements Serializable {
    private static final long serialVersionUID = 8264809800930266499L;
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("批次号")
    private String batchNo;
    @ApiModelProperty("状态")
    private String status;
    @ApiModelProperty("状态描述")
    private String statusDesc;
    @ApiModelProperty("失败原因")
    private String errorMessage;
    @ApiModelProperty("公司简称")
    private String companyShortName;
    @ApiModelProperty("债权主体")
    private String transferSubject;
    @ApiModelProperty("债权主体描述")
    private String transferSubjectDesc;
    @ApiModelProperty("受让主体")
    private String assignedSubject;
    @ApiModelProperty("文件名称")
    private String fileName;
    @ApiModelProperty("下载方式")
    private String downloadWay;
    @ApiModelProperty("下载方式描述")
    private String downloadWayDesc;
    @ApiModelProperty("文件路径")
    private String filePath;
    @ApiModelProperty("文件密码")
    private String filePasswordEn;
    @ApiModelProperty("生成时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
    @ApiModelProperty("过期时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date overdueTime;
    @ApiModelProperty("生成方式")
    private String generateWay;
    @ApiModelProperty("生成方式描述")
    private String generateWayDesc;
    @ApiModelProperty("操作人")
    private String updatedBy;
}