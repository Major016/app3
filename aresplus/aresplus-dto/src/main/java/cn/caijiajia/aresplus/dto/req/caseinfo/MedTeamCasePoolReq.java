package cn.caijiajia.aresplus.dto.req.caseinfo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 调解团队案件池请求
 *
 * @author shijianpeng
 */
@ApiModel("调解团队案件池请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class MedTeamCasePoolReq extends MedBaseCasePoolReq {
}