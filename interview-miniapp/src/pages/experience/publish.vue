<template>
  <view class="page">
    <view class="banner">
      <text>{{ bound ? '已绑定手机号，提交后进入待审。' : '发布前需绑定手机号。' }}</text>
      <text v-if="!bound" class="banner__link" @tap="openBind">去绑定</text>
    </view>

    <view class="card mt-16">
      <view class="field">
        <text class="label">公司</text>
        <input v-model="form.company" class="input" placeholder="可选，填写后支持匿名展示" />
        <view class="row between mt-8">
          <text class="hint">匿名展示公司名称</text>
          <switch :checked="form.anonymous" color="#0f5d6b" @change="onAnonymousChange" />
        </view>
      </view>

      <view class="field">
        <text class="label">岗位</text>
        <input v-model="form.role" class="input" placeholder="例如 Java 后端开发" />
      </view>

      <view class="field-row">
        <view class="field field--half">
          <text class="label">面试时间</text>
          <picker mode="date" :value="form.interviewDate" @change="onDateChange">
            <view class="input" :class="{ 'input--placeholder': !form.interviewDate }">
              {{ form.interviewDate || '请选择' }}
            </view>
          </picker>
        </view>
        <view class="field field--half">
          <text class="label">轮次</text>
          <picker mode="selector" :range="rounds" :value="roundIndex" @change="onRoundChange">
            <view class="input">{{ form.round }}</view>
          </picker>
        </view>
      </view>

      <view class="field">
        <text class="label">结果</text>
        <picker mode="selector" :range="results" :value="resultIndex" @change="onResultChange">
          <view class="input">{{ form.result }}</view>
        </picker>
      </view>

      <view class="field">
        <view class="row between">
          <text class="label">面经正文</text>
          <text class="hint">{{ form.content.length }}/2000</text>
        </view>
        <textarea
          v-model="form.content"
          class="textarea"
          maxlength="2000"
          placeholder="纯文本，支持换行；请勿填写面试官姓名、联系方式或公司机密。"
          placeholder-class="input--placeholder"
        />
      </view>

      <view class="field">
        <view class="row between">
          <text class="label">标签</text>
          <text class="hint">已选 {{ selectedTagIds.length }}/5</text>
        </view>
        <view class="chip-row mt-8">
          <view
            v-for="tag in visibleTags"
            :key="tag.id"
            class="chip"
            :class="{ 'chip--active': selectedTagIds.includes(tag.id) }"
            @tap="toggleTag(tag.id)"
          >
            {{ tag.name }}
          </view>
          <text v-if="tags.length === 0" class="hint">标签加载中…</text>
        </view>
        <text
          v-if="tags.length > TAG_PREVIEW_COUNT"
          class="tag-toggle"
          @tap="tagsExpanded = !tagsExpanded"
        >
          {{ tagsExpanded ? '收起' : `展开全部 ${tags.length} 个` }}
        </text>
      </view>

      <view class="field">
        <text class="label">引用题目</text>
        <view v-if="selectedQuestions.length" class="chip-row mt-8">
          <view
            v-for="question in selectedQuestions"
            :key="question.id"
            class="chip chip--active"
            @tap="removeQuestion(question.id)"
          >
            {{ question.title }}
          </view>
        </view>
        <view class="input input--placeholder mt-8" @tap="openPicker">
          {{ selectedQuestions.length ? '继续添加题目' : '从题库选择（最多 20 题）' }}
        </view>
      </view>

      <view class="field">
        <view class="row between">
          <text class="label">补充题目</text>
          <text class="hint">题库没有的题，待入库</text>
        </view>
        <input v-model="supplementTitle" class="input" placeholder="题目文本" />
        <textarea
          v-model="supplementAnswer"
          class="textarea textarea--short mt-8"
          maxlength="2000"
          placeholder="可选答案"
          placeholder-class="input--placeholder"
        />
        <view class="link-row mt-8">
          <text class="link-more" @tap="addSupplement">+ 添加补充题目</text>
        </view>
        <view v-if="supplements.length" class="supp-list">
          <view
            v-for="(item, index) in supplements"
            :key="item.title + index"
            class="supp-item"
          >
            <text class="supp-item__title">{{ item.title }}</text>
            <text class="supp-item__remove" @tap="removeSupplement(index)">移除</text>
          </view>
        </view>
      </view>

      <button class="primary-btn" :disabled="submitting" @tap="submit">
        {{ submitting ? '提交中…' : '提交审核' }}
      </button>
      <text class="hint mt-8">提交后进入待审状态；同一 IP 与账号有频率限制。</text>
    </view>

    <BindPhoneModal v-model:visible="showBind" @bound="onBound" />

    <view v-if="pickerVisible" class="modal" @tap="pickerVisible = false">
      <view class="modal__panel" @tap.stop>
        <view class="modal__handle"></view>
        <view class="row between">
          <text class="modal__title">选择引用题目</text>
          <text class="modal__action" @tap="pickerVisible = false">完成</text>
        </view>
        <input
          v-model="pickerKeyword"
          class="input mt-16"
          placeholder="输入关键词搜索题目"
          confirm-type="search"
          @confirm="searchPicker"
        />
        <scroll-view scroll-y class="picker">
          <view v-if="pickerLoading" class="hint picker__state">加载中…</view>
          <view v-else-if="pickerItems.length === 0" class="hint picker__state">
            没有找到题目，换个关键词试试。
          </view>
          <template v-else>
            <view
              v-for="item in pickerItems"
              :key="item.id"
              class="picker__item"
              @tap="toggleQuestion(item)"
            >
              <view class="picker__main">
                <text class="picker__title">{{ item.title }}</text>
                <text class="picker__meta">{{ item.categoryName }}</text>
              </view>
              <view
                class="check"
                :class="{ 'check--on': selectedQuestionIds.includes(item.id) }"
              ></view>
            </view>
          </template>
        </scroll-view>
        <view class="picker__foot">
          <text class="hint">已选 {{ selectedQuestions.length }}/20</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { createExperience } from '@/api/experience.api'
