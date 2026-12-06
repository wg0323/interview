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

export interface LoginResult {
  accessToken: string
  expiresIn: number
  user: AppUser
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
