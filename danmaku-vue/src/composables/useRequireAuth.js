import { useUserStore } from '@/stores/user'
import { useModalStore } from '@/stores/modal'

export function useRequireAuth() {
  const userStore = useUserStore()
  const modalStore = useModalStore()

  const requireAuth = () => {
    if (!userStore.isLoggedIn) {
      modalStore.openLoginModal()
      return false
    }
    return true
  }

  return { requireAuth }
}
