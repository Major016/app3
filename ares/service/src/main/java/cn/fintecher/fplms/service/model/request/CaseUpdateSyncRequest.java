package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.LoanInfo;
import cn.fintecher.fplms.entity.domain.PersonalAddress;
import cn.fintecher.fplms.entity.domain.PersonalContact;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Auther: chengyaunbo
 * @Description: 代码参数同步请求参数
 * @Date: 10:59 2021/1/15
 */

@Data
public class CaseUpdateSyncRequest {

    @ApiModelProperty(value = "账户信息集合")
    private List<CaseInfo> caseInfoList;

    @ApiModelProperty(value = "借据信息集合")
    private List<LoanInfo> loanInfoList;

    @ApiModelProperty(value = "联系人集合")
    private List<PersonalContact> personalContactList;

    @ApiModelProperty(value = "地址集合")
    private List<PersonalAddress> personalAddressList;
}
