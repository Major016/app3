package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.entity.managentment.OutSourceCompany;
import lombok.Data;

import java.util.List;

@Data
public class OutSourceCompanyResponse extends OutSourceCompany {

    private List<List<Long>> deptIdList;

}
