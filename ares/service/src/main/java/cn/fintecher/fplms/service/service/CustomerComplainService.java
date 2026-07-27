package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.OrgOut;
import cn.fintecher.fplms.entity.managentment.QOrgOut;
import cn.fintecher.fplms.entity.managentment.QUser;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.model.request.ComplainCompanyNameRequest;
import cn.fintecher.fplms.service.model.request.ComplainUserNameRequest;
import cn.fintecher.fplms.service.model.request.CustomerComplainListRequest;
import cn.fintecher.fplms.service.model.request.CustomerComplainRequest;
import cn.fintecher.fplms.service.model.response.ComplainCompanyNameResponse;
import cn.fintecher.fplms.service.model.response.ComplainUserNameResponse;
import cn.fintecher.fplms.service.model.response.CustomerComplainResponse;
import cn.fintecher.fplms.service.repository.*;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service("customerComplainService")
public class CustomerComplainService  {
    @Autowired
    private CustomerComplainRepository customerComplainRepository;
    @Autowired
    private CustomerComplainHistoryRepository customerComplainHistoryRepository;
    @Autowired
    private PersonalRepository personalRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private OrgOutRepository orgOutRepository;

    public void saveComplain(CustomerComplainRequest request, UserModel userModel){
        Optional<Personal> personal = personalRepository.findOne(QPersonal.personal.personalNo.eq(request.getCustNo()));
        if(!personal.isPresent()){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"客户不存在");
        }
        if(!personal.get().getPersonalName().equals(request.getCustName())){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"客户号与客户名不匹配");
        }
        Date date = new Date();
        //新增
        if(request.getId() == null || request.getId() == 0){
            CustomerComplain customerComplain = new CustomerComplain();
            MyBeanUtils.copyProperties(request,customerComplain);
            customerComplain.setId(null);
            customerComplain.setSerialNo("BATCH-" + UUID.randomUUID().toString().replaceAll("-","").toUpperCase().substring(0,14));
            customerComplain.setCreatePersonNo(userModel.getUserId());
            customerComplain.setCreatePersonName(userModel.getRealName());
            customerComplain.setCreateTime(date);
            customerComplain.setLatestHandleNo(userModel.getUserId());
            customerComplain.setLatestHandleName(userModel.getRealName());
            customerComplain.setLatestHandleTime(date);
            CustomerComplain save = customerComplainRepository.save(customerComplain);
            CustomerComplainHistory history = new CustomerComplainHistory();
            history.setCustomerComplainId(save.getId());
            history.setLatestHandleName(userModel.getRealName());
            history.setLatestHandleNo(userModel.getUserId());
            history.setComplainStatus(save.getComplainStatus());
            history.setCreateTime(date);
            history.setFollowUp(save.getFollowUp());
            customerComplainHistoryRepository.save(history);
        }else {
            //修改
            CustomerComplain one = customerComplainRepository.getOne(request.getId());
            MyBeanUtils.copyProperties(request,one);
            one.setUpdateTime(date);
            one.setLatestHandleNo(userModel.getUserId());
            one.setLatestHandleName(userModel.getRealName());
            one.setLatestHandleTime(date);
            CustomerComplain save = customerComplainRepository.save(one);
            CustomerComplainHistory history = new CustomerComplainHistory();
            history.setCustomerComplainId(save.getId());
            history.setLatestHandleName(userModel.getRealName());
            history.setLatestHandleNo(userModel.getUserId());
            history.setComplainStatus(save.getComplainStatus());
            history.setCreateTime(new Date());
            history.setFollowUp(save.getFollowUp());
            customerComplainHistoryRepository.save(history);
        }
    }

    public String getCustNameById(String custNo){
        if(StringUtils.isEmpty(custNo)){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"客户ID不能为空");
        }
        Optional<Personal> one = personalRepository.findOne(QPersonal.personal.personalNo.eq(custNo));
        if(!one.isPresent()){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"客户不存在");
        }
        return one.get().getPersonalName();
    }

    public Page<CustomerComplainResponse> getCustomerComplainList(CustomerComplainListRequest request, Pageable pageable){
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if(StringUtils.isNotEmpty(request.getComplainedPerson())){
            booleanBuilder.and(QCustomerComplain.customerComplain.complainedPerson.like(request.getComplainedPerson().concat("%")));
        }
        if(StringUtils.isNotEmpty(request.getComplainPersonName())){
            booleanBuilder.and(QCustomerComplain.customerComplain.complainPersonName.eq(request.getComplainPersonName()));
        }
        if(StringUtils.isNotEmpty(request.getContractPhone())){
            booleanBuilder.and(QCustomerComplain.customerComplain.contractPhone.eq(request.getContractPhone()));
        }
        if(StringUtils.isNotEmpty(request.getCustName())){
            booleanBuilder.and(QCustomerComplain.customerComplain.custName.eq(request.getCustName()));
        }
        if(StringUtils.isNotEmpty(request.getCustNo())){
            booleanBuilder.and(QCustomerComplain.customerComplain.custNo.eq(request.getCustNo()));
        }
        if(StringUtils.isNotEmpty(request.getSerialNo())){
            booleanBuilder.and(QCustomerComplain.customerComplain.serialNo.like(request.getSerialNo().concat("%")));
        }
        if(request.getComplainModule() != null){
            booleanBuilder.and(QCustomerComplain.customerComplain.complainModule.eq(request.getComplainModule()));
        }
        if(request.getComplainPersonType() != null){
            booleanBuilder.and(QCustomerComplain.customerComplain.complainPersonType.eq(request.getComplainPersonType()));
        }
        if(request.getComplainSource() != null){
            booleanBuilder.and(QCustomerComplain.customerComplain.complainSource.eq(request.getComplainSource()));
        }
        if(request.getComplainStatus() != null){
            booleanBuilder.and(QCustomerComplain.customerComplain.complainStatus.eq(request.getComplainStatus()));
        }
        if(request.getComplainType() != null){
            booleanBuilder.and(QCustomerComplain.customerComplain.complainType.eq(request.getComplainType()));
        }
        Date creatStartOfDay = null;
        Date creatEndOfDay = null;
        if(request.getCreateBeginTime() != null){
            creatStartOfDay = ZwDateUtil.getStartOfDay(request.getCreateBeginTime());
        }
        if(request.getCreateEndTime() != null){
            creatEndOfDay = ZwDateUtil.getEndOfDay(request.getCreateEndTime());
        }
        if(creatStartOfDay != null && creatEndOfDay == null){
            booleanBuilder.and(QCustomerComplain.customerComplain.createTime.after(creatStartOfDay));
        }
        if(creatStartOfDay != null && creatEndOfDay != null){
            booleanBuilder.and(QCustomerComplain.customerComplain.createTime.between(creatStartOfDay,creatEndOfDay));
        }
        if(creatStartOfDay == null && creatEndOfDay != null){
            booleanBuilder.and(QCustomerComplain.customerComplain.createTime.before(creatEndOfDay));
        }
        if(request.getLatestHandleNo() != null){
            booleanBuilder.and(QCustomerComplain.customerComplain.latestHandleNo.eq(request.getLatestHandleNo()));
        }
        Date startOfDay = null;
        if(request.getHandleBeginTime() != null){
            startOfDay = ZwDateUtil.getStartOfDay(request.getHandleBeginTime());
        }
        Date endOfDay = null;
        if(request.getHandleEndTime() != null){
            endOfDay = ZwDateUtil.getEndOfDay(request.getHandleEndTime());
        }
        if(startOfDay != null && endOfDay == null){
            booleanBuilder.and(QCustomerComplain.customerComplain.latestHandleTime.after(startOfDay));
        }
        if(startOfDay != null && endOfDay != null){
            booleanBuilder.and(QCustomerComplain.customerComplain.latestHandleTime.between(startOfDay,endOfDay));
        }
        if(startOfDay == null && endOfDay != null){
            booleanBuilder.and(QCustomerComplain.customerComplain.latestHandleTime.before(endOfDay));
        }
        Pageable pageableNew = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), new Sort(Sort.Direction.DESC, "createTime"));
        Page<CustomerComplain> all = customerComplainRepository.findAll(booleanBuilder, pageableNew);
        if(all == null || all.getContent() == null || all.getContent().size() == 0){
            return null;
        }
        List<CustomerComplainResponse> customerComplainResponses = new ArrayList<>();
        for (CustomerComplain customerComplain : all.getContent()) {
            CustomerComplainResponse customerComplainResponse = new CustomerComplainResponse();
            MyBeanUtils.copyProperties(customerComplain,customerComplainResponse);
            customerComplainResponses.add(customerComplainResponse);
        }
        return new PageImpl<>(customerComplainResponses,pageable,all.getTotalElements());
    }

    public Page<ComplainUserNameResponse> getComplainUserNameList(ComplainUserNameRequest request,Pageable pageable){
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QUser.user.department.deptCode.like(request.getDeptCode()));
        if(StringUtils.isNotEmpty(request.getUserName())){
            booleanBuilder.and(QUser.user.realName.eq(request.getUserName()));
        }
        if(request.getIsAdmin() != null){
            booleanBuilder.and(QUser.user.isAdmin.eq(request.getIsAdmin()));
        }
        Page<User> all = userRepository.findAll(booleanBuilder, pageable);
        if (all == null || all.getContent() == null || all.getContent().size() == 0){
            return null;
        }
        List<ComplainUserNameResponse> responseList = new ArrayList<>();
        for (User user : all.getContent()) {
            ComplainUserNameResponse userNameResponse = new ComplainUserNameResponse();
            userNameResponse.setCaseSwitch(user.getCaseSwitch());
            userNameResponse.setDeptName(user.getDepartment().getDeptName());
            userNameResponse.setIsAdmin(user.getIsAdmin());
            userNameResponse.setState(user.getUserStatus());
            userNameResponse.setUserName(user.getRealName());
            responseList.add(userNameResponse);
        }
        return new PageImpl<>(responseList,pageable,all.getTotalElements());
    }

    public Page<ComplainCompanyNameResponse> getComplainCompanyNameList(ComplainCompanyNameRequest request,Pageable pageable){
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if(StringUtils.isNotEmpty(request.getCompanyName())){
            booleanBuilder.and(QOrgOut.orgOut.outOrgName.eq(request.getCompanyName()));
        }
        if(StringUtils.isNotEmpty(request.getCompanyNo())){
            booleanBuilder.and(QOrgOut.orgOut.divisionCode.eq(request.getCompanyNo()));
        }
        Page<OrgOut> all = orgOutRepository.findAll(booleanBuilder, pageable);
        if (all == null || all.getContent() == null || all.getContent().size() == 0){
            return null;
        }
        List<ComplainCompanyNameResponse> list = new ArrayList<>();
        for (OrgOut orgOut : all.getContent()) {
            ComplainCompanyNameResponse response = new ComplainCompanyNameResponse();
            response.setCompanyName(orgOut.getOutOrgName());
            response.setCompanyNo(orgOut.getDivisionCode());
            response.setDeptStatus(orgOut.getDivisionStatus());
            list.add(response);
        }
        return new PageImpl<>(list,pageable,all.getTotalElements());
    }
}
