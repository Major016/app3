package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.LoanInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Auther: chengyaunbo
 * @Description: 代码参数同步请求参数
 * @Date: 10:59 2021/1/15
 */

@Data
public class HistoryCaseUpdateSyncRequest {

    @ApiModelProperty(value = "账户信息集合")
    private List<CaseInfo> caseInfoList;

    @ApiModelProperty(value = "借据信息集合")
    private List<LoanInfo> loanInfoList;
}
