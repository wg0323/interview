export interface ApiResult<T> {
  code: number
  message: string
  data: T
}

export interface PageResult<T> {
  total: number
  pageNo: number
  pageSize: number
  records: T[]
}

export interface TagItem {
  id: string
  name: string
}

export interface CategoryItem {
  id: string
  name: string
  description: string
  imageUrl: string
  sort: number
  status: number
}

export interface QuestionListItem {
  id: string
  title: string
  categoryId: string
  categoryName: string
  tags: TagItem[]
  difficulty: number
  type: number
  updateTime: string
}

export interface QuestionDetail extends QuestionListItem {
  answerMd: string
}

export interface AppUser {
  id: string
  nickname: string
  avatarUrl: string
  phoneBound: boolean
}

export interface AppProfile extends AppUser {
  phoneLast4: string
  unreadMessageCount?: number
}

export interface LoginIdentity {
  id: string
  clientId: string
  displayName: string
}

export interface LoginResult {
  accessToken: string
  refreshToken: string
  expiresIn: number
  user: LoginIdentity
}

export interface SearchQuestionItem {
  id: string
  title: string
  highlightTitle: string
  snippet: string
  categoryId: string
  categoryName: string
  tags: string[]
  difficulty: number
  type: number
}

export interface SearchExperienceItem {
  id: string
  title: string
  highlightTitle: string
  snippet: string
  company: string
  role: string
  interviewDate: string
  round: string
  result: string
  likeCount: number
  commentCount: number
}

export interface PresignResult {
  uploadUrl: string
  objectKey: string
  publicUrl: string
  expiresIn: number
}

export interface ExperienceCardItem {
  id: string
  authorName: string
  avatarUrl: string
  interviewDate: string
  round: string
  result: string
  company: string
  role: string
  excerpt: string
  questionCount: number
  likeCount: number
  commentCount: number
}

export interface PaperItem {
  questionId: string
  title: string
  categoryName: string
  difficulty: number
  sort: number
  offline: boolean
}

export interface PaperDetail {
  id: string
  categoryIds: string[]
  itemCount: number
  items: PaperItem[]
  hasFullCategoryCoverage?: boolean
  shortage?: boolean
  createTime: string
}

export interface ExperienceQuestion {
  questionId?: string
  supplementId?: string
  title: string
  pending: boolean
}

export interface ExperienceDetail extends ExperienceCardItem {
  content: string
  tags: TagItem[]
  questions: ExperienceQuestion[]
  liked: boolean
  own: boolean
}

export interface ExperienceLikeResult {
  liked: boolean
  likeCount: number
}

export interface MyExperienceItem {
  id: string
  company: string
  role: string
  interviewDate: string
  round: string
  result: string
  status: number
  rejectReason: string
  likeCount: number
  commentCount: number
  createTime: string
}

export interface ExperienceSupplementPayload {
  title: string
  answerMd?: string
}

export interface ExperienceSavePayload {
  company: string
  companyAnonymous: boolean
  role: string
  interviewDate?: string
  round: string
  result: number
  content: string
  tagIds: string[]
  questionIds: string[]
  supplements: ExperienceSupplementPayload[]
}

export interface CommentItem {
  id: string
  targetType: number
  targetId: string
  userId: string
  authorName: string
  avatarUrl: string
  content: string
  parentId: string
  rootId: string
  correctionType?: number
  correctionStatus: number
  status: number
  risk: boolean
  createTime: string
  replies: CommentItem[]
}

export interface MyCommentItem {
  id: string
  targetType: number
  targetId: string
  targetTitle: string
  targetDeleted: boolean
  content: string
  status: number
  correctionType?: number
  correctionStatus: number
  createTime: string
}

export interface NotificationItem {
  id: string
  type: number
  title: string
  content: string
  targetType: number
  targetId?: string
  read: boolean
  createTime: string
}
