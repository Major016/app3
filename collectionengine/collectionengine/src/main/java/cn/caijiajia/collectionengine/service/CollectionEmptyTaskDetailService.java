package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.domain.collectionengine.CollectionEmptyDetail;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionEmptyDetailExample;
import cn.caijiajia.collectionengine.dto.EmptyTaskDetailsQueryRequest;
import cn.caijiajia.collectionengine.form.PageBean;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionEmptyDetailMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/12/13 13:33
 */
@Slf4j
@Service
public class CollectionEmptyTaskDetailService {

    @Autowired
    private CollectionEmptyDetailMapper collectionEmptyDetailMapper;


    public PageBean<CollectionEmptyDetail> queryEmptyTaskDetails(EmptyTaskDetailsQueryRequest req) {
        PageHelper.startPage(req.getPageNo(), req.getPageSize());
        CollectionEmptyDetailExample emptyDetailExample=new CollectionEmptyDetailExample();
        emptyDetailExample.setOrderByClause("id desc");
        CollectionEmptyDetailExample.Criteria criteria = emptyDetailExample.createCriteria();
        if (StringUtils.isNotBlank(req.getTaskId())) {
            criteria.andTaskIdEqualTo(req.getTaskId());
        }
        if(CollectionUtils.isNotEmpty(req.getCustomers())){
            criteria.andCustomerNoIn(req.getCustomers());
        }
        if(StringUtils.isNotBlank(req.getStatus())){
            criteria.andStatusEqualTo(req.getStatus());
        }
        if (CollectionUtils.isNotEmpty(req.getUids())) {
            criteria.andUidIn(req.getUids());
        }
        if (CollectionUtils.isNotEmpty(req.getRuleCodes())) {
            //只有一条，则模糊查询
            if(req.getRuleCodes().size()==1){
                criteria.andRuleCodeLike(req.getRuleCodes().get(0) + "%");
            }
            //多条，精确查询
            if(req.getRuleCodes().size()>1){
                criteria.andRuleCodeIn(req.getRuleCodes());
            }
        }
        if (CollectionUtils.isNotEmpty(req.getStrategyCodes())) {
            //只有一条，则模糊查询
            if(req.getStrategyCodes().size()==1){
                criteria.andExecActionCodeLike(req.getStrategyCodes().get(0) + "%");
            }
            //多条，精确查询
            if(req.getStrategyCodes().size()>1){
                criteria.andExecActionCodeIn(req.getStrategyCodes());
            }
        }
        List<CollectionEmptyDetail> collectionEmptyDetails=collectionEmptyDetailMapper.selectByExampleWithBLOBs(emptyDetailExample);
        if(CollectionUtils.isEmpty(collectionEmptyDetails)){
            return new PageBean<>();
        }
        PageInfo<CollectionEmptyDetail> pageResult = new PageInfo<>(collectionEmptyDetails);
        PageBean<CollectionEmptyDetail> pageBean = new PageBean<>();
        pageBean.setData(pageResult.getList());
        pageBean.setRecordTotalCount(pageResult.getTotal());
        return pageBean;
    }
}
