package cn.caijiajia.collectioncore.controller.aibot.text;

import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.common.vo.airobot.text.KnowledgeCategoryItemVo;
import cn.caijiajia.collectioncore.common.vo.airobot.text.KnowledgeSearchItemVo;
import cn.caijiajia.collectioncore.service.aibot.AiRobotRelationKnowledgeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
@RestController
@Api(tags = "机器人配置管理")
@Slf4j
@RequestMapping("/airobot/manage/knowledge")
public class AiRobotKnowledgeController {

    @Autowired
    private AiRobotRelationKnowledgeService aiRobotRelationKnowledgeService;

    // ==================== 文本机器人详情页 - 底部标签 & 知识配置 ====================
    // 数据存储：t_bot_relation（rel_type: BOTTOM_TAG / KNOWLEDGE）
    // 外部依赖：kbcore（知识点搜索、知识分类列表）
    /**
     * 搜索知识点（底部标签选择弹窗用）
     * @param type 知识内容类型：QA / MAP / MULTI
     * @param keyword 关键词，匹配标准问/名称（可选）
     * @param page 页码，默认 1
     * @param size 每页条数，默认 20
     * @return 知识点分页列表（refId/refType/refName/categoryName）
     */
    @GetMapping("/search")
    @ApiOperation("搜索知识点（底部标签选择弹窗）")
    public ResultDto<PageBean<KnowledgeSearchItemVo>> searchKnowledge(@RequestParam("type") String type,
                                                                      @RequestParam(value = "keyword", required = false) String keyword,
                                                                      @RequestParam(value = "page", defaultValue = "1") Integer page,
                                                                      @RequestParam(value = "size", defaultValue = "20") Integer size) {
        return ResultDto.success(aiRobotRelationKnowledgeService.searchKnowledge(type, keyword, page, size));
    }

    @GetMapping("/category/tree")
    @ApiOperation("获得知识分类树")
    public ResultDto<List<KnowledgeCategoryItemVo>> queryKnowledgeCategory() {
        return ResultDto.success(aiRobotRelationKnowledgeService.queryKnowledgeCategory());
    }

}
