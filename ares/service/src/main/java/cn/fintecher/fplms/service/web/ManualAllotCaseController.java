package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.context.UserContext;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.service.config.ResourceAuthInterceptor;
import cn.fintecher.fplms.service.model.request.ManualAllotCaseRequest;
import cn.fintecher.fplms.service.model.response.ManualAllotCaseParseResp;
import cn.fintecher.fplms.service.service.ManualAllotForMajorService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


/**
 * @Author: chenyuhu
 * @Date: 2021/7/20 17:43
 * @Description:
 */
@RestController
@RequestMapping("/api/manualAllot")
@Api(value = "手动分案")
public class ManualAllotCaseController {

    private static final Logger logger = LoggerFactory.getLogger(ManualAllotCaseController.class);

    @Autowired
    private ManualAllotForMajorService manualAllotForMajorService;

    @Autowired
    private ResourceAuthInterceptor resourceAuthInterceptor;


    @ApiOperation(value = "选择手动分案 - 分案条件的判断", notes = "选择手动分案 - 分案条件的判断")
    @PostMapping("/toJudge")
    public ResponseEntity<ManualAllotCaseRequest> manualAllotPremiseToJudge(@Validated @RequestBody ManualAllotCaseRequest request) {
        logger.info("REST request to manualAllotCase {}", request);
        request = manualAllotForMajorService.verifyManualData(request);
        return ResponseEntity.ok().body(request);
    }

    @ApiOperation(value = "手动分案/上传分案确定操作", notes = "手动分案手动分案/上传分案确定操作")
    @PostMapping("/allotCase")
    public void manualAllotCase(@Validated @RequestBody ManualAllotCaseRequest request,
                                @ApiIgnore @CurrentOperator UserModel userModel,
                                HttpServletResponse response,
                                HttpServletRequest httpServletRequest) throws Exception {
        logger.debug("REST request to manualAllotCase {}", request);
        //垂直
        Boolean checkRolePermission = manualAllotForMajorService.checkRolePermission(request, userModel,httpServletRequest);
      if (Boolean.TRUE.equals(checkRolePermission)){
          manualAllotForMajorService.manualAllotCase(request, userModel);
      }else {
          logger.info("垂直越权-用户redis资源查询为空,用户id:{}", userModel.getUserId());
          response.setContentType("application/json;charset=UTF-8");
          response.sendError(Constants.RETURN_INFO_CODE, "你没有访问该资源的权限");
          resourceAuthInterceptor.extractedLog(httpServletRequest, userModel.getUserId().toString());
      }
    }

    @ApiOperation(value = "团队案件池上传分配-解析excel", notes = "团队案件池上传分配-解析excel")
    @PostMapping("/uploadCaseNumberExcel")
    public ManualAllotCaseParseResp uploadCaseNumberExcel(MultipartFile file,
                                                          @ApiIgnore @CurrentOperator UserModel userModel) {
        return manualAllotForMajorService.caseNumbersExcel(file, true, userModel);
    }

    @ApiOperation(value = "全部案件池上传分配-解析excel", notes = "上传分配-解析excel")
    @PostMapping("/uploadCaseNumberExcelAll")
    public ManualAllotCaseParseResp uploadCaseNumberExcelAll(MultipartFile file, @ApiIgnore @CurrentOperator UserModel userModel) {

        return manualAllotForMajorService.caseNumbersExcel(file, false, userModel);
    }
}
