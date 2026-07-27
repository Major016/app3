package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeRecordListReq;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeRecordPhotoReq;
import cn.caijiajia.aresplus.dto.resp.face.FaceRecognizeRecordListResp;
import cn.caijiajia.aresplus.dto.resp.face.FaceRecognizeRecordPhotoResp;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.utils.AddressUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 人脸识别管理
 *
 * @author shijianpeng
 */
@RestController
@RequestMapping("/api")
@Api(value = "人脸识别管理")
public class FaceRecognizeController {
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;

    /**
     * 人脸认证记录
     *
     * @return CommonResp<String>
     */
    @ApiOperation(value = "人脸认证记录", notes = "人脸认证记录")
    @PostMapping("/face/recognize/record")
    public PageResponse<FaceRecognizeRecordListResp> getFaceRecognizeRecord(@Valid @RequestBody FaceRecognizeRecordListReq req) {
        return systemBasisFeignClient.getFaceRecognizeRecord(req);
    }

    /**
     * 人脸认证照片查看
     *
     * @return CommonResp<String>
     */
    @ApiOperation(value = "人脸认证照片查看", notes = "人脸认证照片查看")
    @GetMapping("/face/recognize/record/photo")
    public FaceRecognizeRecordPhotoResp getFaceRecognizeRecordPhoto(FaceRecognizeRecordPhotoReq req,
                                                                    HttpServletRequest request,
                                                                    @ApiIgnore @CurrentOperator UserModel userModel) {
        // 获取Ip
        req.setIp(AddressUtils.getIpAddr(request));
        // 当前用户名
        req.setUserName(userModel.getUserName());
        return systemBasisFeignClient.getFaceRecognizeRecordPhoto(req);
    }
}
