package cn.caijiajia.themis.dto.resp.law;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 法诉案件分配结果响应
 * 返回案件分配的执行结果,包括总数、成功数量、失败数量
 *
 * @author shijianpeng
 * @date 2026-02-03
 */
@Data
public class LawCaseAllotResp {
    @ApiModelProperty(value = "总数")
    private Long total;
    @ApiModelProperty(value = "成功数量")
    private Long suc;
    @ApiModelProperty(value = "失败数量")
    private Long fail;
}