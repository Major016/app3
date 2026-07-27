package cn.caijiajia.collectioncore.job;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.AuthDataSourceConfig;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.idaas.common.req.resource.tree.CreateNodeResourceDetailReq;
import cn.caijiajia.idaas.common.req.resource.tree.CreateNodeResourceReq;
import cn.caijiajia.idaas.feignclient.api.ResourceTreeApiFeignClient;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * ClassName: SyncTenantDataSourceJob <br/>
 * Function:  同步身份管理平台数据资源jib<br/>
 * date: 2025年08月20日 19:56 <br/>
 *
 * @author sukailiang
 * @since JDK 1.8
 */
@JobInfo(jobName = "syncTenantDataSourceJob")
@Slf4j
public class SyncTenantDataSourceJob extends JobExecutor {

    @Autowired
    private Configs config;

    @Autowired
    private ResourceTreeApiFeignClient resourceTreeApiFeignClient;


    @Override
    public JobResult execute(String externalData) {
        if (StringUtils.isEmpty(externalData)) {
            log.warn("入参不能为空");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        Map<String, AuthDataSourceConfig> authDataSourceMap = config.getAuthDataSourceMap();
        AuthDataSourceConfig authDataSourceConfig = authDataSourceMap.get(externalData);
        if (Objects.isNull(authDataSourceConfig) || CollectionUtils.isEmpty(authDataSourceConfig.getDataNodes())) {
            log.warn("未找到数据资源配置");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        ParameterThreadLocal.setTenantCode("shuhe");
        ParameterThreadLocal.setUid("shuheCollectioncore");
        ParameterThreadLocal.setName("shuheQuality");
        CreateNodeResourceReq createNodeResourceReq = CreateNodeResourceReq.builder()
                .resourceTreeCode(authDataSourceConfig.getResourceTreeCode())
                .dataResourceTypeCode(authDataSourceConfig.getDataResourceTypeCode())
                .build();
        List<CreateNodeResourceDetailReq> createNodeResourceDetailReqList = authDataSourceConfig.getDataNodes().stream().map(item -> CreateNodeResourceDetailReq.builder()
                .dataResourceCode(item.getDataResourceCode())
                .dataResourceName(item.getDataResourceName())
                .resourceTreeNodeCode(item.getResourceTreeNodeCode())
                .build())
                .collect(Collectors.toList());
        createNodeResourceReq.setDetailList(createNodeResourceDetailReqList);
        log.info("开始创建数据资源[{}]", JSON.toJSONString(createNodeResourceReq));
        try {
            resourceTreeApiFeignClient.createNodeResource(createNodeResourceReq);
        } catch (Exception e) {
            log.error("resourceTreeApiFeignClient createNodeResource error", e);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
