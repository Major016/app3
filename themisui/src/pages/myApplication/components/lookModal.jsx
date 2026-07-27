/* eslint-disable  */
import { approvalFileGet } from '@/services/myApplicationService';
import { fileBase64Download } from '@/utils/fileBase64Download';
import { fileDownload } from '@/utils/fileDownload';

const lookModal = (props) => {
  const { setPreviewUrl, setPreviewModalVisiable } = props;

  return {
    showCloseButton: false,
    size: 'lg',
    title: '申请详情',
    className: 'lookApplyModal',
    body: {
      type: 'form',
      body: [
        {
          type: 'group',
          body: [
            {
              disabled: true,
              type: 'input-text',
              label: '申请号',
              name: 'detailInfo.applyNo',
              columnRatio: 6,
            },
            {
              disabled: true,
              type: 'input-text',
              label: '审批类型',
              name: 'detailInfo.applyCategoryDesc',
              columnRatio: 6,
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              disabled: true,
              type: 'input-text',
              label: '申请人',
              name: 'detailInfo.applyRealName',
              columnRatio: 6,
            },
            {
              disabled: true,
              type: 'input-text',
              label: '申请时间',
              name: 'detailInfo.applyTime',
              columnRatio: 6,
            },
          ],
        },
        {
          visibleOn:
            "${detailInfo.applyCategory !== 'MEDIATION_CLOSE' && detailInfo.applyCategory !== 'MEDIATION_LEAVE'}",
          type: 'group',
          body: [
            {
              disabled: true,
              type: 'textarea',
              label: '申请内容',
              name: 'detailInfo.content',
              columnRatio: 12,
            },
          ],
        },
        {
          visibleOn: "${detailInfo.applyCategory === 'MEDIATION_CLOSE'}",
          type: 'group',
          body: [
            {
              type: 'group',
              label: '申请内容',
              direction: 'vertical',
              withoutMarginBottom: true,
              body: [
                {
                  labelWidth: 150,
                  title: '',
                  type: 'form',
                  mode: 'horizontal',
                  body: [
                    {
                      type: 'group',
                      body: [
                        {
                          type: 'static',
                          label: '调解案件总数',
                          name: 'detailInfo.caseCount',
                        },
                      ],
                    },
                    {
                      type: 'group',
                      body: [
                        {
                          type: 'input-group',
                          label: '申请调解总金额',
                          static: true,
                          suffix: '元',
                          body: [
                            {
                              type: 'input-text',
                              name: 'detailInfo.sumAmount',
                            },
                          ],
                        },
                      ],
                    },
                    {
                      type: 'group',
                      body: [
                        {
                          type: 'static',
                          label: '申请调解结果',
                          name: 'detailInfo.medStatusDesc',
                        },
                      ],
                    },
                    {
                      type: 'group',
                      withoutMarginBottom: true,
                      body: [
                        {
                          label: false,
                          type: 'input-table',
                          name: 'detailInfo.cases',
                          columns: [
                            {
                              name: 'medNo',
                              label: '调解案号',
                            },
                            {
                              name: 'applyName',
                              label: '申请人名称',
                            },
                            {
                              name: 'respondentName',
                              label: '被申请人名称',
                            },
                            {
                              name: 'medMoney',
                              label: '申请调解金额（元）',
                            },
                            {
                              name: 'medFilingDateFormat',
                              label: '调解立案日期',
                            },
                            {
                              name: 'medOperatorName',
                              label: '调解员',
                            },
                          ],
                        },
                      ],
                    },
                  ],
                  actions: [],
                },
              ],
            },
          ],
        },
        {
          visibleOn: "${detailInfo.applyCategory === 'MEDIATION_LEAVE'}",
          type: 'group',
          body: [
            {
              type: 'group',
              label: '申请内容',
              direction: 'vertical',
              withoutMarginBottom: true,
              body: [
                {
                  labelWidth: 150,
                  title: '',
                  type: 'form',
                  mode: 'horizontal',
                  body: [
                    {
                      type: 'group',
                      body: [
                        {
                          type: 'static',
                          label: '调解案件总数',
                          name: 'detailInfo.caseCount',
                        },
                      ],
                    },
                    {
                      type: 'group',
                      body: [
                        {
                          type: 'input-group',
                          label: '申请调解总金额',
                          static: true,
                          suffix: '元',
                          body: [
                            {
                              type: 'input-text',
                              name: 'detailInfo.sumAmount',
                            },
                          ],
                        },
                      ],
                    },
                    {
                      type: 'group',
                      body: [
                        {
                          type: 'static',
                          label: '调解截止日期',
                          name: 'detailInfo.medExpiryDate',
                        },
                      ],
                    },
                    {
                      type: 'group',
                      body: [
                        {
                          type: 'static',
                          label: '调解留案日期',
                          name: 'detailInfo.medLeaveDateDesc',
                        },
                      ],
                    },
                    {
                      type: 'group',
                      body: [
                        {
                          type: 'static',
                          label: '留案说明',
                          name: 'detailInfo.reason',
                        },
                      ],
                    },
                    {
                      type: 'group',
                      withoutMarginBottom: true,
                      label: '申请留案案件清单',
                      body: [
                        {
                          label: false,
                          type: 'input-table',
                          name: 'detailInfo.cases',
                          columns: [
                            {
                              name: 'medNo',
                              label: '调解案号',
                            },
                            {
                              name: 'channelCustNo',
                              label: '客户唯一标识',
                            },
                            {
                              name: 'applyName',
                              label: '申请人名称',
                            },
                            {
                              name: 'respondentName',
                              label: '被申请人名称',
                            },
                            {
                              name: 'medMoney',
                              label: '申请调解金额',
                            },
                            {
                              name: 'medFilingDate',
                              label: '调解立案日期',
                            },
                            {
                              name: 'medOperatorName',
                              label: '调解员',
                            },
                          ],
                        },
                      ],
                    },
                  ],
                  actions: [],
                },
              ],
            },
          ],
        },
        {
          visibleOn:
            "${detailInfo.applyCategory === 'MEDIATION_CLOSE' && detailInfo.applyDescription}",
          type: 'group',
          body: [
            {
              disabled: true,
              type: 'textarea',
              label: '申请原因',
              name: 'detailInfo.applyDescription',
              columnRatio: 12,
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              visibleOn: '${detailInfo.file}',
              type: 'button-toolbar',
              name: 'button-toolbar1',
              label: '文件',
              buttons: [
                {
                  type: 'button',
                  level: 'link',
                  label: '${detailInfo.file.fileName}',
                  onEvent: {
                    click: {
                      actions: [
                        {
                          actionType: 'custom',
                          script: (context, doAction, e) => {
                            const { detailInfo } = e.data;
                            if (
                              detailInfo?.file?.fileName &&
                              detailInfo?.file?.fileBase64
                            ) {
                              fileBase64Download(
                                detailInfo.file.fileName,
                                detailInfo?.file?.fileBase64,
                              );
                            }
                          },
                        },
                      ],
                    },
                  },
                },
              ],
            },
            {
              visibleOn: '${detailInfo.files}',
              type: 'button-toolbar',
              name: 'button-toolbar1',
              label: '文件',
              buttons: [
                {
                  type: 'button',
                  level: 'link',
                  label: '${detailInfo.files[0].fileName}',
                  onEvent: {
                    click: {
                      actions: [
                        {
                          actionType: 'custom',
                          script: (context, doAction, e) => {
                            const { detailInfo } = e.data;
                            const type =
                              detailInfo?.files[0]?.fileName?.split('.')[1];

                            switch (type) {
                              case 'pdf':
                                setPreviewUrl({
                                  url: `${location.origin}${CONTEXT_PATH}approval/file/get?fileIdEn=${detailInfo?.files[0]?.fileIdEn}&applyNo=${detailInfo.applyNo}`,
                                  httpHeaders: {
                                    'x-themis-token':
                                      localStorage.getItem('x-themis-token'),
                                    'x-themis-id':
                                      localStorage.getItem('x-themis-id'),
                                  },
                                });
                                setPreviewModalVisiable(true);
                                break;
                              case 'zip':
                                approvalFileGet({
                                  fileIdEn: detailInfo?.files[0]?.fileIdEn,
                                  applyNo: detailInfo.applyNo,
                                }).then((res) => {
                                  fileDownload(res);
                                });
                                break;

                              default:
                                setPreviewModalVisiable(true);
                                setPreviewUrl({
                                  fileIdEn: detailInfo?.files[0]?.fileIdEn,
                                  applyNo: detailInfo.applyNo,
                                  type,
                                });
                                break;
                            }
                          },
                        },
                      ],
                    },
                  },
                },
              ],
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              type: 'input-table',
              label: '审批流程',
              name: 'detailInfo.applyFlows',
              columns: [
                {
                  width: 20,
                  name: 'step',
                  label: '序号',
                },
                {
                  width: 110,
                  name: 'roleNames',
                  label: '审批角色',
                },
                {
                  width: 110,
                  name: 'operatorRealName',
                  label: '操作人',
                },
                {
                  width: 110,
                  name: 'updatedAt',
                  label: '操作时间',
                },
                {
                  width: 110,
                  name: 'applyStatusDesc',
                  label: '审批结果',
                },
                {
                  width: 110,
                  type: 'tooltip-wrapper',
                  content: '${approvalOpinion}',
                  className: 'tooltipClass',
                  name: 'approvalOpinion',
                  label: '审批意见',
                },
              ],
            },
          ],
        },
      ],
    },
    actions: [
      {
        type: 'button',
        actionType: 'cancel',
        label: '关闭',
      },
    ],
  };
};

export default lookModal;
