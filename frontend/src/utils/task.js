//에러 메시지
export const getErrorMessage = (err, fallback) => {
  return err.response?.data?.detail || fallback;
};

export const TYPE_LABEL = {
  ONCE: "할 일",
  REPEAT: "반복하는 일",
  DAY: "챙길 날",
};

//남은 일수 문구
export const getDaysText = (type, daysLeft) => {
  if (daysLeft < 0) {
    return type === "ONCE" ? `${-daysLeft}일 지남` : `${-daysLeft}일 늦음`;
  }
  if (daysLeft === 0) {
    if (type === "ONCE") return "오늘까지";
    if (type === "DAY") return "오늘이에요";
    return "오늘 할 차례";
  }
  return `${daysLeft}일 남음`;
};
