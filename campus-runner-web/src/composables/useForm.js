import { ref, reactive } from 'vue'

export function useForm(initialForm = {}, rules = {}) {
  const form = reactive({ ...initialForm })
  const formRef = ref(null)
  const loading = ref(false)
  
  const resetForm = () => {
    Object.keys(initialForm).forEach(key => {
      form[key] = initialForm[key]
    })
    if (formRef.value) {
      formRef.value.resetFields()
    }
  }
  
  const validate = async () => {
    if (!formRef.value) return true
    try {
      await formRef.value.validate()
      return true
    } catch {
      return false
    }
  }
  
  const validateField = async (prop) => {
    if (!formRef.value) return true
    try {
      await formRef.value.validateField(prop)
      return true
    } catch {
      return false
    }
  }
  
  const clearValidate = (props) => {
    if (formRef.value) {
      formRef.value.clearValidate(props)
    }
  }
  
  const setFieldValue = (field, value) => {
    form[field] = value
  }
  
  const setFormValues = (values) => {
    Object.keys(values).forEach(key => {
      if (key in form) {
        form[key] = values[key]
      }
    })
  }
  
  const getFieldValue = (field) => {
    return form[field]
  }
  
  const getFormValues = () => {
    return { ...form }
  }
  
  const submit = async (submitFn) => {
    const isValid = await validate()
    if (!isValid) return false
    
    loading.value = true
    try {
      await submitFn(form)
      return true
    } finally {
      loading.value = false
    }
  }
  
  return {
    form,
    formRef,
    loading,
    rules,
    resetForm,
    validate,
    validateField,
    clearValidate,
    setFieldValue,
    setFormValues,
    getFieldValue,
    getFormValues,
    submit
  }
}
