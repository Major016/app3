package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * The type Law case leave count req.
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "留案统计请求")
public class LawCaseLeaveCountReq extends LawCaseInfoQueryReq {
    private static final long serialVersionUID = -6119502194861005344L;
}
