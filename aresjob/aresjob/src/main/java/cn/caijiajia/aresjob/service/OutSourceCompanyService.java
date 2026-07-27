package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcOutSourceCompany;
import cn.caijiajia.aresjob.ares.mapper.PlcOutSourceCompanyMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 委外公司
 *
 * @Author: chenyuhu
 * @Date: 2021/7/19 16:00
 * @Description:
 */
@Service
public class OutSourceCompanyService {


    @Autowired
    private PlcOutSourceCompanyMapper plcOutSourceCompanyMapper;

    /**
     * 根据id查询公司
     *
     * @param id
     * @return
     */
    public PlcOutSourceCompany viewCompanyDetail(Long id) {
        return plcOutSourceCompanyMapper.selectByPrimaryKey(id);
    }


}
