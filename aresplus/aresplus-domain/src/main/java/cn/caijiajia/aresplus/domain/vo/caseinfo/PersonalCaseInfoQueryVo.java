package cn.caijiajia.aresplus.domain.vo.caseinfo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 个人案件池从 ares 迁移到 aresPlus
 * @author wudi
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(value = "PersonalCaseInfoQueryVo", description = "个人案件池请求VO")
public class PersonalCaseInfoQueryVo extends BaseCaseInfoQueryVo {


}
