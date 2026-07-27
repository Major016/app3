import dayjs from 'dayjs';

export const momentDate = (value) => {
  const date = value || '';
  if (date) {
    return dayjs(date).format('YYYY-MM-DD');
  }
  return undefined;
};

export const momentFormat = (value) => {
  const date = value || '';
  if (date) {
    return dayjs(date, 'YYYY-MM-DD');
  }
  return undefined;
};
