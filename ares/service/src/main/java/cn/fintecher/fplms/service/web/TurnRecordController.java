package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.entity.domain.TurnRecord;
import cn.fintecher.fplms.service.model.request.AllTurnRecordRequest;
import cn.fintecher.fplms.service.model.response.AllTurnRecordResponse;
import cn.fintecher.fplms.service.model.response.TurnRecordResponse;
import cn.fintecher.fplms.service.model.request.TurnRecordRequest;
import cn.fintecher.fplms.service.service.TurnRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.List;

/**
 * @author
 */
@RestController
@RequestMapping("/api/turnRecordController")
@Api(value = "案件流转记录")
public class TurnRecordController {

    @Autowired
    private TurnRecordService turnRecordService;

    @ApiOperation(value = "添加案件流转记录", notes = "添加案件流转记录")
    @PostMapping(value = "/addTurnRecordObject")
    public void addTurnRecordObject(@RequestBody TurnRecord turnRecordObject){
        turnRecordService.saveTurnRecord(turnRecordObject);
    }

    @ApiOperation(value = "批量添加案件流转记录", notes = "批量添加案件流转记录")
    @PostMapping(value = "/addTurnRecordList")
    public void addTurnRecordList(@RequestBody List<TurnRecord> turnRecordList){
        turnRecordService.saveTurnRecordList(turnRecordList);
    }

    @ApiOperation(value = "查询案件流转记录", notes = "查询案件流转记录")
    @GetMapping(value = "/findTurnRecordDetailPage")
    public ResponseEntity<Page<TurnRecordResponse>> findTurnRecordDetailPage(@ApiIgnore Pageable pageable, @Valid TurnRecordRequest request){
        return ResponseEntity.ok(turnRecordService.queryTurnRecordDetailPage(pageable, request));
    }

    @ApiOperation(value = "业务查询-案件流转查询", notes = "业务查询-案件流转查询")
    @GetMapping(value = "/findAllTurnRecord")
    public ResponseEntity<Page<AllTurnRecordResponse>> findAllTurnRecord(@ApiIgnore Pageable pageable, @Valid AllTurnRecordRequest request){
        return ResponseEntity.ok(turnRecordService.findAllTurnRecord(pageable, request));
    }
}
