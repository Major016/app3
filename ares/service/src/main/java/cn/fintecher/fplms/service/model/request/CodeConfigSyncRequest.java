package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Auther: chengyaunbo
 * @Description: 代码参数同步请求参数
 * @Date: 10:59 2021/1/15
 */

@Data
public class CodeConfigSyncRequest {


    @ApiModelProperty(value = "操作类型 0-新增 1-修改 2-删除")
    private Integer type;


}
