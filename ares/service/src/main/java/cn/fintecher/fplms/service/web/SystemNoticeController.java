package cn.fintecher.fplms.service.web;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.SystemNotice;
import cn.fintecher.fplms.service.model.request.SystemNoticeQueryReq;
import cn.fintecher.fplms.service.model.request.SystemNoticeRequest;
import cn.fintecher.fplms.service.model.response.SystemNoticeResponse;
import cn.fintecher.fplms.service.repository.SystemNoticeRepository;
import cn.fintecher.fplms.service.service.SystemNoticeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Optional;

@RestController
@RequestMapping("api/systemNotice")
@Api(value = "系统广播")
public class SystemNoticeController {

    @Autowired
    private SystemNoticeRepository systemNoticeRepository;
    @Autowired
    private SystemNoticeService systemNoticeService;

    @ApiOperation(value = "新增、编辑系统广播", notes = "新增、编辑系统广播")
    @PostMapping(value = "/saveSystemNotice")
    public ResponseEntity<Void> saveSystemNotice(@Validated @RequestBody SystemNoticeRequest systemNoticeRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        systemNoticeService.saveSystemNotice(systemNoticeRequest, userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "查看系统广播", notes = "查看系统广播")
    @GetMapping(value = "/getSystemNoticeById")
    public ResponseEntity<SystemNoticeResponse> getSystemNoticeById(@RequestParam Long id) {
        Optional<SystemNotice> byId = systemNoticeRepository.findById(id);
        if(!byId.isPresent()){
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_NOTICE_NOT_EXISTS_CODE,
                    ErrorResponseConstant.SYSTEM_NOTICE_NOT_EXISTS_MSG);
        }
        SystemNotice systemNotice = byId.get();
        SystemNoticeResponse response = new SystemNoticeResponse();
        BeanUtils.copyProperties(systemNotice,response);
        return ResponseEntity.ok().body(response);
    }

    @ApiOperation(value = "发布（终止）广播", notes = "发布（终止）广播")
    @PutMapping(value = "/updateSystemNoticeStatus")
    public ResponseEntity<Void> updateSystemNoticeStatus(@RequestBody SystemNoticeQueryReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        systemNoticeService.updateSystemNoticeStatus(req.getId(), req.getPublishStatus(), userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "条件查询广播", notes = "条件查询广播")
    @GetMapping(value = "/getSystemNotice")
    public ResponseEntity<Page<SystemNoticeResponse>> getSystemNotice(@ModelAttribute SystemNoticeQueryReq req, Pageable pageable) {
        Page<SystemNoticeResponse> systemNotice = systemNoticeService.getSystemNotice(req, pageable);
        return ResponseEntity.ok().body(systemNotice);
    }

}
