package cn.caijiajia.textengine.feignclient.kbcore.client;

import cn.caijiajia.textengine.feignclient.kbcore.dto.SkillDetailRequest;
import cn.caijiajia.textengine.feignclient.kbcore.dto.SkillDetailResponse;
import cn.caijiajia.textengine.feignclient.kbcore.dto.SkillMetaListRequest;
import cn.caijiajia.textengine.feignclient.kbcore.dto.SkillMetaResponse;
import cn.caijiajia.textengine.feignclient.kbcore.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * AgentSkill 智能体技能管理 Feign Client
 *
 * <p>调用 kbcore 服务的 agentSkill 接口</p>
 * <p>使用 feign2-starter 的服务发现机制，通过 caijiajia.invoke.kbcore.url 配置服务地址</p>
 *
 * @author zhangshixi + claude
 * @since 2026-03-03
 */
@FeignClient(value = "kbcore", path = "/kbcore/agentSkill", qualifier = "agentSkillFeignClient")
public interface SkillFeignClient {

    /**
     * 查询技能列表
     * <p>
     * 根据租户和等级标签查询技能列表（元数据，不含详情内容）
     *
     * @param request 查询请求
     * @return 技能元数据列表
     */
    @PostMapping("/list")
    ApiResponse<List<SkillMetaResponse>> listSkills(@RequestBody SkillMetaListRequest request);

    /**
     * 查询技能详情
     * <p>
     * 根据技能名称列表查询技能详情（包含详情内容）
     *
     * @param request 查询请求
     * @return 技能详情列表
     */
    @PostMapping("/detail")
    ApiResponse<List<SkillDetailResponse>> getSkillDetails(@RequestBody SkillDetailRequest request);
}
