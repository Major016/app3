package cn.caijiajia.collectioncore.common.req.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 文件名：AiRobotManageListReq
 * 创建日期：2025/10/22
 * 作者：sukailiang
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiEmployeeReq", description = "坐席查询请求体")
public class AiEmployeeReq {

    @ApiModelProperty("组织id")
    private List<String> orgIdList;

    @ApiModelProperty("分页: 页码")
    private Integer pageNum;

    @ApiModelProperty("分页: 页大小")
    private Integer pageSize;



}
