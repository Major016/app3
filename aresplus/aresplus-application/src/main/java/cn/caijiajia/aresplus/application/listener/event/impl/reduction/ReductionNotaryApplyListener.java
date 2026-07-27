package cn.caijiajia.aresplus.application.listener.event.impl.reduction;

import cn.caijiajia.aresplus.application.listener.event.AbstractEventBusListener;
import cn.caijiajia.aresplus.application.service.notary.NotaryService;
import cn.caijiajia.collectionbase.enums.DepartmentType;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.model.event.ReductionNotaryApplyEvent;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcDepartmentMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.Department;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import com.google.common.eventbus.AllowConcurrentEvents;
import com.google.common.eventbus.Subscribe;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 减免申请赋强公证申请事件
 */
@Component
@Slf4j
public class ReductionNotaryApplyListener extends AbstractEventBusListener {
    @Autowired
    private NotaryService notaryService;

    @Autowired
    private PlcUserMapper plcUserMapper;

    @Autowired
    private PlcDepartmentMapper plcDepartmentMapper;

    /**
     * 处理减压公证申请事件的执行方法。
     *
     * @param event 代表一个减压公证申请事件的对象。此参数用于传递事件的详细信息，包括申请人、申请内容等。
     *              通过分析和处理这些信息，方法将执行相应的业务逻辑。
     */
    @Subscribe
    @AllowConcurrentEvents
    public void execute(ReductionNotaryApplyEvent event) {
        log.info("减免申请赋强公证申请事件开始，reductionNo：{}，userId：{} ，bizSerialNo：{}", event.getReductionNo(), event.getUserId(), event.getBizSerialNo());
        PlcUser user = plcUserMapper.findByPrimaryKey(event.getUserId());
        UserModel userModel = new UserModel();
        userModel.setUserId(event.getUserId());
        userModel.setUid(user.getUserUid());
        userModel.setDeptId(user.getDeptId());
        Department department = plcDepartmentMapper.findByPrimaryKey(user.getDeptId());
        userModel.setDepartmentType(DepartmentType.valueOf(department.getDeptType()));
        notaryService.reductionApply(event, userModel);
        log.info("减免申请赋强公证申请事件结束，reductionNo：{} userModel：{}", event.getReductionNo(), userModel);
    }
}
