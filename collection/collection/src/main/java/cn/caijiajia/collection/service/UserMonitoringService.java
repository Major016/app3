package cn.caijiajia.collection.service;


import cn.caijiajia.accountsettlement.common.util.DateUtil;
import cn.caijiajia.collection.ares.domain.PlcBatchJobStatus;
import cn.caijiajia.collection.ares.domain.PlcBatchJobStatusExample;
import cn.caijiajia.collection.ares.domain.PlcUserMonitor;
import cn.caijiajia.collection.ares.domain.PlcUserMonitorExample;
import cn.caijiajia.collection.ares.mapper.PlcBatchJobStatusMapper;
import cn.caijiajia.collection.ares.mapper.PlcUserMonitorMapper;
import cn.caijiajia.collection.bo.PageBean;
import cn.caijiajia.collection.dto.UserMonitorRequest;
import cn.caijiajia.collection.dto.UserMonitorResponse;
import cn.caijiajia.collection.realtime.domain.DsaresAresPlcUser;
import cn.caijiajia.collection.realtime.domain.DsaresAresPlcUserExample;
import cn.caijiajia.collection.realtime.mapper.DsaresAresPlcUserExtendMapper;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/10/25 16:30
 */

@Service
@Slf4j
public class UserMonitoringService {

    private static String USER_MONITOR_KEY="user.monitor.date";

    private static final String USER_MONITOR_INIT_JOB="USER_MONITOR_INIT_JOB";

    @Autowired
    private DsaresAresPlcUserExtendMapper dsaresAresPlcUserExtendMapper;

    @Autowired
    private PlcUserMonitorMapper plcUserMonitorMapper;

    @Autowired
    private PlcBatchJobStatusMapper plcBatchJobStatusMapper;

    public PageBean<UserMonitorResponse> queryMonitorDateV2(UserMonitorRequest req){
        DsaresAresPlcUserExample plcUserExample = new DsaresAresPlcUserExample();
        plcUserExample.createCriteria().andIdEqualTo(req.getUserId())
                .andIsDelEqualTo(1);
        List<DsaresAresPlcUser> aresPlcUserList = dsaresAresPlcUserExtendMapper.selectByExample(plcUserExample);
        if(CollectionUtils.isEmpty(aresPlcUserList) || (aresPlcUserList.get(0).getIsAdmin()==0 && CollectionUtils.isEmpty(req.getDepartmentId())) ||
                (aresPlcUserList.get(0).getIsAdmin()==0 && !StringUtils.join(req.getDepartmentId().toArray(),",").equals(String.valueOf(aresPlcUserList.get(0).getDeptId().intValue())) && CollectionUtils.isNotEmpty(req.getDepartmentId()))){
            PageBean<UserMonitorResponse> pageBean = new PageBean<>();
            List<UserMonitorResponse> list = new ArrayList<>();
            UserMonitorResponse userMonitorResponses = new UserMonitorResponse();
            userMonitorResponses.setMessage("没有权限查询别的机构的信息,请选择正确机构！");
            list.add(userMonitorResponses);
            pageBean.setData(list);
            return pageBean;
        }
        PageHelper.startPage(req.getPageNo(), req.getPageSize());
        List<UserMonitorResponse> userMonitorResponseList=plcUserMonitorMapper.queryByConditions(req.getJobMarket(),req.getDepartmentId(),req.getRealName());
        if (CollectionUtils.isEmpty(userMonitorResponseList)) {
            return new PageBean<>();
        }
        this.getField(userMonitorResponseList);
        PageInfo<UserMonitorResponse> pageResult = new PageInfo<>(userMonitorResponseList);
        PageBean<UserMonitorResponse> pageBean = new PageBean<>();
        pageBean.setData(pageResult.getList());
        pageBean.setRecordTotalCount(pageResult.getTotal());
        return pageBean;
    }

