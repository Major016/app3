package cn.caijiajia.aresplus.controller.outsource;

import cn.caijiajia.aresplus.application.service.outsource.OutSourceCompanyService;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.outsource.OutSourceCompanyCodeReq;
import cn.caijiajia.aresplus.dto.req.outsource.OutSourceCompanyIdReq;
import cn.caijiajia.aresplus.dto.req.outsource.OutSourceCompanyListRequest;
import cn.caijiajia.aresplus.dto.req.outsource.OutSourceCompanyRequest;
import cn.caijiajia.aresplus.dto.resp.outsource.OutSourceCompanyIdResp;
import cn.caijiajia.aresplus.dto.resp.outsource.OutSourceCompanyResponse;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 公司信息
 *
 * @author shijianpeng
 */
@RestController
@RequestMapping("/api/outsource/company")
public class OutSourceCompanyController {
    @Resource
    private OutSourceCompanyService outSourceCompanyService;

    /**
     * 公司信息
     *
     * @param req req
     * @return OutSourceCompanyResponse
     */
    @GetMapping("/get")
    public OutSourceCompanyResponse getCompany(OutSourceCompanyRequest req) {
        return outSourceCompanyService.getCompany(req);
    }

    /**
     * 根据公司Id，获取公司Code
     *
     * @param req req
     * @return List<String>
     */
    @PostMapping("/code/get")
    public List<String> getCompanyCode(@RequestBody OutSourceCompanyCodeReq req) {
        return outSourceCompanyService.getCompanyCode(req);
    }

    /**
     * 公司列表
     *
     * @param req req
     * @return OutSourceCompanyResponse
     */
    @PostMapping("/list")
    public PageResponse<OutSourceCompanyResponse> getCompanyList(@Valid @RequestBody OutSourceCompanyListRequest req) {
        return outSourceCompanyService.getCompanyList(req);
    }

    /**
     * 根据机构Id，获取公司Id
     *
     * @param deptIdList 机构Id
     * @return List<Long>
     * @see OutSourceCompanyController#getCompanyIdByDeptIdList(OutSourceCompanyIdReq)
     */
    @Deprecated
    @GetMapping("/companyId/get")
    public List<Long> getCompanyIdByDeptIdList(@RequestParam("deptIdList") List<Long> deptIdList) {
        return outSourceCompanyService.getCompanyIdByDeptIdList(deptIdList);
    }

    /**
     * 根据机构Id，获取公司Id
     *
     * @param req req
     * @return List<Long>
     */
    @PostMapping("/companyId/get")
    public OutSourceCompanyIdResp getCompanyIdByDeptIdList(@Valid @RequestBody OutSourceCompanyIdReq req) {
        OutSourceCompanyIdResp resp = new OutSourceCompanyIdResp();
        List<Long> companyIdList = outSourceCompanyService.getCompanyIdByDeptIdList(req.getDeptIdList());
        resp.setCompanyIdList(companyIdList);
        return resp;
    }

    /**
     * 根据公司Id，获取机构Id
     *
     * @param companyId 公司Id
     * @return List<Long>
     */
    @GetMapping("/deptId/get")
    public List<Long> getDeptIdByCompanyId(@RequestParam("companyId") Long companyId) {
        return outSourceCompanyService.getDeptIdByCompanyId(companyId);
    }

}
