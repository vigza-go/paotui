export const phoneRule = {
  pattern: /^1[3-9]\d{9}$/,
  message: '请输入正确的手机号',
  trigger: 'blur'
}

export const emailRule = {
  type: 'email',
  message: '请输入正确的邮箱地址',
  trigger: 'blur'
}

export const studentIdRule = {
  pattern: /^\d{8,12}$/,
  message: '请输入正确的学号（8-12位数字）',
  trigger: 'blur'
}

export const passwordRule = {
  pattern: /^(?=.*[a-zA-Z])(?=.*\d)[a-zA-Z\d@$!%*#?&]{6,20}$/,
  message: '密码需包含字母和数字，长度6-20位',
  trigger: 'blur'
}

export const idCardRule = {
  pattern: /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/,
  message: '请输入正确的身份证号',
  trigger: 'blur'
}

export const amountRule = {
  validator: (rule, value, callback) => {
    if (value === '' || value === null || value === undefined) {
      callback(new Error('请输入金额'))
    } else if (isNaN(Number(value))) {
      callback(new Error('请输入有效的金额'))
    } else if (Number(value) <= 0) {
      callback(new Error('金额必须大于0'))
    } else if (Number(value) > 9999.99) {
      callback(new Error('金额不能超过9999.99'))
    } else {
      callback()
    }
  },
  trigger: 'blur'
}

export const requiredRule = (message = '此项为必填项') => ({
  required: true,
  message,
  trigger: 'blur'
})

export const lengthRule = (min, max, message) => ({
  min,
  max,
  message: message || `长度在 ${min} 到 ${max} 个字符`,
  trigger: 'blur'
})

export const createRequiredRule = (field) => requiredRule(`请输入${field}`)

export const createSelectRule = (field) => ({
  required: true,
  message: `请选择${field}`,
  trigger: 'change'
})

export const validateForm = async (formRef) => {
  if (!formRef) {
    return false
  }
  try {
    await formRef.validate()
    return true
  } catch {
    return false
  }
}

export const resetForm = (formRef) => {
  if (formRef) {
    formRef.resetFields()
  }
}

export const clearValidate = (formRef, props) => {
  if (formRef) {
    formRef.clearValidate(props)
  }
}

export const loginRules = {
  phone: [requiredRule('请输入手机号'), phoneRule],
  password: [requiredRule('请输入密码'), lengthRule(6, 20, '密码长度为6-20位')],
  code: [requiredRule('请输入验证码'), lengthRule(4, 6, '验证码长度为4-6位')]
}

export const registerRules = {
  phone: [requiredRule('请输入手机号'), phoneRule],
  password: [requiredRule('请输入密码'), passwordRule],
  confirmPassword: [
    requiredRule('请确认密码'),
    {
      validator: (rule, value, callback, source) => {
        if (value !== source.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  code: [requiredRule('请输入验证码')]
}

export const taskCreateRules = {
  categoryId: [createSelectRule('任务类型')],
  pickupAddress: [createRequiredRule('取件地址')],
  deliveryAddress: [createRequiredRule('送达地址')],
  itemDescription: [createRequiredRule('物品描述'), lengthRule(5, 200, '物品描述长度为5-200字')],
  reward: [requiredRule('请设置赏金'), amountRule],
  deadline: [createSelectRule('截止时间')]
}

export const addressRules = {
  name: [createRequiredRule('收货人姓名'), lengthRule(2, 20)],
  phone: [createRequiredRule('联系电话'), phoneRule],
  address: [createRequiredRule('详细地址'), lengthRule(5, 100)]
}

export const withdrawRules = {
  amount: [
    requiredRule('请输入提现金额'),
    {
      validator: (rule, value, callback) => {
        if (isNaN(Number(value))) {
          callback(new Error('请输入有效的金额'))
        } else if (Number(value) < 1) {
          callback(new Error('最低提现金额为1元'))
        } else if (Number(value) > 5000) {
          callback(new Error('单次提现金额不能超过5000元'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

export const evaluationRules = {
  score: [createSelectRule('评分')],
  content: [lengthRule(0, 200, '评价内容不能超过200字')]
}
