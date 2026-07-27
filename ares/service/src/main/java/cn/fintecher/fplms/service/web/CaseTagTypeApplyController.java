package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseTagTypeApply;
import cn.fintecher.fplms.entity.domain.UserTag;
import cn.fintecher.fplms.service.model.request.CaseTypeSingleAdjustmentRequest;
import cn.fintecher.fplms.service.model.request.FindAllApplyRequest;
import cn.fintecher.fplms.service.service.CaseTagTypeApplyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @Auther: xiaqun
 * @Description: 案件类型调整相关接口
 * @Date: 10:44 上午 2020/11/21
 */

@RestController
@RequestMapping("/api/caseTagTypeApply")
@Api(value = "案件类型调整相关接口")
public class CaseTagTypeApplyController {
    private static final Logger log = LoggerFactory.getLogger(CaseTagTypeApplyController.class);

    @Autowired
    private CaseTagTypeApplyService caseTagTypeApplyService;

    /**
     * 案件类型单笔调整
     */
    @PostMapping("/singleAdjustment")
    @ApiOperation(value = "案件类型单笔调整", notes = "案件类型单笔调整")
    public ResponseEntity<Void> singleAdjustment(@RequestBody CaseTypeSingleAdjustmentRequest request,
                                                 @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to single adjustment,{}", request);
        caseTagTypeApplyService.singleAdjustment(request, userModel);
        return ResponseEntity.ok().build();
    }



    /**
     * 分页查询案件类型调整申请
     */
    @GetMapping("/findAllApply")
    @ApiOperation(value = "分页查询案件类型调整申请", notes = "分页查询案件类型调整申请")
    public ResponseEntity<Page<CaseTagTypeApply>> findAllApply(FindAllApplyRequest request,
                                                               Pageable pageable,
                                                               @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to find all apply,{}", request);
        request.setTenantCode(userModel.getSelectTenantCode());//从userModel中获取"默认租户编号"
        Page<CaseTagTypeApply> page = caseTagTypeApplyService.findAllApply(request, pageable);
        return ResponseEntity.ok().body(page);
    }

    /**
     * 根据ID获取案件类型调整申请信息
     */
    @GetMapping("/getCaseTagApplyByNo")
    @ApiOperation(value = "根据No获取案件类型调整申请信息", notes = "根据No获取案件类型调整申请信息")
    public ResponseEntity<List<CaseTagTypeApply>> getCaseTagApplyById(@RequestParam String applyNo,
                                                                @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to get case tag type apply by no,{}", applyNo);
        List<CaseTagTypeApply> objects = new ArrayList<>();
        String[] split = applyNo.split(",");
        for (int i = 0; i < split.length; i++) {
            objects.add(caseTagTypeApplyService.getCaseTagApplyByNo(split[i]));
        }
        return ResponseEntity.ok().body(objects);
    }
}
