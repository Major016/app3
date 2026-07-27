package cn.caijiajia.collectioncore.service.cycle;

import cn.caijiajia.collectioncore.common.req.cycle.*;
import cn.caijiajia.collectioncore.common.resp.cycle.*;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.constants.CompensationBeanNameConstant;
import cn.caijiajia.collectioncore.domain.enums.AiChannelApiEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.UserStatusEnum;
import cn.caijiajia.collectioncore.service.feign.AresFeignClient;
import cn.caijiajia.collectioncore.service.gateway.CollectionGatewayAdaptor;
import cn.caijiajia.collectioncore.util.CycleUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/13
 */
@Service
@Slf4j
public class SyncOrgAndStaffService {

    private static final String EMAIL_SUFFIX = "@shuhe.com";

    @Autowired
    private CollectionGatewayAdaptor collectionGatewayAdaptor;

    @Autowired
    private Configs configs;

    @Autowired
    private AresFeignClient aresFeignClient;

    @Autowired
    private CycleUtil cycleUtil;

    @Resource(name = "syncOrgAndStaffTaskExecutor")
    private ThreadPoolTaskExecutor taskExecutor;

    public void syncOrgAndStaff(String channel, Map<String, String> syncStaffMap) {
        List<SubDepartmentResponse> subDepartmentResponseList = aresFeignClient.queryAllDepartment();
        List<OrganizationRequest> requests = new ArrayList<>();
        subDepartmentResponseList.forEach(item -> {
            OrganizationRequest organizationRequest = OrganizationRequest.builder()
                    .id(item.getDeptCode())
                    .name(item.getDeptName())
                    .parent(StringUtils.isEmpty(item.getParentCode()) ? "" : item.getParentCode())
                    .build();
            requests.add(organizationRequest);
        });
        //分批上传
        List<List<OrganizationRequest>> requestList = CycleUtil.splitBySize(requests, configs.getSize());

        AiChannelApiEnum apiChannelEnum = AiChannelApiEnum.SYNC_ORGANIZATION;
        //可重试次数
        Integer definedNum = configs.getOrgRepeatNum() == null ? 2 : configs.getOrgRepeatNum();
        requestList.forEach(item -> {
            //当前重试次数
            Integer repeatNum = 0;
            OrganizationMainRequest request = new OrganizationMainRequest();
            request.setData(item);
            CycleSyncOrganizationResp cycleSyncOrganizationResp = null;
            invokeXunHuanUploadOrg(cycleSyncOrganizationResp, channel, apiChannelEnum, JSON.toJSONString(request),
                    repeatNum, definedNum, syncStaffMap);
        });
    }