    /*public PageBean<UserMonitorResponse> queryMonitorData(UserMonitorRequest req){

        DsaresAresPlcUserExample plcUserExample = new DsaresAresPlcUserExample();
        plcUserExample.createCriteria().andIdEqualTo(req.getUserId())
                .andIsDelEqualTo(1);
        List<DsaresAresPlcUser> aresPlcUserList = dsaresAresPlcUserExtendMapper.selectByExample(plcUserExample);
        if(CollectionUtils.isEmpty(aresPlcUserList) || (aresPlcUserList.get(0).getIsAdmin()==0 && CollectionUtils.isEmpty(req.getDepartmentId())) ||
                (aresPlcUserList.get(0).getIsAdmin()==0 && !StringUtils.join(req.getDepartmentId().toArray(),",").equals(String.valueOf(aresPlcUserList.get(0).getDeptId().intValue())) && CollectionUtils.isNotEmpty(req.getDepartmentId()))){
            PageBean<UserMonitorResponse> pageBean = new PageBean<>();
            List<UserMonitorResponse> list = new ArrayList<>();
            UserMonitorResponse userMonitorResponses = new UserMonitorResponse();
            userMonitorResponses.setMessage("没有权限查询别的机构的信息,请选择正确机构！");
            list.add(userMonitorResponses);
            pageBean.setData(list);
            return pageBean;
        }
        String  userMonitorResponseCacheListString= redisClient.getRedisOps().opsForValue().get(USER_MONITOR_KEY);
        if(StringUtils.isBlank(userMonitorResponseCacheListString)){
            this.queryMonitorDataToCash();
            userMonitorResponseCacheListString= redisClient.getRedisOps().opsForValue().get(USER_MONITOR_KEY);
        }
        List<UserMonitorResponse>  userMonitorResponseCacheList=JSON.parseArray(userMonitorResponseCacheListString,UserMonitorResponse.class);
        if(userMonitorResponseCacheList.size()<=0){
            log.info("业务查询未查询到缓存，根据查询条件走DB");
            PageHelper.startPage(req.getPageNo(), req.getPageSize());
            List<UserMonitorResponse> userMonitorResponseList=dsaresAresPlcUserExtendMapper.queryByConditions(req.getJobMarket(),req.getDepartmentId(),req.getRealName());
            if (CollectionUtils.isEmpty(userMonitorResponseList)) {
                return new PageBean<>();
            }
            this.getField(userMonitorResponseList);
            PageInfo<UserMonitorResponse> pageResult = new PageInfo<>(userMonitorResponseList);
            PageBean<UserMonitorResponse> pageBean = new PageBean<>();
            pageBean.setData(pageResult.getList());
            pageBean.setRecordTotalCount(pageResult.getTotal());
            return pageBean;
        }else{
            log.info("业务查询查询到缓存，根据查询条件走redis");
            //获取页面的查询条件下的经办id
            DsaresAresPlcUserExample dsaresAresPlcUserExample=new DsaresAresPlcUserExample();
            DsaresAresPlcUserExample.Criteria criteria=dsaresAresPlcUserExample.createCriteria();
            criteria.andUserStatusEqualTo("ONTHEJOB");
            if(CollectionUtils.isNotEmpty(req.getJobMarket())){
                criteria.andJobMarketIn(req.getJobMarket());
            }
            if(CollectionUtils.isNotEmpty(req.getDepartmentId())){
                criteria.andDeptIdIn(req.getDepartmentId());
            }
            if(StringUtils.isNotBlank(req.getRealName())){
                criteria.andRealNameLike(req.getRealName()+"%");
            }
            List<DsaresAresPlcUser> dsaresAresPlcUsers=dsaresAresPlcUserExtendMapper.selectByExample(dsaresAresPlcUserExample);
            if(CollectionUtils.isEmpty(dsaresAresPlcUsers)){
                //未插叙到经办信息，直接返回
                return new PageBean<>();
            }
            log.info("开始返回数据");
            List<Long> uids=dsaresAresPlcUsers.stream().map(DsaresAresPlcUser::getId).collect(Collectors.toList());
            List<UserMonitorResponse> userMonitorResponseAres=userMonitorResponseCacheList.stream().filter(item->uids.contains(item.getCollectorId())).collect(Collectors.toList());
            //获取每页的起始和结束
            int begin=req.getPageNo()==1?0:(req.getPageNo()-1)*req.getPageSize();
            int end=req.getPageSize()*req.getPageNo()>=userMonitorResponseAres.size()?userMonitorResponseAres.size():req.getPageSize()*req.getPageNo();
            List<UserMonitorResponse> returnResult=userMonitorResponseAres.subList(begin,end);
            PageInfo<UserMonitorResponse> pageResult = new PageInfo<>(returnResult);
            PageBean<UserMonitorResponse> pageBean = new PageBean<>();
            pageBean.setData(pageResult.getList());
            pageBean.setRecordTotalCount(userMonitorResponseAres.size());
            return pageBean;


        }

    }*/


    /*public void queryMonitorDataToCash(){
        List<UserMonitorResponse> userMonitorResponseList=dsaresAresPlcUserExtendMapper.queryByConditions(null,null,null);
        if (CollectionUtils.isEmpty(userMonitorResponseList)) {
            log.error("未查询到用户监控数据！！！");
            return ;
        }
        this.getField(userMonitorResponseList);
        //将数据缓存到redis
        redisClient.getRedisOps().opsForValue().set(USER_MONITOR_KEY,JSON.toJSONString(userMonitorResponseList));
    }*/

