import { ref } from 'vue'

export function useLoading(initLoading = false) {
  const loading = ref(initLoading)
  
  const startLoading = () => {
    loading.value = true
  }
  
  const stopLoading = () => {
    loading.value = false
  }
  
  const withLoading = async (fn) => {
    startLoading()
    try {
      return await fn()
    } finally {
      stopLoading()
    }
  }
  
  return {
    loading,
    startLoading,
    stopLoading,
    withLoading
  }
}

export function useAsync() {
  const loading = ref(false)
  const error = ref(null)
  
  const execute = async (fn) => {
    loading.value = true
    error.value = null
    try {
      return await fn()
    } catch (e) {
      error.value = e
      throw e
    } finally {
      loading.value = false
    }
  }
  
  const reset = () => {
    loading.value = false
    error.value = null
  }
  
  return {
    loading,
    error,
    execute,
    reset
  }
}

export function useRetry(fn, options = {}) {
  const { maxRetries = 3, delay = 1000 } = options
  const retries = ref(0)
  const loading = ref(false)
  
  const execute = async (...args) => {
    loading.value = true
    retries.value = 0
    
    while (retries.value < maxRetries) {
      try {
        const result = await fn(...args)
        loading.value = false
        return result
      } catch (error) {
        retries.value++
        if (retries.value >= maxRetries) {
          loading.value = false
          throw error
        }
        await new Promise(resolve => setTimeout(resolve, delay))
      }
    }
    
    loading.value = false
  }
  
  return {
    loading,
    retries,
    execute
  }
}