import { pageQuestions } from '@/api/question.api'
import { searchQuestions } from '@/api/search.api'
import { listTags } from '@/api/tag.api'
import { getProfile } from '@/api/user.api'
import BindPhoneModal from '@/components/BindPhoneModal/BindPhoneModal.vue'
import { useUserStore } from '@/store/user'
import type { ExperienceSavePayload, TagItem } from '@/types/api'
import { ensureLogin } from '@/utils/auth'
import { back, toast } from '@/utils/uni'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { computed, reactive, ref } from 'vue'

interface PickerEvent {
  detail: {
    value: string | number
  }
}

interface SwitchEvent {
  detail: {
    value: boolean
  }
}

type PickerItem = { id: string; title: string; categoryName: string }
type SelectedQuestion = { id: string; title: string }
type Supplement = { title: string; answerMd: string }

const rounds = ['一面', '二面', '三面', 'HR 面']
const results = ['待定', '通过', '未通过']
const TAG_PREVIEW_COUNT = 9

const userStore = useUserStore()
const tags = ref<TagItem[]>([])
const selectedTagIds = ref<string[]>([])
const tagsExpanded = ref(false)
const selectedQuestions = ref<SelectedQuestion[]>([])
const supplements = ref<Supplement[]>([])
const supplementTitle = ref('')
const supplementAnswer = ref('')
const pickerVisible = ref(false)
const pickerKeyword = ref('')
const pickerItems = ref<PickerItem[]>([])
const pickerLoading = ref(false)
const submitting = ref(false)
const showBind = ref(false)
const pendingSubmit = ref(false)

const form = reactive({
  company: '',
  anonymous: true,
  role: '',
  interviewDate: '',
  round: '二面',
  result: '待定',
  content: '',
})

const roundIndex = computed(() => Math.max(rounds.indexOf(form.round), 0))
const resultIndex = computed(() => Math.max(results.indexOf(form.result), 0))
const bound = computed(() => Boolean(userStore.user?.phoneBound))
const selectedQuestionIds = computed(() => selectedQuestions.value.map((item) => item.id))
const visibleTags = computed(() => {
  if (tagsExpanded.value) {
    return tags.value
  }
  const preview = tags.value.slice(0, TAG_PREVIEW_COUNT)
  const previewIds = new Set(preview.map((tag) => tag.id))
  const selectedBeyondPreview = tags.value.filter(
    (tag) => !previewIds.has(tag.id) && selectedTagIds.value.includes(tag.id),
  )
  return [...preview, ...selectedBeyondPreview]
})

function onAnonymousChange(event: Event): void {
  form.anonymous = (event as unknown as SwitchEvent).detail.value
}

function onDateChange(event: PickerEvent): void {
  form.interviewDate = String(event.detail.value)
}

function onRoundChange(event: PickerEvent): void {
  form.round = rounds[Number(event.detail.value)] ?? rounds[0]
}

