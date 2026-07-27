package cn.caijiajia.aresplus.controller.login;

import cn.caijiajia.aresplus.application.service.login.FaceRecognizeMangeService;
import cn.caijiajia.aresplus.application.service.login.FaceRecognizeService;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeCheckReq;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeRecordListReq;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeRecordPhotoReq;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeUrlGetReq;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeResultReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.face.*;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 人脸识别
 *
 * @author shijianpeng
 */
@RestController
public class FaceRecognizeController {
    @Resource
    private FaceRecognizeService faceRecognizeService;
    @Resource
    private FaceRecognizeMangeService faceRecognizeMangeService;

    /**
     * 人脸识别预校验
     *
     * @param req req
     * @return FaceRecognizeCheckResp
     */
    @ApiOperation(value = "人脸识别预校验", notes = "人脸识别预校验")
    @PostMapping("/face/recognize/check")
    public FaceRecognizeCheckResp faceRecognizeCheck(@Valid @RequestBody FaceRecognizeCheckReq req) {
        CommonResult<FaceRecognizeCheckResp> resp = faceRecognizeService.faceRecognizeCheck(req);
        return resp.getData();
    }

    /**
     * 人脸识别预校验
     *
     * @param req req
     * @return CommonResult<FaceRecognizeCheckResp>
     */
    @ApiOperation(value = "人脸识别预校验", notes = "人脸识别预校验")
    @PostMapping("/face/recognize/check/v2")
    public CommonResult<FaceRecognizeCheckResp> faceRecognizeCheckV2(@Valid @RequestBody FaceRecognizeCheckReq req) {
        return faceRecognizeService.faceRecognizeCheck(req);
    }

    /**
     * 查询人脸授权协议
     *
     * @return FaceAgreementGetResp
     */
    @ApiOperation(value = "查询人脸授权协议", notes = "查询人脸授权协议")
    @PostMapping("/face/recognize/agreement")
    public FaceAgreementGetResp getFaceRecognizeAgreement() {
        return faceRecognizeService.getFaceRecognizeAgreement();
    }

    /**
     * 获取人脸识别发起Url
     *
     * @param req req
     * @return FaceRecognizeUrlGetResp
     */
    @ApiOperation(value = "获取人脸识别发起Url", notes = "获取人脸识别发起Url")
    @PostMapping("/face/recognize/url")
    public FaceRecognizeUrlGetResp getFaceRecognizeUrl(@Valid @RequestBody FaceRecognizeUrlGetReq req) {
        return faceRecognizeService.getFaceRecognizeUrl(req);
    }

    /**
     * 获取人脸识别结果
     *
     * @param req req
     * @return FaceRecognizeResultResp
     */
    @ApiOperation(value = "获取人脸识别结果", notes = "获取人脸识别结果")
    @PostMapping("/face/recognize/result")
    public FaceRecognizeResultResp getFaceRecognizeResult(@Valid @RequestBody FaceRecognizeResultReq req) {
        return faceRecognizeService.getFaceRecognizeResult(req);
    }

    /**
     * 人脸识别记录
     *
     * @param req req
     * @return PageResponse<FaceRecognizeRecordListResp>
     */
    @ApiOperation(value = "人脸识别记录", notes = "人脸识别记录")
    @PostMapping("/face/recognize/record")
    public PageResponse<FaceRecognizeRecordListResp> getFaceRecognizeRecord(@Valid @RequestBody FaceRecognizeRecordListReq req) {
        return faceRecognizeMangeService.getFaceRecognizeRecord(req);
    }

    /**
     * 人脸识别照片查看
     *
     * @param req req
     * @return FaceRecognizeRecordPhotoResp
     */
    @ApiOperation(value = "人脸识别照片查看", notes = "人脸识别照片查看")
    @PostMapping("/face/recognize/record/photo")
    public FaceRecognizeRecordPhotoResp getFaceRecognizeRecordPhoto(@Valid @RequestBody FaceRecognizeRecordPhotoReq req) {
        return faceRecognizeMangeService.getFaceRecognizeRecordPhoto(req);
    }

}