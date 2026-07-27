package cn.fintecher.fplms.service.model.response;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: jian.li
 * @Description: 案件备注查询返回Response
 * @Date 2018/10/18
 */
@Data
@ApiModel(value = "CaseRemarkResponse", description = "案件注记")
public class CaseRemarkResponse {

    @ApiModelProperty("注记时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("操作人")
    private String operatorRealName;

    @ApiModelProperty(value = "注记内容")
    private String contents;

}