function onResultChange(event: PickerEvent): void {
  form.result = results[Number(event.detail.value)] ?? results[0]
}

function toggleTag(id: string): void {
  if (selectedTagIds.value.includes(id)) {
    selectedTagIds.value = selectedTagIds.value.filter((item) => item !== id)
    return
  }
  if (selectedTagIds.value.length >= 5) {
    toast('标签最多选择 5 个')
    return
  }
  selectedTagIds.value = [...selectedTagIds.value, id]
}

function openPicker(): void {
  pickerVisible.value = true
  if (pickerItems.value.length === 0) {
    loadPicker('')
  }
}

function searchPicker(): void {
  loadPicker(pickerKeyword.value.trim())
}

async function loadPicker(keyword: string): Promise<void> {
  pickerLoading.value = true
  try {
    if (keyword) {
      const page = await searchQuestions(keyword, 1, 20)
      pickerItems.value = page.records.map((item) => ({
        id: item.id,
        title: item.title,
        categoryName: item.categoryName,
      }))
    } else {
      const page = await pageQuestions({ pageNo: 1, pageSize: 20, sort: 'latest' })
      pickerItems.value = page.records.map((item) => ({
        id: item.id,
        title: item.title,
        categoryName: item.categoryName,
      }))
    }
  } catch (exception) {
    toast(exception instanceof Error ? exception.message : '题目加载失败')
  } finally {
    pickerLoading.value = false
  }
}

function toggleQuestion(item: PickerItem): void {
  if (selectedQuestionIds.value.includes(item.id)) {
    removeQuestion(item.id)
    return
  }
  if (selectedQuestions.value.length >= 20) {
    toast('引用题目最多 20 个')
    return
  }
  selectedQuestions.value = [...selectedQuestions.value, { id: item.id, title: item.title }]
}

function removeQuestion(id: string): void {
  selectedQuestions.value = selectedQuestions.value.filter((item) => item.id !== id)
}

function addSupplement(): void {
  const title = supplementTitle.value.trim()
  if (!title) {
    toast('请填写补充题目')
    return
  }
  if (supplements.value.length >= 5) {
    toast('补充题目最多 5 个')
    return
  }
  supplements.value = [...supplements.value, { title, answerMd: supplementAnswer.value.trim() }]
  supplementTitle.value = ''
  supplementAnswer.value = ''
}

function removeSupplement(index: number): void {
  supplements.value = supplements.value.filter((_item, itemIndex) => itemIndex !== index)
}

async function refreshProfile(): Promise<void> {
  try {
    userStore.setUser(await getProfile())
  } catch {
    // 未登录或资料不可用时保持本地状态
  }
}

async function openBind(): Promise<void> {
  try {
    await ensureLogin()
  } catch {
    toast('登录失败，请重试')
    return
  }
  showBind.value = true
}

async function onBound(): Promise<void> {
  await refreshProfile()
  if (pendingSubmit.value) {
    pendingSubmit.value = false
    submit()
  }
}

async function submit(): Promise<void> {
  if (submitting.value) {
    return
  }
  if (!form.role.trim()) {
    toast('请填写岗位')
    return
  }
  if (!form.content.trim()) {
    toast('请填写面经正文')
    return
  }
  if (!bound.value) {
    pendingSubmit.value = true
    await openBind()
    return
  }
  submitting.value = true
  try {
    await ensureLogin()
    const payload: ExperienceSavePayload = {
      company: form.company.trim(),
      companyAnonymous: form.anonymous,
      role: form.role.trim(),
      round: form.round,
      result: results.indexOf(form.result),
      content: form.content.trim(),
      tagIds: selectedTagIds.value,
      questionIds: selectedQuestionIds.value,
      supplements: supplements.value.map((item) =>
        item.answerMd ? { title: item.title, answerMd: item.answerMd } : { title: item.title },
      ),
      ...(form.interviewDate ? { interviewDate: form.interviewDate } : {}),
    }
    await createExperience(payload)
    toast('已提交审核', 'success')
    setTimeout(back, 600)
  } catch (exception) {
    toast(exception instanceof Error ? exception.message : '提交失败')
  } finally {
    submitting.value = false
  }
}

onLoad(() => {
  listTags()
    .then((items) => {
      tags.value = items
    })
    .catch(() => toast('标签加载失败'))
})

onShow(() => {
  userStore.restore()
  ensureLogin()
    .then(refreshProfile)
    .catch(() => undefined)
})
</script>

