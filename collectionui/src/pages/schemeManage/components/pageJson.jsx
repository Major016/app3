import { addRule } from '@dataseed/amis';
import moment from 'moment';
import { useEffect } from 'react';

import { indexTypeOptions } from '@/pages/targetManage/constant';
import {
  getInsertHtml,
  insertNode,
  removeNonBreakingSpaces,
  splitBySingleQuotedStrings,
} from '@/utils/inserTag.js';

import {
  MONTH,
  processTypeOptions,
  statusOptions,
  taskStatus1Options,
  taskStatusOptions,
} from '../constant';

const getExpressionStr = () => {
  const expressionDom = document.querySelector('.inputEquation');
  const expressionStr = expressionDom.innerText;
  const str = expressionStr.replace(/[\n\r]/g, '');
  return str.trim();
};

export const Form = () => {
  return {
    title: '',
    submitText: '',
    body: [
      {
        type: 'group',
        mode: 'horizontal',
        body: [
          {
            columnRatio: 4,
            clearable: true,
            type: 'select',
            name: 'sceneForm',
            label: '使用场景',
            labelField: 'paramName',
            valueField: 'paramCode',
            source: {
              method: 'get',
              url: '/collectionmeasure/constantConfig/queryConstantConfig',
              data: {
                paramCode: 'useScene',
              },
            },
          },
          {
            columnRatio: 4,
            clearable: true,
            label: '方案名称',
            name: 'planNameForm',
            type: 'input-text',
          },
          {
            columnRatio: 4,
            clearable: true,
            label: '状态',
            type: 'select',
            name: 'statusForm',
            options: statusOptions,
          },
          {
            type: 'select',
            label: '业务线',
            name: 'tenantCodeForm',
            clearable: true,
            columnRatio: 4,
            source: {
              method: 'get',
              url: '/collectionmeasure/badge/configure/get/user/tenantCode',
              adaptor: (payload) => {
                return payload?.map((item) => ({
                  value: item?.value,
                  label: item?.name,
                }));
              },
            },
          },
        ],
      },
    ],
    actions: [
      {
        type: 'submit',
        level: 'primary',
        label: '查 询',
      },
      {
        type: 'reset',
        label: '重 置',
      },
    ],
  };
};

export const Table = (props) => {
  const { sceneOptions, jobTagOptions } = props;

  return [
    {
      width: 200,
      name: 'scene',
      label: '使用场景',
      type: 'mapping',
      map: sceneOptions,
    },
    {
      name: 'tenantCodeDesc',
      label: '业务线',
    },
    {
      width: 200,
      name: 'planName',
      label: '方案名称',
      type: 'tooltip-wrapper',
      content: '${planName}',
      className: 'tooltipClass',
    },
    {
      width: 200,
      name: 'remark',
      label: '备注',
      type: 'tooltip-wrapper',
      content: '${remark}',
      className: 'tooltipClass',
    },
    {
      width: 200,
      name: 'effectDate',
      label: '生效日期',
    },
    {
      width: 200,
      name: 'status',
      label: '状态',
      type: 'mapping',
      map: statusOptions,
    },
    {
      width: 200,
      name: 'operator',
      label: '操作人',
    },
    {
      width: 200,
      name: 'operateTime',
      label: '操作时间',
    },
    {
      width: 200,
      align: 'center',
      fixed: 'right',
      type: 'operation',
      label: '操作',
      // collapseOnExceed: 6,
      buttons: [
        {
          visibleOn: '${LOOK}',
          type: 'button',
          label: '查看',
          level: 'link',
          actionType: 'ajax',
          api: {
            url: '/collectionmeasure/plan/detail',
            method: 'get',
            data: {
              planCode: '${planCode}',
            },
            adaptor: (payload, res) => {
              const status = Number(res.code);
              const calculationDay = res?.data?.calculationDay;
              return {
                status: status === 200 ? 0 : status,
                data: {
                  ...res.data,
                  modalTitle: 'look',
                  calculationDay: calculationDay || undefined,
                },
              };
            },
          },
          feedback: {
            ...Modal({
              modalTitle: '查看',
              apiUrl: '',
            }),
          },
        },
        {
          visibleOn: '${COPY}',
          type: 'button',
          label: '复制',
          level: 'link',
          actionType: 'ajax',
          api: {
            url: '/collectionmeasure/plan/detail',
            method: 'get',
            data: {
              planCode: '${planCode}',
            },
            adaptor: (payload, res) => {
              const status = Number(res.code);
              return {
                status: status === 200 ? 0 : status,
                data: {
                  ...res.data,
                  modalTitle: 'copy',
                },
              };
            },
          },
          feedback: {
            ...Modal({
              modalTitle: '复制',
              apiUrl: '/collectionmeasure/plan/add',
            }),
          },
        },
        {
          visibleOn: '${TRYRUN}',
          type: 'button',
          label: '试跑',
          level: 'link',
          actionType: 'dialog',
          dialog: TrialRunModal({
            apiUrl: '/collectionmeasure/task/trial/list',
            sceneOptions,
            jobTagOptions,
          }),
        },
        {
          visibleOn: '${REALRUN}',
          type: 'button',
          label: '实跑',
          level: 'link',
          actionType: 'dialog',
          dialog: PracticalModal({ sceneOptions }),
        },
        {
          visibleOn: '${EDIT}',
          type: 'button',
          label: '编辑',
          level: 'link',
          actionType: 'ajax',
          api: {
            url: '/collectionmeasure/plan/detail',
            method: 'get',
            data: {
              planCode: '${planCode}',
            },
            adaptor: (payload, res) => {
              const status = Number(res.code);
              const calculationDay = res?.data?.calculationDay;
              return {
                status: status === 200 ? 0 : status,
                data: {
                  ...res.data,
                  modalTitle: 'edit',
                  calculationDay: calculationDay || undefined,
                },
              };
            },
          },
          feedback: {
            ...Modal({
              modalTitle: '编辑',
              apiUrl: '/collectionmeasure/plan/update',
            }),
          },
        },
        {
          visibleOn: "${status === 'DISABLE' && DEL}",
          type: 'button',
          label: '删除',
          level: 'link',
          actionType: 'dialog',
          dialog: {
            title: '删除',
            body: {
              type: 'form',
              api: {
                url: '/collectionmeasure/plan/delete',
                method: 'post',
                data: {
                  planCode: '${planCode}',
                },
                adaptor: (payload, res) => {
                  const status = Number(res.code);
                  return {
                    status: status === 200 ? 0 : status,
                    msg: res?.message,
                  };
                },
              },
              body: [
                {
                  type: 'tpl',
                  tpl: '您确认要删除该绩效方案?',
                },
              ],
            },
          },
        },
      ],
    },
  ];
};

