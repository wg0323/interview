import type { CategoryItem } from '@/types/api'

const CATEGORY_IMAGE_MAP: Record<string, string> = {
  '1001': '/static/category/cat-java.png',
  '1002': '/static/category/cat-collection.png',
  '1003': '/static/category/cat-concurrency.png',
  '1004': '/static/category/cat-jvm.png',
  '1005': '/static/category/cat-mysql.png',
  '1006': '/static/category/cat-redis.png',
  '1007': '/static/category/cat-mybatis.png',
  '1008': '/static/category/cat-spring.png',
  '1009': '/static/category/cat-springboot.png',
  '1010': '/static/category/cat-springcloud.png',
  '1011': '/static/category/cat-mq.png',
  '1012': '/static/category/cat-network.png',
  '1013': '/static/category/cat-pattern.png',
  '1014': '/static/category/cat-backend-scenario.png',
  '1015': '/static/category/cat-backend-design.png',
}

const CATEGORY_NAME_MAP: Record<string, string> = {
  'Java 基础': '/static/category/cat-java.png',
  集合: '/static/category/cat-collection.png',
  并发: '/static/category/cat-concurrency.png',
  JVM: '/static/category/cat-jvm.png',
  MySQL: '/static/category/cat-mysql.png',
  Redis: '/static/category/cat-redis.png',
  MyBatis: '/static/category/cat-mybatis.png',
  Spring: '/static/category/cat-spring.png',
  SpringBoot: '/static/category/cat-springboot.png',
  SpringCloud: '/static/category/cat-springcloud.png',
  消息队列: '/static/category/cat-mq.png',
  计算机网络: '/static/category/cat-network.png',
  设计模式: '/static/category/cat-pattern.png',
  后端场景: '/static/category/cat-backend-scenario.png',
  后端系统设计: '/static/category/cat-backend-design.png',
}

export function resolveCategoryImage(category: CategoryItem): string {
  return (
    category.imageUrl ||
    CATEGORY_IMAGE_MAP[category.id] ||
    CATEGORY_NAME_MAP[category.name] ||
    '/static/category/cat-pattern.png'
  )
}
