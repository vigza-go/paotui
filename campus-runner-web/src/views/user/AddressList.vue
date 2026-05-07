<template>
  <div class="address-list">
    <el-card>
      <template #header>
        <div class="header">
          <span>我的地址</span>
          <el-button type="primary" @click="showEditDialog()">新增地址</el-button>
        </div>
      </template>
      
      <el-empty v-if="addresses.length === 0" description="暂无地址" />
      
      <div class="address-item" v-for="addr in addresses" :key="addr.id">
        <div class="info">
          <div class="name-phone">
            <span class="name">{{ addr.name }}</span>
            <span class="phone">{{ addr.phone }}</span>
            <el-tag v-if="addr.isDefault" type="danger" size="small">默认</el-tag>
          </div>
          <div class="address">{{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.address }}</div>
        </div>
        <div class="actions">
          <el-button type="primary" text @click="setDefault(addr)" v-if="!addr.isDefault">设为默认</el-button>
          <el-button type="primary" text @click="showEditDialog(addr)">编辑</el-button>
          <el-button type="danger" text @click="handleDelete(addr.id)">删除</el-button>
        </div>
      </div>
    </el-card>
    
    <el-dialog v-model="editVisible" :title="editForm.id ? '编辑地址' : '新增地址'" width="500px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="收件人">
          <el-input v-model="editForm.name" placeholder="请输入收件人姓名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="所在地区">
          <el-input v-model="editForm.district" placeholder="如: XX大学XX校区" />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="editForm.address" type="textarea" :rows="2" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="地址标签">
          <el-radio-group v-model="editForm.tag">
            <el-radio value="宿舍">宿舍</el-radio>
            <el-radio value="教学楼">教学楼</el-radio>
            <el-radio value="图书馆">图书馆</el-radio>
            <el-radio value="其他">其他</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="editForm.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAddresses, createAddress, updateAddress, deleteAddress, setDefaultAddress } from '@/api/address'
import { ElMessage, ElMessageBox } from 'element-plus'

const addresses = ref([])
const editVisible = ref(false)
const editForm = reactive({
  id: null,
  name: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  address: '',
  tag: '宿舍',
  isDefault: 0
})

const loadAddresses = async () => {
  const res = await getAddresses()
  addresses.value = res.data || []
}

const showEditDialog = (addr) => {
  if (addr) {
    Object.assign(editForm, addr)
  } else {
    Object.assign(editForm, {
      id: null,
      name: '',
      phone: '',
      province: '',
      city: '',
      district: '',
      address: '',
      tag: '宿舍',
      isDefault: 0
    })
  }
  editVisible.value = true
}

const handleSave = async () => {
  if (!editForm.name || !editForm.phone || !editForm.address) {
    ElMessage.warning('请填写完整信息')
    return
  }
  
  if (editForm.id) {
    await updateAddress(editForm)
  } else {
    await createAddress(editForm)
  }
  
  ElMessage.success('保存成功')
  editVisible.value = false
  loadAddresses()
}

const setDefault = async (addr) => {
  await setDefaultAddress(addr.id)
  ElMessage.success('已设为默认地址')
  loadAddresses()
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确定删除该地址吗？', '提示')
  await deleteAddress(id)
  ElMessage.success('删除成功')
  loadAddresses()
}

onMounted(() => {
  loadAddresses()
})
</script>

<style lang="scss" scoped>
.address-list {
  .header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .address-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 15px;
    border-bottom: 1px solid #eee;
    
    &:last-child {
      border-bottom: none;
    }
    
    .info {
      .name-phone {
        margin-bottom: 8px;
        
        .name {
          font-weight: 500;
          margin-right: 10px;
        }
        
        .phone {
          color: #666;
          margin-right: 10px;
        }
      }
      
      .address {
        color: #999;
        font-size: 13px;
      }
    }
    
    .actions {
      display: flex;
      gap: 10px;
    }
  }
}
</style>
