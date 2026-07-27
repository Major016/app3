export const setStorageKey = (key, value) => {
  sessionStorage.setItem(key, value);
};

export const getStorageKey = (key) => {
  return sessionStorage.getItem(key);
};
