package cn.caijiajia.aresplus.application.listener.event.impl.negotiate;

import cn.caijiajia.aresplus.application.listener.event.AbstractEventBusListener;
import cn.caijiajia.aresplus.application.service.notary.NotaryService;
import cn.caijiajia.collectionbase.enums.DepartmentType;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.model.event.NotaryApplyEvent;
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
 * 协商还款赋强公证申请事件
 */
@Component
@Slf4j
public class NegotiateRepaymentNotaryApplyListener extends AbstractEventBusListener {

    @Autowired
    private NotaryService notaryService;

    @Autowired
    private PlcUserMapper plcUserMapper;

    @Autowired
    private PlcDepartmentMapper plcDepartmentMapper;

    /**
     * 处理公证申请事件的执行方法。
     *
     * @param event 公证申请事件，包含申请的详细信息。
     *              该参数用于传递公证申请的相关数据，以便于方法内部根据这些数据执行相应的处理逻辑。
     *
     *              注意：此方法不返回任何值，即没有返回值。
     */
    @Subscribe
    @AllowConcurrentEvents
    public void execute(NotaryApplyEvent event) {
        log.info("协商还款赋强公证申请事件开始，negotiateNo：{}，userId：{} ，bizSerialNo：{}", event.getNegotiateNo(), event.getUserId(), event.getBizSerialNo());
        PlcUser user = plcUserMapper.findByPrimaryKey(event.getUserId());
        UserModel userModel = new UserModel();
        userModel.setUserId(event.getUserId());
        userModel.setUid(user.getUserUid());
        userModel.setDeptId(user.getDeptId());
        Department department = plcDepartmentMapper.findByPrimaryKey(user.getDeptId());
        userModel.setDepartmentType(DepartmentType.valueOf(department.getDeptType()));
        notaryService.apply(event, userModel);
        log.info("协商还款赋强公证申请事件结束，NegotiateNo：{} userModel：{}", event.getNegotiateNo(), userModel);
    }

}
