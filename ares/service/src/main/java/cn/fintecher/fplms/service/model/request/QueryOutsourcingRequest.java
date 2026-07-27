package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author shijianpeng
 */
@Data
@ApiModel(description = "查询委外催记数据请求")
public class QueryOutsourcingRequest implements Serializable {
    private static final long serialVersionUID = 1590196689256597874L;
    @ApiModelProperty("当前页")
    private Integer currentPage;
    @ApiModelProperty("分页大小")
    private Integer pageSize;
    @ApiModelProperty("客户号")
    private String custNo;
    @ApiModelProperty("本人手机号")
    private String selfTelphone;
    @ApiModelProperty("催收开始时间")
    private Date collectionStartAt;
    @ApiModelProperty("催收结束时间")
    private Date collectionEndAt;
    @ApiModelProperty("客户uid")
    private String uid;
    @ApiModelProperty("类别")
    private String collectionType;
    @ApiModelProperty("联络人")
    private String contactsName;
    @ApiModelProperty("结果")
    private String collectionStatus;
}