    public void getField(List<UserMonitorResponse> userMonitorResponseList){
        userMonitorResponseList.stream().forEach(item->{
            if( Objects.isNull(item.getDealPercent())){
                item.setDealPercent("0.00%");
            }else{
                BigDecimal percent=BigDecimal.valueOf(Double.valueOf(item.getDealPercent().toString())).multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP);
                item.setDealPercent(percent+"%");
            }
            if( Objects.isNull(item.getEffectivePercent())){
                item.setEffectivePercent("0.00%");
            }else{
                BigDecimal percent=BigDecimal.valueOf(Double.valueOf(item.getEffectivePercent().toString())).multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP);
                item.setEffectivePercent(percent+"%");
            }
            //用户在催均件金额
            if(Objects.isNull(item.getInCollectionAmount()) || Objects.isNull(item.getInCollectionCount()) || item.getInCollectionCount()<=0){
                item.setInCollectionAve(new BigDecimal(0));
            }else{
                item.setInCollectionAve(item.getInCollectionAmount().divide(new BigDecimal(item.getInCollectionCount()),2,BigDecimal.ROUND_HALF_UP));
            }
            //用户新进均件金额
            if(Objects.isNull(item.getNewCaseAmount()) || Objects.isNull(item.getNewCaseCount()) || item.getNewCaseCount()<=0){
                item.setNewCaseAve(new BigDecimal(0));
            }else{
                item.setNewCaseAve(item.getNewCaseAmount().divide(new BigDecimal(item.getNewCaseCount()),2,BigDecimal.ROUND_HALF_UP));
            }
        });
    }

    public void initDate(){
        Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        String batchNo = this.generateBatchNo(currentDate);
        //step0:查看当日的初始化job是否已经执行过，已执行成功则不执行;
        PlcBatchJobStatusExample plcBatchJobStatusExample=new PlcBatchJobStatusExample();
        plcBatchJobStatusExample.createCriteria().andJobTypeEqualTo(USER_MONITOR_INIT_JOB).andBatchNoEqualTo(batchNo).andStatusEqualTo("DONE");
        if(plcBatchJobStatusMapper.countByExample(plcBatchJobStatusExample)>0){
            return;
        }
        //step1:删除系统昨日批次数据
        Date yesterDay= DateUtil.addDays(-1);
        String lastBatchNo=this.generateBatchNo(yesterDay);
        PlcUserMonitorExample plcUserMonitorExample=new PlcUserMonitorExample();
        plcUserMonitorExample.createCriteria().andBatchNoEqualTo(lastBatchNo);
        plcUserMonitorMapper.deleteByExample(plcUserMonitorExample);
        //step2:初始化所有数据
        List<UserMonitorResponse> userList=dsaresAresPlcUserExtendMapper.queryInitDate();
        if(CollectionUtils.isNotEmpty(userList)){
            userList.stream().forEach(x->{
                PlcUserMonitor plcUserMonitor=new PlcUserMonitor();
                plcUserMonitor.setDeptId(x.getDeptId());
                plcUserMonitor.setUserName(x.getRealName());
                plcUserMonitor.setUserId(x.getCollectorId());
                plcUserMonitor.setWorkPlace(x.getJobMarket());
                plcUserMonitor.setDeptName(x.getDeptName());
                plcUserMonitor.setBatchNo(batchNo);
                plcUserMonitor.setInCollectionAmount(new BigDecimal(0.00));
                plcUserMonitor.setInCollectionCount(0L);
                plcUserMonitor.setInCollectionDealCount(0L);
                plcUserMonitor.setInCollectionEffectiveDealCount(0L);
                plcUserMonitor.setInCollectionPtpCount(0L);
                plcUserMonitor.setNewCaseCount(0L);
                plcUserMonitor.setOldCaseAllDealCount(0L);
                plcUserMonitor.setNewCaseAmount(new BigDecimal(0.00));
                plcUserMonitor.setNewCaseTodayDealCount(0L);
                plcUserMonitor.setCreatedAt(new Date());
                plcUserMonitor.setUpdatedAt(new Date());
                plcUserMonitorMapper.insert(plcUserMonitor);
            });
        }
        //step3,插入初始化job完成记录到plc_batch_job_status记录表
        PlcBatchJobStatus plcBatchJobStatus=new PlcBatchJobStatus();
        plcBatchJobStatus.setBatchNo(batchNo);
        plcBatchJobStatus.setDay(new Date());
        plcBatchJobStatus.setCompleteCount(Long.valueOf(userList.size()));
        plcBatchJobStatus.setStatus("DONE");
        plcBatchJobStatus.setJobType(USER_MONITOR_INIT_JOB);
        plcBatchJobStatus.setCreatedAt(new Date());
        plcBatchJobStatus.setUpdatedAt(new Date());
        plcBatchJobStatusMapper.insertSelective(plcBatchJobStatus);
    }

    public static String generateBatchNo(Date currentDate){
        return DateUtils.convert2Str(currentDate,DateUtils.YMD)+"001";
    }

    public Boolean check(){
        Boolean flag=false;
        //step1:查询昨日批次是否已删除
        Date yesterDay= DateUtil.addDays(-1);
        String lastBatchNo=this.generateBatchNo(yesterDay);
        PlcUserMonitorExample plcUserMonitorExample=new PlcUserMonitorExample();
        plcUserMonitorExample.createCriteria().andBatchNoEqualTo(lastBatchNo);
        if(plcUserMonitorMapper.countByExample(plcUserMonitorExample)>1){
            log.info("用户监控昨日数据未删除,批次号:{}",lastBatchNo);
            return flag;
        }
        Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        String batchNo = this.generateBatchNo(currentDate);
        PlcBatchJobStatusExample plcBatchJobStatusExample=new PlcBatchJobStatusExample();
        plcBatchJobStatusExample.createCriteria().andBatchNoEqualTo(batchNo).andJobTypeEqualTo(USER_MONITOR_INIT_JOB).andStatusEqualTo("DONE");
        if(plcBatchJobStatusMapper.countByExample(plcBatchJobStatusExample)<=0){
            log.info("用户监控数据初始化未完成,批次号:{}",batchNo);
            return flag;
        }
        flag=true;
        return flag;
    }

    /*
     *用户监控填充：新进案件数，新进案件总金额，在催案件数，在催案件总金额
     */
    public void fullDate1(Integer shardingTotal,Integer shardingItem){
        if(this.check()){
        //验证通过，开始数据填充，根据userId进行分片
            Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
            String batchNo = this.generateBatchNo(currentDate);
            List<Long> userIds=plcUserMonitorMapper.selectUserIdByShardItem(batchNo,shardingTotal,shardingItem);
            if(CollectionUtils.isNotEmpty(userIds)){
                List<UserMonitorResponse> userMonitorResponseList= dsaresAresPlcUserExtendMapper.queryDate1ByUserIds(userIds);
                if(CollectionUtils.isNotEmpty(userMonitorResponseList) && userMonitorResponseList.size()>0){
                    userMonitorResponseList.stream().forEach(x->{
                        PlcUserMonitor plcUserMonitor=new PlcUserMonitor();
                        plcUserMonitor.setNewCaseAmount(x.getNewCaseAmount());
                        plcUserMonitor.setNewCaseCount(x.getNewCaseCount());
                        plcUserMonitor.setInCollectionCount(x.getInCollectionCount());
                        plcUserMonitor.setInCollectionAmount(x.getInCollectionAmount());
                        PlcUserMonitorExample plcUserMonitorExample=new PlcUserMonitorExample();
                        plcUserMonitorExample.createCriteria().andUserIdEqualTo(x.getCollectorId()).andBatchNoEqualTo(batchNo);
                        plcUserMonitorMapper.updateByExampleSelective(plcUserMonitor,plcUserMonitorExample);
                    });
                }
            }
        }
    }

    /*
     *用户监控填充：新进案件处理总数，在催案件处理总数，存量案件处理总数，案件有效处理数，ptp案件数
     */
    public void fullDate2(Integer shardingTotal,Integer shardingItem){
        if(this.check()){
            //验证通过，开始数据填充，根据userId进行分片
            Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
            String batchNo = this.generateBatchNo(currentDate);
            List<Long> userIds=plcUserMonitorMapper.selectUserIdByShardItem(batchNo,shardingTotal,shardingItem);
            if(CollectionUtils.isNotEmpty(userIds)){
                List<UserMonitorResponse> userMonitorResponseList= dsaresAresPlcUserExtendMapper.queryDate2ByUserIds(userIds);
                if(CollectionUtils.isNotEmpty(userMonitorResponseList) && userMonitorResponseList.size()>0){
                    userMonitorResponseList.stream().forEach(x->{
                        PlcUserMonitor plcUserMonitor=new PlcUserMonitor();
                        plcUserMonitor.setNewCaseTodayDealCount(x.getNewCaseTodayDealCount());
                        plcUserMonitor.setInCollectionDealCount(x.getInCollectionDealCount());
                        plcUserMonitor.setOldCaseAllDealCount(x.getOldCaseAllDealCount());
                        plcUserMonitor.setInCollectionPtpCount(x.getInCollectionPtpCount());
                        plcUserMonitor.setInCollectionEffectiveDealCount(x.getInCollectionEffectiveDealCount());
                        PlcUserMonitorExample plcUserMonitorExample=new PlcUserMonitorExample();
                        plcUserMonitorExample.createCriteria().andUserIdEqualTo(x.getCollectorId()).andBatchNoEqualTo(batchNo);
                        plcUserMonitorMapper.updateByExampleSelective(plcUserMonitor,plcUserMonitorExample);
                    });
                }
            }
        }
    }


}
