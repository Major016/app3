package cn.fintecher.fplms.service.web;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.entity.managentment.Company;
import cn.fintecher.fplms.entity.managentment.QCompany;
import cn.fintecher.fplms.service.model.request.CompanyRequest;
import cn.fintecher.fplms.service.model.request.ModifyCompanyRequest;
import cn.fintecher.fplms.service.model.response.CompanyResponse;
import cn.fintecher.fplms.service.repository.CompanyRepository;
import cn.fintecher.fplms.service.service.CompanyService;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.lang.reflect.Type;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @Author: qijigui
 * @Date: 2018-09-03 11:11
 * @Description:
 */

@RestController
@RequestMapping("/api/companyController")
@Api(value = "公司信息管理")
public class CompanyController {

    private static Logger logger = LoggerFactory.getLogger(CompanyController.class);

    @Autowired
    CompanyRepository companyRepository;
    @Autowired
    CompanyService companyService;
    @Autowired
    ModelMapper modelMapper;

    @ApiOperation(value = "创建公司", notes = "创建公司")
    @PostMapping(value = "/createCompany")
    public ResponseEntity<Void> createCompany(@Valid @RequestBody CompanyRequest companyRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to create company : {}", companyRequest);
        boolean exists = companyRepository.exists(QCompany.company.companyName.eq(StringUtils.trim(companyRequest.getCompanyName())));
        if (exists) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "公司名称已存在");
        }
        Company company = new Company();
        MyBeanUtils.copyProperties(companyRequest, company);
        //获取公司code码
        company.setCompanyCode(companyService.getCompanyCode());
        company.setTimeCreated(new Date());
        company.setOperatorRealName(userModel.getRealName());
        company.setOperatorId(userModel.getUserId());
        companyService.createCompany(company, userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "修改公司", notes = "修改公司")
    @PostMapping(value = "/modify")
    public ResponseEntity<Void> modify(@Valid @RequestBody ModifyCompanyRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to modify company : {}", request);
        Company company = companyRepository.findById(request.getId()).orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "公司不存在"));
        MyBeanUtils.copyProperties(request, company);
        company.setOperatorRealName(userModel.getRealName());
        company.setOperatorId(userModel.getUserId());
        company.setTimeCreated(new Date());
        companyRepository.save(company);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "获取所有公司-不分页展示", notes = "获取所有公司-不分页展示")
    @GetMapping("/findAllCompany")
    public ResponseEntity<List<CompanyResponse>> findAllCompany(@RequestParam(required = false) String companyName, Pageable pageable) {
        logger.debug("REST request to find all company {}", companyName);
        QCompany qCompany = QCompany.company;
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (StringUtils.isNotBlank(companyName)) {
            booleanBuilder.and(qCompany.companyName.contains(companyName));
        }
        Iterable<Company> companyRepositoryAll = companyRepository.findAll(booleanBuilder, pageable);
        Type listType = new TypeToken<List<CompanyResponse>>() {
        }.getType();
        List<CompanyResponse> list = modelMapper.map(Lists.newArrayList(companyRepositoryAll), listType);
        return Optional.ofNullable(list).map(result -> new ResponseEntity<>(result, HttpStatus.OK)).orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @ApiOperation(value = "获取所有公司-分页展示", notes = "获取所有公司-分页展示")
    @GetMapping("/queryAllCompanyPage")
    public ResponseEntity<Page<CompanyResponse>> queryAllCompanyPage(@RequestParam(required = false) String companyName, Pageable pageable) {
        logger.debug("REST request to find all company {}", companyName);
        QCompany qCompany = QCompany.company;
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (StringUtils.isNotBlank(companyName)) {
            booleanBuilder.and(qCompany.companyName.contains(companyName));
        }
        Page<Company> companyRepositoryAll = companyRepository.findAll(booleanBuilder, pageable);
        Type listType = new TypeToken<List<CompanyResponse>>() {
        }.getType();
        List<CompanyResponse> list = modelMapper.map(Lists.newArrayList(companyRepositoryAll), listType);
        Page<CompanyResponse> result = new PageImpl<>(list, companyRepositoryAll.getPageable(), companyRepositoryAll.getTotalElements());
        return ResponseEntity.ok().body(result);
    }
}

