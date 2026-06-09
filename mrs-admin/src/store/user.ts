import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, type LoginParams } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const username = ref(localStorage.getItem('username') || '')
  const userId = ref(Number(localStorage.getItem('userId')) || 0)
  const level = ref(Number(localStorage.getItem('level')) || 0)

  const levelLabels: Record<number, string> = {
    0: '普通会员',
    1: '银卡会员',
    2: '金卡会员',
    3: '钻石会员'
  }

  function getLevelLabel(lv: number) {
    return levelLabels[lv] || '普通会员'
  }

  async function loginAction(params: LoginParams) {
    const res = await loginApi(params)
    token.value = res.token
    username.value = res.username
    userId.value = res.userId
    level.value = res.level

    localStorage.setItem('token', res.token)
    localStorage.setItem('username', res.username)
    localStorage.setItem('userId', String(res.userId))
    localStorage.setItem('level', String(res.level))

    router.push('/')
  }

  function logout() {
    token.value = ''
    username.value = ''
    userId.value = 0
    level.value = 0
    localStorage.clear()
    router.push('/login')
  }

  return { token, username, userId, level, getLevelLabel, loginAction, logout }
})
