package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 手动委案统计请求
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "手动委案统计请求")
public class LawCaseDistributeCountReq extends LawCaseInfoQueryReq {
    private static final long serialVersionUID = -1909797875583286191L;
}
