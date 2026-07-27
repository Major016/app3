package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.domain.PersonalAddress;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: xiaqun
 * @Description: 地址信息同步请求参数
 * @Date: 10:59 2021/1/13
 */

@Data
public class PersonalAddressSyncRequest {

    @ApiModelProperty(notes = "案件号")
    private String caseNumber;

    @ApiModelProperty(value = "地址对象")
    private PersonalAddress personalAddress;

    @ApiModelProperty(value = "操作类型 0-新增 1-修改 2-删除")
    private Integer type;
}
