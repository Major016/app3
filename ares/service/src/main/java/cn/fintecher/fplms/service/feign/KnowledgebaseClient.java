package cn.fintecher.fplms.service.feign;

import feign.Response;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "knowledgebase", path = "/knowledgebase")
public interface KnowledgebaseClient {

    @GetMapping(value = "/record-list/record-play/{bizSerial}")
    Response recordPlay(@RequestParam("bizSerial") String bizSerial);

}