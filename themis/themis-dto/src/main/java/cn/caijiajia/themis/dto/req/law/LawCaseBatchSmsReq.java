package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 全部案件池-案件批量发短信请求
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "全部案件池-案件批量发短信请求")
public class LawCaseBatchSmsReq extends LawCaseInfoQueryReq {
    private static final long serialVersionUID = -9054307284121895021L;
}