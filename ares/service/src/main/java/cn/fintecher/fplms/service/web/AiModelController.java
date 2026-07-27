package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.ai.ViewSimilarityReq;
import cn.caijiajia.aresplus.dto.resp.ai.ViewSimilarityResp;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.config.Configs;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * ai模型对接接口
 */
@RestController
@RequestMapping("/api/aiModel")
public class AiModelController {

    @Autowired
    private SystemBasisFeignClient systemBasisFeignClient;

    /**
     * 相似度查询
     * @param req           req
     * @param userModel     userModel
     * @return List<ViewSimilarityResp>
     */
    @PostMapping("/view/similarity")
    public List<ViewSimilarityResp> viewSimilarity(@RequestBody ViewSimilarityReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        req.setOperateId(userModel.getUserId());
        return systemBasisFeignClient.viewSimilarity(req);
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
                                                         @ApiIgnore @CurrentOperator UserModel userModel){
        return systemBasisFeignClient.viewSimilarityByFile(file, scene, uid, userModel.getUserId());
    }

}
