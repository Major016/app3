package cn.fintecher.fplms.service.web;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.LegalStage;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseLegalRecord;
import cn.fintecher.fplms.entity.domain.CaseLegalRecordFile;
import cn.fintecher.fplms.entity.domain.QCaseLegalRecord;
import cn.fintecher.fplms.entity.domain.QCaseLegalRecordFile;
import cn.fintecher.fplms.service.model.request.CaseLegalRecordAddRequest;
import cn.fintecher.fplms.service.model.request.CaseLegalRecordListRequest;
import cn.fintecher.fplms.service.model.response.CaseLegalRecordFileResponse;
import cn.fintecher.fplms.service.model.response.CaseLegalRecordListResponse;
import cn.fintecher.fplms.service.model.response.CaseLegalRecordResponse;
import cn.fintecher.fplms.service.repository.CaseLegalRecordFileRepository;
import cn.fintecher.fplms.service.repository.CaseLegalRecordRepository;
import cn.fintecher.fplms.service.service.CaseLegalRecordService;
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
import java.util.Objects;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 15:59 2021/2/27
 */
@RestController
@RequestMapping("/api/caseLegalRecordController")
@Api(value = "诉讼案件操作记录处理")
public class CaseLegalRecordController {

    private static final Logger logger = LoggerFactory.getLogger(CaseLegalRecordController.class);

    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private CaseLegalRecordRepository caseLegalRecordRepository;
    @Autowired
    private CaseLegalRecordFileRepository caseLegalRecordFileRepository;
    @Autowired
    private CaseLegalRecordService caseLegalRecordService;

    @ApiOperation(value = "分页查询诉讼记录", notes = "分页查询诉讼记录")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    @GetMapping(value = "/getCaseLegalRecord")
    public ResponseEntity<Page<CaseLegalRecordResponse>> getCaseLegalRecord(CaseLegalRecordListRequest caseLegalRecordListRequest, Pageable pageable) {
        BooleanBuilder booleanBuilder = caseLegalRecordListRequest.generateQueryBuilder();
        booleanBuilder.and(QCaseLegalRecord.caseLegalRecord.caseInfo.id.eq(caseLegalRecordListRequest.getCaseId()));
        Page<CaseLegalRecord> caseLegalRecordPage = caseLegalRecordRepository.findAll(booleanBuilder, pageable);
        Type listType = new TypeToken<List<CaseLegalRecordResponse>>() {
        }.getType();
        List<CaseLegalRecordResponse> caseLegalRecordResponseList = modelMapper.map(caseLegalRecordPage.getContent(), listType);

        BooleanBuilder booleanBuilder1 = caseLegalRecordListRequest.generateQueryBuilder();
        booleanBuilder1.and(QCaseLegalRecordFile.caseLegalRecordFile.caseInfo.id.eq(caseLegalRecordListRequest.getCaseId()));
        Page<CaseLegalRecordFile> caseLegalRecordFilePage = caseLegalRecordFileRepository.findAll(booleanBuilder1, pageable);
        List<CaseLegalRecordFile> caseLegalRecordFileList = caseLegalRecordFilePage.getContent();

        for(CaseLegalRecordFile caseLegalRecordFile:caseLegalRecordFileList){
            CaseLegalRecordResponse caseLegalRecordResponse = new CaseLegalRecordResponse();
            caseLegalRecordResponse.setId(caseLegalRecordFile.getId());
            caseLegalRecordResponse.setLegalStage(LegalStage.FILE);
            caseLegalRecordResponseList.add(caseLegalRecordResponse);
        }
        Page<CaseLegalRecordResponse> page = new PageImpl<>(caseLegalRecordResponseList, caseLegalRecordPage.getPageable(), caseLegalRecordResponseList.size());
        return ResponseEntity.ok().body(page);
    }

    @ApiOperation(value = "新增诉讼记录", notes = "新增诉讼记录")
    @PostMapping(value = "/addCaseLegalRecord")
    public ResponseEntity<Long> addCaseLegalRecord(@RequestBody CaseLegalRecordAddRequest caseLegalRecordAddRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST to request to caseLegalRecord pause case : {}", caseLegalRecordAddRequest);
        Long resultId = caseLegalRecordService.addCaseLegalRecord(caseLegalRecordAddRequest,userModel);
        return ResponseEntity.ok(resultId);
    }

    @ApiOperation(value = "修改诉讼记录", notes = "修改诉讼记录")
    @PostMapping(value = "/editCaseLegalRecord")
    public ResponseEntity editCaseLegalRecord(@RequestBody CaseLegalRecordAddRequest caseLegalRecordAddRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST to request to caseLegalRecord pause case : {}", caseLegalRecordAddRequest);
        caseLegalRecordService.editCaseLegalRecord(caseLegalRecordAddRequest,userModel);
        return ResponseEntity.ok().build();
    }

    @ApiOperation(value = "查看诉讼详情", notes = "查看诉讼详情")
    @GetMapping(value = "/getCaseLegalRecordById")
    public ResponseEntity<CaseLegalRecordListResponse> getCaseLegalRecordById(@RequestParam Long caseLegalRecordId, @ApiIgnore @CurrentOperator UserModel userModel) {
        CaseLegalRecordListResponse caseLegalRecordListResponse = caseLegalRecordService.getCaseLegalRecordById(caseLegalRecordId);
        if(Objects.nonNull(caseLegalRecordListResponse)){
            return ResponseEntity.ok().body(caseLegalRecordListResponse);
        }else{
            throw new CjjClientException(ErrorResponseConstant.CASE_LEGAL_RECORD_ERROR_CODE,
                    ErrorResponseConstant.CASE_LEGAL_RECORD_ERROR_MSG);
        }
    }

    @ApiOperation(value = "查看诉讼附件详情", notes = "查看诉讼附件详情")
    @GetMapping(value = "/getCaseLegalRecordFileById")
    public ResponseEntity<List<CaseLegalRecordFileResponse>> getCaseLegalRecordFileById(@RequestParam Long caseLegalRecordId, @ApiIgnore @CurrentOperator UserModel userModel) {
        List<CaseLegalRecordFileResponse> caseLegalRecordFileList = caseLegalRecordService.getCaseLegalRecordFileById(caseLegalRecordId);
        if(Objects.nonNull(caseLegalRecordFileList)){
            return ResponseEntity.ok().body(caseLegalRecordFileList);
        }else{
            throw new CjjClientException(ErrorResponseConstant.CASE_LEGAL_RECORD_ERROR_CODE,
                    ErrorResponseConstant.CASE_LEGAL_RECORD_ERROR_MSG);
        }
    }
}
