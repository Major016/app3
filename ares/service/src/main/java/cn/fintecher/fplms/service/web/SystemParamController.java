package cn.fintecher.fplms.service.web;


import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.OperatorUtil;
import cn.fintecher.fplms.entity.managentment.QSystemParam;
import cn.fintecher.fplms.entity.managentment.SystemParam;
import cn.fintecher.fplms.service.model.request.ModifySystemParamRequest;
import cn.fintecher.fplms.service.model.request.SearchSystemParamRequestBase;
import cn.fintecher.fplms.service.model.response.SystemParamResponse;
import cn.fintecher.fplms.service.repository.SystemParamRepository;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Date;
import java.util.Objects;

/**
 * @Author: SunHao
 * @Description: 系统参数管理
 * @Date: 2018/9/5.
 */

@RestController
@RequestMapping("api/systemParamController")
@Api(value = "系统参数管理")

public class SystemParamController {
    private final Logger logger = LoggerFactory.getLogger(SystemParamController.class);
    @Autowired
    private SystemParamRepository systemParamRepository;
    @Autowired
    private ModelMapper modelMapper;

    @ApiOperation(value = "修改系统参数", notes = "修改系统参数")
    @PostMapping(value = "/modifySystemParam")
    public ResponseEntity<Void> modifySystemParam(@Valid @RequestBody ModifySystemParamRequest request, @ApiIgnore @CurrentOperator UserModel userModel
    ) {
        SystemParam systemParam = new SystemParam();
        if (Objects.nonNull(request.getId())) {
            logger.debug("REST request to modify system param: {}", request);
            systemParam = systemParamRepository.findById(request.getId())
                    .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.SYSTEM_PARAM_IS_NOT_EXIST_CODE,
                            ErrorResponseConstant.SYSTEM_PARAM_IS_NOT_EXIST_MSG));
        } else {
            logger.debug("REST request to save system param: {}", request);
        }
        BeanUtils.copyProperties(request, systemParam);
        systemParam.setUpdateUserId(userModel.getUserId());
        systemParam.setUpdateRealName(userModel.getRealName());
        if(OperatorUtil.isAdministrator(userModel)){
            systemParam.setCompanyCode(null);
        }else {
            systemParam.setCompanyCode(userModel.getCompanyCode());
        }
        systemParam.setUpdateTime(new Date());
        systemParamRepository.save(systemParam);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "系统参数查询", notes = "系统参数查询")
    @GetMapping("/getSystemParams")
    public ResponseEntity<Page<SystemParamResponse>> getSystemParams(@ApiIgnore Pageable pageable, SearchSystemParamRequestBase request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to query system param: {}", request);
        BooleanBuilder booleanBuilder = request.generateQueryBuilder();
        if(!OperatorUtil.isAdministrator(userModel) && StringUtils.isNotEmpty(userModel.getCompanyCode())){
            booleanBuilder.and(QSystemParam.systemParam.companyCode.eq(userModel.getCompanyCode()));
        }
        Page<SystemParam> paramRepositoryAll = systemParamRepository.findAll(booleanBuilder, pageable);
        Page<SystemParamResponse> list = paramRepositoryAll.map(((SystemParam systemParam) -> modelMapper.map(systemParam, SystemParamResponse.class)));

        return ResponseEntity.ok().body(list);
    }

    @ApiOperation(value = "系统参数查询", notes = "系统参数查询")
    @GetMapping("/getSystemParamByParamCode")
    public String getSystemParamByParamCode(@RequestParam String  paramCode) {
        logger.debug("REST request to query system param: {}", paramCode);
        return systemParamRepository.getSystemParamByParamCode(paramCode);

    }
}
