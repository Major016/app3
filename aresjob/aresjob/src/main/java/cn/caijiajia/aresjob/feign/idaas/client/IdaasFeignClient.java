package cn.caijiajia.aresjob.feign.idaas.client;


import cn.caijiajia.aresjob.feign.idaas.vo.DeptInfo;
import cn.caijiajia.aresjob.feign.idaas.vo.StaffInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * IdaasFeignClient
 *
 * @author shijianpeng
 */
@FeignClient(name = "idaas", path = "/idaas")
@Service
public interface IdaasFeignClient {
    /**
     * 获取所有员工
     *
     * @return List<StaffInfo>
     */
    @GetMapping("/migration-innersso/vo-api/all-employees")
    List<StaffInfo> getAllStaffInfo();

    /**
     * 获取所有部门
     */
    @GetMapping("/migration-innersso/vo-api/orgs")
    List<DeptInfo> getAllDept();
}