package cn.caijiajia.aresplus.domain.vo.caseinfo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 调解全部案件池查询
 *
 * @author wudi
 */
@ApiModel("调解全部案件池查询")
@EqualsAndHashCode(callSuper = true)
@Data
public class MedAllCaseInfoQueryVo extends MedTeamCaseInfoQueryVo {
}
