import './index.less';

import { render as amisRender } from '@dataseed/amis';
import { message } from 'antd';
import { useEffect, useState } from 'react';
import { history, useOutletContext } from 'umi';

import { HTTP_CODE } from '@/constant/httpCode';
import { useAuth } from '@/hooks';
import { themisCaseDetail } from '@/services/waitCasePoolDetail';
import { getStorageKey } from '@/utils/index';

import {
  ImageInformation,
  OrderDetail,
  PaymentHistory,
  Rembursement,
  RepaymentSchedule,
} from './components/pagesJson';

const CasePoolDetail = () => {
  const { env } = useOutletContext();

  const checkAuth = useAuth();
  const [
    ORDER, // 订单详情 874
    REMBURSEMENT_PLAN, // 还款计划 875
    REMBURSEMENT_RECORD, // 还款记录 876
    IMG_INFO, // 影像信息列表 877
    IMG_VIEW, // 影像信息列表-查看 878
    IMG_DOWNLOAD, // 影像信息列表-下载 879
    LOOK_CASE_PROGRESS, // 查看案件进展 881
    FILE_CASE_PROGRESS, // 查看案件进展附件查看 883
    COMMISSION_FLOW, // 委案流水 884
    REPAYMENT, // 还款 885
  ] = checkAuth([874, 875, 876, 877, 878, 879, 881, 883, 884, 885]);

  const [detailInfo, setDetailInfo] = useState({});

  const [isReload, setIsReload] = useState('');

  const myCaseDetailReq = async () => {
    try {
      const value = getStorageKey('detailOrderNo');
      const res = await themisCaseDetail({ orderNo: value });
      if (res.code === HTTP_CODE.SUCCESS) {
        setDetailInfo(res.data);
      }
    } catch (error) {
      if (error?.message) {
        message.error(error.message);
      }
    }
  };

  const isReloadProgress = (value) => {
    setIsReload(value);
  };

  useEffect(() => {
    myCaseDetailReq();
  }, []);

  return (
    <div className="casePoolDetail">
      {amisRender(
        {
          type: 'page',
          data: {
            isReload,
            orderNo: getStorageKey('detailOrderNo'),
            detailInfo,
            ORDER,
            REMBURSEMENT_PLAN,
            REMBURSEMENT_RECORD,
            IMG_INFO,
            IMG_VIEW,
            IMG_DOWNLOAD,
            LOOK_CASE_PROGRESS,
            FILE_CASE_PROGRESS,
            COMMISSION_FLOW,
            REPAYMENT,
          },
          body: [
            {
              type: 'flex',
              justify: 'flex-end',
              alignItems: 'center',
              items: [
                {
                  style: {
                    margin: 10,
                  },
                  type: 'button',
                  level: 'primary',
                  icon: 'fas fa-reply',
                  onClick: () => {
                    const value = getStorageKey('whenceRoute');
                    history.push(value);
                  },
                },
              ],
            },
            {
              type: 'form',
              columnCount: 3,
              title: '',
              mode: 'horizontal',
              static: true,
              body: [
                {
                  label: '姓名',
                  type: 'static',
                  name: '${detailInfo.cusNam}',
                },
                {
                  label: 'uid',
                  type: 'static',
                  name: '${detailInfo.uid}',
                },
                {
                  label: '性别',
                  type: 'static',
                  name: '${detailInfo.sexTyp}',
                },
                {
                  label: '民族',
                  type: 'static',
                  name: '${detailInfo.minZu}',
                },
                {
                  label: '订单号',
                  type: 'static',
                  name: '${detailInfo.orderNo}',
                },
                {
                  label: '手机号',
                  type: 'static',
                  name: '${detailInfo.regMob}',
                },
                {
                  label: '证件号码',
                  type: 'static',
                  name: '${detailInfo.idtNo}',
                },
                {
                  label: '证件地址',
                  type: 'static',
                  name: '${detailInfo.idtAdr}',
                },
              ],
              actions: [],
            },
            {
              type: 'tabs',
              tabsMode: 'card',
              tabs: [
                {
                  visibleOn: '${ORDER}',
                  title: '订单详情',
                  body: OrderDetail({ detailInfo, isReloadProgress }),
                },
                {
                  visibleOn: '${REMBURSEMENT_PLAN}',
                  title: '还款计划',
                  body: RepaymentSchedule(),
                },
                {
                  visibleOn: '${REMBURSEMENT_RECORD}',
                  title: '还款记录',
                  body: PaymentHistory(),
                },
                {
                  visibleOn: '${IMG_INFO}',
                  title: '影像信息',
                  body: ImageInformation(),
                },
                {
                  visibleOn: '${REPAYMENT}',
                  title: '还款',
                  body: Rembursement(),
                },
              ],
            },
            {
              style: {
                marginLeft: 15,
              },
              visibleOn: '${COMMISSION_FLOW}',
              type: 'tpl',
              tpl: '委案流水',
              className: 'tplTitle',
            },
            {
              visibleOn: '${COMMISSION_FLOW}',
              type: 'crud',
              syncLocation: false,
              autoFillHeight: true,
              alwaysShowPagination: true,
              perPage: 20,
              footerToolbar: [
                'statistics',
                {
                  type: 'pagination',
                  layout: 'perPage,pager,go',
                  perPageAvailable: [20, 50, 100, 200],
                },
              ],
              api: {
                url: '${window:CONTEXT_PATH}case/wait/turnRecord/list',
                method: 'get',
                data: {
                  orderNo: '${orderNo}',
                  pageNum: '${page}',
                  pageSize: '${perPage}',
                },
                adaptor: (payload, res) => {
                  const status = Number(res?.code);
                  return {
                    data: {
                      rows: res?.data?.list,
                      total: res?.data?.total,
                    },
                    status: status === HTTP_CODE.SUCCESS ? 0 : status,
                    msg: res?.message,
                  };
                },
              },
              columns: [
                {
                  name: 'updatedAt',
                  label: '操作时间',
                },
                {
                  name: 'batchNo',
                  label: '批次号',
                  width: 200,
                  type: 'tooltip-wrapper',
                  content: '${batchNo}',
                  innerStyle: {
                    maxWidth: `200px`,
                    textOverflow: 'ellipsis',
                    display: 'inline-block',
                    overflow: 'hidden',
                    whiteSpace: 'nowrap',
                    marginTop: '7px',
                  },
                },
                {
                  name: 'turnType',
                  label: '类型',
                },
                {
                  name: 'action',
                  label: '动作',
                },
                {
                  name: 'companyShortName',
                  label: '公司简称',
                },
                {
                  name: 'entrustEndDate',
                  label: '委案到期日',
                },
                {
                  name: 'updatedBy',
                  label: '操作人',
                },
              ],
            },
          ],
        },
        {
          data: {},
        },
        env,
      )}
    </div>
  );
};

export default CasePoolDetail;
