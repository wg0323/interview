import { http } from "@/utils/http";
import { idempotentHeaders } from "@/utils/http/idempotent";

export interface AdminPage<T> {
  total: number;
  pageNo: number;
  pageSize: number;
  records: T[];
}

export interface AdminExperienceItem {
  id: string;
  userId: string;
  authorName: string;
  company: string;
  companyAnonymous: boolean;
  role: string;
  interviewDate: string;
  round: string;
  result: string;
  status: number;
  likeCount: number;
  commentCount: number;
  createTime: string;
}

export interface AdminExperienceQuery {
  status?: number;
  pageNo: number;
  pageSize: number;
}

export function pageExperiences(params: AdminExperienceQuery) {
  return http.request<{ success: boolean; data: AdminPage<AdminExperienceItem> }>(
    "get",
    "/api/admin/experiences",
    { params }
  );
}

export async function approveExperience(id: string) {
  const headers = await idempotentHeaders();
  return http.request("post", `/api/admin/experiences/${id}/approve`, {
    headers
  });
}

export async function rejectExperience(id: string, reason: string) {
  const body = { reason };
  const headers = await idempotentHeaders(body);
  return http.request("post", `/api/admin/experiences/${id}/reject`, {
    data: JSON.stringify(body),
    headers: { ...headers, "Content-Type": "application/json" }
  });
}

export async function offlineExperience(id: string) {
  const headers = await idempotentHeaders();
  return http.request("post", `/api/admin/experiences/${id}/offline`, {
    headers
  });
}

export interface AdminCommentItem {
  id: string;
  targetType: number;
  targetId: string;
  userId: string;
  authorName: string;
  content: string;
  status: number;
  correctionType?: number;
  correctionStatus: number;
  risk: boolean;
  createTime: string;
}

export interface AdminCommentQuery {
  status?: number;
  targetType?: number;
  targetId?: string;
  correctionStatus?: number;
  pageNo: number;
  pageSize: number;
}

export function pageComments(params: AdminCommentQuery) {
  return http.request<{ success: boolean; data: AdminPage<AdminCommentItem> }>(
    "get",
    "/api/admin/comments",
    { params }
  );
}

export async function moderateComment(
  id: string,
  action: "approve" | "delete" | "risk"
) {
  const body = { action };
  const headers = await idempotentHeaders(body);
  return http.request("post", `/api/admin/comments/${id}/moderate`, {
    data: JSON.stringify(body),
    headers: { ...headers, "Content-Type": "application/json" }
  });
}

export interface CorrectionGroup {
  questionId: string;
  questionTitle: string;
  pendingCount: number;
  latestTime: string;
}

export function pageCorrections(params: { pageNo: number; pageSize: number }) {
  return http.request<{ success: boolean; data: AdminPage<CorrectionGroup> }>(
    "get",
    "/api/admin/corrections",
    { params }
  );
}

export async function markCorrection(
  commentId: string,
  correctionStatus: 1 | 2
) {
  const body = { correctionStatus };
  const headers = await idempotentHeaders(body);
  return http.request("post", `/api/admin/comments/${commentId}/correction`, {
    data: JSON.stringify(body),
    headers: { ...headers, "Content-Type": "application/json" }
  });
}

export interface ReportItem {
  id: string;
  reporterId: string;
  reporterName: string;
  targetType: number;
  targetId: string;
  reasonType: number;
  reasonText: string;
  snapshot: string;
  status: number;
  createTime: string;
}

export function pageReports(params: {
  status?: number;
  pageNo: number;
  pageSize: number;
}) {
  return http.request<{ success: boolean; data: AdminPage<ReportItem> }>(
    "get",
    "/api/admin/reports",
    { params }
  );
}

export interface ReportHandlePayload {
  action: "dispose" | "reject";
  hideTarget?: boolean;
  punishType?: string;
  punishReason?: string;
}

export async function handleReport(id: string, payload: ReportHandlePayload) {
  const headers = await idempotentHeaders(payload);
  return http.request("post", `/api/admin/reports/${id}/handle`, {
    data: JSON.stringify(payload),
    headers: { ...headers, "Content-Type": "application/json" }
  });
}

export interface AdminAppUserItem {
  id: string;
  nickname: string;
  avatarUrl: string;
  phoneLast4: string;
  status: number;
  muteUntil: string;
  lastLoginTime: string;
  createTime: string;
}

