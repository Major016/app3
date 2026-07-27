//package cn.fintecher.fplms.service.web;
//
//
//import cn.fintecher.fplms.common.annotation.CurrentOperator;
//import cn.fintecher.fplms.common.model.UserModel;
//import cn.fintecher.fplms.service.model.request.CaseTelRecordAddRequest;
//
//
//import cn.fintecher.fplms.service.service.CaseTelRecordService;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//import springfox.documentation.annotations.ApiIgnore;
//
//@RestController
//@RequestMapping("/api/CaseTelController")
//@Api(value = "电话相关接口")
//public class CaseTelController {
//    @Autowired
//    private CaseTelRecordService caseTelRecordService;
//
//
//    /**
//     * 新增电话总结
//     */
//    @PostMapping("/saveSummary")
//    @ApiOperation(value = "新增案件调整类型", notes = "新增案件调整类型")
//    public ResponseEntity<Void> saveSummary(@RequestBody CaseTelRecordAddRequest request,
//                                            @ApiIgnore @CurrentOperator UserModel userModel) {
//        caseTelRecordService.saveSummary(request, userModel);
//        return ResponseEntity.ok().build();
//    }
//
//}
