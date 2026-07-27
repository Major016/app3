package cn.caijiajia.aresplus.domain.vo.caseinfo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.Date;

/**
 * 团队案件池从 ares 迁移到 aresPlus
 * @author wudi
 */
@Data
@ApiModel(value = "AllCaseInfoQueryVo", description = "所有案件池请求VO")
public class AllCaseInfoQueryVo extends AbstractMutiCaseInfoQueryVo {

}
