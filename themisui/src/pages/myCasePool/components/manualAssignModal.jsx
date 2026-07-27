import { HTTP_CODE } from '@/constant/httpCode';

const manualAssignModal = (formValue) => {
  return {
    title: '手动分配',
    size: 'lg',
    standardMode: true,
    id: 'manualAssignForm',
    showCloseButton: false,
    body: [
      {
        type: 'spinner',
        showOn: '${isEnd === false}',
        overlay: true,
        standardMode: true,
        body: [
          {
            type: 'form',
            standardMode: true,
            actions: [],
            api: {
              url: '${window:CONTEXT_PATH}case/my/allot',
              method: 'post',
              cache: 2000,
              data: {
                ...formValue,
                allotType: '${allotType}',
                userIds: '${ARRAYMAP(selectedOperators,item => item.id)}',
              },
              adaptor: (payload, res) => {
                const status = Number(res?.code);
                const isSuccess = status === HTTP_CODE.SUCCESS;
                return {
                  status: isSuccess ? 0 : status,
                  msg: isSuccess ? '' : res?.message,
                  data: {
                    ...res?.data,
                    startTime: Date.now(),
                  },
                };
              },
            },
            onEvent: {
              submitSucc: {
                actions: [
                  {
                    actionType: 'reload',
                    componentId: 'pollService',
                    data: {
                      requestSerial: '${event.data.result.data.requestSerial}',
                      startTime: '${event.data.result.data.startTime}',
                    },
                  },
                  {
                    actionType: 'setValue',
                    componentId: 'manualAssignForm',
                    args: {
                      value: {
                        isEnd: false,
                      },
                    },
                  },
                ],
              },
            },
            body: [
              {
                type: 'group-container',
                standardMode: true,
                isSmallGroup: true,
                items: [
                  {
                    type: 'panel',
                    standardMode: true,
                    body: [
                      {
                        type: 'group',
                        body: [
                          {
                            type: 'static',
                            label: '批次号',
                            name: 'batchNo',
                            columnRatio: 12,
                          },
                        ],
                      },
                      {
                        type: 'group',
                        body: [
                          {
                            type: 'static',
                            label: 'UID总数',
                            name: 'uidCount',
                            columnRatio: 4,
                          },
                          {
                            type: 'static',
                            label: '案件总数',
                            name: 'caseCount',
                            columnRatio: 4,
                          },
                          {
                            type: 'static',
                            label: '委案总金额',
                            name: 'lftUnpaidAmt',
                            columnRatio: 4,
                            tpl: '${lftUnpaidAmt ? ${lftUnpaidAmt|number} + "元" : "<span class=text-muted>-</span>"}',
                          },
                        ],
                      },
                      {
                        type: 'group',
                        body: [
                          {
                            required: true,
                            type: 'select',
                            label: '分案方式',
                            clearable: true,
                            name: 'allotType',
                            columnRatio: 12,
                            valueField: 'code',
                            labelField: 'name',
                            source: '${allotTypes}',
                          },
                        ],
                      },
                    ],
                  },
                  {
                    type: 'panel',
                    standardMode: true,
                    header: {
                      title: '分配经办',
                    },
                    body: [
                      {
                        type: 'crud',
                        syncLocation: false,
                        standardMode: true,
                        alwaysShowPagination: true,
                        perPage: 10,
                        primaryField: 'employeeNumber',
                        pickerMode: true,
                        multiple: true,
                        keepItemSelectionOnPageChange: true,
                        api: {
                          url: '${window:CONTEXT_PATH}user/getLawUserList',
                          method: 'post',
                          data: {
                            batchNo: formValue.batchNo,
                            pageNum: '${page}',
                            pageSize: '${perPage}',
                            realName: '${realName}',
                            employeeNumber: '${employeeNumber}',
                          },
                          adaptor: (payload, res) => {
                            const status = Number(res?.code);
                            return {
                              data: {
                                items: res?.data?.content,
                                total: res?.data?.totalElements || 0,
                              },
                              status: status === HTTP_CODE.SUCCESS ? 0 : status,
                              msg: res?.message,
                            };
                          },
                        },
                        filter: {
                          body: [
                            {
                              type: 'input-text',
                              name: 'realName',
                              label: '姓名',
                              clearable: true,
                              placeholder: '请输入姓名',
                              columnRatio: 6,
                            },
                            {
                              type: 'input-text',
                              name: 'employeeNumber',
                              clearable: true,
                              label: '工号',
                              placeholder: '请输入工号',
                              columnRatio: 6,
                            },
                          ],
                        },
                        columns: [
                          {
                            name: 'realName',
                            label: '姓名',
                          },
                          {
                            name: 'employeeNumber',
                            label: '工号',
                          },
                          {
                            name: 'moduleDesc',
                            label: '模块',
                          },
                          {
                            name: 'caseSwitchDesc',
                            label: '分案开关',
                          },
                          {
                            name: 'proportion',
                            label: '分案系数',
                          },
                          {
                            name: 'userStatusDesc',
                            label: '状态',
                          },
                        ],
                        onEvent: {
                          selectedChange: {
                            actions: [
                              {
                                actionType: 'setValue',
                                componentId: 'manualAssignForm',
                                args: {
                                  value: {
                                    selectedOperators: '${selectedItems}',
                                  },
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
            type: 'service',
            id: 'pollService',
            api: {
              url: '${window:CONTEXT_PATH}case/my/allot/result',
              sendOn: '${requestSerial}',
              data: {
                requestSerial: '${requestSerial}',
              },
              tdata: {
                startTime: '${startTime}',
              },
              config: {
                rejectedToFulfilled: true,
              },
              method: 'POST',
              adaptor: (payload, res, api) => {
                const { startTime } = api.tdata;
                const status = Number(res?.code);
                const currentTime = Date.now();
                const elapsedTime = currentTime - startTime;
                const maxTime = 5 * 60 * 1000; // 5分钟
                // 错误信息
                const msg =
                  res?.message ||
                  res?.data?.developerMessage ||
                  res?.data?.message;

                // 超过5分钟，停止轮询,如果最后一次是成功也算成功
                if (elapsedTime > maxTime && status !== HTTP_CODE.SUCCESS) {
                  return {
                    status: 0,
                    msg: '',
                    data: {
                      isEnd: true,
                      runState: 'TIMEOUT',
                      message: '轮询超时，请稍后查看结果',
                    },
                  };
                }
                // 接口成功
                if (status === HTTP_CODE.SUCCESS) {
                  const { total = 0, suc = 0, fail = 0 } = res.data || {};
                  return {
                    status: 0,
                    data: {
                      isEnd: true,
                      runState: 'SUCCESS',
                      message: `总共分配${total}，成功：${suc}，失败：${fail}`,
                    },
                  };
                }
                // 接口部分成功
                if (status === 17000008) {
                  return {
                    status: 0,
                    msg: '',
                    data: {
                      isEnd: false,
                      message: '分配中',
                    },
                  };
                }
                return {
                  status: 0,
                  msg: '',
                  data: {
                    isEnd: true,
                    runState: 'ERROR',
                    message: msg,
                  },
                };
              },
            },
            interval: 1000,
            silentPolling: false,
            loadingConfig: {
              show: false,
            },
            initFetch: false,
            stopAutoRefreshWhen: '${isEnd === true}',
            onEvent: {
              fetchInited: {
                actions: [
                  // 接口成功的提示
                  {
                    actionType: 'toast',
                    args: {
                      msgType: 'success',
                      msg: '${event.data.message}',
                    },
                    stopPropagation: '${!isEnd}',
                    expression:
                      '${event.data.isEnd && ARRAYSOME(["SUCCESS"], item => item === event.data.runState)}',
                  },
                  // 接口失败的提示
                  {
                    actionType: 'toast',
                    args: {
                      msgType: 'error',
                      msg: '${event.data.message}',
                    },
                    // 超时和接口失败
                    expression:
                      '${ARRAYSOME(["ERROR","TIMEOUT"], item => item === event.data.runState)}',
                  },
                  {
                    actionType: 'setValue',
                    componentId: 'manualAssignForm',
                    args: {
                      value: {
                        isEnd: undefined,
                      },
                    },
                    // 超时和接口失败
                    expression:
                      '${ARRAYSOME(["ERROR","TIMEOUT"], item => item === event.data.runState)}',
                  },
                  {
                    //  成功的时候关闭弹出框
                    actionType: 'closeDialog',
                    expression:
                      '${ARRAYSOME(["SUCCESS"], item => item === event.data.runState)}',
                  },
                ],
              },
            },
          },
        ],
      },
    ],
    actions: [
      {
        type: 'button',
        actionType: 'cancel',
        label: '取消',
        id: 'cancelBtn',
        disabledOn: '${isEnd === false}',
      },
      {
        reload: 'none',
        type: 'button',
        close: false,
        actionType: 'confirm',
        label: '确认',
        primary: true,
        id: 'confirmBtn',
        disabledOn:
          '${!selectedOperators || selectedOperators.length === 0 || isEnd === false}',
        disabledTip:
          '${!selectedOperators || selectedOperators.length === 0 ? "至少选择一位经办" : "分配中"}',
      },
    ],
  };
};

export default manualAssignModal;
