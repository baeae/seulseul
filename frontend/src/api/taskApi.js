import axiosInstance from "./axiosInstance";

//홈
export const getHome = async () => {
  const res = await axiosInstance.get("/api/tasks/home");
  return res.data;
};

//오늘의 몫
export const getTodayPicks = async () => {
  const res = await axiosInstance.get("/api/tasks/today-picks");
  return res.data;
};

//전체 목록
export const searchTasks = async ({ keyword, type, page }) => {
  const res = await axiosInstance.get("/api/tasks", {
    params: { keyword: keyword || undefined, type: type || undefined, page },
  });
  return res.data;
};

//완료 목록
export const getCompletedTasks = async (page) => {
  const res = await axiosInstance.get("/api/tasks/completed", { params: { page } });
  return res.data;
};

//상세
export const getTask = async (taskId) => {
  const res = await axiosInstance.get(`/api/tasks/${taskId}`);
  return res.data;
};

//등록
export const createTask = async (task) => {
  // task : {type, title, memo, ...종류별 항목}
  const res = await axiosInstance.post("/api/tasks", task);
  return res.data;
};

//완료
export const completeTask = async (taskId) => {
  const res = await axiosInstance.post(`/api/tasks/${taskId}/completion`);
  return res.data;
};

//완료 취소
export const cancelCompleteTask = async (taskId) => {
  const res = await axiosInstance.delete(`/api/tasks/${taskId}/completion`);
  return res.data;
};

//방금 했어
export const addLog = async (taskId, log) => {
  // log : {doneDate: "yyyy-MM-dd", memo}
  const res = await axiosInstance.post(`/api/tasks/${taskId}/logs`, log);
  return res.data;
};

//기록 이력
export const getLogs = async (taskId, page) => {
  const res = await axiosInstance.get(`/api/tasks/${taskId}/logs`, { params: { page } });
  return res.data;
};

//주기 제안 조회
export const getIntervalSuggestion = async (taskId) => {
  const res = await axiosInstance.get(`/api/tasks/${taskId}/interval-suggestion`);
  return res.data;
};

//주기 바꾸기
export const changeInterval = async (taskId, intervalDays) => {
  const res = await axiosInstance.patch(`/api/tasks/${taskId}/interval`, { intervalDays });
  return res.data;
};

//기록 삭제
export const deleteLog = async (taskId, logId) => {
  const res = await axiosInstance.delete(`/api/tasks/${taskId}/logs/${logId}`);
  return res.data;
};
