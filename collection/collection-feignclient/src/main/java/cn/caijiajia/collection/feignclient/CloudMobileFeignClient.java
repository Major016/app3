package cn.caijiajia.collection.feignclient;

import cn.caijiajia.collection.common.req.CloudMobileQueryPhoneReq;
import cn.caijiajia.collection.common.req.CloudMobileQueryUserNameReq;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Date;

/**
 * The interface Cloud mobile feign client.
 */
@FeignClient(value = "collection", path = "/collection")
public interface CloudMobileFeignClient {

    /**
     * Gets phone by uid sha 256.
     *
     * @param cloudMobileQueryPhoneReq the cloud mobile query phone req
     * @return the phone by uid sha 256
     */
    @PostMapping("/cloudMobile/getPhoneByUidSha256")
    public String getPhoneByUidSha256(@Validated @RequestBody CloudMobileQueryPhoneReq cloudMobileQueryPhoneReq);


    /**
     * Gets user name by cloud account.
     *
     * @param req the req
     * @return the user name by cloud account
     */
    @PostMapping("/cloudMobile/getUserNameByCloudAccount")
    public String getUserNameByCloudAccount(@RequestBody CloudMobileQueryUserNameReq req);

}
