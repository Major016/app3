package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.AddOrUpdateExtendRequest;
import cn.fintecher.fplms.service.service.CaseInfoRecordExtendService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/caseInfoRecordExtend")
@Api(value = "分案信息扩展")
public class CaseInfoRecordExtendController {

    @Autowired
    private CaseInfoRecordExtendService caseInfoRecordExtendService;

    @PostMapping("/addOrUpdateExtend")
    @ApiOperation(value = "新增/更新个人备注", notes = "新增/更新个人备注")
    public void addOrUpdateExtend(@RequestBody @Valid AddOrUpdateExtendRequest request,
                                  @ApiIgnore @CurrentOperator UserModel userModel) {
        caseInfoRecordExtendService.addOrUpdateExtend(request.getCaseNumber(), request.getCaseRemark(), userModel);
    }

}
