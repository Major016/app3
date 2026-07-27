/* eslint-disable */
/**
 * 出让记录
 */
import { HTTP_CODE } from '@/constant/httpCode';

const SellList = () => {
  return [
    {
      type: 'group-container',
      items: [
        {
          type: 'panel',
          header: {
            title: '出让记录',
          },
          visibleOn: '${SELL_RECORD}',
          body: [
            {
              type: 'crud',
              perPage: 10,
              footerToolbar: [
                'statistics',
                {
                  type: 'pagination',
                  layout: 'perPage,pager,go',
                  perPageAvailable: [10, 20, 50, 100],
                },
              ],
              api: {
                url: '${window:CONTEXT_PATH}asset/all/turnRecord/list',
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
                      items: payload.list,
                      total: payload.total,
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
                  name: 'assignedSubject',
                  label: '受让公司',
                },
                {
                  name: 'updatedBy',
                  label: '操作人',
                },
              ],
            },
          ],
        },
      ],
    },
  ];
};

export default SellList;