    private void invokeXunHuanUploadOrg(CycleSyncOrganizationResp cycleSyncOrganizationResp, String channel, AiChannelApiEnum apiChannelEnum, String param,
                                        Integer repeatNum, Integer definedNum, Map<String, String> syncStaffMap) {
        try {
            if (repeatNum <= definedNum) {
                repeatNum++;
                cycleSyncOrganizationResp = collectionGatewayAdaptor.sendMsg(channel, apiChannelEnum, param, CycleSyncOrganizationResp.class);
                log.info("repeatNum:[{}],syncOrgAndStaffService cycle sync organizations response:[{}]", repeatNum, cycleSyncOrganizationResp == null ? null : JSON.toJSONString(cycleSyncOrganizationResp));
                while (repeatNum <= definedNum && (cycleSyncOrganizationResp == null || !cycleSyncOrganizationResp.isSuccess())) {
                    repeatNum++;
                    cycleSyncOrganizationResp = collectionGatewayAdaptor.sendMsg(channel, apiChannelEnum, param, CycleSyncOrganizationResp.class);
                    log.info("repeatNum:[{}], syncOrgAndStaffService cycle sync organizations response:[{}]", repeatNum, cycleSyncOrganizationResp == null ? null : JSON.toJSONString(cycleSyncOrganizationResp));
                }
                if (cycleSyncOrganizationResp != null && cycleSyncOrganizationResp.isSuccess()) {
                    List<SyncOrganizationResp> syncOrganizationRespData = cycleSyncOrganizationResp.getData();
                    AtomicReference<Integer> successNum = new AtomicReference<>(0);
                    syncOrganizationRespData.forEach(item -> {
                        if (item.isSuccess() && syncStaffMap.containsKey(item.getId())) {
                            successNum.getAndSet(successNum.get() + 1);
                        }
                    });
                    CountDownLatch countDownLatch = new CountDownLatch(successNum.get());
                    syncOrganizationRespData.forEach(item -> {
                        if (item.isSuccess()) {
                            if (syncStaffMap.containsKey(item.getId())) {
                                taskExecutor.execute(() -> {
                                    //部门下相关人员上传
                                    try {
                                        syncStaff(channel, item.getId(), syncStaffMap.get(item.getId()));
                                    } catch (Exception e) {
                                        log.error("upload staff error,deptCode[{}]", item.getId(), e);
                                    } finally {
                                        countDownLatch.countDown();
                                    }
                                });
                            }
                        } else {
                            //单个部门上传失败重试
                            log.info("syncOrgAndStaffService invoke queryDepartmentByCode begin,deptCode[{}]", item.getId());
                            List<SubDepartmentResponse> subDepartmentResponses = aresFeignClient.queryDepartmentByCode(item.getId());
                            log.info("syncOrgAndStaffService invoke queryDepartmentByCode end,response[{}]", CollectionUtils.isEmpty(subDepartmentResponses) ? "" : JSON.toJSONString(subDepartmentResponses.get(0)));
                            if (CollectionUtils.isNotEmpty(subDepartmentResponses)) {
                                SubDepartmentResponse subDepartmentResponse = subDepartmentResponses.get(0);
                                OrganizationMainRequest failOrgRequest = new OrganizationMainRequest();
                                List<OrganizationRequest> failOrg = new ArrayList<>();
                                OrganizationRequest organizationRequest = OrganizationRequest.builder()
                                        .id(subDepartmentResponse.getDeptCode())
                                        .parent(StringUtils.isEmpty(subDepartmentResponse.getParentCode()) ? "" : subDepartmentResponse.getParentCode())
                                        .name(subDepartmentResponse.getDeptName())
                                        .build();
                                failOrg.add(organizationRequest);
                                failOrgRequest.setData(failOrg);
                                Integer singleDeptRepeatNum = 0;
                                CycleSyncOrganizationResp singleResp = null;
                                invokeXunHuanUploadOrg(singleResp, channel, apiChannelEnum, JSON.toJSONString(failOrgRequest), singleDeptRepeatNum, definedNum, syncStaffMap);
                            }
                            log.error("can not syc staff infos, sync org error,deptCode[{}]", item.getId());
                        }
                    });
                    countDownLatch.await();
                } else {
                    CompensationOrgAndStaffRequest compensationOrgAndStaffRequest = CompensationOrgAndStaffRequest.builder()
                            .orgOrStaffRequestList(param)
                            .syncStaffMap(syncStaffMap)
                            .build();
                    cycleUtil.addExternalCallCompensationLog(channel, apiChannelEnum.getField(), JSON.toJSONString(compensationOrgAndStaffRequest), CompensationBeanNameConstant.UPLOAD_ORG_SERVICE, "");
                }
            } else {
                CompensationOrgAndStaffRequest compensationOrgAndStaffRequest = CompensationOrgAndStaffRequest.builder()
                        .orgOrStaffRequestList(param)
                        .syncStaffMap(syncStaffMap)
                        .build();
                cycleUtil.addExternalCallCompensationLog(channel, apiChannelEnum.getField(), JSON.toJSONString(compensationOrgAndStaffRequest), CompensationBeanNameConstant.UPLOAD_ORG_SERVICE, "");
            }
        } catch (InterruptedException e) {
            log.error("sync org and staff countDown error", e);
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            log.error("repeatNum:[{}], syncOrgAndStaffService invokeXunHuanUploadOrg error", repeatNum, e);
            invokeXunHuanUploadOrg(cycleSyncOrganizationResp, channel, apiChannelEnum, param, repeatNum, definedNum, syncStaffMap);
        }
    }

    public void syncStaff(String channel, String deptCode, String role) {
        List<StaffInfoRequest> requests = new ArrayList<>();
        log.info("syncOrgAndStaffService invoke getAllUsersByDept begin,deptCode[{}]", deptCode);
        String responseStr = aresFeignClient.getAllUsersByDept(deptCode);
        List<DeptStaffResp> allUsersByDept = JSON.parseArray(responseStr, DeptStaffResp.class);
        if (CollectionUtils.isEmpty(allUsersByDept)) {
            log.error("there are no employees under the division.deptCode[{}]", deptCode);
            return;
        }
        allUsersByDept.forEach(item -> {
            StaffInfoRequest staffInfoRequest = StaffInfoRequest.builder()
                    .id(item.getUserName())
                    .name(item.getRealName())
                    .email(item.getUserName() + EMAIL_SUFFIX)
                    .dept_id(item.getDepartment().getDeptCode())
                    .manager(item.getDepartment().getDeptOwnerUserName())
                    .is_dimission(!UserStatusEnum.ON_THE_JOB.getCode().equals(item.getUserStatus()))
                    .build();
            if ("SYNC_ASSIST".equals(item.getCallAssistType())) {
                staffInfoRequest.setTag(Lists.newArrayList("RtaUser"));
            } else {
                staffInfoRequest.setTag(Lists.newArrayList(""));
            }
            requests.add(staffInfoRequest);
        });
        //分批上传
        List<List<StaffInfoRequest>> requestList = CycleUtil.splitBySize(requests, configs.getSize());
        AiChannelApiEnum apiChannelEnum = AiChannelApiEnum.SYNC_STAFF_INFO;
        //可重试次数
        Integer definedNum = configs.getStaffRepeatNum() == null ? 2 : configs.getOrgRepeatNum();
        requestList.forEach(item -> {
            //当前重试次数
            Integer repeatNum = 0;
            StaffInfoMainRequest request = new StaffInfoMainRequest();
            request.setData(item);
            CycleSyncStaffInfoResp cycleSyncStaffInfoResp = null;
            invokeXunHuanUploadStaff(cycleSyncStaffInfoResp, channel, apiChannelEnum, JSON.toJSONString(request), repeatNum, definedNum, role);
        });
    }

