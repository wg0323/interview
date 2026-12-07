const Layout = () => import("@/layout/index.vue");

const pages = [
  {
    path: "/experience",
    name: "ExperienceReview",
    title: "面经审核",
    icon: "ri/article-line",
    rank: 1,
    component: () => import("@/views/interview/experience/index.vue")
  },
  {
    path: "/comment",
    name: "CommentReview",
    title: "评论审核",
    icon: "ri/chat-3-line",
    rank: 2,
    component: () => import("@/views/interview/comment/index.vue")
  },
  {
    path: "/correction",
    name: "CorrectionReview",
    title: "纠错处理",
    icon: "ri/edit-box-line",
    rank: 3,
    component: () => import("@/views/interview/correction/index.vue")
  },
  {
    path: "/report",
    name: "ReportHandle",
    title: "举报处置",
    icon: "ri/alarm-warning-line",
    rank: 4,
    component: () => import("@/views/interview/report/index.vue")
  },
  {
    path: "/user",
    name: "UserManage",
    title: "用户管理",
    icon: "ri/user-settings-line",
    rank: 5,
    component: () => import("@/views/interview/user/index.vue")
  },
  {
    path: "/audit",
    name: "AuditLog",
    title: "操作日志",
    icon: "ri/file-list-3-line",
    rank: 6,
    component: () => import("@/views/interview/audit/index.vue")
  },
  {
    path: "/sensitive",
    name: "SensitiveWord",
    title: "敏感词",
    icon: "ri/filter-3-line",
    rank: 7,
    component: () => import("@/views/interview/sensitive/index.vue")
  },
  {
    path: "/category",
    name: "CategoryManage",
    title: "分类管理",
    icon: "ri/folder-2-line",
    rank: 8,
    component: () => import("@/views/interview/category/index.vue")
  },
  {
    path: "/question",
    name: "QuestionManage",
    title: "题目管理",
    icon: "ri/question-answer-line",
    rank: 9,
    component: () => import("@/views/interview/question/index.vue")
  },
  {
    path: "/import",
    name: "QuestionImport",
    title: "题库导入",
    icon: "ri/upload-cloud-2-line",
    rank: 10,
    component: () => import("@/views/interview/import/index.vue")
  }
];

export default {
  path: "/",
  name: "InterviewAdmin",
  component: Layout,
  redirect: "/experience",
  meta: {
    icon: "ri/organization-chart",
    title: "面试题库",
    rank: 0,
    flatMenu: true
  },
  children: pages.map(({ path, name, title, icon, rank, component }) => ({
    path,
    name,
    component,
    meta: { title, icon, rank }
  }))
};
