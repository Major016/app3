package cn.fintecher.fplms.service.model.response;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.Date;

/**
 * @Author tzl
 * @Date 2021/6/23 14:59
 * @Desc
 */
@Data
public class RedAlertResponse {

    @ApiModelProperty("用户Id")
    private Long id;

    @ApiModelProperty("联系信息值(电话号码)")
    private String  contValue;

    @ApiModelProperty("单位名称")
    private String  unitName;

    @ApiModelProperty("敏感类型")
    private String  agilityType;

    @ApiModelProperty("数据来源")
    private String  fromSource;

    @ApiModelProperty("创建人姓名")
    private String  createdRealName;

    @ApiModelProperty(value = "修改人姓名")
    private String updatedRealName;

    @ApiModelProperty("修改时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

}
