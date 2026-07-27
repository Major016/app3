package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresplus.dto.enums.DeleteStatus;
import cn.caijiajia.contactinfrastructure.common.req.WorkPhoneWeChatFriendAssignmentReq;
import cn.caijiajia.contactinfrastructure.common.resp.ResultDto;
import cn.caijiajia.contactinfrastructure.common.resp.WechatFriendAssignToAccount;
import cn.caijiajia.contactinfrastructure.common.resp.WechatFriendAssignToAccountResp;
import cn.caijiajia.contactinfrastructure.common.resp.WechatFriendRelationship;
import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import cn.caijiajia.contactinfrastructure.feignclient.CloudWorkPhoneFeignClient;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collectors;

/**
 * 云微信
 */
@Service
@Slf4j
public class CloudMobileWechatService {


    @Autowired
    private PlcCloudMobileWechatFriendTaskMapper plcCloudMobileWechatFriendTaskMapper;
    @Autowired
    private PlcCloudMobileWechatFriendDetailMapper plcCloudMobileWechatFriendDetailMapper;
    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Autowired
    private CloudWorkPhoneFeignClient cloudWorkPhoneFeignClient;
    @Autowired
    private Configs configs;
    @Autowired
    private PlcCloudMobileAccountMapper plcCloudMobileAccountMapper;
    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Autowired
    private PlcUserMapper plcUserMapper;

    @Resource(name = "wechatFriendTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    /**
     * 执行特定操作的函数
     * <p>
     * 本函数接收外部数据作为输入，根据输入的数据执行相应的操作
     * 此处的注释应该简要说明函数的目的和功能，以及接收的参数类型和期望的输入格式
     *
     * @param externalData 外部输入的数据，其类型和格式决定了函数如何处理这些数据
     */
    public void execute(String externalData){
        //查最近10000条记录
        int num = 10000;
        if(StringUtils.isNotBlank(externalData)){
            num = Integer.parseInt(externalData);
        }
        List<PlcCloudMobileWechatFriendTask> list = plcCloudMobileWechatFriendTaskMapper.selectTaskInfoByLimit(num);
        //如果记录为空则返回
        if(CollectionUtils.isEmpty(list)){
            return;
        }
        Map<String, Optional<PlcCloudMobileWechatFriendTask>> map = list.stream().collect(
                Collectors.groupingBy(PlcCloudMobileWechatFriendTask::getCaseNumber,
                        Collectors.maxBy(Comparator.comparingLong(PlcCloudMobileWechatFriendTask::getId))));
        CountDownLatch countDownLatch = new CountDownLatch(map.size());

        map.entrySet().stream().forEach(entry->{
            threadPoolTaskExecutor.execute(() -> {
                try{
                    delPlcCloudMobileWechatFriendTask(entry.getKey(), entry.getValue().get());
                }catch (Exception e){
                    log.warn("delPlcCloudMobileWechatFriendTask",e);
                }finally {
                    countDownLatch.countDown();
                }
            });
        });
        //等待所有同优先级的itemTask处理完成
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            log.error(e.getMessage());
        }


    }

