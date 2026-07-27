package cn.fintecher.fplms.service.web;


import cn.fintecher.fplms.service.model.request.PhoneEventReq;
import cn.fintecher.fplms.service.service.PhoneEventService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@Api(value = "事件操作接口")
@RequestMapping("/api")
public class PhoneEventController {


    @Autowired
    private PhoneEventService eventService;

    @PostMapping("/phone/event")
    @ApiOperation("保存电话事件")
    public void save(@RequestBody@Valid PhoneEventReq phoneEventReq){
        eventService.save(phoneEventReq);
    }
}
