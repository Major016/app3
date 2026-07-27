package cn.caijiajia.collectionmeasure.application.feignClient;

import cn.caijiajia.collectionmeasure.dto.req.OrgUserQueryReq;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * AresPlusFeignClient
 */
@FeignClient(name = "aresplus", path = "/aresplus")
public interface AresPlusFeignClient {
    /**
     * 组织范围用户集合
     *
     * @param req req
     * @return ResponseEntity<List<String>>
     */
    @ApiOperation(value = "组织范围用户集合", notes = "根据 userName/tenantCode + 标志位返回组织范围的用户名集合")
    @PostMapping("/api/user/org/usersUnderTree")
    ResponseEntity<List<String>> usersUnderTree(@Valid @RequestBody OrgUserQueryReq req);

    /**
     * 根据 userName 判断其所属机构是否为负责人
     * @param req req
     * @return boolean
     */
    @ApiOperation(value = "判断是否为负责人", notes = "根据 userName 判断其所属机构是否为负责人")
    @PostMapping("/api/user/isLeaderByUser")
    ResponseEntity<Boolean> isLeaderByUser(@RequestBody Map<String, String> req);
}