package cn.fintecher.fplms.service.service.node;

import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.node.slot.WorkCallInMsg;
import cn.fintecher.fplms.service.service.node.slot.WorkCallInSlot;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import com.yomahub.liteflow.annotation.LiteflowComponent;
import com.yomahub.liteflow.core.NodeCondComponent;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 查询来电用户
 */
@Slf4j
@LiteflowComponent("workCallInQueryCallInUser")
public class WorkCallInQueryCallInUserNodeCond extends NodeCondComponent {
    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;
    @Autowired
    private SmsRecordRepository smsRecordRepository;
    @Autowired
    private PersonalContactRepository personalContactRepository;
    @Autowired
    private MobileAccountRepository mobileAccountRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Override
    public String processCond() throws Exception {
        WorkCallInMsg workCallInMsg = this.getSlot().getRequestData();
        WorkCallInSlot workCallInSlot = this.getSlot();

        String phone=workCallInMsg.getPhone();
        List<String> caseNumberList = new ArrayList<>();
        //查72小时呼出的信息
        PlcCallRecord plcCallRecord= plcCallRecordReposittory.findByPhoneAndCreatedAt(phone, DateUtil.offset(DateUtil.date(), DateField.DAY_OF_YEAR, -3).toString());
        boolean findUser=false;//是否找到用户
        if(plcCallRecord!=null){
            findUser=true;
            if(!"本人".equals(plcCallRecord.getSocialRelations())){
                workCallInSlot.setThirdMobile(true);
            }
            caseNumberList.add(plcCallRecord.getCaseNumber());
        }
        //查72小时短信的信息
        if(!findUser){
            SmsRecord smsRecord = smsRecordRepository.findByPhoneAndCreatedAt(phone,DateUtil.offset(DateUtil.date(),DateField.DAY_OF_YEAR,-3).toString());
            if(smsRecord!=null){
                findUser=true;
                if(!"本人".equals(smsRecord.getCustomerRelationship())){
                    workCallInSlot.setThirdMobile(true);
                }
                caseNumberList.add(smsRecord.getCaseNumber());
            }
        }
        //查询号码库本人的
        if(!findUser){
            PersonalContact personalContact = personalContactRepository.findFirstOwnerByContValue(phone);
            if(personalContact!=null){
                findUser=true;
                caseNumberList.add(personalContact.getCaseNumber());
            }
        }
        //查询号码库三方
        if(!findUser){
            List<PersonalContact> personalContacts = personalContactRepository.findOtherByContValue(phone);
            if(CollectionUtil.isNotEmpty(personalContacts)){
                findUser=true;
                workCallInSlot.setThirdMobile(true);
                personalContacts.stream().forEach(personalContact -> {
                    caseNumberList.add(personalContact.getCaseNumber());
                });
            }
        }

        if(caseNumberList.isEmpty()){
            return "workCallInQueryMobileUserXml";
        }

        //走持卡人流程
        //查持卡人
        User user = getMobileUserInfo(workCallInMsg.getDeviceId());
        workCallInSlot.setUser(user);
        //查询案件
        if(user!=null){
            List<CaseInfoRecord> caseInfoRecords = caseInfoRecordRepository.findAllByCaseNumber(caseNumberList);
            if(CollectionUtil.isNotEmpty(caseInfoRecords)){
                //排序
                Collections.sort(caseInfoRecords, new Comparator<CaseInfoRecord>() {
                    @Override
                    public int compare(CaseInfoRecord o1, CaseInfoRecord o2) {
                        return o2.getCaseInfo().getTotalOverdueAmount().compareTo(o1.getCaseInfo().getTotalOverdueAmount());
                    }
                });
                //查持卡人的
                List<CaseInfoRecord> currentCollectorCase = caseInfoRecords.stream().filter(caseInfoRecord -> user.getId().equals(caseInfoRecord.getCurrentCollectorId())).collect(Collectors.toList());;
                CaseInfoRecord caseInfoRecord = null;
                if(CollectionUtil.isNotEmpty(currentCollectorCase)){
                    caseInfoRecord=currentCollectorCase.get(0);
                }else{
                    caseInfoRecord=caseInfoRecords.get(0);
                }

                //设置caseNumber 主催、协催
                workCallInSlot.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
                workCallInSlot.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
                workCallInSlot.setAssistCollectorId(caseInfoRecord.getAssistCollectorId());
                log.info("workCallInQueryCallInUser:{}",workCallInSlot);
                return "workCallInQueryCollectorXml";
            }
        }
//        //查询逾期金额最高的
//        List<CaseInfo> caseInfos = caseInfoRepository.findAllByCaseNumbers(caseNumberList);
//        if(CollectionUtil.isNotEmpty(caseInfos)){
//            workCallInSlot.setCaseNumber(caseInfos.get(0).getCaseNumber());
//        }



        return "workCallInQueryMobileUserXml";
    }

    /**
     * 查询持卡人
     * @param mobileNumber
     * @return
     */
    public User getMobileUserInfo(String deviceId){
        String userName =mobileAccountRepository.findUserNameByDeviceId(deviceId);
        if(StringUtil.isBlank(userName)){
            return null;
        }
        List<User> users=userRepository.findByUserName(userName);
        if(CollectionUtil.isEmpty(users)){
            return null;
        }
        return users.get(0);
    }
}
