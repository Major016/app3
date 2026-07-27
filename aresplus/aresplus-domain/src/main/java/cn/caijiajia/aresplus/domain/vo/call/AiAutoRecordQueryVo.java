package cn.caijiajia.aresplus.domain.vo.call;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 案件跟进记录查询参数
 *
 * @author shijianpeng
 */
@Data
public class AiAutoRecordQueryVo {
    @ApiModelProperty("客户号")
    private List<String> caseNumbers;
    @ApiModelProperty("操作开始时间")
    private Date operatorAtMin;
    @ApiModelProperty("操作结束时间")
    private Date operatorAtMax;
    @ApiModelProperty("呼叫类型")
    private Integer callType;
    @ApiModelProperty("联系人姓名")
    private String contName;
    @ApiModelProperty("社会关系")
    private String relationShip;
    @ApiModelProperty("电话码")
    private List<String> phoneCodes;
    @ApiModelProperty("电话码")
    private String phoneCode;
    @ApiModelProperty("操作人")
    private String operatorRealName;
    @ApiModelProperty("是否查询历史：true-是,false-否")
    private Boolean searchHistory;
}