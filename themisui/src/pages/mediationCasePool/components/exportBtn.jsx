import $http from '@/utils/request';

import { apiCaseExport } from '../service';

/** 导出 */
const exportBtn = (config = {}) => ({
  type: 'button',
  label: '导出',
  onEvent: {
    click: {
      actions: [
        {
          actionType: 'custom',
          script: async (_context, doAction, e) => {
            const data = e.data?.formValues || {};
            $http.downloadFile(apiCaseExport, 'post', data);
          },
        },
      ],
    },
  },
  ...config,
});

export default exportBtn;
