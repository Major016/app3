package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 全部案件池-案件批量打标统计请求
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "全部案件池-案件批量打标统计请求")
public class LawCaseBatchTagCountReq extends LawCaseInfoQueryReq {
    private static final long serialVersionUID = 1307637084435888391L;
}