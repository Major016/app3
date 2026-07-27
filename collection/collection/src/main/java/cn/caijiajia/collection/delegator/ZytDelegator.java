package cn.caijiajia.collection.delegator;

import cn.caijiajia.collection.common.req.ziyintong.ImportCaseReq;
import cn.caijiajia.collection.common.req.ziyintong.LoginVerifyReq;
import cn.caijiajia.collection.common.resp.zixintong.ImportCaseResp;
import cn.caijiajia.collection.common.resp.zixintong.LoginResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.feign.client.HttpClientTemplate;
import cn.caijiajia.feign.constant.HttpMediaTypeConstant;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ZytDelegator {

    private static final String URL_IMPORT_CASE_BASE_INFO = "/api/v1/platformBatch/importCaseBaseinfo";

    @Autowired
    private Configs configs;

    @Autowired
    private HttpClientTemplate httpClient;

    public LoginResp verifyLogin() {
        LoginVerifyReq loginVerifyReq = new LoginVerifyReq();
        loginVerifyReq.setUserName(configs.getWeiweiParam().getZiyitongUsername());
        loginVerifyReq.setPassWord(configs.getWeiweiParam().getZiyitongPassword());
        return JSON.parseObject(
                httpClient.doPostJson(configs.getWeiweiParam().getZiyitongApi() + URL_IMPORT_CASE_BASE_INFO,
                        JSON.toJSONString(loginVerifyReq),
                        null,
                        HttpMediaTypeConstant.MEDIA_TYPE_JSON
                ),
                LoginResp.class
        );
    }

    public ImportCaseResp importCase(ImportCaseReq importCaseReq) {
        return JSON.parseObject(
                httpClient.doPostJson(configs.getWeiweiParam().getZiyitongApi() + URL_IMPORT_CASE_BASE_INFO,
                        JSON.toJSONString(importCaseReq),
                        null,
                        HttpMediaTypeConstant.MEDIA_TYPE_JSON
                ),
                ImportCaseResp.class
        );
    }
}
