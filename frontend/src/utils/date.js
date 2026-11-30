// Date → "yyyy-MM-dd" (브라우저의 현지 시간 기준)
// toISOString()은 UTC 기준이라 한국 시간 새벽 0~9시에 하루 전 날짜가 나와서 쓰지 않음
export const toDateString = (date) => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
};

export const today = () => toDateString(new Date());

export const yesterday = () => {
  const date = new Date();
  date.setDate(date.getDate() - 1);
  return toDateString(date);
};
