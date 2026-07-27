package cn.fintecher.fplms.service.feign;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "idaas", path = "/idaas")
@Service
public interface IdaasFeignClient {
    /**
     * 获取所有员工 新接口
     */
    @GetMapping("/migration-innersso/vo-api/all-employees")
    String getAllStaffInfoV2();

    /**
     * 获取所有部门
     */
    @GetMapping("/migration-innersso/vo-api/orgs")
    String getAllDept();
}