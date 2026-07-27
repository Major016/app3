package cn.caijiajia.aresplus.controller.ai;

import cn.caijiajia.aresplus.application.service.AiModelService;
import cn.caijiajia.aresplus.dto.req.ai.ViewSimilarityReq;
import cn.caijiajia.aresplus.dto.resp.ai.ViewSimilarityResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;

/**
 * ai相关的接口
 */
@RestController
@RequestMapping("/api/ai/model")
@Api(value = "ai相关的接口")
public class AiModelController {

    @Resource
    private AiModelService aiModelService;

    /**
     * ·相似度查询
     * @param req 查询参数
     * @return 查询结果
     */
    @ApiOperation(value = "相似度查询", notes = "相似度查询")
    @PostMapping(value = "/view/similarity")
    public List<ViewSimilarityResp> viewSimilarity(@RequestBody ViewSimilarityReq req){
        return aiModelService.viewSimilarity(req);
    }

    /**
     * 图片版相似度查询
     * @param file      file
     * @param scene     scene
     * @param uid       uid
     * @return List<ViewSimilarityResp>
     */
    @ApiOperation(value = "相似度查询：图片版", notes = "相似度查询")
    @PostMapping(value = "/view/similarity/file")
    public List<ViewSimilarityResp> viewSimilarityByFile(@RequestPart("file") MultipartFile file,
                                                   @RequestParam("scene") String scene,
                                                   @RequestParam("uid") String uid,
                                                         @RequestParam("operateId") Long operateId ){
        return aiModelService.viewSimilarityByFile(file, scene, uid, operateId);
    }
}
