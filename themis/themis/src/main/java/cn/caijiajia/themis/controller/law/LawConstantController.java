package cn.caijiajia.themis.controller.law;

import cn.caijiajia.themis.application.service.law.LawCourtInfoService;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.PageResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * The type Law constant controller.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/25
 */
@Slf4j
@RestController
@RequestMapping("/constant")
@Api(value = "常量查询")
public class LawConstantController {
    @Resource
    private LawCourtInfoService lawCourtInfoService;

    /**
     * Query repay apply my common resp.
     *
     * @param courtName the court name
     * @param pageNum   the page num
     * @param pageSize  the page size
     * @return the common resp
     */
    @GetMapping("/court")
    @ApiOperation(value = "法院查询", notes = "法院查询")
    public CommonResp<PageResp<String>> queryRepayApplyMy(@RequestParam(value = "courtName",required = false)String courtName, @RequestParam("pageNum") int pageNum, @RequestParam("pageSize") int pageSize){
        return CommonResp.ok(lawCourtInfoService.queryLawCourtNamePage(courtName, pageNum, pageSize));
    }
}
