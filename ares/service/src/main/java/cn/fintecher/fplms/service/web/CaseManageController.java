package cn.fintecher.fplms.service.web;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.QStopCollection;
import cn.fintecher.fplms.entity.domain.StopCollection;
import cn.fintecher.fplms.service.model.request.CaseStopListRequest;
import cn.fintecher.fplms.service.model.request.UpdateStopDaysRequest;
import cn.fintecher.fplms.service.model.response.CaseStopApplyResponse;
import cn.fintecher.fplms.service.model.response.StopUpdateResponse;
import cn.fintecher.fplms.service.repository.StopCollectionRepository;
import cn.fintecher.fplms.service.service.CasePauseActiveService;
import cn.fintecher.fplms.service.service.enums.RemoveApplyStatusEnum;
import cn.fintecher.fplms.service.service.enums.StopStatusEnum;
import cn.fintecher.fplms.service.service.enums.StopTypeEnum;
import cn.fintecher.fplms.service.utils.DateUtils;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: jpp
 * @Description: 停催查询
 * @Date 2021/8/21
 */
@RestController
@RequestMapping("/api/telCaseManage")
@Api(value = "停催查询")
public class CaseManageController {

    private static final Logger logger = LoggerFactory.getLogger(CaseManageController.class);

    @Autowired
    private StopCollectionRepository stopCollectionRepository;

    @Autowired
    private CasePauseActiveService casePauseActiveService;

