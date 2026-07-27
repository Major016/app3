package cn.caijiajia.themis.dto.req.asset;

import cn.caijiajia.themis.dto.req.PageReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * 资处案件池查询请求
 *
 * @Author qiumingli3368
 * @Date 2024/6/7
 */
@Data
@ApiModel(value = "AssetCaseInfoQueryReq",description = "资处案件池查询请求")
public class AssetCaseInfoQueryReq extends PageReq {

    private static final long serialVersionUID = -8487198425746563967L;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("批量订单号")
    private List<String> orderNos;

    @ApiModelProperty("客户uid")
    private List<String> uid;

    @ApiModelProperty("客户姓名")
    private String customerName;

    @ApiModelProperty("案件状态")
    private String caseStatus;

    @ApiModelProperty("公司简称")
    private String companyShortName;

    @ApiModelProperty("债权主体")
    private String transferSubject;

    @ApiModelProperty("打标状态")
    private String tagStatus;

    @ApiModelProperty("封包开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date packetStartTime;

    @ApiModelProperty("封包结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date packetEndTime;

    @ApiModelProperty("出让开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date soldStartTime;

    @ApiModelProperty("出让结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date soldEndTime;
}
