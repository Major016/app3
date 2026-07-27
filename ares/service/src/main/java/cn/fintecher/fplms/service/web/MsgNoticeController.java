package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.common.enums.NoticeMsgStatus;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.feign.InfoconverterFeignClient;
import cn.fintecher.fplms.service.model.request.MsgMatchNoticeRequest;
import cn.fintecher.fplms.service.model.request.MsgNoticeRequest;
import cn.fintecher.fplms.service.model.request.SendMsgRequest;
import cn.fintecher.fplms.service.model.response.MsgNoticeResponse;
import cn.fintecher.fplms.service.service.MsgNoticeService;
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

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("api/msgNotice")
@Api(value = "任务流程消息通知、业务跟进类通知")
public class MsgNoticeController {
    private static final Logger logger = LoggerFactory.getLogger(MsgNoticeController.class);

    @Autowired
    private MsgNoticeService msgNoticeService;
    @Autowired
    private InfoconverterFeignClient infoconverterFeignClient;

    @ApiOperation(value = "分页查询当前经办的通知", notes = "分页查询当前经办的通知")
    @GetMapping(value = "/getAllNotice")
    public ResponseEntity<Page<MsgNoticeResponse>> getAllNotice(@RequestParam MsgNoticeType noticeType, @RequestParam NoticeMsgType  noticeMsgType, @RequestParam NoticeMsgStatus msgStatus, Pageable pageable, @ApiIgnore @CurrentOperator UserModel userModel) {
        Page<MsgNoticeResponse> allNotice = msgNoticeService.getAllNotice(noticeType,noticeMsgType, msgStatus, pageable, userModel);
        return ResponseEntity.ok().body(allNotice);
    }

    @ApiOperation(value = "查看消息详情（同时标记为已读）", notes = "查看消息详情（同时标记为已读）")
    @GetMapping(value = "/getNoticeById")
    public ResponseEntity<MsgNoticeResponse> getNoticeById(@RequestParam Long id, @ApiIgnore @CurrentOperator UserModel userModel) {
        MsgNoticeResponse response = msgNoticeService.getNoticeById(id);
        return ResponseEntity.ok().body(response);
    }

    @ApiOperation(value = "标记消息为已读、删除消息", notes = "标记消息为已读、删除消息")
    @PutMapping(value = "/updateNoticeStatus")
    public ResponseEntity<MsgNoticeResponse> updateNoticeStatus(@RequestBody MsgNoticeRequest msgNoticeRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        msgNoticeService.updateNoticeStatusById(msgNoticeRequest, userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "一键已读、删除消息", notes = "一键已读、删除消息")
    @PutMapping(value = "/updateMatchNoticeStatus")
    public ResponseEntity<MsgNoticeResponse> updateAllNoticeStatus(@RequestBody MsgMatchNoticeRequest noticeRequest,
                                                                   @ApiIgnore @CurrentOperator UserModel userModel) {
        // 一键已读、删除消息
        msgNoticeService.markAllMsg(noticeRequest, userModel);
        return ResponseEntity.ok().body(null);
    }


    @ApiOperation(value = "消息详情标记为已读）", notes = "消息详情标记为已读）")
    @GetMapping(value = "/readNoticeById")
    public ResponseEntity<MsgNoticeResponse> readNoticeById(@RequestParam Long id) {
        msgNoticeService.readNoticeById(id);
        return ResponseEntity.ok().body(null);
    }


    @ApiOperation(value = "获取消息中真实的手机号", notes = "获取消息中真实的手机号")
    @GetMapping(value = "/getRealMobile")
    public ResponseEntity<String> getRealMobile(@RequestParam String fakeMobile) {

        return ResponseEntity.ok().body(infoconverterFeignClient.getRealMobile(fakeMobile));
    }

    @ApiOperation(value = "根据客户号发送案件转入消息", notes = "根据客户号发送案件转入消息")
    @PostMapping(value = "/sendMsgByCaseNumbers")
    public void sendMsgByCaseNumbers(@RequestBody SendMsgRequest request) {
        msgNoticeService.sendMsgByCaseNumbers(request);
    }
}