export interface AdminAppUserDetail extends AdminAppUserItem {
  phoneBound: boolean;
  experienceCount: number;
  commentCount: number;
}

export function pageUsers(params: {
  keyword?: string;
  status?: number;
  pageNo: number;
  pageSize: number;
}) {
  return http.request<{ success: boolean; data: AdminPage<AdminAppUserItem> }>(
    "get",
    "/api/admin/users",
    { params }
  );
}

export function getUserDetail(id: string) {
  return http.request<{ success: boolean; data: AdminAppUserDetail }>(
    "get",
    `/api/admin/users/${id}`
  );
}

export async function punishUser(
  id: string,
  payload: { type: string; reason?: string }
) {
  const headers = await idempotentHeaders(payload);
  return http.request("post", `/api/admin/users/${id}/punish`, {
    data: JSON.stringify(payload),
    headers: { ...headers, "Content-Type": "application/json" }
  });
}

export interface SensitiveWordItem {
  id: string;
  word: string;
  status: number;
  createTime: string;
}

export function pageSensitiveWords(params: {
  keyword?: string;
  status?: number;
  pageNo: number;
  pageSize: number;
}) {
  return http.request<{ success: boolean; data: AdminPage<SensitiveWordItem> }>(
    "get",
    "/api/admin/sensitive-words",
    { params }
  );
}

export async function createSensitiveWord(payload: {
  word: string;
  status: number;
}) {
  const headers = await idempotentHeaders(payload);
  return http.request<string>("post", "/api/admin/sensitive-words", {
    data: JSON.stringify(payload),
    headers: { ...headers, "Content-Type": "application/json" }
  });
}

export async function updateSensitiveWord(
  id: string,
  payload: { word: string; status: number }
) {
  const headers = await idempotentHeaders(payload);
  return http.request("put", `/api/admin/sensitive-words/${id}`, {
    data: JSON.stringify(payload),
    headers: { ...headers, "Content-Type": "application/json" }
  });
}

export function deleteSensitiveWord(id: string) {
  return http.request("delete", `/api/admin/sensitive-words/${id}`);
}

export interface AdminCategory {
  id: string;
  name: string;
  description: string;
  imageUrl: string;
  sort: number;
  status: number;
  questionCount: number;
  updateTime: string;
}

export interface CategoryPayload {
  name: string;
  description?: string;
  imageUrl?: string;
  sort: number;
  status: number;
}

export function listCategories() {
  return http.request<{ success: boolean; data: AdminCategory[] }>(
    "get",
    "/api/admin/categories"
  );
}

export async function createCategory(payload: CategoryPayload) {
  const headers = await idempotentHeaders(payload);
  return http.request<{ success: boolean; data: AdminCategory }>(
    "post",
    "/api/admin/categories",
    { data: JSON.stringify(payload), headers: { ...headers, "Content-Type": "application/json" } }
  );
}

export async function updateCategory(id: string, payload: CategoryPayload) {
  const headers = await idempotentHeaders(payload);
  return http.request<{ success: boolean; data: AdminCategory }>(
    "put",
    `/api/admin/categories/${id}`,
    { data: JSON.stringify(payload), headers: { ...headers, "Content-Type": "application/json" } }
  );
}

export function deleteCategory(id: string) {
  return http.request("delete", `/api/admin/categories/${id}`);
}

export interface AdminQuestionItem {
  id: string;
  title: string;
  categoryId: string;
  categoryName: string;
  difficulty: number;
  type: number;
  status: number;
  answerSourceType?: number;
  reviewStatus?: number;
  updateTime: string;
}

export interface AdminTag {
  id: string;
  name: string;
}

export interface AdminQuestionDetail extends AdminQuestionItem {
  tags: AdminTag[];
  answerMd: string;
  sourceCompany?: string;
  sourceRole?: string;
  sourceYear?: number;
  reviewNote?: string;
}

export interface AdminQuestionQuery {
  pageNo: number;
  pageSize: number;
  categoryId?: string;
  status?: number;
  difficulty?: number;
  type?: number;
  answerSourceType?: number;
  reviewStatus?: number;
  keyword?: string;
}

export interface QuestionPayload {
  categoryId: string;
  title: string;
  difficulty: number;
  type: number;
  tagIds: string[];
  answerMd: string;
  status: number;
  sourceCompany?: string;
  sourceRole?: string;
  sourceYear?: number;
}