const InputEquation = (props) => {
  const { data, onChange, disabled } = props;

  useEffect(() => {
    if (
      document.querySelector('.inputEquation') &&
      data.expression &&
      document.querySelector('.inputEquation').innerText !== data.expression
    ) {
      /**
       * 初始化时，匹配数据是否包含【'**'】关键字，有的话，转化为指标tag
       */
      splitBySingleQuotedStrings(data.expression, disabled);
    }
  }, []);

  const onInput = (e) => {
    const str = getExpressionStr();
    onChange(str, 'isChange');
  };

  const onKeyDown = (e) => {
    if (e.key === 'Backspace' || e.key === 'Delete') {
      insertNode(
        document.querySelector('.inputEquation'),
        '',
        false,
        false,
        true,
      );
    }
  };

  const onFocus = () => {
    const expressionDom = document.querySelector('.inputEquation');
    removeNonBreakingSpaces(expressionDom);
    insertNode(expressionDom, '', false, false, true);
  };

  return (
    <div
      onKeyDown={onKeyDown}
      onFocus={onFocus}
      onInput={onInput}
      className="inputEquation"
      suppressContentEditableWarning
      contentEditable={!disabled}
      style={{ width: '100%', height: 'auto', padding: '3px 7px' }}
    />
  );
};

