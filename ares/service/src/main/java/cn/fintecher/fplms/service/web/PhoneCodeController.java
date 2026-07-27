package cn.fintecher.fplms.service.web;


import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.PhoneCode;
import cn.fintecher.fplms.entity.managentment.Reminder;
import cn.fintecher.fplms.service.model.PhoneCodeModel;
import cn.fintecher.fplms.service.model.request.PhoneCodeRequest;
import cn.fintecher.fplms.service.model.request.ReminderRequest;
import cn.fintecher.fplms.service.model.response.PhoneCodesResponse;
import cn.fintecher.fplms.service.model.result.ResEntity;
import cn.fintecher.fplms.service.repository.PhoneCodeRepository;
import cn.fintecher.fplms.service.repository.ReminderRepository;
import cn.fintecher.fplms.service.service.PhoneCodeServer;
import com.google.common.reflect.TypeToken;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.lang.reflect.Type;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/phoneCode")
@Api(value = "电话码管理")
public class PhoneCodeController {

    @Autowired
    private PhoneCodeRepository phoneCodeRepository;

    @Autowired
    private ReminderRepository reminderRepository;//查询实体类
    @Autowired
    private PhoneCodeServer phoneCodeServer;
    @Autowired
    private ModelMapper modelMapper;

    private static Logger logger = LoggerFactory.getLogger(PhoneCodeController.class);


    @ApiOperation(value = "新建&修改电话码", notes = "新建&修改电话码")
    @PostMapping(value = "/addAndUpdatePhoneCode")
    public ResponseEntity<Void> addAndUpdatePhoneCode(@Valid @RequestBody PhoneCodeRequest phoneCodeRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to create PhoneCode: {}", phoneCodeRequest);
        if(phoneCodeRequest.getId()==null&&phoneCodeRepository.existsByPriority(phoneCodeRequest.getPriority())){
            throw new CjjClientException(ErrorResponseConstant.PHONE_CODE_PRIORITY_REPEAT_CODE,
                    ErrorResponseConstant.PHONE_CODE_PRIORITY_REPEAT_MSG);
        }else {
            if(!phoneCodeRequest.getPriority().equals(phoneCodeRepository.findPriorityById(phoneCodeRequest.getId()))){
               if(phoneCodeRepository.existsByPriority(phoneCodeRequest.getPriority())){
                   throw new CjjClientException(ErrorResponseConstant.PHONE_CODE_PRIORITY_REPEAT_CODE,
                           ErrorResponseConstant.PHONE_CODE_PRIORITY_REPEAT_MSG);
               }
            }
        }
        PhoneCode phoneCode = new PhoneCode();
        BeanUtils.copyProperties(phoneCodeRequest,phoneCode);
        phoneCode.setOperatorId(userModel.getUserId());
        phoneCode.setOperatorRealName(userModel.getRealName());
        Date toDay = new Date();
        if(null!=phoneCodeRequest.getId()){
            phoneCode.setCreatedAt(phoneCodeRepository.getOne(phoneCodeRequest.getId()).getCreatedAt());
        }else{
            phoneCode.setCreatedAt(toDay);
        }
        phoneCode.setUpdatedAt(toDay);
        //新增"催收方式"，"用途"
        String collectionTypeOut =phoneCodeRequest.getCollectionType();
        phoneCode.setCollectionType(collectionTypeOut);
        if(StringUtils.isNotEmpty(phoneCodeRequest.getPurpose())){
            phoneCode.setPurpose(phoneCodeRequest.getPurpose());
        }
        phoneCode.setPurpose(phoneCodeRequest.getPurpose());
        phoneCodeRepository.save(phoneCode);
        String telephoneCode = phoneCodeRequest.getTelephoneCode();
        //保存催记
        if(Objects.nonNull(phoneCodeRequest.getReminders())){//有催记
            Set<Reminder> reminders =phoneCodeRequest.getReminders();
            addAndUpdateReminderContent(reminders,telephoneCode,userModel);
        }else {//无催记场景：新增电话码+编辑电话码(无催记)
            reminderRepository.deleteByPhoneCodeId(telephoneCode);
        }
        return ResponseEntity.ok().body(null);
    }

