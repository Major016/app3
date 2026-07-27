package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.enums.EliminateType;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.request.EliminateStrateRequest;
import cn.fintecher.fplms.service.model.response.RecordDetailSearchResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.RecordDetailSearchRepository;
import cn.fintecher.fplms.service.repository.StrategyRecordSearchRepository;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.IterableUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @ClassName: EliminateStrategyLogController
 * @Author: xixi.wang
 * @Date: 2020/11/30 17:16
 * @Version: 1.0
 */
@Slf4j
@RestController
@RequestMapping("/api/eliminateStrategyLogController")
@Api(value = "剔除策略日志")
public class EliminateStrategyLogController {

    @Resource
    StrategyRecordSearchRepository strategyRecordSearchRepository;

    @Resource
    RecordDetailSearchRepository recordDetailRepository;

    @Autowired
    CaseInfoRepository caseInfoRepository;

    /**
     * 查询策略运行日志
     * @param id
     * @param startTime
     * @param endTime
     * @return
     */
    @ApiOperation(value = "查询策略运行日志", notes = "查询策略运行日志")
    @GetMapping(value = "/queryStrategyRecordList")
    public ResponseEntity<Page<StrategyRecordSearch>> queryStrategyRecordList(@RequestParam Long id, @RequestParam EliminateType eliminateType, Date startTime, Date endTime, Pageable pageable){
        BooleanBuilder builder = new BooleanBuilder();
        QStrategyRecordSearch qStrategyRecordSearch = QStrategyRecordSearch.strategyRecordSearch;
        builder.and(qStrategyRecordSearch.strategyId.eq(id)).and(qStrategyRecordSearch.eliminateType.eq(eliminateType));
        if(Objects.nonNull(startTime)){
            builder.and(qStrategyRecordSearch.executeTime.goe(startTime));
        }
        if(Objects.nonNull(endTime)){
            builder.and(qStrategyRecordSearch.executeTime.loe(endTime));
        }
        Page<StrategyRecordSearch> strategyRecordSearchIterable = strategyRecordSearchRepository.findAll(builder,pageable);
        return ResponseEntity.ok().body(strategyRecordSearchIterable);
    }


    @ApiOperation(value = "查询策略运行明细", notes = "查询策略运行明细")
    @GetMapping(value = "/queryRecordDetailList")
    public ResponseEntity<Page<RecordDetailSearchResponse>> queryRecordDetailList(@ModelAttribute EliminateStrateRequest request, @ApiIgnore Pageable pageable) throws ParseException {
        BooleanBuilder booleanBuilder = request.generateQueryBuilder();
        Page<RecordDetailSearch> recordDetailSearchPage = recordDetailRepository.findAll(booleanBuilder, pageable);
        List<RecordDetailSearchResponse> responseList = new ArrayList<>();
        List<String> caseNumberList = new ArrayList<>();
        for (RecordDetailSearch detailSearch : recordDetailSearchPage.getContent()) {
            caseNumberList.add(detailSearch.getCaseNumber());
        }
        Iterable<CaseInfo> all = caseInfoRepository.findAll(QCaseInfo.caseInfo.caseNumber.in(caseNumberList));
        for (RecordDetailSearch detailSearch : recordDetailSearchPage.getContent()) {
            for (CaseInfo caseInfo : IterableUtils.toList(all)) {
                if(caseInfo.getCaseNumber().equals(detailSearch.getCaseNumber())){
                    RecordDetailSearchResponse response = new RecordDetailSearchResponse();
                    MyBeanUtils.copyProperties(detailSearch,response);
                    response.setOverdueDays(caseInfo.getOverdueDays());
                    response.setQueueCode(caseInfo.getRuleCode());
                    responseList.add(response);
                }
            }
        }
        return ResponseEntity.ok(new PageImpl<>(responseList,pageable,recordDetailSearchPage.getTotalElements()));
    }

}
