import dayjs from 'dayjs';

export const dayjsDate = (value) => {
  const date = value || '';
  if (date) {
    return dayjs(date).format('YYYY-MM-DD');
  }
  return undefined;
};

export const dayjsFormat = (value) => {
  const date = value || '';
  if (date) {
    return dayjs(date, 'YYYY-MM-DD');
  }
  return undefined;
};

export const dayjsMonthDate = (value) => {
  const date = value || '';
  if (date) {
    return dayjs(date).format('YYYY-MM');
  }
  return undefined;
};

export const dayjsMonthFormat = (value) => {
  const date = value || '';
  if (date) {
    return dayjs(date, 'YYYY-MM');
  }
  return undefined;
};
