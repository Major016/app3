/* eslint-disable */
import './index.less';

import { registerFilter, render as amisRender } from '@dataseed/amis';
import { useOutletContext } from 'umi';

import { HTTP_CODE } from '@/constant/httpCode';
import { useAuth } from '@/hooks';
import { v4 as uuidv4 } from 'uuid';
import { Form, Table } from './components/pageJson';

registerFilter('filterPwd', (id, filePassword, list) => {
  console.log(id, filePassword, list);
  if (!filePassword) return list;
  const newList = list.map((item) => {
    if (item.id.toString() === id) {
      return { ...item, filePasswordEn: filePassword, isShowPwd: true };
    }
    return item;
  });
  return newList;
});

const AdminicularEvidenceDownload = () => {
  const { env } = useOutletContext();
  const checkAuth = useAuth();

  /**
   * 权限控制
   * DOWNLOAD  补充证据的下载  812
   * EVIDENCE_MATERIAL  补充证据tab  811
   * BATCH_MATERIAL 批次材料tab  1104
   * LOOK_PWD 查看密码  1105
   */
  const [
    DOWNLOAD,
    EVIDENCE_MATERIAL,
    BATCH_MATERIAL,
    LOOK_PWD,
    MATERIAL_DOWNLOAD,
  ] = checkAuth([812, 811, 1104, 1105, 1175]);

  return (
    <div className="adminicularEvidenceDownload">
      {amisRender(
        {
          type: 'page',
          id: 'material-page',
          body: [
            {
              type: 'tabs',
              tabs: [
                {
                  title: '批次材料',
                  visibleOn: '${BATCH_MATERIAL}',
                  tab: {
                    type: 'crud',
                    id: 'batch-crud-id',
                    api: {
                      url: '${window:CONTEXT_PATH}sftp/push/batch/list',
                      method: 'post',
                      data: {
                        pageNum: '${page}',
                        pageSize: '${perPage}',
                        batchNo: '${batchNo}',
                        transferSubject: '${transferSubject}',
                        updatedAtStart:
                          "${createDate ? SPLIT(createDate,',')[0] + ' 00:00:00': ''}",
                        updatedAtEnd:
                          "${createDate ? SPLIT(createDate,',')[1] + ' 23:59:59': ''}",
                      },
                      adaptor: (payload, res) => {
                        const status = Number(res?.code);
                        return {
                          data: {
                            items: payload.list.map((item) => {
                              return { ...item, uuid: uuidv4() };
                            }),
                            total: payload.total,
                          },
                          status: status === HTTP_CODE.SUCCESS ? 0 : status,
                          msg: res?.message,
                        };
                      },
                    },
                    primaryField: 'xxxx',
                    updateAllRows: true,
                    // source: '${dataSource}',
                    columns: [
                      {
                        name: 'batchNo',
                        label: '批次号',
                        searchable: true,
                      },
                      {
                        name: 'companyShortName',
                        label: '公司简称',
                      },
                      {
                        name: 'transferSubjectDesc',
                        label: '债权主体',
                        searchable: {
                          type: 'select',
                          name: 'transferSubject',
                          label: '债权主体',
                          placeholder: '请选择',
                          clearable: true,
                          labelField: 'name',
                          valueField: 'code',
                          source: {
                            method: 'get',
                            url: '${window:CONTEXT_PATH}asset/transfer/subject/list',
                          },
                        },
                      },
                      {
                        name: 'assignedSubject',
                        label: '受让主体',
                        searchable: {
                          type: 'ds-date-range-picker',
                          name: 'createDate',
                          label: '生成时间',
                          format: 'YYYY-MM-DD',
                        },
                      },
                      {
                        name: 'fileName',
                        label: '材料名称',
                      },
                      {
                        name: 'downloadWayDesc',
                        label: '下载方式',
                      },
                      {
                        label: '文件路径',
                        type: 'container',
                        body: [
                          {
                            type: 'button',
                            label: '下载',
                            level: 'link',
                            visibleOn:
                              '${downloadWay == "OSS" && status == "SUCCESS" && MATERIAL_DOWNLOAD}',
                            onEvent: {
                              click: {
                                actions: [
                                  {
                                    actionType: 'ajax',
                                    api: {
                                      url: '${window:CONTEXT_PATH}sftp/push/batch/file/get',
                                      method: 'post',
                                      data: {
                                        id: '${id}',
                                      },
                                      adaptor: (payload, res) => {
                                        const status = Number(res?.code);
                                        if (status === HTTP_CODE.SUCCESS) {
                                          const fileUrl = res?.data?.fileUrl;
                                          if (fileUrl) {
                                            window.open(fileUrl);
                                            return {
                                              status: 0,
                                              msg: '操作成功',
                                            };
                                          }
                                        }
                                        return {
                                          status: status,
                                          msg: res?.message || '操作失败！',
                                        };
                                      },
                                    },
                                  },
                                ],
                              },
                            },
                          },
                          {
                            type: 'tpl',
                            tpl: '${filePath}',
                            visibleOn:
                              '${!(downloadWay == "OSS" && status == "SUCCESS") && MATERIAL_DOWNLOAD}',
                          },
                        ],
                      },
                      {
                        name: 'updatedAt',
                        label: '生成时间',
                        width: 180,
                      },
                      {
                        name: 'overdueTime',
                        label: '失效时间',
                        width: 180,
                      },
                      {
                        name: 'generateWayDesc',
                        label: '生成方式',
                      },
                      {
                        name: 'updatedBy',
                        label: '操作人',
                      },

                      {
                        name: 'filePasswordEn', // TODO:
                        label: '文件密码',
                        type: 'flex',
                        gap: true,
                        items: [
                          {
                            type: 'form',
                            wrapWithPanel: true,
                            visibleOn: '${filePasswordEn && LOOK_PWD}',
                            bodyClassName: 'bg-transparent',
                            idExpr: 'pwd_${uuid}_${index}',
                            body: [
                              {
                                type: 'static',
                                name: 'filePasswordEn',
                                label: false,
                              },
                              {
                                type: 'icon',
                                visibleOn:
                                  '${filePasswordEn && LOOK_PWD && !isShow}',
                                icon: 'invisible',
                                onEvent: {
                                  click: {
                                    actions: [
                                      {
                                        actionType: 'ajax',
                                        args: {
                                          api: {
                                            url: '${window:CONTEXT_PATH}sftp/push/batch/password/get',
                                            method: 'post',
                                            data: {
                                              id: '${id}',
                                            },
                                            adaptor: (payload, res) => {
                                              const status = Number(res?.code);
                                              return {
                                                data: {
                                                  filePassword:
                                                    res.data.filePassword,
                                                  currId: res.data.id,
                                                  code: status,
                                                },
                                                status:
                                                  status === HTTP_CODE.SUCCESS
                                                    ? 0
                                                    : status,
                                                msg:
                                                  status === HTTP_CODE.SUCCESS
                                                    ? undefined
                                                    : res.message,
                                              };
                                            },
                                          },
                                        },
                                      },
                                      {
                                        actionType: 'setValue',
                                        componentId:
                                          'pwd_${event.data.uuid}_${event.data.index}',
                                        args: {
                                          value: {
                                            filePasswordEn:
                                              '${event.data.responseResult.responseData.filePassword}',
                                            isShow: true,
                                          },
                                        },
                                      },
                                    ],
                                  },
                                },
                              },
                              {
                                type: 'icon',
                                visibleOn:
                                  '${filePasswordEn && LOOK_PWD && isShow}',
                                icon: 'view',
                                onEvent: {
                                  click: {
                                    actions: [
                                      {
                                        actionType: 'setValue',
                                        componentId:
                                          'pwd_${event.data.uuid}_${event.data.index}',
                                        args: {
                                          value: {
                                            filePasswordEn: '**********',
                                            isShow: false,
                                          },
                                        },
                                      },
                                    ],
                                  },
                                },
                              },
                            ],
                            actions: [],
                          },
                        ],
                      },
                    ],
                  },
                },
                {
                  title: '补充证据',
                  visibleOn: '${EVIDENCE_MATERIAL}',
                  tab: {
                    type: 'crud',
                    primaryField: 'id',
                    syncLocation: false,
                    autoFillHeight: { maxHeight: 800 },
                    alwaysShowPagination: true,
                    perPage: 20,
                    api: {
                      url: '${window:CONTEXT_PATH}law/supplement/evidence/download/list',
                      method: 'get',
                      data: {
                        batchNo: '${batchNo}',
                        transferSubject: '${transferSubject}',
                        type: '${type}',
                        createdAtStart:
                          "${date ? SPLIT(date,',')[0] + ' 00:00:00': ''}",
                        createdAtEnd:
                          "${date ? SPLIT(date,',')[1] + ' 23:59:59': ''}",
                        pageNum: '${page}',
                        pageSize: '${perPage}',
                      },
                      requestAdaptor(api) {
                        return {
                          ...api,
                          data: { ...api.data },
                        };
                      },
                      adaptor: (payload, res) => {
                        const status = Number(res?.code);
                        return {
                          data: {
                            items: res?.data?.list,
                            total: res?.data?.total,
                          },
                          status: status === HTTP_CODE.SUCCESS ? 0 : status,
                          msg: res?.message,
                        };
                      },
                    },
                    filter: Form(),
                    headerToolbar: [],
                    footerToolbar: [
                      'statistics',
                      {
                        type: 'pagination',
                        layout: 'perPage,pager,go',
                        perPageAvailable: [20, 50, 100, 200],
                      },
                    ],
                    bulkActions: [],
                    columns: Table({}),
                  },
                },
              ],
            },
          ],
        },
        {
          data: {
            DOWNLOAD,
            EVIDENCE_MATERIAL,
            BATCH_MATERIAL,
            LOOK_PWD,
            MATERIAL_DOWNLOAD,
          },
          standardMode: true,
        },
        env,
      )}
    </div>
  );
};

export default AdminicularEvidenceDownload;
