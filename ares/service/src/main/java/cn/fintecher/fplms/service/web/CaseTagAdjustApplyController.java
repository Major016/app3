package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseTagAdjustApply;
import cn.fintecher.fplms.entity.domain.UserTag;
import cn.fintecher.fplms.service.model.request.AllTagRequest;
import cn.fintecher.fplms.service.model.request.FindTagAdjustApplyRequest;
import cn.fintecher.fplms.service.model.request.TagSingleAdjustmentRequest;
import cn.fintecher.fplms.service.model.response.AllTagResponse;
import cn.fintecher.fplms.service.model.response.BatchAdjustResponse;
import cn.fintecher.fplms.service.service.CaseTagAdjustApplyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * @Auther: xiaqun
 * @Description: 账户标签调整相关接口
 * @Date: 3:13 下午 2020/11/21
 */

@RestController
@RequestMapping("/api/caseTagAdjustApply")
@Api(value = "账户标签调整相关接口")
public class CaseTagAdjustApplyController {
    private static final Logger log = LoggerFactory.getLogger(CaseTagAdjustApplyController.class);

    @Autowired
    private CaseTagAdjustApplyService caseTagAdjustApplyService;

    /**
     * 账户标签单笔调整
     */
    @PostMapping("/singleAdjustment")
    @ApiOperation(value = "账户标签单笔调整", notes = "账户标签单笔调整")
    public ResponseEntity<Void> singleAdjustment(@Validated @RequestBody TagSingleAdjustmentRequest request,
                                                 @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to single adjustment,{}", request);
        caseTagAdjustApplyService.singleAdjustment(request, userModel);
        return ResponseEntity.ok().build();
    }

    /**
     * 分页查询账户标签调整申请
     */
    @GetMapping("/findAllCaseTagAdjustApply")
    @ApiOperation(value = "分页查询账户标签调整申请", notes = "分页查询账户标签调整申请")
    public ResponseEntity<Page<CaseTagAdjustApply>> findAllCaseTagAdjustApply(FindTagAdjustApplyRequest request,
                                                                              Pageable pageable,
                                                                              @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to find all case tag adjust apply,{}", request);
        request.setTenantCode(userModel.getSelectTenantCode());//从userModel中获取"默认租户编号"
        Page<CaseTagAdjustApply> page = caseTagAdjustApplyService.findAllCaseTagAdjustApply(request, pageable);
        return ResponseEntity.ok().body(page);
    }

    /**
     * 查询所有账户标签
     */
    @GetMapping("/findAllCaseTags")
    @ApiOperation(value = "查询所有账户标签", notes = "查询所有账户标签")
    public ResponseEntity<Page<AllTagResponse>> findAllCaseTags(AllTagRequest request,
                                                                Pageable pageable,
                                                                @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to find all personal tags,{}", request);
        Page<AllTagResponse> page = caseTagAdjustApplyService.findAllCaseTags(request, pageable,userModel);
        return ResponseEntity.ok().body(page);
    }

    /**
     * 根据ID获取账户标签调整申请
     */
    @GetMapping("/getApplyByNo")
    @ApiOperation(value = "根据No获取账户标签调整申请", notes = "根据No获取账户标签调整申请")
    public ResponseEntity<CaseTagAdjustApply> getApplyById(@RequestParam(value = "applyNo") String applyNo,
                                                           @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to get apply by no,{}", applyNo);
        CaseTagAdjustApply caseTagAdjustApply = caseTagAdjustApplyService.getApplyByNo(applyNo);
        return ResponseEntity.ok().body(caseTagAdjustApply);
    }

    /**
     * 根据账户号获账户标签
     */
    @GetMapping("/getCaseTags")
    @ApiOperation(value = "根据账户号获账户标签", notes = "根据账户号获账户标签")
    public ResponseEntity<List<UserTag>> getCaseTags(@RequestParam(value = "caseNumber") String caseNumber,
                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to get case tags,{}", caseNumber);
        List<UserTag> List = caseTagAdjustApplyService.getCaseTags(caseNumber,userModel);
        return ResponseEntity.ok().body(List);
    }

    /**
     * 下载账户模版
     */
    @GetMapping("/downloadCaseTemplate")
    @ApiOperation(value = "下载账户模版", notes = "下载账户模版")
    public ResponseEntity<String> downloadCaseTemplate() {
        log.debug("REST request to download case template");
        String url = caseTagAdjustApplyService.downloadCaseTemplate();
        return ResponseEntity.ok().body(url);
    }

    /**
     * 批量调整
     */
    @PostMapping("/caseTagBatchAdjust")
    @ApiOperation(value = "批量调整", notes = "批量调整")
    public ResponseEntity<BatchAdjustResponse> caseTagBatchAdjust(MultipartFile file, @ApiIgnore @CurrentOperator UserModel userModel) {
        BatchAdjustResponse batchAdjustResponse = caseTagAdjustApplyService.caseTagBatchAdjust(file, userModel);
        return ResponseEntity.ok().body(batchAdjustResponse);
    }
}
