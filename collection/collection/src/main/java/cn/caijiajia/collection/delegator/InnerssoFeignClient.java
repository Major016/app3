//package cn.caijiajia.collection.delegator;
//
//import com.alibaba.fastjson.JSONObject;
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.Map;
//
//@FeignClient(value  = "innersso",path = "/innersso",qualifier = "innerssoFeignV1")
//public interface InnerssoFeignClient {
//
//    @GetMapping("/api/info")
//    JSONObject userInfo(@RequestHeader Map<String,String> header);
//}
