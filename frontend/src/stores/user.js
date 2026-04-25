import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const currentUser = ref({
    id: 1,
    username: 'admin',
    name: '管理员',
    role: 'ADMIN',
    totalPoints: 0,
    totalHours: 0
  })

  const role = computed(() => currentUser.value.role)
  const isAdmin = computed(() => currentUser.value.role === 'ADMIN')
  const isOrganizer = computed(() => 
    currentUser.value.role === 'ADMIN' || currentUser.value.role === 'ORGANIZER'
  )

  function setUser(user) {
    currentUser.value = user
  }

  function clearUser() {
    currentUser.value = {
      id: null,
      username: '',
      name: '',
      role: '',
      totalPoints: 0,
      totalHours: 0
    }
  }

  return {
    currentUser,
    role,
    isAdmin,
    isOrganizer,
    setUser,
    clearUser
  }
})
