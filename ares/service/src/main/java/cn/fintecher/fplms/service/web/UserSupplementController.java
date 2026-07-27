package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.resultutils.ResultResponse;
import cn.fintecher.fplms.service.model.request.UpdateImgStatusRequest;
import cn.fintecher.fplms.service.model.request.UpdateSupplementRequest;
import cn.fintecher.fplms.service.model.request.UserSupplementRequest;
import cn.fintecher.fplms.service.model.response.ImageResponse;
import cn.fintecher.fplms.service.model.response.QuerySupplementInfoReponse;
import cn.fintecher.fplms.service.model.response.UserSupplementResponse;
import cn.fintecher.fplms.service.service.ApiCloseService;
import cn.fintecher.fplms.service.service.UserSupplementService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/userSupplement")
public class UserSupplementController {

    @Autowired
    private UserSupplementService userSupplementService;

    @ApiOperation(value = "发送用户通知", notes = "发送用户通知")
    @PostMapping("/send")
    public ResultResponse send(@RequestBody UserSupplementRequest request, @ApiIgnore @CurrentOperator UserModel userModel){
        return userSupplementService.send(request, userModel);
    }


    /**
     * 根据案例编号和查询类型，分页查询用户补充信息。
     *
     * 此方法旨在提供一个灵活的查询接口，用于根据案例编号和可选的查询类型，
     * 分页获取用户补充信息。查询结果以Page对象的形式返回，其中包含用户补充信息的响应对象。
     *
     * @param caseNumber 案例编号，用于指定查询的案例。
     * @param queryType 查询类型，可选参数，用于指定查询的特定类型。
     * @param pageable 分页信息，包括页码和每页条数等，用于控制查询的分页方式。
     * @return ResponseEntity封装的Page对象，包含查询结果的分页信息和用户补充信息的响应对象。
     */
    @ApiOperation(value = "根据案件查询用户上传列表", notes = "根据案件查询用户上传列表")
    @GetMapping("/list")
    public ResponseEntity<Page<UserSupplementResponse>> list(@RequestParam("caseNumber") String caseNumber,@RequestParam(value = "queryType",required = false) String queryType, Pageable pageable){
        Page<UserSupplementResponse> responses = userSupplementService.list(caseNumber, pageable,queryType);
        return ResponseEntity.ok(responses);
    }

    @ApiOperation(value = "根据流水号查询用户上传资料", notes = "根据流水号查询用户上传资料")
    @GetMapping("/querySupplementInfo")
    public ResponseEntity<QuerySupplementInfoReponse> querySupplementInfo(@RequestParam("bizSerial") String bizSerial, @RequestParam("uid") String uid){
        QuerySupplementInfoReponse info = userSupplementService.querySupplementInfo(bizSerial, uid);
        return ResponseEntity.ok(info);
    }

    @ApiOperation(value = "更新文本信息", notes = "更新文本信息")
    @PostMapping("/updateSupplementData")
    public void updateSupplementData(@RequestBody UpdateSupplementRequest request){
        userSupplementService.updateSupplementData(request);
    }
    @ApiOperation(value = "删除影像件信息", notes = "删除影像件信息")
    @PostMapping("/updateImgStatus")
    public void updateImgStatus(@RequestBody UpdateImgStatusRequest request){
        userSupplementService.updateImgStatus(request);
    }

}
