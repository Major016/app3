package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.service.model.request.CaseImportManualRequest;
import cn.fintecher.fplms.service.model.response.CaseImportManualResponse;
import cn.fintecher.fplms.service.service.OutSourceService;
import cn.fintecher.fplms.service.service.caseimport.CaseImportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;


/**
 * The type Case import controller.
 */
@RestController
@RequestMapping("/api/caseImport")
public class CaseImportController {
    private static final Logger logger = LoggerFactory.getLogger(CaseImportController.class);

    @Autowired
    private CaseImportService caseImportService;
    /**
     * The Out source service.
     */
    @Autowired
    OutSourceService outSourceService;

    /**
     * To manual response entity.
     *
     * @param request the request
     * @return the response entity
     */
    @PostMapping("/toManual")
    public ResponseEntity<CaseImportManualResponse> toManual(@RequestBody @Valid CaseImportManualRequest request) {
        logger.info("实时转人工接口请求参数:{}",request);
        CaseImportManualResponse response = caseImportService.caseToManual(request);
        return ResponseEntity.ok(response);
    }


    /**
     * Out source ftp response entity.
     *
     * @param batchNo the batch no
     * @return the response entity
     */
    @GetMapping("/outSourceFtp")
    public ResponseEntity<String> outSourceFtp(@RequestParam("batchNo") String batchNo) {
        logger.info("委外ftp:{}",batchNo);
        outSourceService.outSourceFtp(batchNo);
        return ResponseEntity.ok("success");
    }


}
