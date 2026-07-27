/* eslint-disable */
import { addRule } from '@dataseed/amis';
import { useEffect } from 'react';

import {
  getInsertHtml,
  insertNode,
  removeNonBreakingSpaces,
  splitBySingleQuotedStrings,
} from '@/utils/inserTag.js';

import {
  CODE,
  INDEXNAME,
  indexSourceOptions,
  indexTypeOptions,
  processTypeOptions,
  statusOptions,
} from '../constant';

const getExpressionStr = () => {
  const expressionDom = document.querySelector('.inputEquation');
  const expressionStr = expressionDom.innerText;
  const str = expressionStr.replace(/[\n\r]/g, '');
  return str.trim();
};

export const PageForm = (props) => {
  const { sceneOptions } = props;

  return {
    title: '',
    submitText: '',
    body: [
      {
        type: 'group',
        mode: 'horizontal',
        body: [
          {
            clearable: true,
            label: '指标归属',
            type: 'select',
            name: 'sceneForm',
            options: sceneOptions,
            columnRatio: 4,
          },
          {
            clearable: true,
            label: '指标来源',
            type: 'select',
            name: 'indexSourceForm',
            options: indexSourceOptions,
            columnRatio: 4,
          },
          {
            clearable: true,
            label: '指标类型',
            type: 'select',
            name: 'indexTypeForm',
            options: indexTypeOptions,
            columnRatio: 4,
          },
          {
            clearable: true,
            label: '指标名称',
            name: 'indexNameForm',
            type: 'input-text',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            clearable: true,
            label: '指标代码',
            name: 'indexCodeForm',
            type: 'input-text',
            placeholder: '请输入',
            columnRatio: 4,
          },
          {
            clearable: true,
            label: '状态',
            name: 'statusForm',
            type: 'select',
            value: 'ENABLE',
            options: statusOptions,
            columnRatio: 4,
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
                return (payload || []).map((item) => ({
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

export const PageTable = (props) => {
  const { sceneOptions } = props;

  return [
    {
      width: 200,
      name: 'indexSource',
      label: '指标来源',
      type: 'mapping',
      map: indexSourceOptions,
    },
    {
      width: 200,
      name: 'scene',
      label: '指标归属',
      type: 'mapping',
      map: sceneOptions,
    },
    {
      name: 'tenantCodeDesc',
      label: '业务线',
    },
    {
      width: 200,
      name: 'indexType',
      label: '指标类型',
      type: 'mapping',
      map: indexTypeOptions,
    },
    {
      width: 200,
      name: 'indexName',
      label: '指标名称',
    },
    {
      width: 200,
      name: 'indexCode',
      label: '指标代码',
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
      type: 'operation',
      label: '操作',
      width: 200,
      align: 'center',
      fixed: 'right',
      buttons: [
        {
          visibleOn: '${LOOK}',
          type: 'button',
          label: '查看',
          level: 'link',
          actionType: 'ajax',
          api: {
            sendOn: "${modalTitle === 'look'}",
            url: '/collectionmeasure/indexinfo/detail',
            method: 'get',
            data: {
              indexCode: '${indexCode}',
            },
            adaptor: (payload, res) => {
              const status = Number(res.code);
              return {
                status: status === 200 ? 0 : status,
                data: { ...res.data, modalTitle: 'look' },
              };
            },
          },
          feedback: {
            ...Modal({
              modalTitle: '查看',
              apiUrl: '',
              method: '',
            }),
          },
        },
        {
          visibleOn:
            "${COPY && (indexSource === 'METRIC_SYS' || indexSource === 'SYSTEM')}",
          type: 'button',
          label: '复制',
          level: 'link',
          actionType: 'ajax',
          api: {
            url: '/collectionmeasure/indexinfo/detail',
            method: 'get',
            data: {
              indexCode: '${indexCode}',
            },
            adaptor: (payload, res) => {
              const status = Number(res.code);
              return {
                status: status === 200 ? 0 : status,
                data: { ...res.data, modalTitle: 'copy' },
              };
            },
          },
          feedback: {
            ...Modal({
              modalTitle: '复制',
              apiUrl: '/collectionmeasure/indexinfo/add',
              method: 'post',
            }),
          },
        },
        {
          visibleOn: '${EDIT}',
          type: 'button',
          label: '编辑',
          level: 'link',
          actionType: 'ajax',
          api: {
            url: '/collectionmeasure/indexinfo/detail',
            method: 'get',
            data: {
              indexCode: '${indexCode}',
            },
            adaptor: (payload, res) => {
              const status = Number(res.code);
              return {
                status: status === 200 ? 0 : status,
                data: { ...res.data, modalTitle: 'edit' },
              };
            },
          },
          feedback: {
            ...Modal({
              modalTitle: '编辑',
              apiUrl: '/collectionmeasure/indexinfo/modify',
              method: 'put',
            }),
          },
        },
      ],
    },
  ];
};

const IndexNameJson = () => {
  return [
    {
      visibleOn: '${isIndexName}',
      id: 'indexNameID',
      disabledOn: "${modalTitle === 'look'}",
      clearable: true,
      required: true,
      type: 'select',
      name: 'subIndexName',
      value: '${subIndexName|indexNameEcho}',
      label: '指标名称',
      labelField: 'indexName',
      valueField: 'indexName',
      ignoreSchemaCheck: true,
      autoComplete: {
        sendOn: '${tenantCode}',
        method: 'post',
        url: '/collectionmeasure/indexinfo/chooseList',
        data: {
          queryType: 'index',
          pageNum: 1,
          pageSize: '${term ? 1000 : 10}',
          indexName: '${term || subIndexName}',
          processType: '${processType}',
          tenantCode: '${tenantCode}',
          selfIndexCode: "${modalTitle === 'edit' ? indexCode : ''}",
        },
        adaptor: (payload) => {
          return {
            status: 0,
            data: {
              options: [...payload.list],
            },
          };
        },
      },
    },
    {
      visibleOn: '${!isIndexName}',
      id: 'indexNameID',
      disabledOn: "${modalTitle === 'look'}",
      clearable: true,
      required: true,
      type: 'select',
      name: 'subIndexName',
      value: '${subIndexName|indexNameEcho}',
      ignoreSchemaCheck: true,
      label: '指标名称',
      labelField: 'indexName',
      valueField: 'indexName',
      autoComplete: {
        sendOn: '${tenantCode}',
        method: 'post',
        url: '/collectionmeasure/indexinfo/chooseList',
        data: {
          queryType: 'index',
          pageNum: 1,
          pageSize: '${term ? 1000 : 10}',
          indexName: '${term || subIndexName}',
          processType: '${processType}',
          tenantCode: '${tenantCode}',
          selfIndexCode: "${modalTitle === 'edit' ? indexCode : ''}",
        },
        adaptor: (payload) => {
          return {
            status: 0,
            data: {
              options: [...payload.list],
            },
          };
        },
      },
    },
  ];
};

const InputEquation = (props) => {
  const { data, onChange, disabled } = props;

  useEffect(() => {
    if (
      document.querySelector('.inputEquation') &&
      data.subIndexName &&
      data.subIndexName.includes("'")
    ) {
      /**
       * 初始化时，匹配数据是否包含【'**'】关键字，有的话，转化为指标tag
       */
      splitBySingleQuotedStrings(data.expressionStr, disabled);
    } else if (
      document.querySelector('.inputEquation') &&
      data.expressionStr &&
      document.querySelector('.inputEquation').innerText !==
        data.expressionStr &&
      data.expressionStr.includes("'")
    ) {
      /**
       * 初始化时，匹配数据是否包含【'**'】关键字，有的话，转化为指标tag
       */
      splitBySingleQuotedStrings(data.expressionStr, disabled);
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

const CUSTOM_GC = (props) => {
  return [
    {
      /**
       * 当指标来源（indexSource）为指标中心（METRIC_SYS）时，不展示
       */
      visibleOn:
        "${processType === 'CUSTOM_GC' && indexSource !== 'METRIC_SYS' && tenantCode}",
      type: 'group',
      label: '选择指标',
      asFormItem: true,
      clearValueOnHidden: true,
      body: [
        {
          id: 'indexNameID',
          className: 'modaltable',
          type: 'crud',
          primaryField: 'id',
          syncLocation: false,
          // autoFillHeight: true,
          autoFillHeight: { maxHeight: 800 },
          alwaysShowPagination: true,
          perPage: 20,
          api: {
            sendOn: '${tenantCode}',
            trackExpression: '${tenantCode}',
            url: '/collectionmeasure/indexinfo/chooseList',
            method: 'post',
            data: {
              queryType: 'index',
              indexName: '${indexName1}',
              indexCode: '${indexCode1}',
              selfIndexCode: "${modalTitle === 'edit' ? indexCode : ''}",
              processType: '${processType}',
              tenantCode: '${tenantCode}',
              pageNum: '${page}',
              pageSize: '${perPage}',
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
                type: 'group',
                mode: 'horizontal',
                body: [
                  {
                    disabledOn: "${modalTitle === 'look'}",
                    clearable: true,
                    label: '指标名称',
                    name: 'indexName1',
                    type: 'input-text',
                    placeholder: '请输入',
                  },
                  {
                    disabledOn: "${modalTitle === 'look'}",
                    clearable: true,
                    label: '指标代码',
                    name: 'indexCode1',
                    type: 'input-text',
                    placeholder: '请输入',
                  },
                ],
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
                                componentId: 'targetModalId',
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
      /**
       * 当指标来源（indexSource）为指标中心（METRIC_SYS）时，不展示
       */
      visibleOn:
        "${processType === 'CUSTOM_GC' && indexSource !== 'METRIC_SYS' && tenantCode}",
      type: 'group',
      body: [
        {
          visibleOn:
            "${modalTitle === 'edit' || modalTitle === 'add' || modalTitle === 'copy'}",
          label: '公式',
          labelRemark: '支持加、减、乘、除、常数、括号及三元运算',
          name: 'isChange',
          required: true,
          ignoreSchemaCheck: true,
          clearValueOnHidden: true,
          asFormItem: true,
          children: ({ data, onChange }) => {
            return <InputEquation data={data} onChange={onChange} />;
          },
        },
        {
          visibleOn: "${modalTitle === 'look'}",
          className: 'inputEquationAmis',
          label: '公式',
          labelRemark: '支持加、减、乘、除、常数、括号及三元运算',
          name: 'subIndexName',
          clearValueOnHidden: true,
          asFormItem: true,
          ignoreSchemaCheck: true,
          required: true,
          disabledOn: "${modalTitle === 'look'}",
          asFormItem: true,
          children: ({ data, onChange }) => {
            return <InputEquation data={data} onChange={onChange} disabled />;
          },
        },
      ],
    },
    {
      /**
       * 当指标来源（indexSource）为指标中心（METRIC_SYS）时，不展示
       */
      visibleOn:
        "${processType === 'CUSTOM_GC' && indexSource !== 'METRIC_SYS' && tenantCode}",
      type: 'group',
      label: '',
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

const CUSTOM_PM = (props) => {
  return [
    {
      /**
       * 当指标来源（indexSource）为指标中心（METRIC_SYS）时，不展示
       */
      visibleOn:
        "${processType === 'CUSTOM_PM' && indexSource !== 'METRIC_SYS' && tenantCode}",
      type: 'group',
      body: [
        ...IndexNameJson(),
        {
          disabledOn: "${modalTitle === 'look'}",
          clearable: true,
          required: true,
          type: 'select',
          name: 'rankType',
          label: '排名方式',
          options: [
            {
              label: '升序排名',
              value: 'ASC',
            },
            {
              label: '降序排名',
              value: 'DESC',
            },
          ],
        },
      ],
    },
    {
      /**
       * 当指标来源（indexSource）为指标中心（METRIC_SYS）时，不展示
       */
      visibleOn:
        "${processType === 'CUSTOM_PM' && indexSource !== 'METRIC_SYS' && tenantCode}",
      required: true,
      type: 'group',
      label: '范围',
      asFormItem: true,
      body: [
        {
          type: 'panel',
          title: '',
          body: [
            {
              type: 'flex',
              justify: 'space-around',
              items: [
                { type: 'tpl', tpl: '范围类型' },
                { type: 'tpl', tpl: '范围值' },
              ],
            },
            {
              type: 'divider',
            },
            {
              type: 'flex',
              justify: 'space-around',
              items: [
                { type: 'tpl', tpl: '　队列　' },
                {
                  id: 'queueName_id',
                  disabledOn: "${modalTitle === 'look'}",
                  type: 'select',
                  required: true,
                  clearable: true,
                  searchable: true,
                  multiple: true,
                  maxTagCount: 2,
                  checkAll: true,
                  defaultCheckAll: true,
                  ignoreSchemaCheck: true,
                  overflowTagPopover: {
                    title: '',
                  },
                  name: 'queueName',
                  value: "${queueName === 'ALL' ? queueValue : queueName}",
                  className: 'selectStyle',
                  label: '',
                  source: {
                    method: 'get',
                    url: '/collectionmeasure/queue/queueObjectList',
                    sendOn: '${tenantCode}',
                    trackExpression: '${tenantCode}',
                    data: {
                      tenantCode: '${tenantCode}',
                    },
                    adaptor: (payload) => {
                      return (payload?.queueList || []).map((item) => ({
                        value: item?.queueCode,
                        label: item?.queueName,
                      }));
                    },
                  },
                },
              ],
            },
            {
              type: 'divider',
            },
            {
              type: 'flex',
              justify: 'space-around',
              items: [
                { type: 'tpl', tpl: '作业标签' },
                {
                  id: 'jobLabel_id',
                  disabledOn: "${modalTitle === 'look'}",
                  type: 'select',
                  required: true,
                  clearable: true,
                  searchable: true,
                  multiple: true,
                  maxTagCount: 2,
                  checkAll: true,
                  defaultCheckAll: true,
                  ignoreSchemaCheck: true,
                  overflowTagPopover: {
                    title: '',
                  },
                  name: 'jobLabel',
                  value: "${jobLabel === 'ALL' ? jlbValue : jobLabel}",
                  className: 'selectStyle',
                  label: '',
                  source: '${jlbOps}',
                },
              ],
            },
            {
              type: 'divider',
            },
            {
              type: 'flex',
              justify: 'space-around',
              items: [
                { type: 'tpl', tpl: '绩效标识' },
                {
                  id: 'spTag_id',
                  disabledOn: "${modalTitle === 'look'}",
                  required: true,
                  clearable: true,
                  multiple: true,
                  searchable: true,
                  checkAll: true,
                  maxTagCount: 3,
                  type: 'select',
                  name: 'specialTag',
                  className: 'selectStyle',
                  ignoreSchemaCheck: true,
                  label: '',
                  value:
                    "${specialTag === 'ALL' ? specialTagValue : specialTag}",
                  source: '${specialTagOps}',
                },
              ],
            },
            {
              type: 'divider',
            },
            {
              type: 'flex',
              justify: 'space-around',
              items: [
                { type: 'tpl', tpl: '　职场　' },
                {
                  id: 'workplace_id',
                  disabledOn: "${modalTitle === 'look'}",
                  required: true,
                  clearable: true,
                  multiple: true,
                  type: 'select',
                  name: 'workplace',
                  className: 'selectStyle',
                  label: '',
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
          actions: [],
        },
      ],
    },
  ];
};

const CUSTOM_DZ = (props) => {
  return [
    {
      /**
       * 当指标来源（indexSource）为指标中心（METRIC_SYS）时，不展示
       */
      visibleOn:
        "${processType === 'CUSTOM_DZ' && indexSource !== 'METRIC_SYS' && tenantCode}",
      type: 'group',
      body: [
        {
          id: 'comparisonNameId',
          disabledOn: "${modalTitle === 'look'}",
          required: true,
          clearable: true,
          type: 'select',
          name: 'comparisonCode',
          label: '系数名称',
          labelField: 'comparisonName',
          valueField: 'comparisonCode',
          autoComplete: {
            method: 'get',
            url: '/collectionmeasure/comparison/list',
            data: {
              comparisonName: '${term || comparisonName}',
              pageNum: 1,
              pageSize: '${term ? 1000 : 10}',
              tenantCode: '${tenantCode}',
            },
            adaptor: (payload, res, api) => {
              return {
                status: 0,
                data: {
                  options: [...payload.list],
                },
              };
            },
          },
        },
        ...IndexNameJson(),
      ],
    },
    {
      /**
       * 当指标来源（indexSource）为指标中心（METRIC_SYS）时，不展示
       */
      visibleOn:
        "${processType === 'CUSTOM_DZ' && indexSource !== 'METRIC_SYS' && tenantCode}",
      required: true,
      type: 'group',
      label: '范围',
      asFormItem: true,
      body: [
        {
          type: 'panel',
          title: '',
          body: [
            {
              type: 'flex',
              justify: 'space-around',
              items: [
                { type: 'tpl', tpl: '范围类型' },
                { type: 'tpl', tpl: '范围值' },
              ],
            },
            {
              type: 'divider',
            },
            {
              type: 'flex',
              justify: 'space-around',
              items: [
                { type: 'tpl', tpl: '　队列　' },
                {
                  id: 'queueName_id',
                  disabledOn: "${modalTitle === 'look'}",
                  type: 'select',
                  required: true,
                  clearable: true,
                  searchable: true,
                  multiple: true,
                  maxTagCount: 2,
                  checkAll: true,
                  defaultCheckAll: true,
                  ignoreSchemaCheck: true,
                  overflowTagPopover: {
                    title: '',
                  },
                  name: 'queueName',
                  value: "${queueName === 'ALL' ? queueValue : queueName}",
                  className: 'selectStyle',
                  label: '',
                  source: {
                    method: 'get',
                    url: '/collectionmeasure/queue/queueObjectList',
                    sendOn: '${tenantCode}',
                    trackExpression: '${tenantCode}',
                    data: {
                      tenantCode: '${tenantCode}',
                    },
                    adaptor: (payload) => {
                      return (payload?.queueList || []).map((item) => ({
                        value: item?.queueCode,
                        label: item?.queueName,
                      }));
                    },
                  },
                },
              ],
            },
            {
              type: 'divider',
            },
            {
              type: 'flex',
              justify: 'space-around',
              items: [
                { type: 'tpl', tpl: '作业标签' },
                {
                  id: 'jobLabel_id',
                  disabledOn: "${modalTitle === 'look'}",
                  type: 'select',
                  required: true,
                  clearable: true,
                  searchable: true,
                  multiple: true,
                  maxTagCount: 2,
                  checkAll: true,
                  defaultCheckAll: true,
                  ignoreSchemaCheck: true,
                  overflowTagPopover: {
                    title: '',
                  },
                  name: 'jobLabel',
                  value: "${jobLabel === 'ALL' ? jlbValue : jobLabel}",
                  className: 'selectStyle',
                  label: '',
                  source: '${jlbOps}',
                },
              ],
            },
            {
              type: 'divider',
            },
            {
              type: 'flex',
              justify: 'space-around',
              items: [
                { type: 'tpl', tpl: '绩效标识' },
                {
                  id: 'spTag_id',
                  disabledOn: "${modalTitle === 'look'}",
                  required: true,
                  clearable: true,
                  multiple: true,
                  searchable: true,
                  maxTagCount: 3,
                  checkAll: true,
                  type: 'select',
                  name: 'specialTag',
                  className: 'selectStyle',
                  ignoreSchemaCheck: true,
                  label: '',
                  value:
                    "${specialTag === 'ALL' ? specialTagValue : specialTag}",
                  source: '${specialTagOps}',
                },
              ],
            },
            {
              type: 'divider',
            },
            {
              type: 'flex',
              justify: 'space-around',
              items: [
                { type: 'tpl', tpl: '　职场　' },
                {
                  id: 'workplace_id',
                  disabledOn: "${modalTitle === 'look'}",
                  required: true,
                  clearable: true,
                  multiple: true,
                  type: 'select',
                  name: 'workplace',
                  className: 'selectStyle',
                  label: '',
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
          actions: [],
        },
      ],
    },
  ];
};

const CUSTOM_TJ = (props) => {
  return [
    {
      /**
       * 当指标来源（indexSource）为指标中心（METRIC_SYS）时，不展示
       */
      visibleOn:
        "${processType === 'CUSTOM_TJ' && indexSource !== 'METRIC_SYS' && tenantCode}",
      type: 'group',
      body: [
        {
          disabledOn: "${modalTitle === 'look'}",
          required: true,
          clearable: true,
          type: 'select',
          name: 'function',
          label: '统计函数',
          options: [
            {
              label: '平均数',
              value: 'AVG',
            },
            {
              label: '累计',
              value: 'SUM',
            },
            {
              label: '中位数',
              value: 'MEDIAN',
            },
            {
              label: '最小值',
              value: 'MIN',
            },
            {
              label: '最大值',
              value: 'MAX',
            },
          ],
        },
        {
          disabledOn: "${modalTitle === 'look'}",
          clearable: true,
          multiple: true,
          type: 'select',
          name: 'grouping',
          label: '分组',
          labelField: 'paramName',
          valueField: 'paramCode',
          source: {
            method: 'get',
            url: '/collectionmeasure/constantConfig/queryConstantConfig',
            data: {
              paramCode: 'gp',
            },
          },
        },
      ],
    },
    {
      /**
       * 当指标来源（indexSource）为指标中心（METRIC_SYS）时，不展示
       */
      visibleOn:
        "${processType === 'CUSTOM_TJ' && indexSource !== 'METRIC_SYS' && tenantCode}",
      required: true,
      type: 'group',
      label: '范围',
      asFormItem: true,
      body: [
        {
          type: 'panel',
          title: '',
          body: [
            {
              type: 'flex',
              justify: 'space-around',
              items: [
                { type: 'tpl', tpl: '范围类型' },
                { type: 'tpl', tpl: '范围值' },
              ],
            },
            {
              type: 'divider',
            },
            {
              type: 'flex',
              justify: 'space-around',
              items: [
                { type: 'tpl', tpl: '　队列　' },
                {
                  id: 'queueName_id',
                  disabledOn: "${modalTitle === 'look'}",
                  type: 'select',
                  required: true,
                  clearable: true,
                  searchable: true,
                  multiple: true,
                  maxTagCount: 2,
                  checkAll: true,
                  defaultCheckAll: true,
                  ignoreSchemaCheck: true,
                  overflowTagPopover: {
                    title: '',
                  },
                  name: 'queueName',
                  value: "${queueName === 'ALL' ? queueValue : queueName}",
                  className: 'selectStyle',
                  label: '',
                  source: {
                    method: 'get',
                    url: '/collectionmeasure/queue/queueObjectList',
                    sendOn: '${tenantCode}',
                    trackExpression: '${tenantCode}',
                    data: {
                      tenantCode: '${tenantCode}',
                    },
                    adaptor: (payload) => {
                      return (payload?.queueList || []).map((item) => ({
                        value: item?.queueCode,
                        label: item?.queueName,
                      }));
                    },
                  },
                },
              ],
            },
            {
              type: 'divider',
            },
            {
              type: 'flex',
              justify: 'space-around',
              items: [
                { type: 'tpl', tpl: '作业标签' },
                {
                  id: 'jobLabel_id',
                  disabledOn: "${modalTitle === 'look'}",
                  type: 'select',
                  required: true,
                  clearable: true,
                  searchable: true,
                  multiple: true,
                  maxTagCount: 2,
                  checkAll: true,
                  defaultCheckAll: true,
                  ignoreSchemaCheck: true,
                  overflowTagPopover: {
                    title: '',
                  },
                  name: 'jobLabel',
                  value: "${jobLabel === 'ALL' ? jlbValue : jobLabel}",
                  className: 'selectStyle',
                  label: '',
                  source: '${jlbOps}',
                },
              ],
            },
            {
              type: 'divider',
            },
            {
              type: 'flex',
              justify: 'space-around',
              items: [
                { type: 'tpl', tpl: '绩效标识' },
                {
                  id: 'spTag_id',
                  disabledOn: "${modalTitle === 'look'}",
                  required: true,
                  clearable: true,
                  multiple: true,
                  searchable: true,
                  checkAll: true,
                  maxTagCount: 3,
                  type: 'select',
                  name: 'specialTag',
                  className: 'selectStyle',
                  label: '',
                  ignoreSchemaCheck: true,
                  value:
                    "${specialTag === 'ALL' ? specialTagValue : specialTag}",
                  source: '${specialTagOps}',
                },
              ],
            },
            {
              type: 'divider',
            },
            {
              type: 'flex',
              justify: 'space-around',
              items: [
                { type: 'tpl', tpl: '　职场　' },
                {
                  id: 'workplace_id',
                  disabledOn: "${modalTitle === 'look'}",
                  required: true,
                  clearable: true,
                  multiple: true,
                  type: 'select',
                  name: 'workplace',
                  className: 'selectStyle',
                  label: '',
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
            {
              type: 'divider',
            },
            {
              type: 'flex',
              justify: 'space-around',
              items: [
                { type: 'tpl', tpl: '日期范围' },
                {
                  disabledOn: "${modalTitle === 'look'}",
                  required: true,
                  clearable: true,
                  value: 'TODAY',
                  type: 'select',
                  name: 'dateRange',
                  className: 'selectStyle',
                  label: '',
                  options: [
                    {
                      label: '当天',
                      value: 'TODAY',
                    },
                    {
                      label: '本月-上半月',
                      value: 'CURRENT_UP_HALF_MONTH',
                    },
                    {
                      label: '本月-下半月',
                      value: 'CURRENT_DOWN_HALF_MONTH',
                    },
                    {
                      label: '本月至当天',
                      value: 'UNTILDAY',
                    },
                    {
                      label: '上个月',
                      value: 'LASTMONTH',
                    },
                    {
                      label: '上个月-上半月',
                      value: 'LAST_UP_HALF_MONTH',
                    },
                    {
                      label: '上个月-下半月',
                      value: 'LAST_DOWN_HALF_MONTH',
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
  ];
};

// 新增、编辑、查看、复制
export const Modal = (props) => {
  const { modalTitle, apiUrl, method } = props;

  addRule('matchIndexName', (values, value) => {
    if (!value) {
      return {
        error: true,
        msg: '请输入',
      };
    } else if (!INDEXNAME.test(value)) {
      return {
        error: true,
        msg: '只能输入 汉字、数字、字母、_ 、- 、【 】、（ ）',
      };
    }
    return true;
  });

  addRule('matchIndexCode', (values, value) => {
    if (!value) {
      return {
        error: true,
        msg: '请输入',
      };
    } else if (!CODE.test(value)) {
      return {
        error: true,
        msg: '请输入字母大小写和下划线',
      };
    }
    return true;
  });

  return {
    className: 'targetModal',
    title: modalTitle,
    size: 'lg',
    body: {
      type: 'form',
      mode: 'horizontal',
      canAccessSuperData: modalTitle !== '新增',
      id: 'targetModalId',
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
              modalTitle: 'add',
              comparisonCode: undefined,
              createdAt: undefined,
              dateRange: undefined,
              expression: undefined,
              function: undefined,
              id: undefined,
              indexCode: undefined,
              indexName: undefined,
              indexSource: undefined,
              indexType: undefined,
              jobLabel: undefined,
              level: undefined,
              processType: undefined,
              queueName: undefined,
              rankType: undefined,
              remark: undefined,
              scene: undefined,
              status: undefined,
              subIndexCodes: undefined,
              subIndexName: undefined,
              updatedAt: undefined,
              workplace: undefined,
              compileStatus: false,
              tenantCode: undefined,
              isIndexName: false,
              codes: '',
            }
          : {
              codes: '',
              expression: '${expression}',
              inputEquation: '${expression}',
              subIndexName: '${subIndexName}',
              expressionStr: '${subIndexName}',
              isChange: '${subIndexName}',
              modalTitle: '${modalTitle}',
              compileStatus: false,
              isIndexName: false,
            },
      api: {
        url: apiUrl,
        method,
        data: {
          indexType: '${indexType}',
          indexSource: '${indexSource}',
          scene: '${scene}',
          indexName: '${indexName}',
          indexCode: '${indexCode}',
          remark: '${remark}',
          status: '${status}',
          processType: '${processType}',
          expression:
            "${processType === 'CUSTOM_GC' ? expressionStr : subIndexName}",
          rankType: '${rankType}',
          function: '${function}',
          queueName: '${queueName}',
          queueData: '${queueData}',
          jobLabel: '${jobLabel}',
          jlbOps: '${jlbOps}',
          tenantCode: '${tenantCode}',
          workplace: '${workplace}',
          dateRange: '${dateRange}',
          comparisonCode: '${comparisonCode}',
          specialTag: '${specialTag}',
          grouping: '${grouping}',
          tenantCodeOptions: '${tenantCodeOptions}',
        },
        tdata: {
          specialTagOps: '${specialTagOps}',
        },
        requestAdaptor(api) {
          const {
            queueData,
            queueName,
            jlbOps,
            jobLabel,
            processType,
            specialTag,
          } = api.data;
          const { specialTagOps } = api.tdata;
          /**
           * 当作业标签、队列、绩效标识全选时，传给服务端“ALL”
           */
          const queueNames = queueName?.split(',').length || [];
          const jobLabels = jobLabel?.split(',').length || [];
          const specialTagLabels = specialTag?.split(',').length || [];
          if (queueNames === queueData.length) {
            api.data.queueName = 'ALL';
          }
          if (jobLabels === jlbOps.length) {
            api.data.jobLabel = 'ALL';
          }
          if (specialTagLabels === specialTagOps.length) {
            api.data.specialTag = 'ALL';
          }
          delete api.data.jlbOps;
          delete api.data.queueData;

          for (const item in api.data) {
            if (api.data[item] === '') {
              api.data[item] = undefined;
            }
          }

          if (processType === 'CUSTOM_TJ') {
            api.data.grouping = api.data.grouping || '';
          }

          const expressionFn = () => {
            const { processType, expression } = api.data;
            if (processType !== 'CUSTOM_GC' && !expression) {
              return '';
            } else if (processType !== 'CUSTOM_GC' && expression) {
              return `'${expression}'`;
            } else {
              const str = getExpressionStr();
              return str;
            }
          };

          // 指标名称加上业务线前缀 electricPin: 电销
          const tenantCode = api.data.tenantCode;
          const indexName = api.data.indexName;
          const tenantCodeOptions = api.data.tenantCodeOptions;
          const tenantCodeStr = tenantCodeOptions.map(
            (item) => item.label + '_',
          );
          const tenantCodeMap = tenantCodeOptions.reduce((acc, item) => {
            acc[item.value] = item.label + '_';
            return acc;
          }, {});
          const isIn = tenantCodeStr.some((item) => indexName.startsWith(item));
          const indexNameParam =
            indexName && isIn
              ? indexName
              : tenantCodeMap[tenantCode] + indexName;
          return {
            ...api,
            data: {
              ...api.data,
              expression: expressionFn(),
              indexName: indexNameParam,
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
              columnRatio: 4,
              visibleOn: "${modalTitle === 'add'}",
              disabledOn:
                "${modalTitle === 'look' || (modalTitle === 'edit' && processType === 'SYSTEM')}",
              clearable: true,
              required: true,
              value: 'SYSTEM',
              type: 'select',
              name: 'indexSource',
              label: '指标来源',
              options: [
                {
                  label: '衍生指标',
                  value: 'SYSTEM',
                },
                {
                  label: '指标中心',
                  value: 'METRIC_SYS',
                },
              ],
              onEvent: {
                change: {
                  actions: [
                    {
                      expression: "indexSource === 'METRIC_SYS'",
                      actionType: 'setValue',
                      componentId: 'targetModalId',
                      args: {
                        value: {
                          status: 'ENABLE',
                          indexCode: '',
                        },
                      },
                    },
                  ],
                },
              },
            },
            {
              columnRatio: 4,
              visibleOn: "${modalTitle !== 'add'}",
              disabled: true,
              clearable: true,
              required: true,
              type: 'select',
              name: 'indexSource',
              label: '指标来源',
              options: indexSourceOptions,
            },
            {
              columnRatio: 4,
              disabledOn:
                "${modalTitle === 'look' || modalTitle === 'edit' || modalTitle === 'copy' || (modalTitle === 'edit' && processType === 'SYSTEM')}",
              clearable: true,
              required: true,
              type: 'select',
              name: 'scene',
              label: '指标归属',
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
              disabledOn:
                "${modalTitle === 'look' || (modalTitle === 'edit' && processType === 'SYSTEM') || indexSource === 'METRIC_SYS'}",
              required: true,
              type: 'radios',
              name: 'status',
              label: '状态',
              value: 'ENABLE',
              options: statusOptions,
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              columnRatio: 4,
              disabledOn:
                "${modalTitle === 'look' || (modalTitle === 'edit' && processType === 'SYSTEM' && indexSource !== 'METRIC_SYS')}",
              clearable: true,
              required: true,
              showCounter: true,
              maxLength: 50,
              value: "${modalTitle === 'copy' ? '' : indexName}",
              label: '指标名称',
              type: 'input-text',
              name: 'indexName',
              ignoreSchemaCheck: true,
              validateOnChange: true,
              validations: {
                matchIndexName: true,
              },
              placeholder: '请输入',
            },
            {
              visibleOn:
                "${(modalTitle === 'add' || modalTitle === 'copy') && indexSource !== 'METRIC_SYS'}",
              columnRatio: 4,
              type: 'service',
              api: {
                sendOn: "${modalTitle === 'add' || modalTitle === 'copy'}",
                url: '/collectionmeasure/indexinfo/generateCode',
                method: 'get',
                adaptor: (payload, res) => {
                  return {
                    data: {
                      indexCode: res.data,
                    },
                    status: status === 200 ? 0 : status,
                    msg: res?.message,
                  };
                },
              },
              body: [
                {
                  disabledOn: "${indexSource !== 'METRIC_SYS'}",
                  clearable: true,
                  required: true,
                  showCounter: true,
                  maxLength: 30,
                  label: '指标代码',
                  type: 'input-text',
                  name: 'indexCode',
                  validateOnChange: true,
                  validations: {
                    matchIndexCode: true,
                  },
                  placeholder: '请输入',
                },
              ],
            },
            {
              visibleOn:
                "${(modalTitle === 'add' || modalTitle === 'copy') && indexSource === 'METRIC_SYS'}",
              columnRatio: 4,
              clearable: true,
              required: true,
              showCounter: true,
              maxLength: 30,
              label: '指标代码',
              value: "${modalTitle === 'copy' ? '' : indexCode}",
              type: 'input-text',
              name: 'indexCode',
              ignoreSchemaCheck: true,
              placeholder: '请输入',
            },
            {
              visibleOn: "${modalTitle === 'look' || modalTitle === 'edit'}",
              disabled: true,
              columnRatio: 4,
              clearable: true,
              required: true,
              showCounter: true,
              maxLength: 30,
              label: '指标代码',
              type: 'input-text',
              name: 'indexCode',
              placeholder: '请输入',
            },
            {
              columnRatio: 4,
              disabledOn:
                "${modalTitle === 'look' || (modalTitle === 'edit' && processType === 'SYSTEM' && indexSource !== 'METRIC_SYS')}",
              required: true,
              clearable: true,
              label: '指标类型',
              type: 'select',
              name: 'indexType',
              options: indexTypeOptions,
            },
          ],
        },
        {
          type: 'group',
          body: [
            {
              type: 'select',
              label: '业务线',
              name: 'tenantCode',
              required: true,
              disabledOn:
                "${modalTitle === 'edit' || modalTitle === 'look' || modalTitle === 'copy'}",
              columnRatio: 4,
              source: '${tenantCodeOptions}',
              selectFirst: modalTitle === '新增',
              onEvent: {
                change: {
                  actions: [
                    {
                      actionType: 'setValue',
                      componentId: 'targetModalId',
                      args: {
                        value: {
                          modalTitle: 'add',
                          comparisonCode: undefined,
                          createdAt: undefined,
                          dateRange: undefined,
                          expression: undefined,
                          function: undefined,
                          id: undefined,
                          indexName: undefined,
                          indexSource: 'SYSTEM',
                          indexType: undefined,
                          jobLabel: undefined,
                          level: undefined,
                          processType: undefined,
                          queueName: undefined,
                          rankType: undefined,
                          remark: undefined,
                          scene: undefined,
                          status: 'ENABLE',
                          subIndexCodes: undefined,
                          subIndexName: undefined,
                          updatedAt: undefined,
                          workplace: undefined,
                          compileStatus: false,
                          isIndexName: false,
                          specialTag: undefined,
                          codes: '',
                        },
                      },
                    },
                    {
                      actionType: 'clearError',
                      componentId: 'targetModalId',
                    },
                    {
                      actionType: 'setValue',
                      componentId: 'comparisonNameId',
                      value: '',
                    },
                    {
                      actionType: 'setValue',
                      componentId: 'indexNameID',
                      value: '',
                    },
                    {
                      actionType: 'setValue',
                      componentId: 'queueName_id',
                      args: {
                        value: '',
                      },
                    },
                    {
                      actionType: 'setValue',
                      componentId: 'jobLabel_id',
                      args: {
                        value: '',
                      },
                    },
                    {
                      actionType: 'setValue',
                      componentId: 'workplace_id',
                      args: {
                        value: '',
                      },
                    },
                    {
                      actionType: 'setValue',
                      componentId: 'spTag_id',
                      args: {
                        value: '',
                      },
                    },
                    {
                      actionType: 'custom',
                      script: (context, doAction, e) => {
                        if (document.querySelector('.inputEquation')) {
                          document.querySelector('.inputEquation').innerText =
                            '';
                        }

                        doAction({
                          actionType: 'setValue',
                          componentId: 'indexNameID',
                          args: {
                            value: '',
                          },
                        });

                        doAction({
                          actionType: 'reload',
                          componentId: 'indexNameID',
                        });

                        doAction({
                          actionType: 'setValue',
                          componentId: 'targetModalId',
                          args: {
                            value: {
                              isIndexName: '${!isIndexName}',
                            },
                          },
                        });
                      },
                    },
                  ],
                },
              },
            },
          ],
        },
        {
          // 绩效标识
          type: 'service',
          api: {
            method: 'get',
            url: '/collectionmeasure/constantConfig/queryConstantConfig',
            sendOn: '${tenantCode}',
            trackExpression: '${tenantCode}',
            data: {
              paramCode:
                '${tenantCode === "postLoan" ? "spTag" : tenantCode + "_spTag"}',
            },
            adaptor: (payload) => {
              const options = (payload || []).map((item) => ({
                value: item?.paramCode,
                label: item?.paramName,
              }));
              return {
                data: {
                  specialTagOps: options,
                  specialTagValue: options?.map((v) => v?.value)?.join(),
                },
              };
            },
          },
        },
        {
          // 作业标签
          type: 'service',
          api: {
            method: 'get',
            url: '/collectionmeasure/constantConfig/queryConstantConfig',
            sendOn: '${tenantCode}',
            trackExpression: '${tenantCode}',
            data: {
              paramCode:
                '${tenantCode === "postLoan" ? "jlb" : "jlb_" + tenantCode}',
            },
            autoFill: {
              jlbValue: '111',
            },
            adaptor: (payload) => {
              const options = (payload || []).map((item) => ({
                value: item?.paramCode,
                label: item?.paramName,
              }));
              return {
                data: {
                  jlbOps: options,
                  jlbValue: options?.map((v) => v?.value)?.join(),
                },
              };
            },
          },
        },
        {
          type: 'group',
          body: [
            {
              disabledOn: "${modalTitle === 'look'}",
              clearable: true,
              showCounter: true,
              maxLength: 500,
              label: '备注',
              type: 'textarea',
              name: 'remark',
              placeholder: '请输入',
            },
          ],
        },
        {
          type: 'divider',
          visibleOn: "${indexSource !== 'METRIC_SYS'}",
        },
        {
          type: 'group',
          body: [
            {
              columnRatio: 6,
              visibleOn:
                "${processType !== 'SYSTEM' && indexSource !== 'METRIC_SYS'}",
              disabledOn: "${modalTitle === 'look' || modalTitle === 'edit'}",
              clearable: true,
              required: true,
              type: 'select',
              name: 'processType',
              label: '加工方式',
              options: processTypeOptions,
              onEvent: {
                change: {
                  actions: [
                    {
                      actionType: 'setValue',
                      componentId: 'comparisonNameId',
                      value: '',
                    },
                    {
                      actionType: 'setValue',
                      componentId: 'indexNameID',
                      value: '',
                    },
                    {
                      actionType: 'setValue',
                      componentId: 'queueName_id',
                      args: {
                        value: '',
                      },
                    },
                    {
                      actionType: 'setValue',
                      componentId: 'jobLabel_id',
                      args: {
                        value: '',
                      },
                    },
                    {
                      actionType: 'setValue',
                      componentId: 'workplace_id',
                      args: {
                        value: '',
                      },
                    },
                    {
                      actionType: 'setValue',
                      componentId: 'spTag_id',
                      args: {
                        value: '',
                      },
                    },
                  ],
                },
              },
            },
            {
              visibleOn:
                "${processType === 'CUSTOM_TJ' && indexSource !== 'METRIC_SYS' && tenantCode}",
              type: 'group',
              body: [...IndexNameJson()],
            },
          ],
        },
        ...CUSTOM_GC(),
        ...CUSTOM_PM(),
        ...CUSTOM_DZ(),
        ...CUSTOM_TJ(),
      ],
    },
    showCloseButton: "${modalTitle === 'look'}",
    actions: [
      // {
      //   visibleOn: "${modalTitle === 'look'}",
      //   type: 'action',
      //   actionType: 'cancel',
      //   reload: 'none',
      //   label: '返 回',
      // },
      {
        visibleOn: "${modalTitle === 'add'}",
        disabledOn:
          "${(expressionStr !== isChange || !compileStatus) && processType === 'CUSTOM_GC' && indexSource !== 'METRIC_SYS'}",
        disabledTip: {
          content:
            "${(expressionStr !== isChange || !compileStatus) && processType === 'CUSTOM_GC' ? '请先编译公式' : ''}",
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
        disabledOn:
          "${(expressionStr !== isChange || !compileStatus) && processType === 'CUSTOM_GC' && indexSource !== 'METRIC_SYS'}",
        disabledTip: {
          content:
            "${(expressionStr !== isChange || !compileStatus) && processType === 'CUSTOM_GC' ? '请先编译公式' : ''}",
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
      {
        visibleOn: "${modalTitle !== 'look'}",
        reload: 'none',
        type: 'action',
        actionType: 'cancel',
        label: '取 消',
      },
    ],
  };
};
