package cn.caijiajia.collectioncore.service.auth;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.idaas.common.req.authorization.DataAuthorizationCreateReq;
import cn.caijiajia.idaas.common.req.resource.tree.CreateNodeResourceDetailReq;
import cn.caijiajia.idaas.common.req.resource.tree.CreateNodeResourceReq;
import cn.caijiajia.idaas.starter.client.IIdaasAuthClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.util.Strings;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 文件名：AuthService
 * 创建日期：2025/11/7
 * 作者：wangtianqi
 * 权限service
 */
@Service
@Slf4j
public class AibotAuthService {

    @Resource
    private IIdaasAuthClient idaasAuthClient;


    /**
     * 创建权限
     *
     * @param code 编码
     * @param name 名称
     */
    public void createAuth(String code, String name) {
        log.info("创建权限 code:{}",  code);
        ParameterThreadLocal.setTenantCode("shuhe");
        DataAuthorizationCreateReq req = new DataAuthorizationCreateReq();
        req.setDataResourceOuterCode("aibot_" + code);
        req.setDataResourceOuterName(name);
        req.setSubjectType("USER");
        req.setSubjectCode(ParameterThreadLocal.getUid());
        req.setDataResourceTypeCode("drt_jiqiren");
        req.setResourceOperatingMetaCode("dot_owner");
        idaasAuthClient.createDataAuth(Lists.newArrayList(req));
    }

    /**
     * 创建数据资源树节点
     *
     * @param nodeCode 节点编码
     * @param robotCode 机器人编码
     * @param robotName 机器人名称
     */
    public void createNodeResource(String nodeCode, String robotCode, String robotName) {
        log.info("创建数据资源树节点 nodeCode:{}", nodeCode);
        ParameterThreadLocal.setTenantCode("shuhe");
        CreateNodeResourceReq createNodeResourceReq = CreateNodeResourceReq.builder()
                .resourceTreeCode("tree_aibot_robot")
                .dataResourceTypeCode("drt_jiqiren")
                .build();
        List<CreateNodeResourceDetailReq> createNodeResourceDetailReqList = Lists.newArrayList(CreateNodeResourceDetailReq.builder()
                        .dataResourceCode("aibot_" + robotCode)
                        .dataResourceName(robotName)
                        .resourceTreeNodeCode("airobot_"+Strings.toLowerCase(nodeCode))
                        .build());

        createNodeResourceReq.setDetailList(createNodeResourceDetailReqList);
        log.info("开始创建数据资源[{}]", JSON.toJSONString(createNodeResourceReq));
        try {
            idaasAuthClient.createNodeResource(createNodeResourceReq);
        } catch (Exception e) {
            log.error("resourceTreeApiFeignClient createNodeResource error", e);
        }
    }
}