const ModalCrudJson = () => {
  return [
    {
      visibleOn: "${modalTitle !== 'look'}",
      type: 'group',
      label: '选择指标',
      asFormItem: true,
      body: [
        {
          id: 'indexNameID',
          className: 'modalCrud',
          type: 'crud',
          primaryField: 'id',
          syncLocation: false,
          // autoFillHeight: true,
          autoFillHeight: { maxHeight: 800 },
          alwaysShowPagination: true,
          perPage: 20,
          api: {
            url: '/collectionmeasure/indexinfo/chooseList',
            method: 'post',
            sendOn: '${tenantCode}',
            trackExpression: '${tenantCode}',
            data: {
              indexName: '${indexName1}',
              indexCode: '${indexCode1}',
              selfIndexCode: "${modalTitle === 'edit' ? indexCode : ''}",
              processType: 'CUSTOM_GC',
              pageNum: '${page}',
              pageSize: '${perPage}',
              tenantCode: '${tenantCode}',
            },
            adaptor: (payload, res) => {
              const status = Number(res?.code);
              return {
                data: {
                  items: res?.data?.list,
                  count: res?.data?.total,
                  total: res?.data?.total,
                },
                status: status === 200 ? 0 : status,
                msg: res?.message,
              };
            },
          },
          filter: {
            title: '',
            submitText: '',
            body: [
              {
                disabledOn: "${modalTitle === 'look'}",
                clearable: true,
                className: 'modalInputWidth',
                label: '指标名称',
                name: 'indexName1',
                type: 'input-text',
                placeholder: '请输入',
              },
              {
                disabledOn: "${modalTitle === 'look'}",
                clearable: true,
                className: 'modalInputWidth',
                label: '指标代码',
                name: 'indexCode1',
                type: 'input-text',
                placeholder: '请输入',
              },
            ],
            actions: [
              {
                disabledOn: "${modalTitle === 'look'}",
                type: 'submit',
                level: 'primary',
                label: '查 询',
              },
              {
                disabledOn: "${modalTitle === 'look'}",
                type: 'reset',
                label: '重 置',
              },
            ],
          },
          headerToolbar: [],
          columns: [
            {
              name: 'indexType',
              label: '指标类型',
              type: 'mapping',
              map: indexTypeOptions,
            },
            {
              name: 'indexName',
              label: '指标名称',
            },
            {
              name: 'indexCode',
              label: '指标代码',
            },
            {
              name: 'remark',
              label: '备注',
              type: 'tooltip-wrapper',
              content: '${remark}',
              innerStyle: {
                maxWidth: `100px`,
                textOverflow: 'ellipsis',
                display: 'inline-block',
                overflow: 'hidden',
                whiteSpace: 'nowrap',
                marginTop: '7px',
              },
            },
            {
              type: 'operation',
              label: '操作',
              buttons: [
                {
                  disabledOn: "${modalTitle === 'look'}",
                  type: 'button',
                  label: '选择',
                  level: 'link',
                  onEvent: {
                    click: {
                      actions: [
                        {
                          actionType: 'custom',
                          script: (context, doAction, e) => {
                            let sel;
                            let range;
                            let startPos = 0;
                            let endPos = 0;

                            if (window.getSelection) {
                              sel = window.getSelection();
                              if (
                                sel.getRangeAt &&
                                sel.rangeCount &&
                                (sel.anchorNode.className === 'inputEquation' ||
                                  sel.anchorNode.parentElement.className ===
                                    'inputEquation')
                              ) {
                                range = sel.getRangeAt(0);
                                range.deleteContents();

                                /**
                                 * 插入tag
                                 */
                                const el = document.createElement('div');
                                el.innerHTML = getInsertHtml(
                                  `'${e.data.indexName}'`,
                                );

                                const frag = document.createDocumentFragment();

                                const node = el.firstChild;
                                const lastNode = frag.appendChild(node);

                                range.insertNode(frag);

                                /**
                                 * 在插入tag后，将光标移动到tag之后
                                 */
                                if (lastNode) {
                                  range = range.cloneRange();
                                  range.setStartAfter(lastNode);
                                  range.collapse(true);
                                  sel.removeAllRanges();
                                  sel.addRange(range);
                                }

                                /**
                                 * 在插入tag之后，再插入一个空格，解决连续添加多个tag后，点击键盘删除键，会把所有tag都删除问题
                                 */
                                const expressionDom =
                                  document.querySelector('.inputEquation');
                                removeNonBreakingSpaces(expressionDom);
                                insertNode(
                                  expressionDom,
                                  '',
                                  false,
                                  false,
                                  true,
                                );
                              } else {
                                startPos =
                                  document.querySelector('.inputEquation')
                                    .innerText.length;
                                endPos =
                                  document.querySelector('.inputEquation')
                                    .innerText.length;

                                let textToInsert =
                                  document.querySelector(
                                    '.inputEquation',
                                  ).innerText;
                                const indexName = `'${e.data.indexName}'`;

                                /**
                                 * 根据光标插入
                                 */
                                textToInsert =
                                  textToInsert.substring(0, startPos) +
                                  indexName +
                                  textToInsert.substring(
                                    endPos,
                                    textToInsert.length,
                                  );

                                /**
                                 * 插入tag使用appendChild，避免数据重复问题，在插入之前，先把输入框清空，再重新赋值
                                 */
                                const elm =
                                  document.querySelector('.inputEquation');
                                while (elm.hasChildNodes()) {
                                  elm.removeChild(elm.lastChild);
                                }

                                splitBySingleQuotedStrings(textToInsert);
                              }
                            }

                            setTimeout(() => {
                              const str = getExpressionStr();
                              doAction({
                                actionType: 'setValue',
                                componentId: 'projectModalId',
                                args: {
                                  value: {
                                    isChange: str,
                                  },
                                },
                              });
                            }, 0);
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
      ],
    },
    {
      visibleOn: "${modalTitle !== 'look'}",
      type: 'group',
      body: [
        {
          visibleOn: "${modalTitle !== 'look'}",
          label: '公式',
          name: 'isChange',
          id: 'crudEquationId',
          required: true,
          ignoreSchemaCheck: true,
          labelRemark: '支持加、减、乘、除、常数、括号及三元运算',
          asFormItem: true,
          children: ({ data, onChange }) => {
            return <InputEquation data={data} onChange={onChange} />;
          },
        },
      ],
    },
    {
      visibleOn: "${modalTitle !== 'look'}",
      type: 'group',
      label: '',
      withoutMarginBottom: true,
      body: [
        {
          type: 'flex',
          justify: 'flex-start',
          items: [
            {
              disabledOn: "${modalTitle === 'look'}",
              label: '编译',
              type: 'button',
              actionType: 'ajax',
              api: {
                url: '/collectionmeasure/compute/expression/compile',
                method: 'post',
                data: {
                  expressionStr: '${expressionStr}',
                },
                requestAdaptor(api) {
                  const expressionDom =
                    document.querySelector('.inputEquation');
                  removeNonBreakingSpaces(expressionDom);
                  const str = getExpressionStr();

                  return {
                    ...api,
                    data: {
                      ...api.data,
                      expressionStr: str,
                    },
                  };
                },
                adaptor: (payload, res) => {
                  const status = Number(res?.code);
                  const str = getExpressionStr();
                  return {
                    status: status === 200 ? 0 : status,
                    msg: status === 200 ? '编译成功' : res?.message,
                    data: {
                      compileStatus: status === 200,
                      expressionStr: str,
                      isChange: str,
                    },
                  };
                },
              },
            },
            {
              style: {
                marginLeft: 20,
              },
              type: 'tpl',
              tpl: '公式编辑完成后，需对公式进行编译，编译完成后才可提交',
            },
          ],
        },
      ],
    },
  ];
};

// 新增、编辑、查看、复制
export const Modal = (props) => {
  const { apiUrl, modalTitle, staticShow } = props;

  addRule('validateMonth', (values, value) => {
    if (!value) {
      return {
        error: true,
        msg: '请输入 1-31',
      };
    } else if (!MONTH.test(value)) {
      return {
        error: true,
        msg: '请输入正确的格式',
      };
    }
    return true;
  });
  return {
    title: modalTitle,
    size: 'lg',
    showCloseButton: "${modalTitle === 'look'}",
    className: 'projectModal',
    body: [
      {
        type: 'form',
        static: staticShow,
        // mode: 'inline',
        labelWidth: 100,
        canAccessSuperData: modalTitle !== '新增',
        id: 'projectModalId',
        initApi: {
          method: 'get',
          url: '/collectionmeasure/badge/configure/get/user/tenantCode',
          adaptor: (payload) => {
            const tenantCodeOptions = payload?.map((item) => ({
              value: item?.value,
              label: item?.name,
            }));
            return {
              ...payload,
              tenantCodeOptions,
            };
          },
        },
        data:
          modalTitle === '新增'
            ? {
                frequency: undefined,
                planName: undefined,
                calculateType: undefined,
                status: undefined,
                modalTitle: 'add',
                calculationDay: undefined,
                calculationDayType: undefined,
                createdAt: undefined,
                effectDate: undefined,
                expression: undefined,
                id: undefined,
                operateTime: undefined,
                operator: undefined,
                planCode: undefined,
                remark: undefined,
                scene: undefined,
                tenantCode: undefined,
                frequencyInput: undefined,
              }
            : {
                expressionStr: '${expression}',
                modalTitle: '${modalTitle}',
                isChange: '${expression}',
              },
        api: {
          url: apiUrl,
          method: 'post',
          data: {
            planCode: '${planCode}',
            scene: '${scene}',
            effectDate: '${effectDate}',
            frequency: '${frequency}',
            dateNo: '${dateNo}',
            planName: '${planName}',
            status: '${status}',
            expression: '${expression}',
            remark: '${remark}',
            calculationDayType: '${calculationDayType}',
            calculationDay: '${calculationDay}',
            calculateType: '${calculateType}',
            tenantCode: '${tenantCode}',
            tenantCodeOptions: '${tenantCodeOptions}',
          },
          requestAdaptor(api) {
            const str = getExpressionStr();
            const { calculationDay, dateNo } = api.data;
            const { planName, tenantCode, tenantCodeOptions } = api.data;
            const tenantCodeStr = tenantCodeOptions.map(
              (item) => `${item.label}_`,
            );
            const tenantCodeMap = tenantCodeOptions.reduce((acc, item) => {
              acc[item.value] = `${item.label}_`;
              return acc;
            }, {});
            let planNameParam = planName;
            const isIn = tenantCodeStr.some((item) =>
              planName.startsWith(item),
            );
            planNameParam =
              planName && isIn
                ? planName
                : tenantCodeMap[tenantCode] + planName;

            return {
              ...api,
              data: {
                ...api.data,
                expression: str,
                calculationDay: calculationDay
                  ? calculationDay.toString()
                  : undefined,
                dateNo: dateNo ? dateNo.toString() : undefined,
                planName: planNameParam,
                tenantCodeOptions: undefined,
              },
            };
          },
          adaptor: (payload, res) => {
            const status = Number(res?.code);
            return {
              status: status === 200 ? 0 : status,
              msg: res.message,
            };
          },
        },
        body: [
          {
            type: 'group',
            body: [
              {
                disabledOn: "${modalTitle === 'look'}",
                required: true,
                className: 'selectWidth selectStyle',
                clearable: true,
                type: 'select',
                name: 'scene',
                label: '使用场景',
                labelField: 'paramName',
                valueField: 'paramCode',
                source: {
                  method: 'get',
                  url: '/collectionmeasure/constantConfig/queryConstantConfig',
                  data: {
                    paramCode: 'useScene',
                  },
                },
              },
              {
                disabledOn: "${modalTitle === 'look'}",
                required: true,
                type: 'input-date',
                name: 'effectDate',
                className: 'selectStyle',
                label: '生效日期',
                format: 'YYYY-MM-DD',
                minDate: '+1days',
              },
              {
                disabledOn: "${modalTitle === 'look'}",
                type: 'input-group',
                required: true,
                label: '频次',
                labelRemark:
                  '在绩效计算日未选择的情况下，实际绩效计算日为N-1日',
                body: [
                  {
                    required: true,
                    // className: 'frequencySelect',
                    type: 'select',
                    name: 'frequency',
                    label: '频次',
                    value: 'DAY',
                    options: [
                      {
                        label: '每月',
                        value: 'MONTH',
                      },
                      {
                        label: '每日',
                        value: 'DAY',
                      },
                    ],
                    autoFill: {
                      dateNo: undefined,
                    },
                  },
                  {
                    disabledOn: "${modalTitle === 'look'}",
                    visibleOn: "${frequency === 'MONTH'}",
                    clearable: true,
                    required: true,
                    // className: 'frequencyInput',
                    type: 'input-number',
                    name: 'dateNo',
                    placeholder: '请输入1-31',
                    min: 1,
                    max: 31,
                  },
                ],
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                value: "${modalTitle === 'copy' ? '' : planName}",
                disabledOn: "${modalTitle === 'look'}",
                required: true,
                showCounter: true,
                maxLength: 100,
                ignoreSchemaCheck: true,
                className: 'frequencyInput',
                label: '方案名称',
                type: 'input-text',
                name: 'planName',
                placeholder: '请输入',
              },
              {
                type: 'input-group',
                label: '绩效计算日',
                labelRemark: 'N号如果填写31，则代表是月底',
                body: [
                  {
                    disabledOn: "${modalTitle === 'look'}",
                    type: 'select',
                    clearable: true,
                    name: 'calculationDayType',
                    options: [
                      {
                        label: '当月',
                        value: 'CURRENT_MONTH',
                      },
                      {
                        label: '上月',
                        value: 'LAST_MONTH',
                      },
                    ],
                    onEvent: {
                      change: {
                        actions: [
                          {
                            actionType: 'custom',
                            script: (context, doAction, e) => {
                              const { calculationDayType } = e.data;
                              if (!calculationDayType) {
                                doAction({
                                  actionType: 'setValue',
                                  componentId: 'projectModalId',
                                  args: {
                                    value: {
                                      calculationDay: undefined,
                                    },
                                  },
                                });
                              }
                            },
                          },
                        ],
                      },
                    },
                  },
                  {
                    disabledOn:
                      "${!calculationDayType || modalTitle === 'look'}",
                    className: 'frequencyInput',
                    type: 'input-number',
                    name: 'calculationDay',
                    min: 1,
                    max: 31,
                    placeholder: '请输入1-31',
                  },
                ],
              },
              {
                disabledOn: "${modalTitle === 'look'}",
                type: 'radios',
                name: 'calculateType',
                label: '正负值类型',
                required: true,
                value: 'ADD',
                options: [
                  {
                    label: '正向',
                    value: 'ADD',
                  },
                  {
                    label: '负向',
                    value: 'SUBTRACT',
                  },
                ],
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                disabledOn: "${modalTitle === 'look'}",
                required: true,
                name: 'status',
                type: 'radios',
                label: '状态',
                value: 'ENABLE',
                columnRatio: 4,
                options: [
                  {
                    label: '启用',
                    value: 'ENABLE',
                  },
                  {
                    label: '停用',
                    value: 'DISABLE',
                  },
                ],
              },
              {
                type: 'select',
                label: '业务线',
                name: 'tenantCode',
                disabledOn:
                  '${modalTitle === "edit" || modalTitle === "look" || modalTitle === "copy"}',
                required: true,
                columnRatio: 4,
                source: '${tenantCodeOptions}',
                selectFirst: modalTitle === '新增',
                onEvent: {
                  change: {
                    actions: [
                      {
                        actionType: 'reset',
                        componentId: 'projectModalId',
                      },
                      {
                        actionType: 'reset',
                        componentId: 'indexNameID',
                      },
                      {
                        actionType: 'custom',
                        script: (context, doAction, e) => {
                          if (document.querySelector('.inputEquation')) {
                            document.querySelector('.inputEquation').innerText =
                              '';
                          }
                        },
                      },

                      {
                        actionType: 'clearError',
                        componentId: 'projectModalId',
                      },
                    ],
                  },
                },
              },
            ],
          },
          ...ModalCrudJson(),
          {
            type: 'group',
            body: [
              {
                visibleOn: "${modalTitle === 'look'}",
                disabledOn: "${modalTitle === 'look'}",
                clearable: true,
                showCounter: true,
                maxLength: 500,
                label: '加工逻辑',
                asFormItem: true,
                ignoreSchemaCheck: true,
                children: ({ data, onChange }) => {
                  return (
                    <InputEquation data={data} onChange={onChange} disabled />
                  );
                },
                name: 'expression',
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                disabledOn: "${modalTitle === 'look'}",
                clearable: true,
                showCounter: true,
                maxLength: 500,
                label: "${modalTitle === 'look' ? '　　备注' : '备注'}",
                type: 'textarea',
                name: 'remark',
                placeholder: '请输入',
              },
            ],
          },
        ],
      },
    ],
    actions: [
      {
        visibleOn: "${modalTitle === 'add'}",
        disabledOn: '${expressionStr !== isChange || !compileStatus}',
        disabledTip: {
          content:
            "${expressionStr !== isChange || !compileStatus ? '请先编译公式' : ''}",
          placement: 'top',
          mouseLeaveDelay: 0,
          rootClose: true,
        },
        type: 'button',
        actionType: 'submit',
        label: '提交',
        primary: true,
      },
      {
        visibleOn: "${modalTitle !== 'look' && modalTitle !== 'add'}",
        disabledOn: '${expressionStr !== isChange || !compileStatus}',
        disabledTip: {
          content:
            "${expressionStr !== isChange || !compileStatus ? '请先编译公式' : ''}",
          placement: 'top',
          mouseLeaveDelay: 0,
          rootClose: true,
        },
        reload: 'none',
        type: 'button',
        actionType: 'submit',
        label: '提交',
        primary: true,
      },
      // {
      //   visibleOn: "${modalTitle === 'look'}",
      //   type: 'action',
      //   actionType: 'close',
      //   label: '返 回',
      // },
      {
        visibleOn: "${modalTitle !== 'look'}",
        type: 'action',
        actionType: 'close',
        label: '取 消',
      },
    ],
  };
};

// 绩效试算
const TrialModal = (props) => {
  // const { jobTagOptions } = props;

  addRule('validationsDec', (values, value) => {
    const list = value?.split('\n')?.map((i) => i.trim());
    if (!value) {
      return {
        error: true,
        msg: `请输入`,
      };
    } else if (list.length > 200) {
      return {
        error: true,
        msg: `已输入条${list.length}, 超出最大限制200条`,
      };
    }
    return true;
  });

  return {
    className: 'trialModalWizard',
    title: '【${planName}】试跑',
    size: 'lg',
    body: [
      {
        data: {
          submitMeasureDate: moment().subtract(1, 'days').format('YYYY-MM-DD'),
          selected: '',
        },
        id: 'trialModalWizardID',
        type: 'wizard',
        value: 0,
        labelPlacement: 'vertical',
        actionFinishLabel: '确认',
        steps: [
          {
            title: '方案信息',
            mode: 'horizontal',
            body: [
              {
                type: 'group',
                body: [
                  {
                    disabled: true,
                    required: true,
                    className: 'selectClass',
                    type: 'select',
                    name: 'scene',
                    label: '使用场景',
                    labelField: 'paramName',
                    valueField: 'paramCode',
                    source: {
                      method: 'get',
                      url: '/collectionmeasure/constantConfig/queryConstantConfig',
                      data: {
                        paramCode: 'useScene',
                      },
                    },
                  },
                  {
                    disabled: true,
                    required: true,
                    className: 'selectClass',
                    type: 'input-text',
                    name: 'planName',
                    label: '方案名称',
                  },
                ],
              },
              {
                type: 'group',
                body: [
                  {
                    disabled: true,
                    required: true,
                    name: 'expression',
                    label: '公式',
                    ignoreSchemaCheck: true,
                    asFormItem: true,
                    children: ({ data, onChange }) => {
                      return (
                        <InputEquation
                          data={data}
                          onChange={onChange}
                          disabled
                        />
                      );
                    },
                  },
                ],
              },
              {
                style: {
                  marginLeft: 108,
                },
                type: 'crud',
                primaryField: 'id',
                syncLocation: false,
                autoFillHeight: { maxHeight: 800 },
                alwaysShowPagination: true,
                perPage: 20,
                api: {
                  url: '/collectionmeasure/plan/index/list',
                  method: 'post',
                  data: {
                    planCode: '${planCode}',
                    pageNum: '${page}',
                    pageSize: '${perPage}',
                  },
                  adaptor: (payload, res) => {
                    const status = Number(res.code);
                    const items = res?.data?.list.map((item) => {
                      return {
                        ...item,
                        remark: item.remark !== undefined ? item.remark : '',
                      };
                    });
                    return {
                      data: {
                        items,
                        count: res?.data?.total,
                        total: res?.data?.total,
                      },
                      status: status === 200 ? 0 : status,
                      msg: res?.message,
                    };
                  },
                },
                columns: [
                  {
                    name: 'indexName',
                    label: '指标名称',
                  },
                  {
                    name: 'indexType',
                    label: '指标类型',
                    type: 'mapping',
                    map: indexTypeOptions,
                  },
                  {
                    name: 'processType',
                    label: '加工方式',
                    type: 'mapping',
                    map: processTypeOptions,
                  },
                  {
                    name: 'remark',
                    label: '备注',
                  },
                ],
              },
            ],
          },
          {
            title: '选择用户',
            body: [
              {
                type: 'service',
                api: {
                  method: 'get',
                  url: '/collectionmeasure/constantConfig/queryConstantConfig',
                  data: {
                    paramCode:
                      '${tenantCode === "postLoan" ? "jlb" : "jlb_" + tenantCode}',
                  },
                  adaptor: (payload, res) => {
                    const list = Array.isArray(payload)
                      ? payload
                      : payload?.data || [];
                    const jlbColumnMap = (list || []).reduce((acc, item) => {
                      acc[item.paramCode] = item.paramName;
                      return acc;
                    }, {});
                    const jlbColumnOptions = (list || []).map((item) => {
                      return {
                        label: item.paramName,
                        value: item.paramCode,
                      };
                    });
                    return {
                      data: { jlbColumnMap, jlbColumnOptions },
                      status: res.code === 200 ? 0 : res.code,
                    };
                  },
                },
                body: [
                  {
                    className: 'noneTogglerToolbar',
                    type: 'crud',
                    primaryField: 'employeeNo',
                    id: 'stpeTwoCrudID',
                    syncLocation: false,
                    // autoFillHeight: true,
                    autoFillHeight: { maxHeight: 800 },
                    alwaysShowPagination: true,
                    perPage: 100,
                    keepItemSelectionOnPageChange: true,
                    headerToolbar: ['bulk-actions'],
                    bulkActions: [
                      {
                        type: 'tpl',
                        tpl: '',
                      },
                    ],
                    api: {
                      url: '/collectionmeasure/plan/user/list',
                      method: 'post',
                      data: {
                        queueNames:
                          "${queueNames ? SPLIT(queueNames,',') : undefined}",
                        jobLabels:
                          "${jobLabels ? SPLIT(jobLabels,',') : undefined}",
                        jobMarkets:
                          "${jobMarkets ? SPLIT(jobMarkets,',') : undefined}",
                        userNames: "${userNames? [userNames] : ''}",
                        multipleData: '${multipleData}',
                        measureDate: '${measureDate}',
                        pageNum: '${page}',
                        pageSize: '${perPage}',
                        tenantCode: '${tenantCode}',
                      },
                      requestAdaptor(api) {
                        const { multipleData } = api.data;
                        if (multipleData) {
                          api.data.userNames = multipleData
                            .split('\n')
                            .map((i) => i.trim());
                        }
                        delete api.data.multipleData;
                        return {
                          ...api,
                          data: { ...api.data },
                        };
                      },
                      adaptor: (payload, res) => {
                        const status = Number(res.code);

                        const items = res?.data?.list.map((item) => {
                          return {
                            ...item,
                            jobLabel: item.jobLabel ? item.jobLabel : '-',
                          };
                        });

                        return {
                          data: {
                            items,
                            count: res?.data?.total,
                            total: res?.data?.total,
                          },
                          status: status === 200 ? 0 : status,
                          msg: res?.message,
                        };
                      },
                    },
                    onEvent: {
                      selectedChange: {
                        actions: [
                          {
                            actionType: 'custom',
                            script: (context, doAction, e) => {
                              const ids = e.data.newItems.reduce((pre, cur) => {
                                const tmpArr = pre;
                                tmpArr.push(cur.employeeNo);
                                return tmpArr;
                              }, []);

                              setTimeout(() => {
                                doAction({
                                  actionType: 'setValue',
                                  componentId: 'trialModalWizardID',
                                  args: {
                                    value: {
                                      selected: ids,
                                    },
                                  },
                                });
                              }, 0);
                            },
                          },
                        ],
                      },
                    },
                    filter: {
                      title: '',
                      submitText: '',
                      id: 'crudUserNameID',
                      data: {
                        isMultiple: false,
                        multipleData: '',
                      },
                      body: [
                        {
                          type: 'group',
                          mode: 'horizontal',
                          body: [
                            {
                              columnRatio: 4,
                              required: true,
                              name: 'measureDate',
                              type: 'input-date',
                              label: '试算日期',
                              format: 'YYYY-MM-DD',
                              value: '-1days',
                              onEvent: {
                                change: {
                                  actions: [
                                    {
                                      actionType: 'setValue',
                                      componentId: 'trialModalWizardID',
                                      args: {
                                        value: {
                                          submitMeasureDate: '${measureDate}',
                                        },
                                      },
                                    },
                                  ],
                                },
                              },
                            },
                            {
                              columnRatio: 4,
                              type: 'input-group',
                              name: 'input-group',
                              label: '用户账号',
                              body: [
                                {
                                  visibleOn: '${!isMultiple}',
                                  id: 'userNamesInputID',
                                  inputClassName: 'modalInputGroupWidth',
                                  type: 'input-text',
                                  name: 'userNames',
                                },
                                {
                                  visibleOn: '${isMultiple}',
                                  id: 'userNamesMultipleID',
                                  inputClassName: 'modalInputGroupWidth',
                                  type: 'select',
                                  name: 'userNamesMultiple',
                                  multiple: true,
                                  onEvent: {
                                    change: {
                                      actions: [
                                        {
                                          actionType: 'setValue',
                                          componentId: 'crudUserNameID',
                                          args: {
                                            value: {
                                              isMultiple: false,
                                              multipleData: '',
                                            },
                                          },
                                        },
                                      ],
                                    },
                                  },
                                },
                                {
                                  icon: 'fa fa-th-list',
                                  type: 'button',
                                  actionType: 'dialog',
                                  dialog: {
                                    id: 'batch_modal_id',
                                    title: '批量筛选',
                                    body: [
                                      {
                                        type: 'form',
                                        id: 'batchFormTextarea_id',
                                        className: 'batchFormTextarea',
                                        onEvent: {
                                          validateSucc: {
                                            actions: [
                                              {
                                                actionType: 'setValue',
                                                componentId: 'crudUserNameID',
                                                args: {
                                                  value: {
                                                    isMultiple: true,
                                                    multipleData:
                                                      '${userNamesDec}',
                                                  },
                                                },
                                              },
                                              {
                                                actionType: 'setValue',
                                                componentId:
                                                  'userNamesMultipleID',
                                                args: {
                                                  value: '批量数据',
                                                },
                                              },
                                              {
                                                actionType: 'setValue',
                                                componentId: 'userNamesInputID',
                                                args: {
                                                  value: '',
                                                },
                                              },
                                              {
                                                actionType: 'closeDialog',
                                                componentId: 'batch_modal_id',
                                              },
                                            ],
                                          },
                                        },
                                        body: [
                                          {
                                            type: 'tpl',
                                            tpl: '请输入需要筛选的用户账号，每行一条，最大200条！',
                                          },
                                          {
                                            required: true,
                                            type: 'textarea',
                                            name: 'userNamesDec',
                                            label: '',
                                            validateOnChange: true,
                                            validations: {
                                              validationsDec: true,
                                            },
                                          },
                                        ],
                                      },
                                    ],
                                    actions: [
                                      {
                                        type: 'action',
                                        actionType: 'close',
                                        label: '取 消',
                                      },
                                      {
                                        type: 'button',
                                        label: '确认',
                                        primary: true,
                                        onEvent: {
                                          click: {
                                            actions: [
                                              {
                                                actionType: 'validate',
                                                componentId:
                                                  'batchFormTextarea_id',
                                              },
                                            ],
                                          },
                                        },
                                      },
                                    ],
                                  },
                                },
                              ],
                            },
                            {
                              columnRatio: 4,
                              label: '队列',
                              type: 'select',
                              name: 'queueNames',
                              clearable: true,
                              searchable: true,
                              multiple: true,
                              maxTagCount: 2,
                              checkAll: true,
                              defaultCheckAll: true,
                              overflowTagPopover: {
                                title: '',
                              },
                              menuTpl: {
                                type: 'tooltip-wrapper',
                                content: '${label}',
                                body: '<div>${label}</div>',
                              },
                              source: {
                                method: 'get',
                                url: '/collectionmeasure/queue/list',
                                data: {
                                  tenantCode: '${tenantCode}',
                                },
                                adaptor: (payload) => {
                                  const temp = payload.queueNames.map(
                                    (item) => {
                                      return {
                                        label: item,
                                        value: item,
                                      };
                                    },
                                  );
                                  return {
                                    status: 0,
                                    data: {
                                      items: [...temp],
                                    },
                                  };
                                },
                              },
                            },
                            {
                              columnRatio: 4,
                              label: '作业标签',
                              type: 'select',
                              name: 'jobLabels',
                              clearable: true,
                              searchable: true,
                              multiple: true,
                              maxTagCount: 2,
                              checkAll: true,
                              defaultCheckAll: true,
                              overflowTagPopover: {
                                title: '',
                              },
                              menuTpl: {
                                type: 'tooltip-wrapper',
                                content: '${label}',
                                body: '<div>${label}</div>',
                              },
                              source: {
                                method: 'get',
                                url: '/collectionmeasure/constantConfig/queryConstantConfig',
                                sendOn: '${tenantCode}',
                                trackExpression: '${tenantCode}',
                                data: {
                                  paramCode:
                                    '${tenantCode === "postLoan" ? "jlb" : "jlb_" + tenantCode}',
                                },
                                adaptor: (payload) =>
                                  (payload || []).map((item) => ({
                                    value: item?.paramCode,
                                    label: item?.paramName,
                                  })),
                              },
                            },
                            {
                              columnRatio: 4,
                              label: '职场',
                              clearable: true,
                              multiple: true,
                              type: 'select',
                              name: 'jobMarkets',
                              className: 'selectStyle',
                              labelField: 'paramName',
                              valueField: 'paramCode',
                              source: {
                                method: 'get',
                                url: '/collectionmeasure/constantConfig/queryConstantConfig',
                                sendOn: '${tenantCode}',
                                trackExpression: '${tenantCode}',
                                data: {
                                  paramCode:
                                    '${tenantCode === "postLoan" ? "workPlace" : "workPlace_" + tenantCode}',
                                },
                              },
                            },
                          ],
                        },
                      ],
                      actions: [
                        {
                          type: 'submit',
                          level: 'primary',
                          label: '查 询',
                        },
                        {
                          type: 'reset',
                          label: '重 置',
                        },
                      ],
                    },
                    columns: [
                      {
                        name: 'realName',
                        label: '用户姓名',
                      },
                      {
                        name: 'userName',
                        label: '用户账号',
                      },
                      {
                        name: 'employeeNo',
                        label: '工号',
                      },
                      {
                        name: 'queueName',
                        label: '队列',
                      },
                      {
                        name: 'jobLabel',
                        label: '作业标签',
                        type: 'mapping',
                        source: '${jlbColumnMap}',
                      },
                      {
                        name: 'jobMarket',
                        label: '职场',
                      },
                      {
                        name: 'director',
                        label: '主任',
                      },
                      {
                        name: 'supervisor',
                        label: '主管',
                      },
                      {
                        name: 'headOfTheCity',
                        label: '城市负责人',
                      },
                    ],
                  },
                ],
              },
            ],
          },
        ],
        api: {
          url: '/collectionmeasure/plan/trial',
          method: 'post',
          data: {
            planCode: '${planCode}',
            measureDate: '${submitMeasureDate}',
            employeeNos: '${selected}',
          },
          adaptor: (payload, res) => {
            const status = Number(res.code);
            return {
              status: status === 200 ? 0 : status,
              data: { ...res.data },
              msg: res.message,
            };
          },
        },
      },
    ],
    actions: [
      {
        type: 'button',
        actionType: 'cancel',
        label: '取消',
      },
    ],
  };
};

// 试跑
const TrialRunModal = (props) => {
  const { apiUrl, sceneOptions, jobTagOptions } = props;

  return {
    className: 'TrialRunModal',
    title: '【${planName}】试跑',
    size: 'lg',
    body: [
      {
        type: 'crud',
        primaryField: 'id',
        syncLocation: false,
        autoFillHeight: { maxHeight: 800 },
        alwaysShowPagination: true,
        perPage: 20,
        api: {
          url: apiUrl,
          method: 'post',
          data: {
            planCode: '${planCode}',
            taskStatus: '${taskStatus}',
            timeStart: "${taskTime ? SPLIT(taskTime,',')[0] : ''}",
            timeEnd: "${taskTime ? SPLIT(taskTime,',')[1] : ''}",
            pageNum: '${page}',
            pageSize: '${perPage}',
          },
          adaptor: (payload, res) => {
            const status = Number(res.code);
            return {
              data: {
                items: res?.data?.list,
                count: res?.data?.total,
                total: res?.data?.total,
              },
              status: status === 200 ? 0 : status,
              msg: res?.message,
            };
          },
        },
        headerToolbar: [
          {
            label: '发起试跑',
            level: 'primary',
            type: 'button',
            actionType: 'ajax',
            api: {
              url: '/collectionmeasure/plan/detail',
              method: 'get',
              data: {
                planCode: '${planCode}',
              },
              adaptor: (payload, res) => {
                const status = Number(res.code);
                return {
                  status: status === 200 ? 0 : status,
                  data: { ...res.data },
                };
              },
            },
            feedback: {
              ...TrialModal({ jobTagOptions }),
            },
          },
        ],
        filter: {
          title: '',
          submitText: '',
          body: [
            {
              type: 'select',
              name: 'taskStatus',
              className: 'selectStyle',
              label: '状态',
              options: taskStatusOptions,
            },
            {
              label: '创建时间',
              type: 'input-datetime-range',
              name: 'taskTime',
              format: 'YYYY-MM-DD HH:mm:ss',
            },
          ],
          actions: [
            {
              type: 'submit',
              level: 'primary',
              label: '查 询',
            },
            {
              type: 'reset',
              label: '重 置',
            },
          ],
        },
        columns: [
          {
            name: 'scene',
            label: '使用场景',
            type: 'mapping',
            map: sceneOptions,
          },
          {
            name: 'planName',
            label: '方案名称',
          },
          {
            name: 'measureDate',
            label: '绩效日期',
          },
          {
            name: 'operator',
            label: '操作人',
          },
          {
            name: 'status',
            label: '任务状态',
            type: 'mapping',
            map: taskStatusOptions,
          },
          {
            name: 'createdAt',
            label: '创建时间',
          },
          {
            type: 'operation',
            label: '操作',
            buttons: [
              {
                visibleOn: "${status !== 'PROCESSING'}",
                type: 'button',
                label: '查看',
                level: 'link',
                onEvent: {
                  click: {
                    actions: [
                      {
                        actionType: 'custom',
                        script: (context, doAction, e) => {
                          doAction({
                            actionType: 'setValue',
                            componentId: 'trialRunDetailModalId',
                            args: {
                              value: {
                                taskId: e.data.taskId,
                              },
                            },
                          });
                        },
                      },
                    ],
                  },
                },
                actionType: 'dialog',
                dialog: TrialRunDetailModal(),
              },
              {
                visibleOn: "${status !== 'PROCESSING'}",
                label: '删除',
                type: 'button',
                actionType: 'ajax',
                level: 'link',
                confirmText: '确认要删除吗？',
                api: {
                  method: 'post',
                  url: '/collectionmeasure/task/trial/delete',
                  data: {
                    taskId: '${taskId}',
                  },
                  adaptor: (payload, res) => {
                    const status = Number(res.code);
                    return {
                      status: status === 200 ? 0 : status,
                      msg: res?.message,
                    };
                  },
                },
              },
            ],
          },
        ],
      },
    ],
    actions: [
      {
        type: 'button',
        actionType: 'cancel',
        label: '取消',
      },
    ],
  };
};

const TrialRunDetailModal = () => {
  return {
    title: '【${planName}】试跑查看',
    size: 'lg',
    body: [
      {
        type: 'crud',
        className: ' pm-crud',
        syncLocation: false,
        columnsTogglable: false,
        autoFillHeight: { maxHeight: 800 },
        autoGenerateFilter: {
          showBtnToolbar: false,
          defaultExpanded: false,
        },
        api: {
          url: '/collectionmeasure/task/trial/detail',
          method: 'post',
          data: {
            taskId: '${taskId}',
            userName: '${userName}',
            employeeNo: '${employeeNo}',
            pageNum: '${page}',
            pageSize: '${perPage}',
          },
          adaptor: (payload, res) => {
            const status = Number(res.code);

            const fixedFn = (index, data) => {
              if (index < 9) {
                return 'left';
              } else {
                return '';
              }
            };

            const columns = res.data.tableTitle.map((item, index) => {
              return {
                name: item.indexCode,
                label: item.indexName,
                fixed: fixedFn(index, res),
              };
            });
            return {
              data: {
                columns,
                items: res.data.tableBody.list,
                count: res?.data?.tableBody.total,
                isDisabledBtn: !res.data.tableBody.list.length,
              },
              status: status === 200 ? 0 : status,
              msg: res?.message,
            };
          },
        },
        headerToolbar: [
          {
            disabledOn: '${isDisabledBtn}',
            label: '下载',
            level: 'primary',
            type: 'button',
            onEvent: {
              click: {
                actions: [
                  {
                    actionType: 'custom',
                    script: (context, doAction, e) => {
                      const { taskId } = e.data.__super.__super.__super.__super;
                      window.open(
                        `${location.origin}/collectionmeasure/task/trial/detail/download?taskId=${taskId}`,
                      );
                    },
                  },
                ],
              },
            },
          },
          {
            disabledOn: "${!(status === 'SUCCESS' && !isDisabledBtn)}",
            disabledTip: {
              content: '任务状态为成功的可发送邮件！',
              placement: 'top',
              mouseLeaveDelay: 0,
              rootClose: true,
            },
            label: '发送邮件',
            level: 'primary',
            type: 'button',
            actionType: 'dialog',
            dialog: {
              title: '发送邮件',
              body: [
                {
                  type: 'form',
                  mode: 'horizontal',
                  horizontal: {
                    left: 2,
                    right: 10,
                    offset: 2,
                  },
                  api: {
                    url: '/collectionmeasure/task/trial/detail/send',
                    method: 'post',
                    data: {
                      taskIds: '${taskId}',
                      emails: '${emails}',
                    },
                    requestAdaptor(api) {
                      const { emails } = api.data;
                      const list = emails?.split('\n').map((i) => i.trim());
                      return {
                        ...api,
                        data: { ...api.data, emails: list },
                      };
                    },
                    adaptor: (payload, res) => {
                      const status = Number(res?.code);
                      return {
                        status: status === 200 ? 0 : status,
                        msg: res.message,
                      };
                    },
                  },
                  body: [
                    {
                      required: true,
                      label: '收件人',
                      type: 'textarea',
                      name: 'emails',
                      description: '支持录入多个邮箱地址，请用回车键隔开',
                    },
                  ],
                },
              ],
            },
          },
        ],
        filter: {
          title: '',
          submitText: '',
          body: [
            {
              className: 'modalInputWidth',
              clearable: true,
              label: '用户账号',
              placeholder: '请输入',
              name: 'userName',
              type: 'input-text',
            },
            {
              className: 'modalInputWidth',
              clearable: true,
              label: '工号',
              placeholder: '请输入',
              name: 'employeeNo',
              type: 'input-text',
            },
          ],
          actions: [
            {
              type: 'submit',
              level: 'primary',
              label: '查 询',
            },
            {
              type: 'reset',
              label: '重 置',
            },
          ],
        },
      },
    ],
    actions: [
      {
        type: 'action',
        actionType: 'cancel',
        label: '返 回',
      },
    ],
  };
};

// 实跑
const PracticalModal = (props) => {
  const { sceneOptions } = props;

  return {
    id: 'practical_modal_id',
    title: '【${planName}】实跑',
    size: 'lg',
    type: 'dialog',
    body: [
      {
        className: 'PracticalModal',
        type: 'crud',
        primaryField: 'taskId',
        syncLocation: false,
        autoFillHeight: { maxHeight: 800 },
        alwaysShowPagination: true,
        perPage: 20,
        api: {
          url: '/collectionmeasure/task/list',
          method: 'post',
          data: {
            planCode: '${planCode}',
            taskStatus: '${taskStatus}',
            timeStart: "${taskTime ? SPLIT(taskTime,',')[0] : ''}",
            timeEnd: "${taskTime ? SPLIT(taskTime,',')[1] : ''}",
            pageNum: '${page}',
            pageSize: '${perPage}',
          },
          adaptor: (payload, res) => {
            const status = Number(res.code);
            return {
              data: {
                items: res?.data?.list,
                count: res?.data?.total,
                total: res?.data?.total,
              },
              status: status === 200 ? 0 : status,
              msg: res?.message,
            };
          },
        },
        filter: {
          title: '',
          submitText: '',
          body: [
            {
              clearable: true,
              type: 'select',
              name: 'taskStatus',
              className: 'selectStyle',
              label: '状态',
              options: taskStatus1Options,
            },
            {
              clearable: true,
              label: '创建时间',
              type: 'input-datetime-range',
              name: 'taskTime',
              format: 'YYYY-MM-DD HH:mm:ss',
            },
          ],
          actions: [
            {
              type: 'submit',
              level: 'primary',
              label: '查 询',
            },
            {
              type: 'reset',
              label: '重 置',
            },
          ],
        },
        onEvent: {
          selectedChange: {
            actions: [
              {
                actionType: 'setValue',
                componentId: 'practical_modal_id',
                args: {
                  value: {
                    selectedData: '${event.data.newItems}',
                  },
                },
              },
              {},
            ],
          },
        },
        headerToolbar: ['bulkActions'],
        bulkActions: [
          {
            label: '发送邮件',
            level: 'primary',
            type: 'button',
            disabledOn: '${selectedData|sendmailBtn}',
            disabledTip: {
              content: '请勾选任务状态为成功的！',
              placement: 'top',
              mouseLeaveDelay: 0,
              rootClose: true,
            },
            actionType: 'dialog',
            dialog: {
              title: '发送邮件',
              body: [
                {
                  type: 'form',
                  mode: 'horizontal',
                  horizontal: {
                    left: 2,
                    right: 10,
                    offset: 2,
                  },
                  api: {
                    url: '/collectionmeasure/task/detail/send',
                    method: 'post',
                    data: {
                      taskIds: "${SPLIT(ids,',')}",
                      emails: '${emails}',
                    },
                    requestAdaptor(api) {
                      const { emails } = api.data;
                      const list = emails?.split('\n').map((i) => i.trim());
                      return {
                        ...api,
                        data: { ...api.data, emails: list },
                      };
                    },
                    adaptor: (payload, res) => {
                      const status = Number(res?.code);
                      return {
                        status: status === 200 ? 0 : status,
                        msg: res.message,
                      };
                    },
                  },
                  body: [
                    {
                      required: true,
                      label: '收件人',
                      type: 'textarea',
                      name: 'emails',
                      description: '支持录入多个邮箱地址，请用回车键隔开',
                    },
                  ],
                },
              ],
            },
          },
        ],
        columns: [
          {
            name: 'scene',
            label: '使用场景',
            type: 'mapping',
            map: sceneOptions,
          },
          {
            name: 'planName',
            label: '方案名称',
          },
          {
            name: 'measureDate',
            label: '绩效日期',
          },
          {
            name: 'status',
            label: '任务状态',
            type: 'mapping',
            map: taskStatus1Options,
          },
          {
            name: 'createdAt',
            label: '创建时间',
          },
          {
            type: 'operation',
            label: '操作',
            buttons: [
              {
                visibleOn: "${status === 'SUCCESS' || status === 'FAIL'}",
                type: 'button',
                label: '下载',
                level: 'link',
                onEvent: {
                  click: {
                    actions: [
                      {
                        actionType: 'custom',
                        script: (context, doAction, e) => {
                          const { taskId } = e.data;
                          window.open(
                            `${location.origin}/collectionmeasure/task/detail/download?taskId=${taskId}`,
                          );
                        },
                      },
                    ],
                  },
                },
              },
              {
                visibleOn: "${status === 'SUCCESS' || status === 'FAIL'}",
                label: '重启',
                type: 'button',
                actionType: 'ajax',
                level: 'link',
                confirmText: '确认要重启吗？',
                api: {
                  method: 'post',
                  url: '/collectionmeasure/task/rerun',
                  data: {
                    taskId: '${taskId}',
                  },
                  adaptor: (payload, res) => {
                    const status = Number(res.code);
                    return {
                      status: status === 200 ? 0 : status,
                      msg: res?.message,
                    };
                  },
                },
              },
              {
                visibleOn: "${status === 'SUCCESS' || status === 'FAIL'}",
                label: '删除',
                type: 'button',
                actionType: 'ajax',
                level: 'link',
                confirmText: '确认要删除吗？',
                api: {
                  method: 'post',
                  url: '/collectionmeasure/task/delete',
                  data: {
                    taskId: '${taskId}',
                  },
                  adaptor: (payload, res) => {
                    const status = Number(res.code);
                    return {
                      status: status === 200 ? 0 : status,
                      msg: res?.message,
                    };
                  },
                },
              },
            ],
          },
        ],
      },
    ],
    actions: [
      {
        type: 'button',
        actionType: 'cancel',
        label: '取消',
      },
    ],
  };
};