    /**
     * Del plc cloud mobile wechat friend task.
     *
     * @param caseNumber                     the case number
     * @param plcCloudMobileWechatFriendTask the plc cloud mobile wechat friend task
     */
    public void delPlcCloudMobileWechatFriendTask(String caseNumber,PlcCloudMobileWechatFriendTask plcCloudMobileWechatFriendTask){
        //判断案件是否有好友
        PlcCaseInfo plcCaseInfo =plcCaseInfoMapper.findByCaseNumber(caseNumber);
        if(plcCaseInfo==null){
            delPlcCloudMobileWechatFriendTask(plcCloudMobileWechatFriendTask.getCaseNumber(), plcCloudMobileWechatFriendTask.getId());
        }else{
            //该案件是否有微信好友
            ResultDto<List<WechatFriendRelationship>> resultDto = cloudWorkPhoneFeignClient.getWeChatFriends(plcCaseInfo.getUid());
            if(CollectionUtils.isEmpty(resultDto.getData())){
                delPlcCloudMobileWechatFriendTask(plcCloudMobileWechatFriendTask.getCaseNumber(), plcCloudMobileWechatFriendTask.getId());
            }else{
                //判断类型
                if(plcCloudMobileWechatFriendTask.getType().equals("ADD")){
                    PlcCaseInfoRecord plcCaseInfoRecord = plcCaseInfoRecordMapper.findByCaseNumber(plcCaseInfo.getCaseNumber());
                    if(plcCaseInfoRecord==null||plcCaseInfoRecord.getCurrentCollectorId()==null){
                        weChatFriendAssignment(resultDto.getData(),configs.getDefaultWechatName(),plcCaseInfo.getCaseNumber(),plcCaseInfo.getUid());
                    }else{
                        PlcUser plcUser = plcUserMapper.selectByPrimaryKey(plcCaseInfoRecord.getCurrentCollectorId());
                        if(plcUser==null){
                            weChatFriendAssignment(resultDto.getData(),configs.getDefaultWechatName(),plcCaseInfo.getCaseNumber(),plcCaseInfo.getUid());
                        }else{
                            //判断主催是否绑定有微信
                            PlcCloudMobileAccount checkAccount = plcCloudMobileAccountMapper.selectByStaffUserName(plcUser.getUserName(), DeleteStatus.NO.getCode());
                            if(checkAccount==null){
                                weChatFriendAssignment(resultDto.getData(),configs.getDefaultWechatName(),plcCaseInfo.getCaseNumber(),plcCaseInfo.getUid());
                            }else{
                                weChatFriendAssignment(resultDto.getData(),checkAccount.getMobileAccount(),plcCaseInfo.getCaseNumber(),plcCaseInfo.getUid());
                            }
                        }
                    }

                }else if(plcCloudMobileWechatFriendTask.getType().equals("REMOVE")){
                    //调分配好友
                    weChatFriendAssignment(resultDto.getData(),configs.getDefaultWechatName(),plcCaseInfo.getCaseNumber(),plcCaseInfo.getUid());
                }
                delPlcCloudMobileWechatFriendTask(plcCloudMobileWechatFriendTask.getCaseNumber(), plcCloudMobileWechatFriendTask.getId());
            }
        }
    }

