package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.enums.CollectionStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.PersonalContact;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import cn.fintecher.fplms.service.model.response.PersonalContactResponse;
import cn.fintecher.fplms.service.model.response.SmartCollectionResponse;
import cn.fintecher.fplms.service.model.request.IdListRequest;
import cn.fintecher.fplms.service.model.request.MessageCollectionListRequest;
import cn.fintecher.fplms.service.model.request.SmartCollectionRequestBaseBase;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.IterableUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * @Author: qijigui
 * @CreateDate: 2019/3/8 11:32
 * @Description:
 */
@RestController
@RequestMapping("/api/smartCollectionController")
@Api(value = "智能催收")
public class SmartCollectionController {

    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @GetMapping("/getAllCollectionCaseInfo")
    @ApiOperation(value = "智能催收-短信发送-搜索", notes = "智能催收-短信发送-搜索")
    public ResponseEntity<Page<SmartCollectionResponse>> getAllCollectionCaseInfo(SmartCollectionRequestBaseBase smartCollectionRequest, Pageable pageable, @CurrentOperator UserModel userModel) {
        BooleanBuilder builder = smartCollectionRequest.generateCaseSearchQueryBuilder();
        Page<CaseInfoRecord> search = caseInfoRecordRepository.findAll(builder, pageable);
        Type type = new TypeToken<List<SmartCollectionResponse>>() {
        }.getType();
        List<SmartCollectionResponse> list = modelMapper.map(search.getContent(), type);
        Page<SmartCollectionResponse> result = new PageImpl<>(list, search.getPageable(), search.getTotalElements());
        return ResponseEntity.ok().body(result);
    }

    @PostMapping("/getPersonalContacts")
    @ApiOperation(value = "智能催收-发送短信-获取联系人列表", notes = "智能催收-发送短信-获取联系人列表")
    public ResponseEntity<List<PersonalContactResponse>> getPersonalContacts(@RequestBody MessageCollectionListRequest request, @CurrentOperator UserModel userModel) {

        Iterable<CaseInfoRecord> caseInfoRecordSearches = caseInfoRecordRepository.findAllById(request.getCaseIdList());
        List<CaseInfoRecord> caseInfoRecordSearchList = IterableUtils.toList(caseInfoRecordSearches);
        List<PersonalContactResponse> list = new ArrayList<>();
        for (CaseInfoRecord caseInfoRecordSearch : caseInfoRecordSearchList) {
            CaseInfo caseInfo = caseInfoRecordSearch.getCaseInfo();
//            Set<PersonalContact> personalContacts = caseInfo.getPersonalContacts();
//            for (PersonalContact personalContact : personalContacts) {
//                PersonalContactResponse personalContactResponse = new PersonalContactResponse();
//                personalContactResponse.setCaseId(caseInfoRecordSearch.getId());
//                personalContactResponse.setCaseNumber(caseInfo.getCaseNumber());
////                personalContactResponse.setContEmail(caseInfo.getPersonal().getEmail());
//                personalContactResponse.setContName(personalContact.getContName());
////                personalContactResponse.setPersonalId(personalContact.getPersonalId());
//                personalContactResponse.setId(personalContact.getId());
////                personalContactResponse.setIdCard(caseInfo.getPersonal().getIdCard());
//                personalContactResponse.setOverdueAmount(caseInfo.getTotalOverdueAmount());
//                personalContactResponse.setOverdueDays(caseInfo.getOverdueDays());
//                personalContactResponse.setPhone(personalContact.getPhone());
//                personalContactResponse.setRelation(personalContact.getRelation());
////                personalContactResponse.setPersonalName(caseInfo.getPersonal().getPersonalName());
//                personalContactResponse.setPhoneStatus(personalContact.getPhoneStatus());
//                list.add(personalContactResponse);
//            }
        }
        list.sort(Comparator.comparing(personalContactResponse -> personalContactResponse.getCaseNumber()));
        return ResponseEntity.ok().body(list);
    }

    @PostMapping("/getMailPersonal")
    @ApiOperation(value = "智能催收-发送邮件-获取发送人列表", notes = "智能催收-发送邮件-获取发送人列表")
    public ResponseEntity<List<PersonalContactResponse>> getMailPersonal(@RequestBody IdListRequest idListRequest, @CurrentOperator UserModel userModel) {
        Iterable<CaseInfoRecord> caseInfoRecordSearches = caseInfoRecordRepository.findAllById(idListRequest.getIds());
        List<CaseInfoRecord> caseInfoRecordSearchList = IterableUtils.toList(caseInfoRecordSearches);
        List<PersonalContactResponse> list = new ArrayList<>();
        for (CaseInfoRecord caseInfoRecordSearch : caseInfoRecordSearchList) {
            CaseInfo caseInfo = caseInfoRecordSearch.getCaseInfo();
//            Set<PersonalContact> personalContacts = caseInfo.getPersonalContacts();
//            for (PersonalContact personalContact : personalContacts) {
//                PersonalContactResponse personalContactResponse = new PersonalContactResponse();
//                personalContactResponse.setCaseId(caseInfo.getId());
//                personalContactResponse.setCaseNumber(caseInfo.getCaseNumber());
//                personalContactResponse.setContName(personalContact.getContName());
////                personalContactResponse.setPersonalId(personalContact.getPersonalId());
//                personalContactResponse.setId(personalContact.getId());
////                personalContactResponse.setIdCard(caseInfo.getPersonal().getIdCard());
//                personalContactResponse.setOverdueAmount(caseInfo.getTotalOverdueAmount());
//                personalContactResponse.setOverdueDays(caseInfo.getOverdueDays());
//                personalContactResponse.setPhone(personalContact.getPhone());
//                personalContactResponse.setRelation(personalContact.getRelation());
////                personalContactResponse.setPersonalName(caseInfo.getPersonal().getPersonalName());
//                personalContactResponse.setPhoneStatus(personalContact.getPhoneStatus());
//                list.add(personalContactResponse);
//            }
        }
        list.sort(Comparator.comparing(personalContactResponse -> personalContactResponse.getCaseNumber()));
        return ResponseEntity.ok().body(list);
    }
}
