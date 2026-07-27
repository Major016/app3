export const featureInfo = (config = {}) => {
  return {
    type: 'wrapper',
    size: 'none',
    body: [
      {
        type: 'each',
        name: 'featureInfo',
        items: {
          type: 'group',
          disabled: true,
          body: [
            {
              name: '${Arr[0].fieldCode}',
              type: 'input-text',
              label: '${Arr[0].fieldName}',
              value: '${Arr[0].fieldValueDesc}',
              labelWidth: 120,
              columnRatio: 6,
            },
            {
              name: '${Arr[1].fieldCode}',
              type: 'input-text',
              label: '${Arr[1].fieldName}',
              value: '${Arr[1].fieldValueDesc}',
              labelWidth: 120,
              columnRatio: 6,
              visibleOn: '${Arr[1]}',
            },
          ],
        },
      },
    ],
    ...config,
  };
};
