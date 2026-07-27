package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.aspect.ApiShield;
import cn.caijiajia.collection.bo.outsourcing.KlColRecordReq;
import cn.caijiajia.collection.bo.outsourcing.ZytColRecordReq;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.form.CommonResult;
import cn.caijiajia.collection.service.OutsourcingCollectionService;
import cn.caijiajia.collection.service.avaya.AvayaFileProcessService;
import cn.caijiajia.collection.util.rsa.RSAUtils;
import cn.caijiajia.framework.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.Map;

/**
 * 用于接收avaya的回调文件
 * Created by xxx on 2016/12/26.
 */
@RestController
@RequestMapping(value = "/outsourcing")
@Api(description = "接收催收外包回调接口")
public class OutsourcingColController {

    private Logger logger = LoggerFactory.getLogger(OutsourcingColController.class);

    @Value("${kl.public.key}")
    private String publicKey;

    @Autowired
    private AvayaFileProcessService avayaFileProcessService;

    @Autowired
    private OutsourcingCollectionService outsourcingCollectionService;


    /**
     *
     * @author changyong
     * @date 2019/5/7 | 7:41 PM
     *
     * @Description:
     * 接收资易通催记数据
     * @param: 
     * @return: 
     */
    @ApiOperation(value = "接收资易通催记回调", notes = "接收资易通催记回调", httpMethod = "POST")
    @RequestMapping(value = "/zyt", method = RequestMethod.POST)
    public Object resultFile(@RequestBody ZytColRecordReq zytColRecordReq) throws Exception {
        outsourcingCollectionService.saveOutsourcingCollectionRecords(zytColRecordReq);
        return new CommonResult("0", "success");
    }

    @ApiOperation(value = "获取上传文件接口", notes = "获取腾讯上传文件接口", httpMethod = "GET")
    @RequestMapping(value = "/file", method = RequestMethod.GET)
    public void getFile(String filePath, HttpServletResponse response) throws Exception {
        outsourcingCollectionService.getFileInfoByS3(filePath, response);
    }

    /**
     * 接收鲲鲤（即云电猫）记数据
     *
     * @param json
     * @return Object
     */
    @ApiShield(key = "KL_REALTIME_COLLECTION_PUSH_BUCKET")
    @ApiOperation(value = "接收鲲鲤实时带标签催记数据回调", notes = "接收鲲鲤实时带标签催记数据回调", httpMethod = "POST")
    @RequestMapping(value = "/kl/collection/push", method = RequestMethod.POST)
    public Object receiveKLCollectionRecords(@RequestBody String json) {
        Map<String, String> params = JSON.parseObject(json, Map.class);
        if (!RSAUtils.checkSignature(params, publicKey)) {
            return new CommonResult(false, ErrorResponseConstants.VERIFY_XML_ERROR_CODE, ErrorResponseConstants.VERIFY_XML_ERROR_MESSAGE);
        }
        KlColRecordReq klColRecordReq = JSON.parseObject(params.get("bizData"), KlColRecordReq.class);
        CommonResult result;
        try {
            result = outsourcingCollectionService.saveKlCollectionRecords(klColRecordReq);
        } catch (Exception e) {
            return new CommonResult(false, 500, e.getMessage());
        }
        return result;
    }

}