<style scoped lang="scss">
.banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18rpx 22rpx;
  border-radius: 16rpx;
  background: #eef6f6;
  color: $app-primary;
  font-size: 24rpx;
}

.banner__link {
  color: $app-primary;
  font-weight: 600;
}

.label {
  display: block;
  margin-bottom: 10rpx;
  color: $app-muted;
  font-size: 24rpx;
}

.field + .field,
.field-row + .field {
  margin-top: 24rpx;
}

.field-row {
  display: flex;
  margin-top: 24rpx;
}

/* 半宽字段同处一行，不能再叠加字段间距 */
.field-row .field + .field {
  margin-top: 0;
}

.field--half {
  flex: 1;
}

.field--half + .field--half {
  margin-left: 18rpx;
}

.input,
.textarea {
  width: 100%;
  border-radius: 14rpx;
  background: #f7f9f9;
  border: 1rpx solid $app-border;
  font-size: 26rpx;
  color: $app-text;
  box-sizing: border-box;
}

.input {
  height: 84rpx;
  padding: 0 20rpx;
  line-height: 84rpx;
}

.input--placeholder {
  color: #a5b3b6;
}

.textarea {
  height: 240rpx;
  padding: 18rpx 20rpx;
  line-height: 1.6;
}

.textarea--short {
  height: 140rpx;
}

.hint {
  display: block;
  color: $app-muted;
  font-size: 22rpx;
}

.chip-row {
  display: flex;
  flex-wrap: wrap;
}

.chip {
  margin: 0 12rpx 12rpx 0;
  padding: 8rpx 20rpx;
  border-radius: 999rpx;
  background: #f4f7f7;
  color: $app-muted;
  font-size: 24rpx;
  max-width: 100%;
}

.chip--active {
  background: $app-primary-soft;
  color: $app-primary;
  font-weight: 600;
}

.tag-toggle {
  display: inline-block;
  margin-top: 4rpx;
  color: $app-primary;
  font-size: 24rpx;
}

.link-row {
  display: flex;
}

.link-more {
  color: $app-primary;
  font-size: 24rpx;
}

.supp-list {
  margin-top: 8rpx;
}

.supp-item {
  display: flex;
  align-items: center;
  padding: 12rpx 0;
}

.supp-item + .supp-item {
  border-top: 1rpx solid $app-border;
}

.supp-item__title {
  flex: 1;
  font-size: 24rpx;
  color: $app-text;
  margin-right: 12rpx;
}

.supp-item__remove {
  color: $app-accent;
  font-size: 22rpx;
}

.primary-btn {
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  border-radius: 999rpx;
  background: $app-primary;
  color: #ffffff;
  font-size: 30rpx;
  margin-top: 28rpx;
}

.primary-btn[disabled] {
  opacity: 0.6;
}

.modal {
  position: fixed;
  inset: 0;
  z-index: 99;
  background: rgba(20, 34, 38, 0.46);
  display: flex;
  align-items: flex-end;
}

.modal__panel {
  width: 100%;
  max-height: 80vh;
  background: #ffffff;
  border-radius: 28rpx 28rpx 0 0;
  padding: 20rpx 32rpx calc(32rpx + env(safe-area-inset-bottom));
  display: flex;
  flex-direction: column;
}

.modal__handle {
  width: 72rpx;
  height: 8rpx;
  border-radius: 8rpx;
  background: #d8e1e2;
  margin: 0 auto 24rpx;
}

.modal__title {
  font-size: 32rpx;
  font-weight: 600;
}

.modal__action {
  color: $app-primary;
  font-size: 26rpx;
}

.picker {
  height: 46vh;
  margin-top: 12rpx;
}

.picker__state {
  padding: 40rpx 0;
  text-align: center;
}

.picker__item {
  display: flex;
  align-items: center;
  padding: 18rpx 0;
  border-bottom: 1rpx solid $app-border;
}

.picker__main {
  flex: 1;
  min-width: 0;
  margin-right: 12rpx;
}

.picker__title {
  display: block;
  font-size: 26rpx;
  color: $app-text;
  line-height: 1.5;
}

.picker__meta {
  display: block;
  margin-top: 4rpx;
  color: $app-muted;
  font-size: 22rpx;
}

.check {
  width: 34rpx;
  height: 34rpx;
  border-radius: 50%;
  border: 2rpx solid #c3d2d5;
}

.check--on {
  background: $app-primary;
  border-color: $app-primary;
}
</style>
