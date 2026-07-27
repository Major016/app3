package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseTurnRecord;
import cn.fintecher.fplms.entity.domain.CaseTurnRecordHistory;
import cn.fintecher.fplms.entity.domain.QCaseTurnRecord;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.model.request.CaseTurnHistoryRequest;
import cn.fintecher.fplms.service.model.response.CaseTurnHistoryResponse;
import cn.fintecher.fplms.service.repository.CaseTurnRecordHistoryRepository;
import cn.fintecher.fplms.service.repository.CaseTurnRecordRepository;
import cn.fintecher.fplms.service.repository.ConstantConfigRepository;
import cn.fintecher.fplms.service.service.ConstantConfigService;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/caseTurnRecordController")
@Api(value = "流转记录相关接口")
public class CaseTurnRecordController {

    @Autowired
    private CaseTurnRecordRepository caseTurnRecordRepository;

    @Autowired
    private ConstantConfigRepository constantConfigRepository;

    @Autowired
    private ConstantConfigService constantConfigService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private SwitchConfigs switchConfigs;
    @Autowired
    private Configs configs;

    @Autowired
    private AresPlusFeignClient aresPlusFeignClient;
    @Autowired
    private CaseTurnRecordHistoryRepository caseTurnRecordHistoryRepository;

    @ApiOperation(value = "分页查询历史轨迹", notes = "分页查询历史轨迹")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    @GetMapping(value = "/getCaseTurnHistory")
    public Object getCaseTurnHistory(CaseTurnHistoryRequest caseTurnHistoryRequest, Pageable pageable,
                                                                            @ApiIgnore @CurrentOperator UserModel userModel) {
        //工作台
        cn.caijiajia.aresplus.dto.req.caseinfo.CaseTurnHistoryRequest turnHistoryRequest = new cn.caijiajia.aresplus.dto.req.caseinfo.CaseTurnHistoryRequest();
        turnHistoryRequest.setCaseNumber(caseTurnHistoryRequest.getCaseNumber());
        turnHistoryRequest.setTurnProperty(caseTurnHistoryRequest.getTurnProperty() == null ? null : caseTurnHistoryRequest.getTurnProperty().name());
        turnHistoryRequest.setPage(pageable.getPageNumber() + 1);
        turnHistoryRequest.setSize(pageable.getPageSize());
        turnHistoryRequest.setCreatedAtMax(caseTurnHistoryRequest.getCreatedAtMax());
        turnHistoryRequest.setCreatedAtMin(caseTurnHistoryRequest.getCreatedAtMin());
        return aresPlusFeignClient.getCaseTurnHistory(turnHistoryRequest, userModel.getToken());
    }

}
