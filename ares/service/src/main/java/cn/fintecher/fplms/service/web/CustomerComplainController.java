package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CustomerComplain;
import cn.fintecher.fplms.entity.domain.CustomerComplainHistory;
import cn.fintecher.fplms.entity.domain.QCustomerComplainHistory;
import cn.fintecher.fplms.service.model.request.ComplainCompanyNameRequest;
import cn.fintecher.fplms.service.model.request.ComplainUserNameRequest;
import cn.fintecher.fplms.service.model.request.CustomerComplainListRequest;
import cn.fintecher.fplms.service.model.request.CustomerComplainRequest;
import cn.fintecher.fplms.service.model.response.ComplainCompanyNameResponse;
import cn.fintecher.fplms.service.model.response.ComplainUserNameResponse;
import cn.fintecher.fplms.service.model.response.CustomerComplainResponse;
import cn.fintecher.fplms.service.repository.CustomerComplainHistoryRepository;
import cn.fintecher.fplms.service.repository.CustomerComplainRepository;
import cn.fintecher.fplms.service.service.CustomerComplainService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.IterableUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

@RestController
@RequestMapping("/api/customerComplain")
@Api(value = "客诉管理")
public class CustomerComplainController {
    @Autowired
    private CustomerComplainService customerComplainService;
    @Autowired
    private CustomerComplainHistoryRepository customerComplainHistoryRepository;
    @Autowired
    private CustomerComplainRepository customerComplainRepository;

    @ApiOperation(value = "登记客诉-保存", notes = "登记客诉-保存")
    @PostMapping(value = "/saveComplain")
    public ResponseEntity<Void> saveComplain(@RequestBody CustomerComplainRequest request, @ApiIgnore @CurrentOperator UserModel userModel){
        customerComplainService.saveComplain(request,userModel);
        return ResponseEntity.ok().build();
    }

    @ApiOperation(value = "根据客户号查询客户姓名", notes = "根据客户号查询客户姓名")
    @GetMapping(value = "/getCustNameById")
    public ResponseEntity<String> getCustNameById(@RequestParam String custNo){
        String custName = customerComplainService.getCustNameById(custNo);
        return ResponseEntity.ok().body(custName);
    }

    @ApiOperation(value = "查询客诉信息（编辑）", notes = "查询客诉信息（编辑）")
    @GetMapping(value = "/getCustomerComplainById")
    public ResponseEntity<CustomerComplainResponse> getCustomerComplainById(Long id, @ApiIgnore @CurrentOperator UserModel userModel){
        CustomerComplain one = customerComplainRepository.getOne(id);
        CustomerComplainResponse response = new CustomerComplainResponse();
        BeanUtils.copyProperties(one,response);
        return ResponseEntity.ok().body(response);
    }

    @ApiOperation(value = "查询历史跟进纪录", notes = "查询历史跟进纪录")
    @GetMapping(value = "/getComplainHistoryList")
    public ResponseEntity<List<CustomerComplainHistory>> getComplainHistoryList(Long id, @ApiIgnore @CurrentOperator UserModel userModel){
        Iterable<CustomerComplainHistory> all = customerComplainHistoryRepository.findAll(QCustomerComplainHistory.customerComplainHistory.customerComplainId.eq(id));
        return ResponseEntity.ok().body(IterableUtils.toList(all));
    }

    @ApiOperation(value = "查询客诉列表", notes = "查询客诉列表")
    @GetMapping(value = "/getCustomerComplainList")
    public ResponseEntity<Page<CustomerComplainResponse>> getCustomerComplainList(@ModelAttribute CustomerComplainListRequest request, Pageable pageable, @ApiIgnore @CurrentOperator UserModel userModel){
        Page<CustomerComplainResponse> customerComplainList = customerComplainService.getCustomerComplainList(request, pageable);
        return ResponseEntity.ok().body(customerComplainList);
    }

    @ApiOperation(value = "查询投诉人员列表", notes = "查询投诉人员列表")
    @GetMapping(value = "/getComplainUserNameList")
    public ResponseEntity<Page<ComplainUserNameResponse>> getComplainUserNameList(@ModelAttribute ComplainUserNameRequest request,Pageable pageable, @ApiIgnore @CurrentOperator UserModel userModel){
        Page<ComplainUserNameResponse> complainNameList = customerComplainService.getComplainUserNameList(request, pageable);
        return ResponseEntity.ok().body(complainNameList);
    }

    @ApiOperation(value = "查询投诉外包公司列表", notes = "查询投诉外包公司列表")
    @GetMapping(value = "/getComplainCompanyNameList")
    public ResponseEntity<Page<ComplainCompanyNameResponse>> getComplainCompanyNameList(@ModelAttribute ComplainCompanyNameRequest request, Pageable pageable , @ApiIgnore @CurrentOperator UserModel userModel){
        Page<ComplainCompanyNameResponse> complainCompanyNameList = customerComplainService.getComplainCompanyNameList(request, pageable);
        return ResponseEntity.ok().body(complainCompanyNameList);
    }

}
