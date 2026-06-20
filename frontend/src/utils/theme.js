// 主题管理工具

export const ThemeType = {
  DAY: 'day',
  NIGHT: 'night'
};

export const getCurrentTheme = () => {
  return localStorage.getItem('theme') || ThemeType.DAY;
};

export const setTheme = (theme) => {
  localStorage.setItem('theme', theme);
  document.documentElement.setAttribute('data-theme', theme);
};

export const toggleTheme = () => {
  const currentTheme = getCurrentTheme();
  const newTheme = currentTheme === ThemeType.DAY ? ThemeType.NIGHT : ThemeType.DAY;
  setTheme(newTheme);
  return newTheme;
};

export const initTheme = () => {
  const currentTheme = getCurrentTheme();
  setTheme(currentTheme);
};
