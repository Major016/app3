package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 全部案件池-案件批量发短信统计请求
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "全部案件池-案件批量发短信统计请求")
public class LawCaseBatchSmsCountReq extends LawCaseInfoQueryReq {
    private static final long serialVersionUID = -5772991550918581732L;
}