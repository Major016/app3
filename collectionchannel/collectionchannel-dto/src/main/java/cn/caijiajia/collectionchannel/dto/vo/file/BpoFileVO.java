package cn.caijiajia.collectionchannel.dto.vo.file;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 数据文件列表
 *
 * @author shijianpeng
 */
@ApiModel("Bpo数据文件列表")
@Data
public class BpoFileVO implements Serializable {
    private static final long serialVersionUID = 2210992304873128969L;
    @ApiModelProperty("租户code")
    private String tenantCode;
    @ApiModelProperty("批次号")
    private String batchNo;
    @ApiModelProperty("文件名称")
    private String fileName;
    @ApiModelProperty("案件数量")
    private Long caseCount;
    @ApiModelProperty("是否已分案")
    private String caseDistributeFlag;
    @ApiModelProperty("文件状态")
    private String status;
    @ApiModelProperty("操作时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    @ApiModelProperty("操作人")
    private String operatorName;
}
