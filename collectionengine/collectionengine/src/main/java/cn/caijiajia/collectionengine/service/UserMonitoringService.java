package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.common.constant.JobTypeEnum;
import cn.caijiajia.collectionengine.domain.adbrealtime.DsaresAresPlcUser;
import cn.caijiajia.collectionengine.domain.adbrealtime.DsaresAresPlcUserExample;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionEmptyTaskExample;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionScheduleStaff;
import cn.caijiajia.collectionengine.dto.UserMonitorRequest;
import cn.caijiajia.collectionengine.dto.UserMonitorResponse;
import cn.caijiajia.collectionengine.form.PageBean;
import cn.caijiajia.collectionengine.form.schedule.QueryStaffListReq;
import cn.caijiajia.collectionengine.form.schedule.StaffInfoResp;
import cn.caijiajia.collectionengine.mapper.adbrealtime.DsaresAresPlcUserExtendMapper;
import cn.caijiajia.redis.client.IRedisClient;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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

    @Autowired
    private DsaresAresPlcUserExtendMapper dsaresAresPlcUserExtendMapper;

    @Resource(name = "userMonitor")
    private RedisClient redisClient;


    public PageBean<UserMonitorResponse> queryMonitorData(UserMonitorRequest req){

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

    }


    public void queryMonitorDataToCash(){
        List<UserMonitorResponse> userMonitorResponseList=dsaresAresPlcUserExtendMapper.queryByConditions(null,null,null);
        if (CollectionUtils.isEmpty(userMonitorResponseList)) {
            log.error("未查询到用户监控数据！！！");
            return ;
        }
        this.getField(userMonitorResponseList);
        //将数据缓存到redis
        redisClient.getRedisOps().opsForValue().set(USER_MONITOR_KEY,JSON.toJSONString(userMonitorResponseList));
    }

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
}
