<template>
  <view class="page">
    <view class="banner">
      <text>发布前需绑定手机号。</text>
      <text class="banner__link" @tap="showBind = true">去绑定</text>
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
        <text class="label">引用题目</text>
        <view class="input input--placeholder" @tap="pickQuestions">从题库选择（M3 开放）</view>
      </view>

      <view class="field">
        <text class="label">标签</text>
        <view class="chip-row mt-8">
          <view v-for="tag in tagOptions" :key="tag" class="chip">{{ tag }}</view>
        </view>
        <text class="hint mt-8">标签维护与提交将在 M3 开放。</text>
      </view>

      <button class="primary-btn" @tap="submit">提交审核</button>
      <text class="hint mt-8">提交后进入待审状态；当前页面为 M2 UI 壳。</text>
    </view>

    <BindPhoneModal v-model:visible="showBind" />
  </view>
</template>

<script setup lang="ts">
import BindPhoneModal from '@/components/BindPhoneModal/BindPhoneModal.vue'
import { toast } from '@/utils/uni'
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

const rounds = ['一面', '二面', '三面', 'HR 面']
const results = ['待定', '通过', '未通过']
const tagOptions = ['Java', 'MySQL', 'Redis', '场景题']
const showBind = ref(false)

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

function pickQuestions(): void {
  toast('引用题目将在 M3 开放')
}

function submit(): void {
  if (!form.content.trim()) {
    toast('请填写面经正文')
    return
  }
  toast('发布面经将在 M3 开放')
}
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

.field + .field {
  margin-top: 24rpx;
}

.field-row {
  display: flex;
  margin-top: 24rpx;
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
  padding: 18rpx 20rpx;
  border-radius: 14rpx;
  background: #f7f9f9;
  border: 1rpx solid $app-border;
  font-size: 26rpx;
  color: $app-text;
}

.input--placeholder {
  color: #a5b3b6;
}

.textarea {
  height: 240rpx;
  line-height: 1.6;
}

.hint {
  display: block;
  color: $app-muted;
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
</style>
