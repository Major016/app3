package cn.caijiajia.themis.dto.req.law;

import cn.caijiajia.themis.dto.req.PageReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * LawSupplementEvidenceDownLoadListReq
 *
 * @author shijianpeng
 */
@ApiModel(value = "LawSupplementEvidenceDownLoadListReq", description = "补充证据下载列表请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class LawSupplementEvidenceDownLoadListReq extends PageReq {
    private static final long serialVersionUID = 6893468449873771698L;
    @ApiModelProperty("批次号")
    private String batchNo;
    @ApiModelProperty("债权主体")
    private String transferSubject;
    @ApiModelProperty("证据类型")
    private String type;
    @ApiModelProperty("创建时间-开始:yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtStart;
    @ApiModelProperty("创建时间-结束：yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtEnd;
}