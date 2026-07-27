package cn.caijiajia.aresplus.controller.caseInfo;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.caseinfo.CaseTurnRecordService;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.caseinfo.CaseTurnHistoryRequest;
import cn.caijiajia.aresplus.dto.req.caseinfo.MedCaseChangeListRequest;
import cn.caijiajia.aresplus.dto.resp.caseinfo.CaseTurnHistoryResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@RequestMapping("/api/caseTurnRecordController")
public class CaseTurnRecordController {

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    @ApiOperation(value = "分页查询历史轨迹", notes = "分页查询历史轨迹")
    @PostMapping(value = "/getCaseTurnHistory")
    public PageResponse<CaseTurnHistoryResponse> getCaseTurnHistory(@RequestBody CaseTurnHistoryRequest request,
                                                                    @ApiIgnore @CurrentOperator UserModel userModel) {
        return caseTurnRecordService.getCaseTurnHistory(request, userModel);
    }

    /**
     * 调解案件发生换手
     * @param request   request
     */
    @ApiOperation(value = "调解案件发生换手", notes = "调解案件发生换手")
    @PostMapping(value = "/medCaseChange")
    public void medCaseChange(@RequestBody MedCaseChangeListRequest request) {
        caseTurnRecordService.medCaseChange(request);
    }

}
