package cn.fintecher.fplms.service.web;


import cn.fintecher.fplms.entity.domain.AppRecord;
import cn.fintecher.fplms.entity.domain.EmailRecord;
import cn.fintecher.fplms.entity.domain.WechatRecord;
import cn.fintecher.fplms.service.model.request.AppRecordRequest;
import cn.fintecher.fplms.service.model.request.EmailRecordRequest;
import cn.fintecher.fplms.service.model.request.WeChatRecordRequest;
import cn.fintecher.fplms.service.repository.AppRecordRepository;
import cn.fintecher.fplms.service.repository.EmailRecordRepository;
import cn.fintecher.fplms.service.repository.WechatRecordRepository;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/sendRecordController")
@Api(value = "邮件/微信/app发送记录查询")
public class SendRecordController {

    @Autowired
    private EmailRecordRepository emailRecordRepository;

    @Autowired
    private WechatRecordRepository wechatRecordRepository;

    @Autowired
    private AppRecordRepository appRecordRepository;

    @ApiOperation(value = "邮件发送记录查询", notes = "邮件发送记录查询")
    @GetMapping(value = "/getAllEmailRecord")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<EmailRecord>> getAllEmailRecord(Pageable pageable, EmailRecordRequest emailRecordRequest) {
        Page<EmailRecord> result = emailRecordRepository.findAll(emailRecordRequest.generaterBooleanBuilder(),pageable);
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "微信发送记录查询", notes = "微信发送记录查询")
    @GetMapping(value = "/getAllWechatRecord")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<WechatRecord>> getAllWechatRecord(Pageable pageable, WeChatRecordRequest weChatRecordRequest) {
        Page<WechatRecord> result = wechatRecordRepository.findAll(weChatRecordRequest.generaterBooleanBuilder(),pageable);
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "app发送记录查询", notes = "app发送记录查询")
    @GetMapping(value = "/getAllAppRecord")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<AppRecord>> getAllAppRecord(Pageable pageable, AppRecordRequest appRecordRequest) {
        Page<AppRecord> result = appRecordRepository.findAll(appRecordRequest.generaterBooleanBuilder(),pageable);
        return ResponseEntity.ok().body(result);
    }

}
