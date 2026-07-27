package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.enums.ApplyType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.request.ContactStopListRequest;
import cn.fintecher.fplms.service.model.response.PersonalContactStopResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.PersonalContactRepository;
import cn.fintecher.fplms.service.repository.StopCollectionRepository;
import cn.fintecher.fplms.service.service.enums.StopStatusEnum;
import cn.fintecher.fplms.service.service.enums.StopTypeEnum;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import com.querydsl.core.BooleanBuilder;
import groovy.util.logging.Slf4j;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: jpp
 * @Description: 停催查询
 * @Date 2021/8/21
 */
@RestController
@RequestMapping("/api/personManage")
@Api(value = "停催查询")
@Slf4j
public class PersonManageController {


    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private StopCollectionRepository stopCollectionRepository;

    @Autowired
    private PersonalContactRepository personalContactRepository;

    @ApiOperation(value = "短信电话停催查询", notes = "短信电话停催查询")
    @PostMapping(value = "/queryStopSmsAndPhone")
    public ResponseEntity<Page<PersonalContactStopResponse>> queryStopSmsAndPhone(@RequestBody ContactStopListRequest request,
                                                                                  @ApiIgnore @CurrentOperator UserModel userModel) {
        List<String> caseNumber = request.getCaseNumber();
        List<String> uid = request.getUid();
        String contName = request.getContName();
        String customerName = request.getCustomerName();
        String applyRealName = request.getApplyRealName();
        Date stopDueDateStart = request.getStopDueDateStart();
        Date stopDueDateEnd = request.getStopDueDateEnd();
        Date stopDateStart = request.getStopDateStart();
        Date stopDateEnd = request.getStopDateEnd();
        String applyCategory = request.getApplyCategory();
        String stopReason = request.getStopReason();
        String stopStatus = request.getStopStatus();
        Integer dueDaysStart = request.getDueDaysStart();
        Integer dueDaysEnd = request.getDueDaysEnd();

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QStopCollection.stopCollection.caseInfo.tenantCode.eq(userModel.getSelectTenantCode()));
        if (!CollectionUtils.isEmpty(caseNumber)) {
            booleanBuilder.and(QStopCollection.stopCollection.caseInfo.caseNumber.in(caseNumber));
        }
        if (!CollectionUtils.isEmpty(uid)) {
            booleanBuilder.and(QStopCollection.stopCollection.caseInfo.uid.in(uid));
        }
        if (StringUtils.isNotBlank(customerName)) {
            booleanBuilder.and(QStopCollection.stopCollection.caseInfo.customerName.like(customerName + "%"));
        }
        if (StringUtils.isNotBlank(contName)) {
            booleanBuilder.and(QStopCollection.stopCollection.contName.like(contName + "%"));
        }
        if (StringUtils.isNotBlank(stopStatus)) {
            booleanBuilder.and(QStopCollection.stopCollection.stopStatus.eq(stopStatus));
        } else {
            List<String> statusList = Arrays.asList(StopStatusEnum.STOPPING.getStatus(), StopStatusEnum.REMOVED.getStatus());
            booleanBuilder.and(QStopCollection.stopCollection.stopStatus.in(statusList));
        }
        if (StringUtils.isNotBlank(stopReason)) {
            booleanBuilder.and(QStopCollection.stopCollection.stopReason.eq(stopReason));
        }
        if (StringUtils.isNotBlank(applyRealName)) {
            booleanBuilder.and(QStopCollection.stopCollection.applyRealName.eq(applyRealName));
        }
        if (Objects.nonNull(stopDueDateEnd)) {
            booleanBuilder.and(QStopCollection.stopCollection.stopEndDate.loe(stopDueDateEnd));
        }
        if (Objects.nonNull(stopDueDateStart)) {
            booleanBuilder.and(QStopCollection.stopCollection.stopEndDate.goe(stopDueDateStart));
        }
        if (Objects.nonNull(stopDateEnd)) {
            booleanBuilder.and(QStopCollection.stopCollection.stopStartTime.loe(stopDateEnd));
        }
        if (Objects.nonNull(stopDateStart)) {
            booleanBuilder.and(QStopCollection.stopCollection.stopStartTime.goe(stopDateStart));
        }
        /*if (Objects.nonNull(dueDaysStart)) {
            Date start = new Date(System.currentTimeMillis() + dueDaysStart * 86400000);
            booleanBuilder.and(QStopCollection.stopCollection.stopEndDate.goe(start));
        }
        if (Objects.nonNull(dueDaysEnd)) {
            Date end = new Date(System.currentTimeMillis() + (dueDaysEnd + 1) * 86400000);
            booleanBuilder.and(QStopCollection.stopCollection.stopEndDate.loe(end));
        }*/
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
        if(StringUtils.isNotBlank(request.getRemoveRealName())){
            booleanBuilder.and(QStopCollection.stopCollection.removeRealName.like(request.getRemoveRealName() + "%"));
        }
        // 历史原因，1为电话停催
        if ("1".equals(applyCategory)) {
            booleanBuilder.and(QStopCollection.stopCollection.stopType.eq(StopTypeEnum.PHONE.getType()));
        }
        // 历史原因，2为短信停催
        if ("2".equals(applyCategory)) {
            booleanBuilder.and(QStopCollection.stopCollection.stopType.eq(StopTypeEnum.SMS.getType()));
        }
        List<Sort.Order> orders = new ArrayList<>();
        Pageable pageable;
        if (Objects.nonNull(request.getSort())) {
            String dueDays = request.getSort().getDueDays();
            if (StringUtils.isNotBlank(dueDays)) {
                orders.add(new Sort.Order("DESC".equalsIgnoreCase(dueDays) ? Sort.Direction.DESC : Sort.Direction.ASC, "stopEndDate"));
                pageable = PageRequest.of(request.getPage(), request.getSize(), Sort.by(orders));
            } else {
                pageable = PageRequest.of(request.getPage(), request.getSize(), new Sort(Sort.Direction.DESC, "stopStartTime"));
            }
        } else {
            pageable = PageRequest.of(request.getPage(), request.getSize(), new Sort(Sort.Direction.DESC, "stopStartTime"));
        }
        Page<StopCollection> stopCollectionPage = stopCollectionRepository.findAll(booleanBuilder, pageable);
        List<PersonalContactStopResponse> personalContactStopResponseList = stopCollectionPage.getContent().stream().map(this::genResponse).collect(Collectors.toList());
        this.setSocialRelation(personalContactStopResponseList);
        PageImpl<PersonalContactStopResponse> result = new PageImpl<>(personalContactStopResponseList, stopCollectionPage.getPageable(), stopCollectionPage.getTotalElements());
        return ResponseEntity.ok().body(result);
    }

    /**
     * 历史原因有很多重复意义的字段,对外接口出参不改造,做好字段映射即可
     */
    private PersonalContactStopResponse genResponse(StopCollection stopCollection) {
        PersonalContactStopResponse response = new PersonalContactStopResponse();
        response.setId(stopCollection.getId());
        response.setStopStatus(stopCollection.getStopStatus());
        response.setContId(stopCollection.getContId());
        response.setCaseNumber(stopCollection.getCaseInfo().getCaseNumber());
        response.setCustomerName(stopCollection.getCaseInfo().getCustomerName());
        response.setUid(stopCollection.getCaseInfo().getUid());
        response.setContName(stopCollection.getContName());
        response.setContValue(PrivacyUtil.encryptMobile(stopCollection.getContValue()));
        response.setStopPhoneDate(stopCollection.getStopStartTime());
        response.setStopPhoneDueDate(stopCollection.getStopEndDate());
        response.setStopSmsDate(stopCollection.getStopStartTime());
        response.setStopSmsDueDate(stopCollection.getStopEndDate());
        response.setStopPhoneReason(stopCollection.getStopReason());
        response.setStopSmsReason(stopCollection.getStopReason());
        response.setStopPhoneReason(stopCollection.getStopReason());
        response.setSmsApplyRealName(stopCollection.getApplyRealName());
        response.setPhoneApplyRealName(stopCollection.getApplyRealName());
        response.setRemoveTime(stopCollection.getRemoveTime());
        response.setRemoveRealName(stopCollection.getRemoveRealName());
        if (Objects.equals(stopCollection.getStopStatus(), StopStatusEnum.STOPPING.getStatus())) {
            response.setSmsStatus(ApplyType.STOP);
            response.setPhoneStatus(ApplyType.STOP);
        } else if (Objects.equals(stopCollection.getStopStatus(), StopStatusEnum.REMOVED.getStatus())) {
            response.setSmsStatus(ApplyType.REMOVE);
            response.setPhoneStatus(ApplyType.REMOVE);
        } else {
            response.setSmsStatus(ApplyType.STOP);
            response.setPhoneStatus(ApplyType.STOP);
        }
        response.setStopSmsRemark(stopCollection.getStopRemark());
        response.setStopPhoneRemark(stopCollection.getStopRemark());
        response.setApplyRealName(stopCollection.getApplyRealName());
        response.setStopReason(stopCollection.getStopReason());
        response.setPhone(PrivacyUtil.encryptMobile(stopCollection.getContValue()));
        response.setStopDate(stopCollection.getStopStartTime());
        response.setStopDueDate(stopCollection.getStopEndDate());
        response.setDueDays(daysBetween(stopCollection.getStopEndDate(), DateUtils.getTimeAtStartOfDay(new Date())) + 1);
        return response;
    }

    private static Long daysBetween(Date one, Date two) {
        long difference = (one.getTime() - two.getTime()) / 86400000;
        return difference;
    }

    /**
     * 处理号码社会关系字段
     */
    private void setSocialRelation(List<PersonalContactStopResponse> personalContactStopResponseList) {
        List<Long> contIdList = personalContactStopResponseList.stream().map(PersonalContactStopResponse::getContId).collect(Collectors.toList());
        List<PersonalContact> personalContactList = personalContactRepository.findAllById(contIdList);
        if (CollectionUtils.isEmpty(personalContactList)) {
            return;
        }
        Map<Long, List<PersonalContact>> contMap = personalContactList.stream().collect(Collectors.groupingBy(PersonalContact::getId));
        personalContactStopResponseList.forEach(response -> {
            List<PersonalContact> contacts = contMap.get(response.getContId());
            if (!CollectionUtils.isEmpty(contacts)) {
                response.setSocialRelation(contacts.get(0).getSocialRelation());
            }
        });
    }
}
