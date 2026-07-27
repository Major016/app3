package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 案件回收统计请求
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "案件回收统计请求")
public class LawCaseRecycleCountReq extends LawCaseInfoQueryReq {
    private static final long serialVersionUID = 6926987707006864857L;
}