package cn.caijiajia.themis.dto.req.file;

import cn.caijiajia.themis.dto.req.PageReq;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 批次材料列表请求
 *
 * @author shijianpeng
 */
@ApiModel("批次材料列表请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class SftpPushRecordListReq extends PageReq {
    private static final long serialVersionUID = -4098276970710317002L;
    @ApiModelProperty("批次号")
    private String batchNo;
    @ApiModelProperty("债权主体")
    private String transferSubject;
    @ApiModelProperty("生成时间开始")
    @DateTimeFormat(value = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAtStart;
    @ApiModelProperty("生成时间结束")
    @DateTimeFormat(value = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAtEnd;
}