import { fileDownload, filterObjectToCompact, pickObject } from '../helper';

export const badgeConfigResultDialog = () => {
  return {
    type: 'dialog',
    title: '【${badgeKey}】试跑结果查看，任务【${taskId}】',
    size: 'lg', // 大小
    actions: [], // 弹窗按钮
    body: [
      {
        type: 'alert',
        title: '',
        body: '试跑功能，仅依赖方案日期的实跑方案数据，不回溯校验用户当时徽章发放情况！',
        level: 'info',
        showIcon: true,
      },
      {
        type: 'alert',
        title: '',
        body: '下载结果为本次试跑的完整结果，与查询条件无关！',
        level: 'info',
        showIcon: true,
      },
      {
        type: 'crud',
        columnsTogglable: false, // 列表列头可拖动删掉
        autoGenerateFilter: {
          showBtnToolbar: false, // 是否显示按钮工具栏
          // defaultExpanded: false,
        },
        perPage: 10,
        api: {
          url: '/collectionmeasure/badge/configure/trial/detail/result',
          method: 'post',
          data: {
            '&': '$$',
            pageNum: '${page}',
            pageSize: '${perPage}',
            badgeKey: '${badgeKey}',
            taskId: '${taskId}',
          },
          requestAdaptor: (req) => {
            const data = req.data || {};
            req.data = filterObjectToCompact({
              ...pickObject(data, [
                'badgeKey',
                'taskId',
                'pageNum',
                'pageSize',
                'userName',
              ]),
            });
            return req;
          },
          adaptor: (payload, res) => {
            return {
              status: res?.code === 200 ? 0 : res?.code,
              data: res?.data,
              msg: res?.message,
            };
          },
        },
        headerToolbar: [
          {
            label: '下载',
            level: 'primary',
            type: 'button',
            actionType: 'ajax',
            api: {
              url: '/collectionmeasure/badge/configure/trial/detail/result/download',
              method: 'post',
              responseType: 'blob', // 关键：设置响应类型为blob
              headers: {
                responseType: 'blob',
              },
              data: {
                '&': '$$',
                pageNum: 1,
                pageSize: 1,
                badgeKey: '${badgeKey}',
                taskId: '${taskId}',
              },
              adaptor: async (payload, res) => {
                const status = res?.status;
                fileDownload(res);
                return {
                  status: status === 200 ? 0 : status,
                  msg: status === 200 ? '下载成功' : res?.message,
                };
              },
            },
          },
        ],
        footerToolbar: [
          {
            type: 'pagination',
            perPageAvailable: [10], // 每页条数可选
            layout: 'total,pager,perPage',
          },
        ],
        columns: [
          {
            name: 'index',
            label: '序号',
          },
          {
            name: 'userName',
            label: '用户名',
            searchable: {
              type: 'input-text',
              placeholder: '请输入',
            },
          },

          {
            name: 'badgeKey',
            label: '徽章代码',
          },
          {
            name: 'badgeName',
            label: '徽章名称',
          },
          {
            name: 'createdAt',
            label: '徽章达成时间',
          },
          {
            name: 'planResult',
            label: '方案值',
          },
        ],
      },
    ],
  };
};