    /**
     * We chat friend assignment.
     *
     * @param list       the list
     * @param userName   the user name
     * @param caseNumber the case number
     * @param uid        the uid
     */
    public void weChatFriendAssignment(List<WechatFriendRelationship> list, String userName,String caseNumber,String uid){
        List<PlcCloudMobileWechatFriendDetail> plcCloudMobileWechatFriendDetailList = new ArrayList<>();

        List<WorkPhoneWeChatFriendAssignmentReq.WechatFriendIdsDTO> dtoList = new ArrayList<>();
        String bizSerial = IdUtil.fastSimpleUUID();
        list.stream().forEach(wechatFriendRelationship -> {
            if(wechatFriendRelationship.getIsValid()!=null&&wechatFriendRelationship.getIsValid()){
                WorkPhoneWeChatFriendAssignmentReq.WechatFriendIdsDTO wechatFriendIdsDTO = new WorkPhoneWeChatFriendAssignmentReq.WechatFriendIdsDTO();
                wechatFriendIdsDTO.setCustUid(wechatFriendRelationship.getCustUid());
                wechatFriendIdsDTO.setCustPhoneSha256(wechatFriendRelationship.getCustPhoneSha256());
                dtoList.add(wechatFriendIdsDTO);
                PlcCloudMobileWechatFriendDetail plcCloudMobileWechatFriendDetail = new PlcCloudMobileWechatFriendDetail();
                plcCloudMobileWechatFriendDetail.setMobileAccount(userName);
                plcCloudMobileWechatFriendDetail.setCaseNumber(caseNumber);
                plcCloudMobileWechatFriendDetail.setUid(uid);
                plcCloudMobileWechatFriendDetail.setPhoneSha256(wechatFriendRelationship.getCustPhoneSha256());
                plcCloudMobileWechatFriendDetail.setStatus(0);
                plcCloudMobileWechatFriendDetailList.add(plcCloudMobileWechatFriendDetail);
            }
        });

        if(CollectionUtils.isEmpty(dtoList)){
            return;
        }
        try{
            WorkPhoneWeChatFriendAssignmentReq workPhoneWeChatFriendAssignmentReq = new WorkPhoneWeChatFriendAssignmentReq();
            workPhoneWeChatFriendAssignmentReq.setBusinessLine("DH");
            workPhoneWeChatFriendAssignmentReq.setBizSerial(bizSerial);
            workPhoneWeChatFriendAssignmentReq.setWechatFriendIds(dtoList);
            workPhoneWeChatFriendAssignmentReq.setUserName(userName);
            ResultDto<WechatFriendAssignToAccountResp> resultDto =cloudWorkPhoneFeignClient.wechatFriendAssignment(workPhoneWeChatFriendAssignmentReq);
            if(!"000".equals(resultDto.getCode())){
                log.error("微信好友分配失败返回:{}",resultDto);
                plcCloudMobileWechatFriendDetailList.stream().forEach(
                        plcCloudMobileWechatFriendDetail -> {
                            plcCloudMobileWechatFriendDetail.setStatus(1);
                            plcCloudMobileWechatFriendDetail.setMsg("失败:"+bizSerial);
                        }
                );
            }else{
                Map<String, WechatFriendAssignToAccount> map = new HashMap<>();
                resultDto.getData().getAssignResults().stream().forEach( wechatFriendAssignToAccount -> {
                    map.put(wechatFriendAssignToAccount.getCustPhoneSha256(), wechatFriendAssignToAccount);
                });
                plcCloudMobileWechatFriendDetailList.stream().forEach(plcCloudMobileWechatFriendDetail -> {
                    WechatFriendAssignToAccount wechatFriendAssignToAccount = map.get(plcCloudMobileWechatFriendDetail.getPhoneSha256());
                    if(wechatFriendAssignToAccount!=null){
                        if(wechatFriendAssignToAccount.getSuccess()!=null&&!wechatFriendAssignToAccount.getSuccess()){
                            plcCloudMobileWechatFriendDetail.setStatus(1);
                            plcCloudMobileWechatFriendDetail.setMsg(wechatFriendAssignToAccount.getErrMsg());
                        }
                    }else{
                        plcCloudMobileWechatFriendDetail.setStatus(1);
                        plcCloudMobileWechatFriendDetail.setMsg("奥创结果未查到返回信息");
                    }
                }
                );
            }
        }catch (Exception e){
            log.error("微信好友分配失败:{}",bizSerial,e);
            plcCloudMobileWechatFriendDetailList.stream().forEach(
                    plcCloudMobileWechatFriendDetail -> {
                        plcCloudMobileWechatFriendDetail.setStatus(1);
                        plcCloudMobileWechatFriendDetail.setMsg("失败:"+bizSerial);
                    }
            );

        }
        plcCloudMobileWechatFriendDetailMapper.batchInsert(plcCloudMobileWechatFriendDetailList);
    }


    /**
     * Del plc cloud mobile wechat friend task.
     *
     * @param caseNumber the case number
     * @param id         the id
     */
    public void delPlcCloudMobileWechatFriendTask(String caseNumber,Long id){
        PlcCloudMobileWechatFriendTaskExample example = new PlcCloudMobileWechatFriendTaskExample();
        example.createCriteria().andCaseNumberEqualTo(caseNumber).andIdLessThanOrEqualTo(id);
        plcCloudMobileWechatFriendTaskMapper.deleteByExample(example);
    }
}
