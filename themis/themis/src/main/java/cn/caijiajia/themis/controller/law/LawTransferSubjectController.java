package cn.caijiajia.themis.controller.law;

import cn.caijiajia.themis.application.service.general.TransferSubjectService;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.vo.system.DictVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 法诉债权主体
 *
 * @author shijianpeng
 */
@Api(value = "法诉债权主体")
@Slf4j
@RestController
@RequestMapping("/law/transfer/subject")
public class LawTransferSubjectController {
    @Resource
    private TransferSubjectService transferSubjectService;

    @ApiOperation(value = "获取法诉债权主体", notes = "获取法诉债权主体")
    @GetMapping("/list")
    public CommonResp<List<DictVO>> getTransferSubject() {
        return CommonResp.ok(transferSubjectService.getTransferSubject());
    }

}
