package cn.caijiajia.textengine.chat.graph.admin.controller;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * 流程引擎手动测试页面 Controller。
 *
 * @author AI
 * @since 2026-05-15
 */
@RestController
@Api(tags = "流程引擎测试页面")
public class FlowTestPageController {

    /**
     * 返回流程多轮对话测试页面。
     *
     * @return 流程多轮对话测试页面 HTML 响应
     * @throws IOException 页面资源读取失败时抛出
     */
    @GetMapping(value = {"/flow-test.html", "/chatbotflow/flow-test.html"},
            produces = Constants.MEDIA_TYPE_TEXT_HTML_UTF8)
    @ApiOperation(value = "流程多轮对话测试页面")
    public ResponseEntity<String> getFlowTestPage() throws IOException {
        Resource resource = new ClassPathResource(Constants.FLOW_TEST_PAGE_RESOURCE_PATH);
        if (!resource.exists()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("");
        }
        try (InputStreamReader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)) {
            return ResponseEntity.ok(FileCopyUtils.copyToString(reader));
        }
    }
}
