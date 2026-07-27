const importModal = {
  id: 'importModal_id',
  title: '导入单价',
  showCloseButton: false,
  className: 'importModal',
  body: {
    type: 'form',
    body: [
      {
        className: 'buttonLink',
        type: 'button',
        label: '下载文件模版',
        level: 'link',
        columnRatio: 2,
        onEvent: {
          click: {
            actions: [
              {
                actionType: 'custom',
                script: (context, doAction, e) => {
                  window.open(
                    `${location.origin}/collectionmeasure/fee/price/download/单价导入模板.xlsx`,
                  );
                },
              },
            ],
          },
        },
      },
      {
        className: 'inputFileCls',
        label: '选择文件',
        type: 'input-file',
        name: 'file',
        accept: '.xls,.xlsx',
        useChunk: false,
        maxSize: 10485760,
        receiver: {
          url: '/collectionmeasure/fee/price/import',
          method: 'post',
          adaptor: (payload, res) => {
            const status = Number(res?.code);
            return {
              status: status === 200 ? 0 : status,
              msg: res?.message,
              data: {},
            };
          },
        },
        onEvent: {
          success: {
            actions: [
              {
                componentId: 'importModal_id',
                actionType: 'close',
              },
              {
                componentId: 'univalenceManage_crud_id',
                actionType: 'reload',
              },
            ],
          },
        },
      },
      {
        className: 'tplInputFileText',
        type: 'tpl',
        tpl: '注:文件格式仅支持xls，xlsx',
      },
    ],
  },
  actions: [
    {
      type: 'button',
      actionType: 'cancel',
      label: '取消',
    },
  ],
};

export default importModal;
