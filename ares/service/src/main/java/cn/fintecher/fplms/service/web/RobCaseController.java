package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseFollowupRecord;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.QCaseFollowupRecord;
import cn.fintecher.fplms.service.model.response.FollowUpRecordResposne;
import cn.fintecher.fplms.service.model.response.RobCaseResponse;
import cn.fintecher.fplms.service.model.request.CaseDistributeRequest;
import cn.fintecher.fplms.service.model.request.RobCasesQueryRequestBaseBase;
import cn.fintecher.fplms.service.repository.CaseFollowupRecordRepository;
import cn.fintecher.fplms.service.service.CaseOperatorPageService;
import cn.fintecher.fplms.service.service.RobCaseService;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.lang.reflect.Type;
import java.util.List;

/**
 * @author
 */
@RestController
@RequestMapping("/api/robCaseController")
@Api(value = "抢案案件相关接口")
public class RobCaseController {

    private static final Logger logger = LoggerFactory.getLogger(RobCaseController.class);

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private RobCaseService robCaseService;

    @Autowired
    private CaseFollowupRecordRepository caseFollowupRecordRepository;
    @Autowired
    private CaseOperatorPageService caseOperatorPageService;

    @ApiOperation(value = "抢案案件池案件信息", notes = "抢案案件池案件信息")
    @GetMapping(value = "/robCasesQuery")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<RobCaseResponse>> robCasesQuery(Pageable pageable, RobCasesQueryRequestBaseBase robCasesQueryRequest,
                                                               @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get robCases {}", robCasesQueryRequest);
        Page<RobCaseResponse> responsePage = robCaseService.robCasesQuery(pageable, robCasesQueryRequest, userModel);
        return ResponseEntity.ok().body(responsePage);
    }

    @ApiOperation(value = "抢案案件池-分案", notes = "抢案案件池-分案")
    @PostMapping(value = "/distributeRobCase")
    public ResponseEntity<Void> distributeRobCase(@RequestBody CaseDistributeRequest caseDistributeRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to distribute robcase : {} ", caseDistributeRequest);
        robCaseService.distributeRobCase(caseDistributeRequest, userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "抢案案件池查询跟进记录", notes = "抢案案件池查询跟进记录")
    @GetMapping(value = "/queryFollowupRecords")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<FollowUpRecordResposne>> queryFollowupRecords(Pageable pageable, @RequestParam Long caseId, @ApiIgnore @CurrentOperator UserModel userModel) {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        CaseInfo caseInfo = caseOperatorPageService.getCaseInfo(caseId);
        Iterable<CaseFollowupRecord> caseFollowupRecords = caseFollowupRecordRepository.findAll(booleanBuilder);
        Type type = new TypeToken<List<FollowUpRecordResposne>>() {
        }.getType();
        List<FollowUpRecordResposne> robCaseResponses = modelMapper.map(caseFollowupRecords, type);
        Page<FollowUpRecordResposne> responsePage = new PageImpl<>(robCaseResponses, pageable, pageable.getPageNumber());
        return ResponseEntity.ok().body(responsePage);
    }

}
