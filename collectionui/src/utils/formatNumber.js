export const formatNumber = (num) => {
  return num.replace(/\d(?=(\d{3})+\.)/g, '$&,');
};
