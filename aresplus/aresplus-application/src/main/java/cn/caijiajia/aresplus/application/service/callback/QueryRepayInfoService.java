package cn.caijiajia.aresplus.application.service.callback;

import cn.caijiajia.aresplus.application.service.notary.NotaryManageService;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.notary.QueryRepayInfoResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author admin
 */
@Service
@Slf4j
public class QueryRepayInfoService implements CallBackService{

    @Autowired
    private NotaryManageService manageService;

    @Override
    public CommonResult callBack(String messageBody) {
        JSONObject jsonObject = JSON.parseObject(messageBody);
        log.info("还款状态查询messageBody:{}",JSON.toJSONString(jsonObject));
        if(jsonObject==null){
            return new CommonResult(-1,"回调信息不能为空");
        }
        QueryRepayInfoResponse queryRepayInfoResponse = manageService.queryRepayInfo(jsonObject.getString("busId"));
        return new CommonResult(200,"success",queryRepayInfoResponse);
    }
}