export function pageQuestions(params: AdminQuestionQuery) {
  return http.request<{ success: boolean; data: AdminPage<AdminQuestionItem> }>(
    "get",
    "/api/admin/questions",
    { params }
  );
}

export function getAdminQuestion(id: string) {
  return http.request<{ success: boolean; data: AdminQuestionDetail }>(
    "get",
    `/api/admin/questions/${id}`
  );
}

export async function createQuestion(payload: QuestionPayload) {
  const headers = await idempotentHeaders(payload);
  return http.request("post", "/api/admin/questions", {
    data: JSON.stringify(payload),
    headers: { ...headers, "Content-Type": "application/json" }
  });
}

export async function updateQuestion(id: string, payload: QuestionPayload) {
  const headers = await idempotentHeaders(payload);
  return http.request("put", `/api/admin/questions/${id}`, {
    data: JSON.stringify(payload),
    headers: { ...headers, "Content-Type": "application/json" }
  });
}

export function deleteQuestion(id: string) {
  return http.request("delete", `/api/admin/questions/${id}`);
}

export function listTags() {
  return http.request<{ success: boolean; data: AdminTag[] }>(
    "get",
    "/api/admin/tags"
  );
}

export interface AuditLogItem {
  id: string;
  adminId: string;
  adminName: string;
  action: string;
  targetType: number;
  targetId: string;
  detail: string;
  ip: string;
  createTime: string;
}

export function pageAuditLogs(params: {
  adminId?: string;
  action?: string;
  targetType?: number;
  targetId?: string;
  pageNo: number;
  pageSize: number;
}) {
  return http.request<{ success: boolean; data: AdminPage<AuditLogItem> }>(
    "get",
    "/api/admin/audit-logs",
    { params }
  );
}

export interface AdminExperienceDetail extends AdminExperienceItem {
  content: string;
  tags: AdminTag[];
  questions: Array<{
    questionId?: string;
    supplementId?: string;
    title: string;
    pending?: boolean;
  }>;
  supplements: Array<{
    id: string;
    title: string;
    answerMd: string;
    status: number;
  }>;
  rejectReason: string;
  phoneLast4: string;
}

export function getAdminExperienceDetail(id: string) {
  return http.request<{ success: boolean; data: AdminExperienceDetail }>(
    "get",
    `/api/admin/experiences/${id}`
  );
}

export interface PresignResult {
  uploadUrl: string;
  objectKey: string;
  publicUrl: string;
  expiresIn: number;
}

export async function presignImage(contentType: string) {
  const body = { contentType };
  const headers = await idempotentHeaders(body);
  return http.request<{ success: boolean; data: PresignResult }>(
    "post",
    "/api/admin/storage/images/presign",
    {
      data: JSON.stringify(body),
      headers: { ...headers, "Content-Type": "application/json" }
    }
  );
}

export async function presignCategoryImage(contentType: string) {
  const body = { contentType };
  const headers = await idempotentHeaders(body);
  return http.request<{ success: boolean; data: PresignResult }>(
    "post",
    "/api/admin/storage/category/presign",
    {
      data: JSON.stringify(body),
      headers: { ...headers, "Content-Type": "application/json" }
    }
  );
}

export interface ImportPreview {
  fileName: string;
  bankName: string;
  categoryName: string;
  categoryExists: boolean;
  total: number;
  existingCount: number;
  relativeImageCount: number;
  samples: string[];
}

export interface ImportCommit {
  categoryName: string;
  total: number;
  success: number;
  failed: number;
  duplicateGroups: number;
}

function importForm(file: File) {
  const data = new FormData();
  data.append("file", file);
  return data;
}

export function previewImport(file: File) {
  return http.request<{ success: boolean; data: ImportPreview }>(
    "post",
    "/api/admin/imports/preview",
    { data: importForm(file), headers: { "Content-Type": "multipart/form-data" } }
  );
}

export function commitImport(file: File) {
  return http.request<{ success: boolean; data: ImportCommit }>(
    "post",
    "/api/admin/imports/commit",
    { data: importForm(file), headers: { "Content-Type": "multipart/form-data" } }
  );
}

export async function reviewQuestion(
  id: string,
  payload: { status: 1 | 2; note?: string }
) {
  const headers = await idempotentHeaders(payload);
  return http.request("post", `/api/admin/questions/${id}/review`, {
    data: JSON.stringify(payload),
    headers: { ...headers, "Content-Type": "application/json" }
  });
}
