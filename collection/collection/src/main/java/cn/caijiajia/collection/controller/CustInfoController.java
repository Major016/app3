package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.common.resp.olei.CustomerInfoResp;
import cn.caijiajia.collection.form.ArrearsCalculationVo;
import cn.caijiajia.collection.service.CustInfoService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Auther: changyong
 * @Date: 2018/8/14 下午6:08
 * @Description:  客户信息请求
 */
@RestController
public class CustInfoController {
    @Autowired
    private CustInfoService custInfoService;

    /**
     *
     * @auther: changyong
     * @date: 2018/8/14 下午5:28
     * 
     * @Description:客户综合信息查询
     */
    @RequestMapping(value = "/cusInfo", method = RequestMethod.GET)
    public CustomerInfoResp getCusInfo(String cusNo) {
        return custInfoService.getCusInfo(cusNo, ParameterThreadLocal.getName());
    }

    /**
     *
     * @auther: changyong
     * @date: 2018/8/14 下午5:28
     *
     * @Description:客户还款交易信息查询
     */
    @RequestMapping(value = "/repaymentInfo", method = RequestMethod.GET)
    public String getRepaymentInfo(String cusNo) {
        return custInfoService.getRepaymentInfo(cusNo, ParameterThreadLocal.getName());
    }


    /**
     * @Description:客户剩余欠款试算
     */
    @RequestMapping(value = "/arrearsInfo", method = RequestMethod.GET)
    public List<ArrearsCalculationVo> getArrearsInfo(String cusNo) {
        return custInfoService.getArrearsInfo(cusNo, ParameterThreadLocal.getName());
    }

    @GetMapping(value = "/complainInfo")
    public Object getComplainInfo(String cusNo) {
        return custInfoService.getComplainInfo(cusNo, ParameterThreadLocal.getName());
    }
}
