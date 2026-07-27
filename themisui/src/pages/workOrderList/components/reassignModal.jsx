/* eslint-disable */
import { HTTP_CODE } from '@/constant/httpCode';

const reassignSecondConfirmModal = (bool) => {
  return {
    type: 'dialog',
    title: bool
      ? '您确认将次工单转派给投诉处理专员吗？'
      : '您确认将此工单转派给该用户吗?',
    body: {
      type: 'form',
      onEvent: {
        submitSucc: {
          actions: [
            {
              actionType: 'close',
            },
            {
              actionType: 'close',
              componentId: 'reassignModal',
            },
            {
              actionType: 'reload',
              componentId: 'workOrderCrud',
            },
          ],
        },
      },
      api: {
        url: '${window:CONTEXT_PATH}work/order/transfer',
        method: 'post',
        data: {
          remark: '${remark}',
          bpmNo: '${bpmNo}',
          transferToComplaint: '${orderType}',
          userName: '${userName}',
        },
        requestAdaptor(api) {
          console.log(api, 'api');
          const { remark, bpmNo, transferToComplaint, userName } =
            api?.data || {};
          const data = {
            remark,
            bpmNos: [bpmNo],
          };
          if (bool) {
            data.transferToComplaint = transferToComplaint;
          } else {
            data.userName = userName;
          }
          return {
            ...api,
            data,
          };
        },

        adaptor: (payload, res) => {
          const status = Number(res?.code);
          return {
            status: status === HTTP_CODE.SUCCESS ? 0 : status,
            msg: res?.message,
          };
        },
      },
      body: [
        {
          type: 'textarea',
          name: 'remark',
          required: true,
          label: '转派原因',
          showCounter: true,
          maxLength: 50,
        },
      ],
    },
  };
};
export const reassignModal = (type) => {
  return {
    title: '${orderTypeDesc}工单转派',
    size: 'xl',
    id: 'reassignModal',
    actions: [],
    body: [
      // {
      //   type: 'service',
      //   id: 'serviceId',
      //   api: {
      //     method: 'get',
      //     url: '${window:CONTEXT_PATH}user/manage/getAllRolesList',
      //     adaptor: (payload, res) => {
      //       const status = Number(res?.code);
      //       return {
      //         status: status === HTTP_CODE.SUCCESS ? 0 : status,
      //         msg: res?.message,
      //         data: {
      //           allRolesList: res.data || [],
      //         },
      //       };
      //     },
      //   },
      // },
      {
        type: 'crud',
        updateAllRows: true,
        api: {
          url: '${window:CONTEXT_PATH}work/order/transfer/user/list',
          method: 'post',
          data: {
            size: '${perPage}',
            page: '${page}',
            workOrderType: '${orderType}',
            // roleId: '${roleId}',
            deptId: '${deptId}',
            name: '${name}',
            userType: '${userType}',
            userName: '${userName}',
            employeeNumber: '${employeeNumber}',
          },
          // tdata: {
          //   allRolesList: '${allRolesList}',
          // },
          requestAdaptor(api, res, tdata) {
            console.log(api, 'tdata');
            const newData = { ...api.data };
            // if (newData.roleId) {
            //   newData.roleName =
            //     api?.tdata?.allRolesList?.find(
            //       (item) => item.id === newData.roleId,
            //     )?.roleName || '';
            // }
            console.log(newData, 'newData');
            return {
              ...api,
              data: { ...newData },
            };
          },
          adaptor: (payload, res) => {
            const status = Number(res?.code);
            return {
              data: {
                items: payload?.content || [],
                total: payload?.totalElements || 0,
              },
              status: status === HTTP_CODE.SUCCESS ? 0 : status,
              msg: res?.message,
            };
          },
        },
        topToolbar: [
          {
            type: 'button',
            visibleOn:
              '${orderType === "COMPLAINT_DEAL" || orderType === "COMPLAINT_FILE_UPLOAD" }',
            label: '转派至投诉处理专员',
            actionType: 'dialog',
            level: 'primary',
            dialog: reassignSecondConfirmModal(true),
          },
        ],
        columnsTogglable: false,
        filter: {
          title: '',
          submitText: '',
          body: [
            {
              type: 'group',
              mode: 'horizontal',
              body: [
                {
                  name: 'userName',
                  type: 'input-text',
                  clearable: true,
                  label: '用户名',
                  placeholder: '请输入',
                  columnRatio: 4,
                },
                {
                  name: 'name',
                  type: 'input-text',
                  clearable: true,
                  label: '姓名',
                  placeholder: '请输入',
                  columnRatio: 4,
                },
                // {
                //   name: 'roleId',
                //   type: 'select',
                //   clearable: true,
                //   label: '角色',
                //   columnRatio: 4,
                //   searchable: true,
                //   labelField: 'roleName',
                //   valueField: 'id',
                //   source: '${allRolesList}',
                // },
                {
                  name: 'employeeNumber',
                  type: 'input-text',
                  clearable: true,
                  label: '工号',
                  placeholder: '请输入',
                  columnRatio: 4,
                },
                {
                  name: 'userType',
                  type: 'select',
                  clearable: true,
                  label: '人员类型',
                  searchable: true,
                  labelField: 'paramName',
                  valueField: 'paramCode',
                  source: '${roleList}',
                  placeholder: '请选择',
                  columnRatio: 4,
                },
                {
                  name: 'deptId',
                  type: 'select',
                  clearable: true,
                  label: '组织机构',
                  placeholder: '请选择',
                  searchable: true,
                  labelField: 'deptName',
                  valueField: 'id',
                  columnRatio: 4,
                  autoComplete: {
                    method: 'get',
                    url: '${window:CONTEXT_PATH}user/queryDepartment?deptName=$term',
                  },
                },
              ],
            },
          ],
          actions: [
            {
              type: 'reset',
              label: '重 置',
            },
            {
              type: 'submit',
              level: 'primary',
              label: '查 询',
            },
          ],
        },
        columns: [
          {
            name: 'employeeNumber',
            label: '工号',
          },
          {
            name: 'realName',
            label: '姓名',
          },
          {
            name: 'userName',
            label: '用户名',
          },
          {
            name: 'userType',
            label: '人员类型',
            type: 'mapping',
            source: '${roleMapping}',
          },
          {
            name: 'deptName',
            label: '组织机构',
          },
          {
            name: 'proportion',
            label: '分案系数',
          },
          {
            name: 'roleName',
            label: '角色',
          },
          {
            name: 'userStatus',
            label: '状态',
            type: 'mapping',
            map: {
              ONTHEJOB: '在职',
              DIMISSION: '离职',
              '*': '-',
            },
          },
          {
            name: 'caseSwitch',
            label: '分案开关',
            type: 'mapping',
            map: {
              OPEN: '开启',
              CLOSE: '关闭',
              '*': '-',
            },
          },
          {
            type: 'operation',
            label: '操作',
            width: 80,
            buttons: [
              {
                label: '转派',
                type: 'button',
                level: 'primary',
                actionType: 'dialog',
                dialog: reassignSecondConfirmModal(false),
              },
            ],
          },
        ],
      },
      {
        type: 'service',
        api: {
          method: 'get',
          url: '${window:CONTEXT_PATH}constant/constantconfig/query',
          data: {
            parentParamCode: 'personnelType',
            paramStatus: 1,
          },
          adaptor: (payload, res) => {
            const status = Number(res?.code);
            const roleMapping = payload.map((item) => {
              return { [item.paramCode]: item.paramName };
            });
            return {
              status: status === HTTP_CODE.SUCCESS ? 0 : status,
              msg: res?.message,
              data: {
                roleList: payload || [],
                roleMapping: roleMapping || [],
              },
            };
          },
        },
        onEvent: {
          fetchInited: {
            actions: [
              {
                actionType: 'setValue',
                componentId: 'reassignModal',
                args: {
                  value: {
                    roleList: '${roleList}',
                    roleMapping: '${roleMapping}',
                  },
                },
              },
            ],
          },
        },
      },
    ],
  };
};
