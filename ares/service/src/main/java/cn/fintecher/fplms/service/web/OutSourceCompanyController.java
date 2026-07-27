package cn.fintecher.fplms.service.web;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.OutSourceCompany;
import cn.fintecher.fplms.entity.managentment.QOutSourceCompany;
import cn.fintecher.fplms.service.model.OutSourceCompanyModel;
import cn.fintecher.fplms.service.model.request.OutSourceCompanyRequest;
import cn.fintecher.fplms.service.model.response.OutSourceCompanyResponse;
import cn.fintecher.fplms.service.repository.OutSourceCompanyRepository;
import cn.fintecher.fplms.service.service.OutSourceCompanyService;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;
import java.util.stream.Collectors;

import static cn.fintecher.fplms.entity.managentment.QOutSourceCompany.outSourceCompany;

/**
 * @Author: chenyuhu
 * @Date: 2021/7/19 15:24
 * @Description:
 */
@RestController
@RequestMapping(value = "/api/outSource")
@Api(produces = "委外公司管理")
public class OutSourceCompanyController {

    private static Logger logger = LoggerFactory.getLogger(OutSourceCompanyController.class);

    @Autowired
    private OutSourceCompanyRepository outSourceCompanyRepository;

    @Autowired
    private OutSourceCompanyService outSourceCompanyService;

    @Autowired
    private ModelMapper modelMapper;

    /**
     * 外包机构管理-添加机构
     */
    @ApiOperation(value = "新增委外公司", notes = "新增委外公司")
    @PostMapping(value = "/addOutSourceCompany")
    public ResponseEntity<Void> addOutSourceCompany(@Validated @RequestBody OutSourceCompanyRequest outSourceCompanyRequest,
                                                                      @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get addOutSourceCompany: {}", outSourceCompanyRequest);
        QOutSourceCompany sourceCompany = outSourceCompany;
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(sourceCompany.archive.eq(0));
        boolean companyNameExist = outSourceCompanyRepository.exists(builder.and(sourceCompany.companyName.eq(outSourceCompanyRequest.getCompanyName())));
        if (companyNameExist) {
            throw new CjjClientException(ErrorResponseConstant.OUTSOURCE_COMPANY_NAME_IS_EXIST_CODE,
                    ErrorResponseConstant.OUTSOURCE_COMPANY_NAME_IS_EXIST_MSG);
        }
        boolean companyCode = outSourceCompanyRepository.exists(builder.and(sourceCompany.companyCode.eq(outSourceCompanyRequest.getCompanyCode())));
        if (companyCode) {
            throw new CjjClientException(ErrorResponseConstant.OUTSOURCE_COMPANY_CODE_IS_EXIST_CODE,
                    ErrorResponseConstant.OUTSOURCE_COMPANY_CODE_IS_EXIST_MSG);
        }
        outSourceCompanyService.saveOutSourceCompany(outSourceCompanyRequest, userModel);
        return ResponseEntity.ok().build();
    }

    /**
     * 编辑
     */
    @ApiOperation(value = "编辑委外公司", notes = "编辑委外公司")
    @PostMapping(value = "/updateOutSourceCompany")
    public ResponseEntity<Void> updateOutSourceCompany(@RequestBody OutSourceCompanyRequest outSourceCompanyRequest,
                                                                         @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get updateOutSourceCompany: {}", outSourceCompanyRequest);
        //更新委外公司信息
        outSourceCompanyService.updatedOutSourceCompany(outSourceCompanyRequest,userModel);
        return ResponseEntity.ok().build();
        }

    /**
     * 查询外包机构管理
     */
    @ApiOperation(value = "查询委外公司", notes = "查询委外公司")
    @GetMapping(value = "/getAllOutCompany")
    public Page<OutSourceCompanyModel> getAllOutOrgInfo(OutSourceCompanyRequest outSourceCompanyRequest,
                                                                   Pageable pageable,
                                                                   @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get getAllOutCompany: {}", outSourceCompanyRequest);
        BooleanBuilder builder = outSourceCompanyRequest.generateQueryBuilder();
        Sort sort  =new Sort(Sort.Direction.DESC,"updatedAt");
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        Page<OutSourceCompany> companies = outSourceCompanyRepository.findAll(builder, pageable);
        // 列表数据
        List<OutSourceCompany> outSourceCompanyList = companies.getContent();
        if (CollectionUtils.isEmpty(outSourceCompanyList)) {
            return Page.empty();
        }
        // 数据转化
        List<OutSourceCompanyModel> outSourceCompanyModelList = outSourceCompanyList.stream().map(outSourceCompany -> {
            OutSourceCompanyModel outSourceCompanyModel = modelMapper.map(outSourceCompany, OutSourceCompanyModel.class);
            // 历史逻辑
            if (outSourceCompanyModel.getUpdatedId() == null) {
                outSourceCompanyModel.setUpdatedAt(null);
            }
            // 脱敏
            outSourceCompanyModel.setContactPhone(PrivacyUtil.encryptMobile(outSourceCompanyModel.getContactPhone()));
            return outSourceCompanyModel;
        }).collect(Collectors.toList());
        return new PageImpl<>(outSourceCompanyModelList, companies.getPageable(), companies.getTotalElements());
    }

    /**
     * 查询外包机构管理
     */
    @ApiOperation(value = "删除公司", notes = "删除公司")
    @GetMapping(value = "/deleteCompany")
    public ResponseEntity<Void> deleteCompany(OutSourceCompanyRequest outSourceCompanyRequest,
                                        @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get deleteCompany: {}", outSourceCompanyRequest);
        outSourceCompanyService.deleteCompany(outSourceCompanyRequest,userModel);
        return ResponseEntity.ok().body(null);
    }

    /**
     * 查询外包机构管理
     */
    @ApiOperation(value = "查看公司详情", notes = "查看公司详情")
    @GetMapping(value = "/viewCompanyDetail")
    public ResponseEntity<OutSourceCompanyResponse> viewCompanyDetail(@RequestParam("id") Long id) {
        logger.debug("REST request to get viewCompanyDetail: {}", id);
        OutSourceCompany outSourceCompany = outSourceCompanyService.viewCompanyDetail(id);
        OutSourceCompanyResponse outSourceCompanyResponse = outSourceCompanyService.getDeptList(outSourceCompany);
        return ResponseEntity.ok().body(outSourceCompanyResponse);
    }

    /**
     * 查询委外公司-批次手别
     */
    @ApiOperation(value = "查询委外公司-批次手别-", notes = "查询委外公司-批次手别")
    @GetMapping(value = "/sourceCompanies")
    public ResponseEntity<Page<OutSourceCompany>> getSourceCompanies(OutSourceCompanyRequest outSourceCompanyRequest,
                                                                     Pageable pageable) {
        logger.debug("REST request to get getSourceCompanies: {}", outSourceCompanyRequest);
        Page<OutSourceCompany> result = outSourceCompanyService.getSourceCompanies(outSourceCompanyRequest, pageable);
        return ResponseEntity.ok().body(result);
    }

}
