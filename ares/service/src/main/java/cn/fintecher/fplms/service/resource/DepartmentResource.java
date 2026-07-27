package cn.fintecher.fplms.service.resource;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.DepartmentModel;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author
 */
@Service("departmentResource")
public class DepartmentResource {

    @Autowired
    private DepartmentRepository departmentRepository;

    public DepartmentModel getDepartmentById(@RequestParam Long id) {
        Department department = departmentRepository.findById(id).orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "组织机构不存在"));
        DepartmentModel departmentModel = new DepartmentModel();
        BeanUtils.copyProperties(department, departmentModel);
        return departmentModel;
    }
}
