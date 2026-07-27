package cn.fintecher.fplms.service.feign;

import cn.fintecher.fplms.common.model.request.GeneralQueryImgInfo;
import cn.fintecher.fplms.common.model.request.UpdateImgStatusReq;
import cn.fintecher.fplms.common.model.response.QueryImageInfoResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.List;

@FeignClient(name = "imagedata", path = "imagedata")
public interface ImagedataFeignClient {

    @RequestMapping(value = "/generalQueryImageInfo",method = RequestMethod.POST)
    List<QueryImageInfoResp> generalQueryImgInfo(@RequestBody GeneralQueryImgInfo req);

    @RequestMapping(value = "/updateImgStatus",method = RequestMethod.POST)
    void updateImgStatus(@RequestBody UpdateImgStatusReq req);

}
