package cn.caijiajia.themis.application.service.workOrder;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.CallServiceType;
import cn.caijiajia.aresplus.dto.enums.WorkOrderType;
import cn.caijiajia.aresplus.dto.req.CallRecordFileReq;
import cn.caijiajia.aresplus.dto.req.user.CurrentUserReq;
import cn.caijiajia.aresplus.dto.req.workOrder.TransferUserQueryReq;
import cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderEnumReq;
import cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderTransferReq;
import cn.caijiajia.aresplus.dto.resp.CommonDownLoadResp;
import cn.caijiajia.aresplus.dto.resp.workOrder.TransferUserQueryResp;
import cn.caijiajia.aresplus.dto.resp.workOrder.WorkOrderEnumResp;
import cn.caijiajia.aresplus.dto.resp.workOrder.WorkOrderQueryWorkOrderResp;
import cn.caijiajia.aresplus.dto.vo.workOrder.CertificateVO;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.converter.system.SysUserConverter;
import cn.caijiajia.themis.application.converter.workOrder.WorkOrderConverter;
import cn.caijiajia.themis.application.manager.system.SysRoleDataAuthManger;
import cn.caijiajia.themis.application.service.system.context.IpContext;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.workOrder.*;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.vo.workOrder.WorkOrderDetailVO;
import cn.caijiajia.themis.dto.vo.workOrder.WorkOrderHandleRecordVO;
import cn.caijiajia.themis.dto.vo.workOrder.WorkOrderListVO;
import cn.caijiajia.themis.dto.vo.workOrder.WorkOrderSensitiveDetailVO;
import cn.caijiajia.themis.infrastructure.config.Configs;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 工单
 *
 * @author shijianpeng
 */
@Service
@Slf4j
public class WorkOrderService {
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;
    @Resource
    private WorkOrderConverter workOrderConverter;
    @Resource
    private SysUserConverter sysUserConverter;
    @Resource
    private SysRoleDataAuthManger sysRoleDataAuthManger;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;
    @Resource
    private Configs configs;
    @Resource
    private OssService ossService;
    @Value("${ares.collection.record.file.bucketName}")
    private String recordBucketName;
    @Value("${ares.oss.bucketName}")
    private String workPhoneBucketName;

    /**
     * 工单列表
     *
     * @param req req
     * @return PageResp<WorkOrderListVO>
     */
    public PageResp<WorkOrderListVO> queryWorkOrderList(WorkOrderListReq req) {
        // 转化请求
        cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderListReq workOrderListReq = workOrderConverter.toWorkOrderListReq(req);
        // 仅查询催收转办，投诉处理，投诉材料上传工单
        ArrayList<String> list = Lists.newArrayList(WorkOrderType.COLLECTION_TRANSFER.name(), WorkOrderType.COMPLAINT_DEAL.name(), WorkOrderType.COMPLAINT_FILE_UPLOAD.name());
        // 判断orderType是否存在
        if (StringUtils.isEmpty(req.getOrderType()) || !list.contains(req.getOrderType())) {
            workOrderListReq.setOrderTypes(list);
            workOrderListReq.setOrderType(null);
        }
        // 是否需要工单详情
        workOrderListReq.setIsNeedDetail(Boolean.FALSE);
        // 设置登陆信息
        CurrentUserReq currentUserReq = this.getCurrentUserReq();
        workOrderListReq.setCurrentUserReq(currentUserReq);
        // 查询
        PageResponse<cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderListVO> resp = aresPlusFeignClient.queryWorkOrderList(workOrderListReq);
        if (resp == null || CollectionUtils.isEmpty(resp.getContent())) {
            // 返回空
            return PageResp.empty();
        }
        // 转化输入
        List<WorkOrderListVO> workOrderListVOList = resp.getContent().stream().map(data ->{
            WorkOrderListVO workOrderListVO = workOrderConverter.voToWorkOrderListVO(data);
            workOrderListVO.setView(data.isView());
            return workOrderListVO;
        }).collect(Collectors.toList());
        // 返回
        return PageResp.of(resp.getTotalElements(), resp.getTotalPages(), workOrderListVOList);
    }

