package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.ChannelType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseApplyAgentRecordDto;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.QCaseApplyAgentRecordDto;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import cn.fintecher.fplms.entity.managentment.QUser;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.model.request.CaseCancelQueryInfoRequest;
import cn.fintecher.fplms.service.model.response.CaseApplyAgentQueryInfoResponse;
import cn.fintecher.fplms.service.model.response.CaseApplyAgentResponse;
import cn.fintecher.fplms.service.repository.CaseApplyAgentRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service("caseApplyAgentService")
public class CaseApplyAgentService {
    /**
    * 案件申请代理经办人
     */
    @Autowired
    private CaseApplyAgentRecordRepository caseApplyAgentRecordRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private UserRepository userRepository;

    /**
     * 根据登录用户的角色获取所有同角色用户的经办代号清单
     *
     * @param userModel 登录用户
     * @return 同角色用户经办代号列表
     */
    public CaseApplyAgentResponse getAllUser(UserModel userModel) {
//        获取当前用户的角色集合
        Optional<User> userOptional = userRepository.findOne(QUser.user.userName.eq(userModel.getUserName()));
        User user = userOptional.orElse(new User());
        log.info("获取到User:{}", user);
//        获取获取和当前用户相同部门的所有用户
        List<String> userHandCodeList = new ArrayList<>(5);
        CaseApplyAgentResponse caseApplyAgentResponse = new CaseApplyAgentResponse();
        caseApplyAgentResponse.setHandlerCodeList(userHandCodeList);
        return caseApplyAgentResponse;
    }

    /**
     * 案件申请代理经办人审核页面信息查询
     *
     * @param caseCancelQueryInfoRequest 页面查询信息请求
     * @return 页面返回
     */
    public CaseApplyAgentQueryInfoResponse caseApplyAgentQueryInfoResponse(CaseCancelQueryInfoRequest caseCancelQueryInfoRequest, UserModel userModel) {
        Optional<CaseApplyAgentRecordDto> caseApplyAgentRecordRepositoryOne = caseApplyAgentRecordRepository.findOne(QCaseApplyAgentRecordDto.caseApplyAgentRecordDto.caseNumber.eq(caseCancelQueryInfoRequest.getCaseNumber()));
        CaseApplyAgentRecordDto caseApplyAgentRecordDto = new CaseApplyAgentRecordDto();
        caseApplyAgentRecordDto.setLeaveDueDate(new Date());
        CaseApplyAgentRecordDto caseApplyAgentRecordDtoNew = caseApplyAgentRecordRepositoryOne.orElse(caseApplyAgentRecordDto);
        CaseApplyAgentQueryInfoResponse caseApplyAgentQueryInfoResponse = new CaseApplyAgentQueryInfoResponse();
        //案件编号
        caseApplyAgentQueryInfoResponse.setCaseNumber(caseApplyAgentRecordDtoNew.getCaseNumber());
        //渠道
        caseApplyAgentQueryInfoResponse.setChannelType(ChannelType.ALL);
        //代办截止时间
        caseApplyAgentQueryInfoResponse.setLeaveDueDate(caseApplyAgentRecordDtoNew.getLeaveDueDate());
        //代理经办人号
        caseApplyAgentQueryInfoResponse.setCurrentAgentCode(caseApplyAgentRecordDtoNew.getCurrentAgentCode());
        //代理经办人姓名
        caseApplyAgentQueryInfoResponse.setCurrentAgentName(caseApplyAgentRecordDtoNew.getCurrentAgentName());
        //案件类型
        caseApplyAgentQueryInfoResponse.setApplyCategory(caseApplyAgentRecordDtoNew.getApplyCategory());
        //代理经办申请原因
        caseApplyAgentQueryInfoResponse.setApplyDescription(caseApplyAgentRecordDtoNew.getApplyDescription());
//        案件信息查询
        Optional<CaseInfo> caseInfoRepositoryOne = caseInfoRepository.findOne(QCaseInfo.caseInfo.caseNumber.eq(caseCancelQueryInfoRequest.getCaseNumber()));
        //        案件客户信息查询
        CaseInfo caseInfoNew = caseInfoRepositoryOne.orElse(new CaseInfo());

        //申请机构
        caseApplyAgentQueryInfoResponse.setDepartmentName(userModel.getDeptName());
        //经办代号
        caseApplyAgentQueryInfoResponse.setHandlerCode(caseApplyAgentRecordDtoNew.getHandlerCode());
        //经办姓名
        caseApplyAgentQueryInfoResponse.setHandlerName(caseApplyAgentRecordDtoNew.getHandlerName());
        //审批状态
        caseApplyAgentQueryInfoResponse.setApplyStatus(ApplyStatus.PENDING);
        return caseApplyAgentQueryInfoResponse;
    }

}
