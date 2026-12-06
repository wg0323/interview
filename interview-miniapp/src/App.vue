<script setup lang="ts">
import { onLaunch, onShow } from '@dcloudio/uni-app'
import { ensureLogin } from '@/utils/auth'
import { useUserStore } from '@/store/user'
import { logger } from '@/utils/logger'

const userStore = useUserStore()

function loginSilently() {
  ensureLogin().catch((error: unknown) => {
    logger.warn('silent login failed', error)
  })
}

onLaunch(() => {
  userStore.restore()
  loginSilently()
})

onShow(() => {
  if (!userStore.token) {
    loginSilently()
  }
})
</script>

<style lang="scss">
@import 'uview-plus/index.scss';
@import './styles/common.scss';
</style>
