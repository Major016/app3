package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatus;
import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusChild;
import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusChildExample;
import cn.caijiajia.aresjob.ares.domain.PlcBatchJobStatusExample;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusChildMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcBatchJobStatusMapper;
import cn.caijiajia.aresjob.common.req.GetJobStatusReq;
import cn.caijiajia.aresjob.enums.CollectionJobStatusEnum;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;

/**
 * PlcBatchJobService
 *
 * @author shijianpeng
 */
@Service
@Slf4j
public class PlcBatchJobService {
    @Autowired
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;
    @Autowired
    private PlcBatchJobStatusChildMapper plcBatchJobStatusChildMapper;

    /**
     * 根据批次号，jobtype和租户号来获取job状态
     * @param batchNo
     * @param jobType
     * @param tenantCode
     * @return
     */
    public String getStatusByBatchNoJobTenant(String batchNo,String jobType,String tenantCode){
        PlcBatchJobStatusExample batchJobStatusExample = new PlcBatchJobStatusExample();
        batchJobStatusExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType)
                .andTenantCodeEqualTo(tenantCode);

        List<PlcBatchJobStatus> plcBatchJobStatusList = plcBatchJobStatusMapper.selectByExample(batchJobStatusExample);
        if(CollectionUtils.isEmpty(plcBatchJobStatusList)){
            return null;
        }else{
            return plcBatchJobStatusList.get(0).getStatus();
        }
    }

    /**
     * 根据批次号，jobtype和租户号,分片号来获取子job状态
     * @param batchNo
     * @param jobType
     * @param tenantCode
     * @return
     */
    public String getChildStatusByBatchNoJobTenant(String batchNo,String jobType,String tenantCode,String item){
        PlcBatchJobStatusChildExample batchJobStatusChildExample = new PlcBatchJobStatusChildExample();
        batchJobStatusChildExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType)
                .andTenantCodeEqualTo(tenantCode)
                .andShardingItemEqualTo(item);

        List<PlcBatchJobStatusChild> plcBatchJobStatusChildList = plcBatchJobStatusChildMapper.selectByExample(batchJobStatusChildExample);
        if(CollectionUtils.isEmpty(plcBatchJobStatusChildList)){
            return null;
        }else{
            return plcBatchJobStatusChildList.get(0).getStatus();
        }
    }


    /**
     * 根据批次号，jobtype和租户号来获取完成的子job数量
     * @param batchNo
     * @param jobType
     * @param tenantCode
     * @return
     */
    public int getDoneStatusNumByBatchNoJobTenant(String batchNo,String jobType,String tenantCode){
        PlcBatchJobStatusChildExample batchJobStatusChildExample = new PlcBatchJobStatusChildExample();
        batchJobStatusChildExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType)
                .andTenantCodeEqualTo(tenantCode)
                .andStatusEqualTo(CollectionJobStatusEnum.DONE.toString());

        return  plcBatchJobStatusChildMapper.countByExample(batchJobStatusChildExample);
    }

    /**
     * 根据批次号，jobtype和租户号更新主job状态
     * @param batchNo
     * @param jobType
     * @param tenantCode
     * @return
     */
    public void updateStatusByBatchNoJobTenant(String batchNo,String jobType,String tenantCode,String status,Long count){
        PlcBatchJobStatus plcBatchJobStatus = new PlcBatchJobStatus();
        plcBatchJobStatus.setStatus(status);
        plcBatchJobStatus.setCompleteCount(count);
        plcBatchJobStatus.setDay(new Date());
        plcBatchJobStatus.setUpdatedAt(new Date());

        PlcBatchJobStatusExample batchJobStatusExample = new PlcBatchJobStatusExample();
        batchJobStatusExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType)
                .andTenantCodeEqualTo(tenantCode);
        plcBatchJobStatusMapper.updateByExampleSelective(plcBatchJobStatus,batchJobStatusExample);

    }

    public Long getSuccessNumBatchNoChildJob(String batchNo,String jobType,String tenantCode){
        PlcBatchJobStatusChildExample batchJobStatusChildExample = new PlcBatchJobStatusChildExample();
        batchJobStatusChildExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType)
                .andTenantCodeEqualTo(tenantCode);
        List<PlcBatchJobStatusChild> plcBatchJobStatusChildList = plcBatchJobStatusChildMapper.selectByExample(batchJobStatusChildExample);

        return plcBatchJobStatusChildList.stream().mapToLong(PlcBatchJobStatusChild::getCompleteCount).sum();

    }

    /**
     * 根据批次号，jobtype和租户号更新子job状态
     * @param batchNo
     * @param jobType
     * @param tenantCode
     * @return
     */
    public void updateChildStatusByBatchNoJobTenant(String batchNo,String jobType,String tenantCode,String status,Long count,String item){



        PlcBatchJobStatusChildExample batchJobStatusChildExample = new PlcBatchJobStatusChildExample();
        batchJobStatusChildExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType)
                .andTenantCodeEqualTo(tenantCode)
                .andShardingItemEqualTo(item);
        List<PlcBatchJobStatusChild> plcBatchJobStatusChildrens = plcBatchJobStatusChildMapper.selectByExample(batchJobStatusChildExample);
        PlcBatchJobStatusChild plcBatchJobStatusChild = plcBatchJobStatusChildrens.get(0);
        plcBatchJobStatusChild.setStatus(status);
        plcBatchJobStatusChild.setCompleteCount(count);
        plcBatchJobStatusChild.setDay(new Date());
        plcBatchJobStatusChild.setUpdatedAt(new Date());
        plcBatchJobStatusChildMapper.updateByPrimaryKeySelective(plcBatchJobStatusChild);
    }

    /**
     * 计数集合job的DONE状态
     * @param batchNo
     * @param jobTypes
     * @param tenantCode
     * @return
     */
    public int countStatusByBatchNoJobTenant(String batchNo,List<String> jobTypes,String tenantCode){
        PlcBatchJobStatusExample batchJobStatusExample = new PlcBatchJobStatusExample();
        batchJobStatusExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeIn(jobTypes)
                .andTenantCodeEqualTo(tenantCode)
                .andStatusEqualTo(CollectionJobStatusEnum.DONE.toString());

        return  plcBatchJobStatusMapper.countByExample(batchJobStatusExample);

    }

    /**
     * 根据批次号、Job类型、租户统计
     *
     * @param batchNo    批次号
     * @param jobType    Job类型
     * @param tenantCode 租户
     * @return int 数量
     */
    public int countStatusByBatchNoJobTenant(String batchNo, String jobType, String tenantCode) {
        PlcBatchJobStatusExample batchJobStatusExample = new PlcBatchJobStatusExample();
        batchJobStatusExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType)
                .andTenantCodeEqualTo(tenantCode)
                .andStatusEqualTo(CollectionJobStatusEnum.DONE.toString());
        return plcBatchJobStatusMapper.countByExample(batchJobStatusExample);
    }

    public int countByStatusAndBatchNoAndJobType(String batchNo,String jobType,String tenantCode){
        PlcBatchJobStatusChildExample ex3= new PlcBatchJobStatusChildExample();
        ex3.createCriteria().andStatusEqualTo(CollectionJobStatusEnum.DONE.toString()).
                andBatchNoEqualTo(batchNo).
                andJobTypeEqualTo(jobType).
                andTenantCodeEqualTo(tenantCode);
        int doneStatusByType = plcBatchJobStatusChildMapper.countByExample(ex3);
        return doneStatusByType;

    }

    /**
     * 根据批次号、Job类型、租户查询Done的子Job
     *
     * @param batchNo    批次号
     * @param jobType    job类型
     * @param tenantCode 租户
     * @return List<PlcBatchJobStatusChild> s
     */
    public List<PlcBatchJobStatusChild> selectByBatchNoAndJobTypeAndStatus(String batchNo, String jobType, String tenantCode) {
        PlcBatchJobStatusChildExample plcBatchJobStatusChildExample = new PlcBatchJobStatusChildExample();
        plcBatchJobStatusChildExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType)
                .andStatusEqualTo(CollectionJobStatusEnum.DONE.toString())
                .andTenantCodeEqualTo(tenantCode);
        return plcBatchJobStatusChildMapper.selectByExample(plcBatchJobStatusChildExample);
    }

    public void updateByBatchNoAndJobTypeAndShardingItem(Long ids,String batchNo,String jobType,String shardingItem,String tenantCode){
        PlcBatchJobStatusChildExample ex2= new PlcBatchJobStatusChildExample();
        ex2.createCriteria().andBatchNoEqualTo(batchNo).andJobTypeEqualTo(jobType).andShardingItemEqualTo(shardingItem).andTenantCodeEqualTo(tenantCode);
        List<PlcBatchJobStatusChild> plcBatchJobStatusChildrens = plcBatchJobStatusChildMapper.selectByExample(ex2);
        PlcBatchJobStatusChild plcBatchJobStatusChild = plcBatchJobStatusChildrens.get(0);
        plcBatchJobStatusChild.setUpdatedAt(new Date());
        plcBatchJobStatusChild.setStatus(CollectionJobStatusEnum.DONE.toString());
        plcBatchJobStatusChild.setCompleteCount(ids);
        plcBatchJobStatusChildMapper.updateByPrimaryKeySelective(plcBatchJobStatusChild);
    }

    public void updateByBatchNoAndJobType(Long caseInfoIds,String batchNo,String jobType,String tenantCode){
        PlcBatchJobStatus p5 = new PlcBatchJobStatus();
        p5.setCompleteCount(caseInfoIds);
        p5.setStatus(CollectionJobStatusEnum.DONE.toString());
        p5.setUpdatedAt(new Date());
        PlcBatchJobStatusExample ex5 = new PlcBatchJobStatusExample();
        ex5.createCriteria().andBatchNoEqualTo(batchNo).andJobTypeEqualTo(jobType).andTenantCodeEqualTo(tenantCode);
        plcBatchJobStatusMapper.updateByExampleSelective(p5,ex5);
    }

    /**
     * 根据批次号、Job类型、租户，状态更新Job
     * @param caseInfoIds 更新数量
     * @param batchNo  batchNo
     * @param jobType jobType
     * @param tenantCode tenantCode
     * @param status status
     */
    public void updateByBatchNoAndJobType(Long caseInfoIds,String batchNo,String jobType,String tenantCode, String status){
        PlcBatchJobStatus p5 = new PlcBatchJobStatus();
        p5.setCompleteCount(caseInfoIds);
        p5.setStatus(status);
        p5.setUpdatedAt(new Date());
        PlcBatchJobStatusExample ex5 = new PlcBatchJobStatusExample();
        ex5.createCriteria().andBatchNoEqualTo(batchNo).andJobTypeEqualTo(jobType).andTenantCodeEqualTo(tenantCode);
        plcBatchJobStatusMapper.updateByExampleSelective(p5,ex5);
    }

    /**
     * 根据批次号，jobtype来获取job状态
     * @param batchNo
     * @param jobType
     * @return
     */
    public String getStatusByBatchNoJobWithOutTenant(String batchNo,String jobType){
        PlcBatchJobStatusExample batchJobStatusExample = new PlcBatchJobStatusExample();
        batchJobStatusExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType);

        List<PlcBatchJobStatus> plcBatchJobStatusList = plcBatchJobStatusMapper.selectByExample(batchJobStatusExample);
        if(CollectionUtils.isEmpty(plcBatchJobStatusList)){
            return null;
        }else{
            return plcBatchJobStatusList.get(0).getStatus();
        }
    }

    public void updateByBatchNoAndJobTypeWithOutTenant(Long caseInfoIds,String batchNo,String jobType){
        PlcBatchJobStatus p1= new PlcBatchJobStatus();
        p1.setCompleteCount(caseInfoIds);
        p1.setStatus(CollectionJobStatusEnum.DONE.toString());
        p1.setUpdatedAt(new Date());
        PlcBatchJobStatusExample pm1 = new PlcBatchJobStatusExample();
        pm1.createCriteria().andBatchNoEqualTo(batchNo).andJobTypeEqualTo(jobType);
        plcBatchJobStatusMapper.updateByExampleSelective(p1,pm1);
    }

    /**
     * 根据批次号，jobtype和分片号来获取子job状态
     * @param batchNo
     * @param jobType
     * @return
     */
    public String getChildStatusByBatchNoJobWithOutTenant(String batchNo,String jobType,String item){
        PlcBatchJobStatusChildExample batchJobStatusChildExample = new PlcBatchJobStatusChildExample();
        batchJobStatusChildExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType)
                .andShardingItemEqualTo(item);

        List<PlcBatchJobStatusChild> plcBatchJobStatusChildList = plcBatchJobStatusChildMapper.selectByExample(batchJobStatusChildExample);
        if(CollectionUtils.isEmpty(plcBatchJobStatusChildList)){
            return null;
        }else{
            return plcBatchJobStatusChildList.get(0).getStatus();
        }
    }

    public int updateByCompleteCountAndBatchNoAndStatusWithOutTenant(String batchNo,String jobType,String shardingItem){
        PlcBatchJobStatusChild plcBatchJobStatusChild = new PlcBatchJobStatusChild();
        plcBatchJobStatusChild.setCompleteCount(0L);
        plcBatchJobStatusChild.setStatus(CollectionJobStatusEnum.DONE.toString());
        plcBatchJobStatusChild.setUpdatedAt(new Date());
        PlcBatchJobStatusChildExample pEx1 = new PlcBatchJobStatusChildExample();
        pEx1.createCriteria().andJobTypeEqualTo(jobType).andShardingItemEqualTo(shardingItem).andBatchNoEqualTo(batchNo);
        int doneStatusByType = plcBatchJobStatusChildMapper.updateByExampleSelective(plcBatchJobStatusChild,pEx1);
        return doneStatusByType;
    }

    public void updateByBatchNoAndJobTypeAndShardingItemWithOutTenant(Long ids,String batchNo,String jobType,String shardingItem){
        PlcBatchJobStatusChildExample ex2= new PlcBatchJobStatusChildExample();
        ex2.createCriteria().andBatchNoEqualTo(batchNo).andJobTypeEqualTo(jobType).andShardingItemEqualTo(shardingItem);
        List<PlcBatchJobStatusChild> plcBatchJobStatusChildrens = plcBatchJobStatusChildMapper.selectByExample(ex2);
        PlcBatchJobStatusChild plcBatchJobStatusChild = plcBatchJobStatusChildrens.get(0);
        plcBatchJobStatusChild.setUpdatedAt(new Date());
        plcBatchJobStatusChild.setStatus(CollectionJobStatusEnum.DONE.toString());
        plcBatchJobStatusChild.setCompleteCount(ids);
        plcBatchJobStatusChildMapper.updateByPrimaryKeySelective(plcBatchJobStatusChild);
    }

    /**
     * 根据批次号，jobtype来获取完成的子job数量
     * @param batchNo
     * @param jobType
     * @return
     */
    public int getDoneStatusNumByBatchNoJobWithOutTenant(String batchNo,String jobType){
        PlcBatchJobStatusChildExample batchJobStatusChildExample = new PlcBatchJobStatusChildExample();
        batchJobStatusChildExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andJobTypeEqualTo(jobType)
                .andStatusEqualTo(CollectionJobStatusEnum.DONE.toString());

        return  plcBatchJobStatusChildMapper.countByExample(batchJobStatusChildExample);
    }

    /**
     * 根据批次号，jobtype和分片号来获取子job状态
     * @param batchNo batchNo
     * @param jobType jobType
     * @param shardingItem shardingItem
     * @return PlcBatchJobStatusChild
     */
    public PlcBatchJobStatusChild selectChildByBatchNoAndJobTypeAndItem(String batchNo,String jobType,Integer shardingItem){
        return plcBatchJobStatusChildMapper.selectByBatchNoAndJobTypeAndItem(batchNo,jobType,shardingItem);
    }

    /**
     * 插入子job
     * @param plcBatchJobStatusChild plcBatchJobStatusChild
     * @return int
     */
    public int insertBatchJobStatusChild(PlcBatchJobStatusChild plcBatchJobStatusChild){
        return plcBatchJobStatusChildMapper.insertSelective(plcBatchJobStatusChild);
    }

    /**
     * 插入job
     * @param plcBatchJobStatus plcBatchJobStatus
     * @return int
     */
    public int insertBatchJobStatus(PlcBatchJobStatus plcBatchJobStatus){
        return plcBatchJobStatusMapper.insertSelective(plcBatchJobStatus);
    }

    /**
     * 根据batchNo和jobType查询job时间
     * @param batchNo  batchNo
     * @param caseResultInfoJob caseResultInfoJob
     * @return Date
     */
    public Date findBeginDateByType(String batchNo, String caseResultInfoJob){
        return plcBatchJobStatusMapper.findBeginDateByType(batchNo,caseResultInfoJob);
    }

    /**
     * 根据batchNo和jobType查询job状态
     * @param batchNo  batchNo
     * @param jobName jobName
     * @return String
     */
    public String findStatus(String batchNo, String jobName){
        return plcBatchJobStatusMapper.findStatus(batchNo, jobName);
    }

    /**
     * 根据batchNo和jobNames查询job状态
     * @param batchNo batchNo
     * @param jobNames jobNames
     * @return
     */
    public List<PlcBatchJobStatus> findStatusByList(String batchNo, List<String> jobNames){
        return plcBatchJobStatusMapper.findStatusByList(batchNo, jobNames);
    }

    /**
     * 当任务完成时，保存父级Job
     *
     * @param batchNo            批次号
     * @param jobType            job类型
     * @param tenantCode         租户code
     * @param totalCompleteCount 完成总数
     * @return int
     */
    public int saveFatherJobWhenDone(String batchNo, String jobType, String tenantCode, long totalCompleteCount) {
        return this.saveFatherJob(batchNo, jobType, tenantCode, totalCompleteCount, CollectionJobStatusEnum.DONE.name());
    }

    /**
     * 保存父级Job
     *
     * @param batchNo            批次号
     * @param jobType            job类型
     * @param tenantCode         租户code
     * @param totalCompleteCount 完成总数
     * @param status             完成状态
     * @return int
     */
    public int saveFatherJob(String batchNo, String jobType, String tenantCode, long totalCompleteCount, String status) {
        // 查询
        Long plcBatchJobStatusId = plcBatchJobStatusMapper.selectIdByParam(batchNo, jobType, tenantCode);
        if (plcBatchJobStatusId == null) {
            PlcBatchJobStatus plcBatchJobStatus = new PlcBatchJobStatus();
            plcBatchJobStatus.setBatchNo(batchNo);
            plcBatchJobStatus.setCompleteCount(totalCompleteCount);
            plcBatchJobStatus.setDay(new Date());
            plcBatchJobStatus.setJobType(jobType);
            plcBatchJobStatus.setStatus(status);
            plcBatchJobStatus.setTenantCode(tenantCode);
            return plcBatchJobStatusMapper.insertSelective(plcBatchJobStatus);
        }
        PlcBatchJobStatus updatePlcBatchJobStatus = new PlcBatchJobStatus();
        updatePlcBatchJobStatus.setId(plcBatchJobStatusId);
        updatePlcBatchJobStatus.setCompleteCount(totalCompleteCount);
        updatePlcBatchJobStatus.setDay(new Date());
        updatePlcBatchJobStatus.setStatus(status);
        return plcBatchJobStatusMapper.updateByPrimaryKeySelective(updatePlcBatchJobStatus);
    }

    /**
     * 查询Job执行状态
     *
     * @param req req
     * @return 1-有已完成任务, 0-无已完成任务
     */
    public int getJobStatus(GetJobStatusReq req) {
        String batchNo = req.getBatchNo();
        String jobType = req.getJobType();
        String tenantCode = req.getTenantCode();
        int doneCunt = this.countStatusByBatchNoJobTenant(batchNo, jobType, tenantCode);
        return doneCunt > 0 ? CommonFlag.YES.getCodeIntValue() : CommonFlag.NO.getCodeIntValue();
    }

}