    private void invokeXunHuanUploadStaff(CycleSyncStaffInfoResp cycleSyncStaffInfoResp, String channel, AiChannelApiEnum apiChannelEnum, String param,
                                          Integer repeatNum, Integer definedNum, String role) {
        try {
            if (repeatNum <= definedNum) {
                repeatNum++;
                cycleSyncStaffInfoResp = collectionGatewayAdaptor.sendMsg(channel, apiChannelEnum, param, CycleSyncStaffInfoResp.class);
                log.info("repeatNum:[{}],syncOrgAndStaffService cycle sync staffs response:[{}]", repeatNum, cycleSyncStaffInfoResp == null ? null : JSON.toJSONString(cycleSyncStaffInfoResp));
                while (repeatNum <= definedNum && (cycleSyncStaffInfoResp == null || !cycleSyncStaffInfoResp.isSuccess())) {
                    repeatNum++;
                    cycleSyncStaffInfoResp = collectionGatewayAdaptor.sendMsg(channel, apiChannelEnum, param, CycleSyncStaffInfoResp.class);
                    log.info("repeatNum:[{}], syncOrgAndStaffService cycle sync staffs response:[{}]", repeatNum, cycleSyncStaffInfoResp == null ? null : JSON.toJSONString(cycleSyncStaffInfoResp));
                }
                if (cycleSyncStaffInfoResp == null || !cycleSyncStaffInfoResp.isSuccess()) {
                    CompensationOrgAndStaffRequest compensationStaffRequest = CompensationOrgAndStaffRequest.builder()
                            .orgOrStaffRequestList(param)
                            .role(role)
                            .build();
                    cycleUtil.addExternalCallCompensationLog(channel, apiChannelEnum.getField(), JSON.toJSONString(compensationStaffRequest), CompensationBeanNameConstant.UPLOAD_STAFF_SERVICE, "");
                } else {
                    List<SyncStaffInfoResp> syncStaffInfoResps = cycleSyncStaffInfoResp.getData();
                    syncStaffInfoResps.forEach(item -> {
                        if (!item.isSuccess()) {
                            //单个员工上传失败重试
                            log.info("SyncOrgAndStaffService invoke getUserByUserName begin,staffUserName[{}]", item.getId());
                            DeptStaffResp singleStaff = aresFeignClient.getUserByUserName(item.getId());
                            log.info("SyncOrgAndStaffService invoke getUserByUserName end,response[{}]", singleStaff == null ? "" : JSON.toJSONString(singleStaff));
                            if (singleStaff != null) {
                                StaffInfoMainRequest failStaffRequest = new StaffInfoMainRequest();
                                List<StaffInfoRequest> failStaff = new ArrayList<>();
                                StaffInfoRequest staffInfoRequest = StaffInfoRequest.builder()
                                        .id(singleStaff.getUserName())
                                        .name(singleStaff.getRealName())
                                        .email(singleStaff.getUserName() + EMAIL_SUFFIX)
                                        .role(role)
                                        .dept_id(singleStaff.getDepartment().getDeptCode())
                                        .is_dimission(!UserStatusEnum.ON_THE_JOB.getCode().equals(singleStaff.getUserStatus()))
                                        .manager(singleStaff.getDepartment().getDeptOwnerUserName())
                                        .build();
                                failStaff.add(staffInfoRequest);
                                failStaffRequest.setData(failStaff);
                                Integer singleStaffRepeatNum = 0;
                                CycleSyncStaffInfoResp singleResp = null;
                                invokeXunHuanUploadStaff(singleResp, channel, apiChannelEnum, JSON.toJSONString(failStaffRequest), singleStaffRepeatNum, definedNum, role);
                            }
                            log.error("sync staff error,userName[{}]", item.getId());
                        }
                    });
                }
            } else {
                CompensationOrgAndStaffRequest compensationStaffRequest = CompensationOrgAndStaffRequest.builder()
                        .orgOrStaffRequestList(param)
                        .role(role)
                        .build();
                cycleUtil.addExternalCallCompensationLog(channel, apiChannelEnum.getField(), JSON.toJSONString(compensationStaffRequest), CompensationBeanNameConstant.UPLOAD_STAFF_SERVICE, "");
            }
        } catch (Exception e) {
            log.error("repeatNum:[{}], syncOrgAndStaffService invokeXunHuanUploadStaff error", repeatNum, e);
            invokeXunHuanUploadStaff(cycleSyncStaffInfoResp, channel, apiChannelEnum, param, repeatNum, definedNum, role);
        }
    }

}
