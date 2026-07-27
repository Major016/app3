export const caseInfo = (config = {}) => {
  return {
    type: 'wrapper',
    size: 'none',
    body: [
      {
        type: 'group',
        body: [
          {
            name: 'caseSwitchDesc',
            type: 'input-text',
            label: '分案开关',
          },
          {
            name: 'proportion',
            type: 'input-text',
            label: '分案系数',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            name: 'caseDiscountDesc',
            type: 'input-text',
            label: '分案情况',
            columnRatio: 6,
          },
        ],
      },
    ],
    ...config,
  };
};
