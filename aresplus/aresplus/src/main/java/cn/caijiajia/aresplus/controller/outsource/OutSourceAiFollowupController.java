package cn.caijiajia.aresplus.controller.outsource;

import cn.caijiajia.aresplus.application.service.outsource.OutSourceAiFollowupService;
import cn.caijiajia.aresplus.dto.resp.outsource.OutsourcingRecordsResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

@RestController
@RequestMapping("/api/collectionHistory")
public class OutSourceAiFollowupController {

    @Autowired
    private OutSourceAiFollowupService outSourceCaseManageService;

    @GetMapping("/queryOutSourceAiFollowup")
    public OutsourcingRecordsResponse queryOutSourceAiFollowup(@RequestParam("currentPage") Integer currentPage,
                                                               @RequestParam("pageSize") Integer pageSize,
                                                               @RequestParam(value = "collectionStartAt", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date collectionStartAt,
                                                               @RequestParam(value = "collectionEndAt", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date collectionEndAt,
                                                               @RequestParam("custNo") String custNo,
                                                               @RequestParam(value = "collectionStatus", required = false) String collectionStatus,
                                                               @RequestParam(value = "collectionType", required = false) String collectionType,
                                                               @RequestParam(value = "contactsName", required = false) String contactsName){
        return outSourceCaseManageService.queryOutSourceAiFollowup(currentPage, pageSize, collectionStartAt, collectionEndAt, custNo, collectionStatus, collectionType, contactsName);
    }

}