    @ApiOperation(value = "客户停催查询", notes = "客户停催查询")
    @PostMapping(value = "/queryStopCase")
    public ResponseEntity<Page<CaseStopApplyResponse>> queryStopCase(@RequestBody CaseStopListRequest request,
                                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        // 从get请求改为了post请求
        List<String> caseNumber = request.getCaseNumber();
        List<String> uid = request.getUid();
        String customerName = request.getCustomerName();
        String applyRealName = request.getApplyRealName();
        Date stopExpireDateStart = request.getStopExpireDateStart();
        Date stopExpireDateEnd = request.getStopExpireDateEnd();
        Date stopOverDateStart = request.getStopOverDateStart();
        Date stopOverDateEnd = request.getStopOverDateEnd();
        String applyReason = request.getApplyReason();
        Integer dueDaysStart = request.getDueDaysStart();
        Integer dueDaysEnd = request.getDueDaysEnd();
        String stopStatus = request.getStopStatus();
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QStopCollection.stopCollection.stopType.eq(StopTypeEnum.CASE.getType()));
        booleanBuilder.and(QStopCollection.stopCollection.caseInfo.tenantCode.eq(userModel.getSelectTenantCode()));
        if (StringUtils.isNotBlank(stopStatus)) {
            booleanBuilder.and(QStopCollection.stopCollection.stopStatus.eq(stopStatus));
        } else {
            List<String> statusList = Arrays.asList(StopStatusEnum.STOPPING.getStatus(), StopStatusEnum.REMOVED.getStatus());
            booleanBuilder.and(QStopCollection.stopCollection.stopStatus.in(statusList));
        }
        if (CollectionUtils.isNotEmpty(caseNumber)) {
            booleanBuilder.and(QStopCollection.stopCollection.caseInfo.caseNumber.in(caseNumber));
        }
        if (CollectionUtils.isNotEmpty(uid)) {
            booleanBuilder.and(QStopCollection.stopCollection.caseInfo.uid.in(uid));
        }
        if (StringUtils.isNotBlank(customerName)) {
            booleanBuilder.and(QStopCollection.stopCollection.caseInfo.customerName.eq(customerName));
        }
        if (StringUtils.isNotBlank(applyRealName)) {
            booleanBuilder.and(QStopCollection.stopCollection.applyRealName.eq(applyRealName));
        }
        if (Objects.nonNull(stopExpireDateEnd)) {
            booleanBuilder.and(QStopCollection.stopCollection.stopEndDate.loe(stopExpireDateEnd));
        }
        if (Objects.nonNull(stopExpireDateStart)) {
            booleanBuilder.and(QStopCollection.stopCollection.stopEndDate.goe(stopExpireDateStart));
        }
        if (Objects.nonNull(dueDaysStart)) {
            Date todayStart = DateUtils.getTimeAtStartOfDay(new Date());
            Date start = DateUtils.addDays(todayStart, dueDaysStart - 1);
            booleanBuilder.and(QStopCollection.stopCollection.stopEndDate.goe(start));
        }
        if (Objects.nonNull(dueDaysEnd)) {
            Date todayStart = DateUtils.getTimeAtStartOfDay(new Date());
            Date end = DateUtils.addDays(todayStart, dueDaysEnd - 1);
            booleanBuilder.and(QStopCollection.stopCollection.stopEndDate.loe(end));
        }
        if (Objects.nonNull(stopOverDateEnd)) {
            booleanBuilder.and(QStopCollection.stopCollection.stopStartTime.loe(stopOverDateEnd));
        }
        if (Objects.nonNull(stopOverDateStart)) {
            booleanBuilder.and(QStopCollection.stopCollection.stopStartTime.goe(stopOverDateStart));
        }
        if (StringUtils.isNotBlank(request.getRemoveRealName())) {
            booleanBuilder.and(QStopCollection.stopCollection.removeRealName.like(request.getRemoveRealName() + "%"));
        }
        if (StringUtils.isNotBlank(applyReason)) {
            booleanBuilder.and(QStopCollection.stopCollection.stopReason.eq(applyReason));
        }
        Pageable pageable;
        List<Sort.Order> orders = new ArrayList<>();
        if (Objects.nonNull(request.getSort())) {
            String dueDays = request.getSort().getDueDays();
            if (StringUtils.isNotBlank(dueDays)) {
                orders.add(new Sort.Order("DESC".equalsIgnoreCase(dueDays) ? Sort.Direction.DESC : Sort.Direction.ASC, "stopEndDate"));
                pageable = PageRequest.of(request.getPage(), request.getSize(), Sort.by(orders));
            } else {
                pageable = PageRequest.of(request.getPage(), request.getSize(), new Sort(Sort.Direction.DESC, "stopStartTime"));
            }
        } else {
            pageable = PageRequest.of(request.getPage(), request.getSize(), new Sort(Sort.Direction.DESC, "id"));
        }
        Page<StopCollection> stopCollectionPage = stopCollectionRepository.findAll(booleanBuilder, pageable);
        List<CaseStopApplyResponse> responseList = stopCollectionPage.getContent().stream().map(this::genResponse).collect(Collectors.toList());
        PageImpl<CaseStopApplyResponse> result = new PageImpl<>(responseList, stopCollectionPage.getPageable(), stopCollectionPage.getTotalElements());
        return ResponseEntity.ok().body(result);
    }

    private static Long daysBetween(Date one, Date two) {
        long difference = (one.getTime() - two.getTime()) / 86400000;
        return difference;
    }

    private CaseStopApplyResponse genResponse(StopCollection stopCollection) {
        CaseStopApplyResponse caseStopApplyResponse = new CaseStopApplyResponse();
        caseStopApplyResponse.setId(stopCollection.getId());
        caseStopApplyResponse.setStopStatus(stopCollection.getStopStatus());
        caseStopApplyResponse.setCaseNumber(stopCollection.getCaseInfo().getCaseNumber());
        caseStopApplyResponse.setUid(stopCollection.getCaseInfo().getUid());
        caseStopApplyResponse.setCustomerName(stopCollection.getCaseInfo().getCustomerName());
        caseStopApplyResponse.setStopOverDate(stopCollection.getStopStartTime());
        caseStopApplyResponse.setStopExpireDate(stopCollection.getStopEndDate());
        caseStopApplyResponse.setApplyReason(stopCollection.getStopReason());
        caseStopApplyResponse.setApplyRealName(stopCollection.getApplyRealName());
        caseStopApplyResponse.setRemoveRealName(stopCollection.getRemoveRealName());
        caseStopApplyResponse.setRemoveTime(stopCollection.getRemoveTime());
        if (Objects.equals(stopCollection.getRemoveApplyStatus(), RemoveApplyStatusEnum.NOT_APPLY.getStatus())) {
            caseStopApplyResponse.setApplyStatus(ApplyStatus.NOTAPPLY);
        } else {
            caseStopApplyResponse.setApplyStatus(ApplyStatus.findType(stopCollection.getRemoveApplyStatus()));
        }
        caseStopApplyResponse.setDueDays(daysBetween(stopCollection.getStopEndDate(), DateUtils.getTimeAtStartOfDay(new Date())) + 1);
        return caseStopApplyResponse;
    }

    /**
     * 停催天数编辑
     */
    @ApiOperation(value = "停催天数编辑", notes = "停催天数编辑")
    @PostMapping(value = "/updateStopDays")
    public StopUpdateResponse updateStopDays(@RequestBody @Validated UpdateStopDaysRequest request,
                                             @ApiIgnore @CurrentOperator UserModel userModel) {
        // 校验入参
        if (Objects.isNull(request.getForever()) || Objects.equals(request.getForever(), Boolean.FALSE)) {
            if (Objects.isNull(request.getStopCollectionDays()) || request.getStopCollectionDays() < 1)
                throw new CjjClientException(ErrorResponseConstant.STOP_COLLECTION_DAY_ERROR_CODE,
                        ErrorResponseConstant.STOP_COLLECTION_DAY_ERROR_MSG);
        }
        // 案件停催
        if (Objects.equals(request.getApplyCategory(), StopTypeEnum.CASE.getType())) {
            // 校验停催天数是否错误
            boolean isStopDaysError = casePauseActiveService.isStopDaysError(request.getForever(), request.getApplyReason(), request.getStopCollectionDays());
            if (isStopDaysError) {
                throw new CjjClientException(ErrorResponseConstant.STOP_COLLECTION_DAY_ERROR_CODE, "停催天数修改内容不合规，请重新调整！");
            }
        }
        return casePauseActiveService.updateStopDays(request, userModel);
    }

}
