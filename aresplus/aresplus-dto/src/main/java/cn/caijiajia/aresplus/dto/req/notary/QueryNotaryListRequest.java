package cn.caijiajia.aresplus.dto.req.notary;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 诉讼查询列表请求类
 * @author liuyafei
 */
@Data
public class QueryNotaryListRequest extends PageRequest implements Serializable {

    private static final long serialVersionUID = 1;

    @ApiModelProperty(value = "客户号")
    private String caseNumber;


    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "业务编号")
    private String busId;


    @ApiModelProperty(value = "公证发起开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date applyStartAt;

    @ApiModelProperty(value = "公证发起结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date applyEndAt;

    @ApiModelProperty(value = "公证执行开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date executeStartAt;

    @ApiModelProperty(value = "公证执行结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date executeEndAt;



}
