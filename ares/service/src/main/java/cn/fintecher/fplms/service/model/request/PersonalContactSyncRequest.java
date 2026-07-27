package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.domain.PersonalContact;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: xiaqun
 * @Description: 联系人信息同步请求参数
 * @Date: 10:46 2021/1/13
 */

@Data
public class PersonalContactSyncRequest {

    @ApiModelProperty(notes = "案件号")
    private String caseNumber;

    @ApiModelProperty(value = "联系人对象")
    private PersonalContact personalContact;

    @ApiModelProperty(value = "操作类型 0-新增 1-修改 2-删除")
    private Integer type;
}
