package cn.caijiajia.collection.service;

import cn.caijiajia.customercenter.sdk.CustomerContactFeignClientProxy;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.personas.common.req.QueryLatestForm;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.ConstactResponse;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * PersonService
 *
 * @author shijianpeng
 */
@Service
public class PersonService {
    @Resource
    private CustomerFeignClientProxy customerFeignClientProxy;
    @Resource
    private CustomerContactFeignClientProxy customerContactFeignClientProxy;

    /**
     * getUserApplyInfo
     *
     * @param req req
     * @return List<UserApplyInfoResp>
     */
    public List<UserApplyInfoResp> getUserApplyInfo(UserApplyInfoReq req) {
        return customerFeignClientProxy.getUserApplyInfo(req);
    }

    /**
     * getUserApplyInfo
     *
     * @param req req
     * @return Map<String, List < ConstactResponse>>
     */
    public Map<String, List<ConstactResponse>> queryLatest(QueryLatestForm req) {
        return customerContactFeignClientProxy.queryLatest(req);
    }

}
