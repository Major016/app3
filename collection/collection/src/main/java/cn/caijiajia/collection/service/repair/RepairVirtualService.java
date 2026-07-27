package cn.caijiajia.collection.service.repair;

import cn.caijiajia.collection.common.req.repair.AxbUnBindingReq;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.RepairBatchConf;
import cn.caijiajia.collection.delegator.EgressgatewayFeignClient;
import cn.caijiajia.collection.domain.RepairVirtualNumber;
import cn.caijiajia.collection.domain.RepairVirtualRelation;
import cn.caijiajia.collection.form.CommonResp;
import cn.caijiajia.collection.form.req.RepairVirtualListReq;
import cn.caijiajia.collection.form.req.RepairVirtualSaveReq;
import cn.caijiajia.collection.form.req.RepairVirtualUpdateReq;
import cn.caijiajia.collection.form.resp.RepairVirtualListResp;
import cn.caijiajia.collection.mapper.RepairVirtualNumberMapper;
import cn.caijiajia.collection.mapper.RepairVirtualRelationMapper;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author xun.wang
 * @description RepairBatchService
 * @date 2021/3/10 上午10:59
 */
@Service
public class RepairVirtualService {

    @Resource
    private RepairVirtualNumberMapper repairVirtualNumberMapper;
    @Resource
    private RepairVirtualRelationMapper repairVirtualRelationMapper;
    @Resource
    private EgressgatewayFeignClient egressgatewayFeignClient;
    @Resource
    private Configs configs;

    public PageInfo<RepairVirtualListResp> list(RepairVirtualListReq listReq){
        PageHelper.startPage(listReq.getPageNum(),listReq.getPageSize());
        List<RepairVirtualListResp> list=repairVirtualNumberMapper.list(listReq);
        return new PageInfo<RepairVirtualListResp>(list);
    }

    public CommonResp save(RepairVirtualSaveReq saveReq){
        int count=repairVirtualNumberMapper.selectCountByUserName(saveReq.getUserName(),null);
        if(count>0){
            return CommonResp.failure("用户名已经存在");
        }
        int exsits=repairVirtualNumberMapper.selectCountByPhone(saveReq.getVirtualNo(),saveReq.getShowNo(),null);
        if(exsits>0){
            return CommonResp.failure("虚拟号和外显号已经存在");
        }
        RepairVirtualNumber vn=new RepairVirtualNumber();
        BeanUtils.copyProperties(saveReq,vn);
        //操作人
        String operator = ParameterThreadLocal.getName();

        Date cur = new Date();
        vn.setCreatedBy(operator);
        vn.setCreatedAt(cur);
        vn.setUpdatedAt(cur);
         repairVirtualNumberMapper.insert(vn);
         return CommonResp.success();
    }
    public CommonResp update(RepairVirtualUpdateReq updateReq){
        int count=repairVirtualNumberMapper.selectCountByUserName(updateReq.getUserName(),updateReq.getId());
        if(count>0){
            return CommonResp.failure("用户名已经存在");
        }
        int exsits=repairVirtualNumberMapper.selectCountByPhone(updateReq.getVirtualNo(),updateReq.getShowNo(),updateReq.getId());
        if(exsits>0){
            return CommonResp.failure("虚拟号和外显号已经存在");
        }
        RepairVirtualNumber vn=new RepairVirtualNumber();
        BeanUtils.copyProperties(updateReq,vn);
        //操作人
        String operator = ParameterThreadLocal.getName();
        Date cur = new Date();
        vn.setUpdatedBy(operator);
        vn.setUpdatedAt(cur);
        repairVirtualNumberMapper.updateByPrimaryKeySelective(vn);
        return CommonResp.success();
    }
    public int delete(String id){
        return repairVirtualNumberMapper.delete(id);
    }
    public CommonResp unbind(String id){
        RepairVirtualRelation vr=repairVirtualRelationMapper.selectByVirtualId(id);
        if(null==vr){
            return CommonResp.failure("id参数错误");
        }
        CommonResp<AxbUnBindingReq>  commonResp=unbinding(vr.getBindId());
        if(!CommonResp.isSuccess(commonResp)){
            return CommonResp.failure(null!=commonResp?commonResp.getMessage():"调用联通金服异常");
        }
        repairVirtualRelationMapper.deleteByPrimaryKey(vr.getId());
        return CommonResp.success();
    }
    private CommonResp<AxbUnBindingReq> unbinding(String bindId){
        RepairBatchConf conf =configs.getRepairBatchConf();
        Map<String,String> header= Maps.newHashMap();
        String token=RepairBatchConf.getToken(conf.getTokenId());
        header.put("Authorization",token);
        AxbUnBindingReq req=AxbUnBindingReq.builder()
                .bindId(bindId).build();
        String respStr= egressgatewayFeignClient.unbinding(conf.getEgressCode(),header,req);
        Type type = new TypeReference<CommonResp<AxbUnBindingReq>>() {}.getType();

        CommonResp<AxbUnBindingReq> commonResp= JSONObject.parseObject(respStr,type);
        return commonResp;
    }

}
