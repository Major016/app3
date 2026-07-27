package cn.caijiajia.collection.delegator;

import cn.caijiajia.collection.bo.DhbResponseInfo;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.common.req.daihoubang.ImportCaseReq;
import cn.caijiajia.collection.common.resp.daihoubang.CreateTaskResp;
import cn.caijiajia.collection.common.resp.daihoubang.ImportCaseResp;
import cn.caijiajia.collection.common.resp.daihoubang.QueryTaskResultResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.feign.client.HttpClientTemplate;
import cn.caijiajia.feign.constant.HttpMediaTypeConstant;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.ServiceInstanceChooser;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Slf4j
public class DhbDelegator {

    @Autowired
    private Configs configs;

    @Autowired
    private HttpClientTemplate httpClient;

    @Autowired
    private ServiceInstanceChooser serviceInstanceChooser;

    private static final String URL_CREATE_TASK = "/rest/docking/v2/entrustCase/task";
    private static final String URL_IMPORT_CASE = "/rest/docking/v2/entrustCase/importCase?taskId=";
    private static final String URL_QUERY_TASK_RESULT = "/rest/docking/v2/entrustCase/taskResult";

    /**
     * 创建Task
     *
     * @return
     */
    public CreateTaskResp createTask() {
        try {
            Map<String, String> params = Maps.newHashMap();
            params.put("privateKey", configs.getWeiweiParam().getDhbPrivateKey());
            params.put("publicKey", configs.getWeiweiParam().getDhbPublicKey());

            String respJson = httpClient.doGet(
                    serviceInstanceChooser.choose("egressgateway").getUri().toString() +
                    configs.getWeiweiParam().getDhbApi() + URL_CREATE_TASK,
                    params,
                    null,
                    HttpMediaTypeConstant.MEDIA_TYPE_FORM
            );
            DhbResponseInfo dhbResponseInfo = JSON.parseObject(respJson, DhbResponseInfo.class);

            log.info("贷后邦结果：" + JSONObject.toJSONString(dhbResponseInfo));

            CreateTaskResp createTaskResp = new CreateTaskResp();
            createTaskResp.setTaskId(dhbResponseInfo.getData());
            createTaskResp.setCode(dhbResponseInfo.getCode());
            createTaskResp.setSuccess(dhbResponseInfo.getSuccess());
            createTaskResp.setDescription(dhbResponseInfo.getDescription());

            return createTaskResp;
        } catch (Exception e) {
            log.error(ErrorResponseConstants.CALL_DHB_ERROR_MESSAGE, e);
            throw new CjjServerException(ErrorResponseConstants.CALL_DHB_ERROR_CODE,
                    ErrorResponseConstants.CALL_DHB_ERROR_MESSAGE, e);
        }

    }

    /**
     * 导入委托案件
     *
     * @param importCaseReq
     * @return
     */
    public ImportCaseResp importCase(ImportCaseReq importCaseReq) {

        try {
            String respJson = httpClient.doPostJson(
                    serviceInstanceChooser.choose("egressgateway").getUri().toString() +
                    configs.getWeiweiParam().getDhbApi() + URL_IMPORT_CASE + importCaseReq.getTaskId(),
                    JSON.toJSONString(importCaseReq.getDhbCases()),
                    null,
                    HttpMediaTypeConstant.MEDIA_TYPE_JSON);

            DhbResponseInfo dhbResponseInfo = JSON.parseObject(respJson, DhbResponseInfo.class);

            ImportCaseResp importCaseResp = new ImportCaseResp();
            importCaseResp.setResult(dhbResponseInfo.getData());
            importCaseResp.setCode(dhbResponseInfo.getCode());
            importCaseResp.setSuccess(dhbResponseInfo.getSuccess());
            importCaseResp.setDescription(dhbResponseInfo.getDescription());

            return importCaseResp;
        } catch (Exception e) {
            log.error(ErrorResponseConstants.CALL_DHB_ERROR_MESSAGE, e);
            throw new CjjServerException(ErrorResponseConstants.CALL_DHB_ERROR_CODE,
                    ErrorResponseConstants.CALL_DHB_ERROR_MESSAGE, e);
        }
    }

    /**
     * 查询Task结果
     *
     * @param taskId
     * @return
     */
    public QueryTaskResultResp queryTaskResult(String taskId) {
        try {
            Map<String, String> params = Maps.newHashMap();
            params.put("taskId", taskId);

            String respJson = httpClient.doGet(
                    serviceInstanceChooser.choose("egressgateway").getUri().toString() +
                    configs.getWeiweiParam().getDhbApi() + URL_QUERY_TASK_RESULT,
                    params,
                    null,
                    HttpMediaTypeConstant.MEDIA_TYPE_FORM
            );
            DhbResponseInfo dhbResponseInfo = JSON.parseObject(respJson, DhbResponseInfo.class);

            QueryTaskResultResp queryTaskResultResp = new QueryTaskResultResp();
            queryTaskResultResp.setCode(dhbResponseInfo.getCode());
            queryTaskResultResp.setSuccess(dhbResponseInfo.getSuccess());
            queryTaskResultResp.setDescription(dhbResponseInfo.getDescription());

            JSONObject dataObject = JSONObject.parseObject(dhbResponseInfo.getData());
            queryTaskResultResp.setCaseCount(dataObject.getInteger("caseCount"));
            queryTaskResultResp.setResult(dataObject.getString("result"));
            queryTaskResultResp.setTaskId(dataObject.getString("taskId"));
            queryTaskResultResp.setTaskStatus(dataObject.getString("taskStatus"));

            return queryTaskResultResp;

        } catch (Exception e) {
            log.error(ErrorResponseConstants.CALL_DHB_ERROR_MESSAGE, e);
            throw new CjjServerException(ErrorResponseConstants.CALL_DHB_ERROR_CODE,
                    ErrorResponseConstants.CALL_DHB_ERROR_MESSAGE, e);
        }
    }

}