    public void addAndUpdateReminderContent(Set<Reminder> reminders, String telephoneCode,UserModel userModel){
        /*//先删除： reminders1(1、2、3) -> ids(2、3、4) 需要找出1
        Iterable<Reminder> reminders1 = reminderRepository.findAll(QReminder.reminder.phoneCodeId.eq(telephoneCode));
        List<Long> ids=new ArrayList<>();
        for(Reminder reminder:reminders){
          ids.add(reminder.getId());
        }
        for (Reminder reminder1:reminders1){
            if(!ids.contains(reminder1.getId())){
                reminderRepository.deleteById(reminder1.getId());
            }
        }*/
        if(reminders.size()>0){reminderRepository.deleteByPhoneCodeId(telephoneCode);}
        //后保存
        for(Reminder reminder:reminders ){
            reminder.setPhoneCodeId(telephoneCode);
            reminder.setOperatorId(userModel.getUserId());
            reminder.setOperatorRealName(userModel.getRealName());
            reminder.setOrderId(reminder.getOrderId());
        }
        reminderRepository.saveAll(reminders);
    }


    @ApiOperation(value = "获取电话码列表", notes = "获取电话码列表")
    @GetMapping(value = "/obtainPhoneCodeList")
    public Page<PhoneCodeModel> obtainPhoneCodeList(PhoneCodeRequest phoneCodeRequest, @RequestParam(value = "page",required = false) Integer page,
                                                               @RequestParam(value = "size",required = false)Integer size) {
        logger.debug("REST request to create PhoneCode: {}", phoneCodeRequest);
        BooleanBuilder booleanBuilder = phoneCodeRequest.generateQueryBuilder();
        if("null".equals(String.valueOf(page))||"null".equals(String.valueOf(size))){
            long count = phoneCodeRepository.count(booleanBuilder);
            page=0;
            size=Integer.valueOf((int)(count==0?20:count));
        }
        Pageable pageable = PageRequest.of(page,size,new Sort(Sort.Direction.ASC,"priority"));
        Page<PhoneCode> phoneCodePage = phoneCodeRepository.findAll(booleanBuilder, pageable);
        Type type = new TypeToken<PhoneCodeModel>() {
        }.getType();
        Date now = new Date();
        List<PhoneCodeModel> phoneCodeModelList = phoneCodePage.getContent().stream()
                .map(phoneCode -> {
                    PhoneCodeModel phoneCodeModel = modelMapper.map(phoneCode, type);
                    phoneCodeModel.setSystemTime(now);
                    return phoneCodeModel;
                })
                .collect(Collectors.toList());
        return new PageImpl<>(phoneCodeModelList, phoneCodePage.getPageable(), phoneCodePage.getTotalElements());
    }

    @ApiOperation(value = "总结获取电话码列表", notes = "总结获取电话码列表")
    @GetMapping(value = "/getPhoneCodeList")
    public ResEntity getPhoneCodeList(PhoneCodeRequest phoneCodeRequest) {
        logger.debug("REST request to create PhoneCode: {}", phoneCodeRequest);
        return phoneCodeServer.getPhoneCodeList(phoneCodeRequest);
    }


    @ApiOperation(value = "获取电话码列表", notes = "获取电话码列表")
    @GetMapping(value = "/phoneCodesList")
    public List<PhoneCodesResponse> phoneCodesList(@RequestParam("phoneCodes") List<String> phoneCodes) {
        return phoneCodeServer.phoneCodesList(phoneCodes);
    }

    @ApiOperation(value = "查询催记内容",notes = "查询催记内容")
    @GetMapping(value = "queryReminder")
    public ResponseEntity<List<Reminder>> queryReminder(ReminderRequest reminderRequest, @ApiIgnore @CurrentOperator UserModel userModel){
        /*BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QReminder.reminder.phoneCodeId.eq(reminderRequest.getPhoneCodeId()));*/
        //Iterable<CaseApplyRecordHistory> caseApplyRecordHistories = caseApplyRecordHistoryRepository.findAll(booleanBuilder, new Sort(Sort.Direction.ASC, "approvalTime"));
        BooleanBuilder booleanBuilder = reminderRequest.generateQueryBuilder();
        Iterable<Reminder> reminders = reminderRepository.findAll(booleanBuilder,new Sort(Sort.Direction.ASC, "orderId"));
        List<Reminder> reminders1= IterableUtils.toList(reminders);
        return ResponseEntity.ok().body(reminders1);
    }


}