    /**
     * 工单详情
     *
     * @param req req
     * @return WorkOrderDetailVO
     */
    public WorkOrderDetailVO queryWorkOrderDetail(WorkOrderDetailReq req) {
        // 转化请求
        cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderDetailReq workOrderDetailReq = workOrderConverter.toWorkOrderDetailReq(req);
        // 获取登陆信息
        CurrentUserReq currentUserReq = this.getCurrentUserReq();
        // 设置登陆信息
        workOrderDetailReq.setCurrentUserReq(currentUserReq);
        // 查询
        cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderDetailVO respVo = aresPlusFeignClient.queryWorkOrderDetail(workOrderDetailReq);
        if (respVo == null) {
            // 报错
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "此工单不存在，请核对后重新查询！");
        }
        // 转化输入
        return workOrderConverter.toWorkOrderDetailVO(respVo);
    }

    /**
     * 工单处理历史列表
     *
     * @param req req
     * @return PageResponse<WorkOrderHandleRecordVO>
     */
    public PageResp<WorkOrderHandleRecordVO> queryWorkOrderHandleRecord(WorkOrderHandleListReq req) {
        // 转化请求
        cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderHandleListReq workOrderHandleListReq = workOrderConverter.toWorkOrderHandleListReq(req);
        // 获取登陆信息
        CurrentUserReq currentUserReq = this.getCurrentUserReq();
        // 设置登陆信息
        workOrderHandleListReq.setCurrentUserReq(currentUserReq);
        // 查询
        PageResponse<cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderHandleRecordVO> resp = aresPlusFeignClient.queryWorkOrderHandleRecord(workOrderHandleListReq);
        if (resp == null) {
            // 返回空
            return PageResp.empty();
        }
        // 转化输入
        List<WorkOrderHandleRecordVO> workOrderListVOList = workOrderConverter.toWorkOrderHandleRecordVO(resp.getContent());
        return PageResp.of(resp.getTotalElements(), resp.getTotalPages(), workOrderListVOList);
    }

    /**
     * 查询号码明文
     *
     * @param req req
     * @return WorkOrderSensitiveDetailVO
     */
    public WorkOrderSensitiveDetailVO decodeContactMobile(WorkOrderSensitiveDetailReq req) {
        // 转化请求
        cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderSensitiveDetailReq workOrderSensitiveDetailReq = workOrderConverter.toWorkOrderSensitiveDetailReq(req);
        // 设置登陆信息
        CurrentUserReq currentUserReq = this.getCurrentUserReq();
        workOrderSensitiveDetailReq.setCurrentUserReq(currentUserReq);
        // 设置Ip
        workOrderSensitiveDetailReq.setIp(IpContext.get());
        // 查询
        cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderSensitiveDetailVO respVo = aresPlusFeignClient.decodeContactMobile(workOrderSensitiveDetailReq);
        if (respVo == null) {
            // 报错
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
        }
        // 转化输入
        return workOrderConverter.toWorkOrderSensitiveDetailVO(respVo);
    }

    /**
     * 工单Uid编辑
     *
     * @param req req
     */
    public void updateOrderUid(WorkOrderUpdateUidReq req) {
        // 转化请求
        cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderUpdaterUidReq workOrderUpdateUidReq = workOrderConverter.toWorkOrderUpdaterUidReq(req);
        // 获取登陆信息
        CurrentUserReq currentUserReq = this.getCurrentUserReq();
        // 设置登陆信息
        workOrderUpdateUidReq.setCurrentUserReq(currentUserReq);
        // 查询
        aresPlusFeignClient.updateOrderUid(workOrderUpdateUidReq);
    }

    /**
     * 工单处理
     *
     * @param req req
     */
    public void handleOrder(WorkOrderHandleReq req) {
        // 转化请求
        cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderHandleReq workOrderHandleReq = workOrderConverter.toWorkOrderHandleReq(req);
        // 获取登陆信息
        CurrentUserReq currentUserReq = this.getWorkHandleCurrentUserReq();
        // 设置登陆信息
        workOrderHandleReq.setCurrentUserReq(currentUserReq);
        // 查询
        aresPlusFeignClient.handleOrder(workOrderHandleReq);
    }

    /**
     * 工单处理各种下拉选项
     *
     * @param req req
     * @return WorkOrderEnumResp
     */
    public WorkOrderEnumResp getWorkOrderEnum(WorkOrderEnumReq req) {
        // 查询
        return aresPlusFeignClient.getWorkOrderEnum(req);
    }

    /**
     * 获取当前用户信息
     *
     * @return CurrentUserReq
     */
    private CurrentUserReq getCurrentUserReq() {
        // 获取用户信息
        SysUserBO sysUserBO = UserContext.get();
        // 转化
        CurrentUserReq currentUserReq = sysUserConverter.toCurrentUserReq(sysUserBO);
        // 数据权限：当前所属机构下(+机构负责人)-机构及子机构下面所有人
        currentUserReq.setDeptAllUserId(sysRoleDataAuthManger.getDataAuthUserId());
        // 数据权限：标识
        currentUserReq.setDataAuth(sysUserBO.getDataAuth());
        return currentUserReq;
    }

    /**
     * 获取当前用户信息-工单处理
     *
     * @return CurrentUserReq
     */
    private CurrentUserReq getWorkHandleCurrentUserReq() {
        // 获取用户信息
        SysUserBO sysUserBO = UserContext.get();
        // 转化
        return sysUserConverter.toCurrentUserReq(sysUserBO);
    }

    /**
     * 工单转交用户列表
     * @param req req
     * @return PageResponse<TransferUserQueryResp>
     */
    public PageResponse<TransferUserQueryResp> workOrderTransferUserList(TransferUserQueryReq req) {
        //themis不能投诉安抚的工单
        if (WorkOrderType.COMPLAINT_APPEASEMENT.getCode().equals(req.getWorkOrderType())) {
            return new PageResponse<>();
        }
        // 查询
        return aresPlusFeignClient.workOrderTransferUserList(req);
    }

    /**
     * 工单转交
     * @param req req
     */
    public void workOrderTransfer(WorkOrderTransferReq req) {
        SysUserBO sysUserBO = UserContext.get();
        // 设置登陆信息
        BaseUserModel baseUserModel = new BaseUserModel();
        // 用户Id
        baseUserModel.setUserId(sysUserBO.getUserId());
        req.setBaseUserModel(baseUserModel);
        // 查询
        aresPlusFeignClient.workOrderTransfer(req);
    }


    /**
     * 查询工单详情
     * @param request WorkOrderDetailReq
     * @return WorkOrderQueryWorkOrderResp
     */
    public WorkOrderQueryWorkOrderResp queryWorkOrder(cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderDetailReq request) {
        // 查询
        ResponseEntity<WorkOrderQueryWorkOrderResp> response = aresPlusFeignClient.queryWorkOrder(request);
        if(Objects.isNull(response)){
            // 空数据
            return new WorkOrderQueryWorkOrderResp();
        }
        return response.getBody();
    }

    /**
     * 获取通话录音文件
     * @param req           req
     * @param response      response
     */
    public void getCallRecordFile(CallRecordFileReq req, HttpServletResponse response) {
        //获取对应的文件地址
        CommonDownLoadResp callRecordFile = systemBasisFeignClient.getCallRecordFile(req);
        if (callRecordFile == null) {
            // 报错
            throw new CjjClientException(ResponseCode.NO_CALL_ERROR_CODE.getCode(), ResponseCode.NO_CALL_ERROR_CODE.getMsg());
        }
        //数据
        String recordFileUrl = callRecordFile.getRecordFileUrl();
        String callType = callRecordFile.getCallType();
        String telService = callRecordFile.getTelService();
        // 下载录音
        if (StringUtils.isNotBlank(recordFileUrl)) {
            log.debug("流方式下载录音文件地址 :{}", recordFileUrl);
            String ossBucketName=recordBucketName;
            if("4".equals(callType)||"5".equals(callType)){
                // 工作手机
                ossBucketName=workPhoneBucketName;
            }else if(CallServiceType.DUYAN.getCode().equals(telService)){
                // 度言桶
                ossBucketName=configs.getDuyanBucketName();
            }else if(CallServiceType.HECC.getCode().equals(telService)){
                // hecc桶
                ossBucketName=configs.getHeccBucketName();
            }

            // 下载文件
            InputStream inputStream = ossService.downloadFile(ossBucketName, recordFileUrl);
            try {
                // 处理返回响应头
                OutputStream out = response.getOutputStream();
                byte[] bytes = IOUtils.toByteArray(inputStream);
                response.reset();
                response.setContentType("audio/wav; charset=utf-8");
                if("4".equals(callType)||"5".equals(callType)){
                    String suffix = recordFileUrl.substring(recordFileUrl.lastIndexOf(".")+1);
                    response.setContentType("audio/"+suffix+"; charset=utf-8");
                }
                // 返回
                out.write(bytes);
                out.flush();
            } catch (IOException e) {
                // 异常
                log.error("getCallRecordFileToId error,req:{}", req, e);
            } finally {
                // 关闭流
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (IOException e) {
                        log.error("getCallRecordFileToId error,req:{}", req, e);
                    }
                }
            }
        }
    }

    /**
     * 查询工单证书
     * @param bpmNo bpmNo
     * @return List<CertificateVO>
     */
    public List<CertificateVO> queryCertificateList(String bpmNo) {
        //获取工单凭证
        return aresPlusFeignClient.queryCertificateList(bpmNo);
    }
}
