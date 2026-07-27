/* eslint-disable no-template-curly-in-string */
export const lifeCycle = (config = {}) => {
  return {
    type: 'wrapper',
    size: 'none',
    body: [
      {
        type: 'each',
        name: 'lifeCycle',
        items: {
          type: 'group',
          disabled: true,
          body: [
            {
              name: '${Arr[0].fieldCode}',
              type: 'input-text',
              label: '${Arr[0].fieldName}',
              value: '${Arr[0].fieldValueDesc}',
              visibleOn: '${Arr[0] && Arr[0].fieldCode}',
              columnRatio: 6,
            },
            {
              name: '${Arr[0].name}',
              type: 'input-text',
              label: '${Arr[0].label}',
              visibleOn: '${Arr[0] && !Arr[0].fieldCode}',
              columnRatio: 6,
            },

            {
              name: '${Arr[1].fieldCode}',
              type: 'input-text',
              label: '${Arr[1].fieldName}',
              value: '${Arr[1].fieldValueDesc}',
              columnRatio: 6,
              visibleOn: '${Arr[1] && Arr[1].fieldCode}',
            },
            {
              name: '${Arr[1].name}',
              type: 'input-text',
              label: '${Arr[1].label}',
              visibleOn: '${Arr[1] && !Arr[1].fieldCode}',
              columnRatio: 6,
            },
          ],
        },
      },
    ],
    ...config,
  };
};
