package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 法诉案件分配请求参数
 * 用于手动分配案件给指定跟进人
 *
 * @author shijianpeng
 * @date 2026-02-03
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class LawCaseAllotReq extends LawCaseInfoQueryReq {
    private static final long serialVersionUID = 1934203675180509121L;
    @ApiModelProperty("分配方式")
    @NotBlank(message = "分配方式不能为空")
    private String allotType;
    @ApiModelProperty("跟进人Id")
    @NotEmpty(message = "跟进人Id不能为空")
    private List<Long> userIds;
}