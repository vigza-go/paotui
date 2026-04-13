import { ref, reactive, computed } from 'vue'

export function usePagination(fetchFn, options = {}) {
  const {
    defaultPageSize = 10,
    defaultCurrent = 1
  } = options
  
  const pagination = reactive({
    current: defaultCurrent,
    pageSize: defaultPageSize,
    total: 0
  })
  
  const list = ref([])
  const loading = ref(false)
  const finished = ref(false)
  
  const hasMore = computed(() => {
    return pagination.current * pagination.pageSize < pagination.total
  })
  
  const fetchData = async (params = {}) => {
    loading.value = true
    try {
      const res = await fetchFn({
        pageNum: pagination.current,
        pageSize: pagination.pageSize,
        ...params
      })
      
      if (res.data) {
        if (pagination.current === 1) {
          list.value = res.data.records || res.data.list || []
        } else {
          list.value = [...list.value, ...(res.data.records || res.data.list || [])]
        }
        pagination.total = res.data.total || 0
        finished.value = list.value.length >= pagination.total
      }
      
      return res
    } finally {
      loading.value = false
    }
  }
  
  const refresh = async (params = {}) => {
    pagination.current = 1
    finished.value = false
    return fetchData(params)
  }
  
  const loadMore = async (params = {}) => {
    if (loading.value || finished.value) return
    pagination.current++
    return fetchData(params)
  }
  
  const changePage = async (page) => {
    pagination.current = page
    return fetchData()
  }
  
  const changePageSize = async (size) => {
    pagination.pageSize = size
    pagination.current = 1
    return fetchData()
  }
  
  const reset = () => {
    pagination.current = defaultCurrent
    pagination.pageSize = defaultPageSize
    pagination.total = 0
    list.value = []
    finished.value = false
  }
  
  return {
    pagination,
    list,
    loading,
    finished,
    hasMore,
    fetchData,
    refresh,
    loadMore,
    changePage,
    changePageSize,
    reset
  }
}
