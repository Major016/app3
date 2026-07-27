package cn.fintecher.fplms.service.resource;

import cn.fintecher.fplms.entity.managentment.Company;
import cn.fintecher.fplms.service.repository.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author: qijigui
 * @CreateDate: 2018/11/27 11:11
 * @Description:
 */
@Service("companyResource")
public class CompanyResource {

    @Autowired
    CompanyRepository companyRepository;

    public List<String> getAllCompanyCode() {
        List<Company> companyList = companyRepository.findAll();
        return companyList.stream().map(e -> e.getCompanyCode()).collect(Collectors.toList());
    }

}
